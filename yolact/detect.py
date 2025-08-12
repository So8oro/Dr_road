import os
import json
import argparse
from typing import List, Dict, Any, Tuple

import cv2
import numpy as np
import torch

from data import set_cfg, cfg
from yolact import Yolact
from utils.augmentations import FastBaseTransform
from layers.output_utils import postprocess
from typing import Optional

# -----------------------------
# 클래스 정책 및 맵 (1-based 키)
# -----------------------------
CLASS_SETTINGS = {
    1:  {"check": False, "thr": 0.00},  # Road
    2:  {"check": False, "thr": 0.00},  # Parking
    3:  {"check": True,  "thr": 0.50},  # Crosswalk - Plain
    4:  {"check": True,  "thr": 0.70},  # Lane Marking - Dashed Line
    5:  {"check": True,  "thr": 0.95},  # Lane Marking - Straight Line
    6:  {"check": True,  "thr": 0.95},  # Lane Marking - Zigzag Line
    7:  {"check": True,  "thr": 0.95},  # Arrow (Left)
    8:  {"check": True,  "thr": 0.95},  # Arrow (Other)
    9:  {"check": True,  "thr": 0.95},  # Arrow (Right)
    10: {"check": True,  "thr": 0.95},  # Arrow (Split Left or Straight)
    11: {"check": True,  "thr": 0.95},  # Arrow (Split Right or Straight)
    12: {"check": True,  "thr": 0.95},  # Arrow (Straight)
    13: {"check": True,  "thr": 0.70},  # Lane Marking - Crosswalk
    14: {"check": True,  "thr": 0.30},  # Lane Marking - Give Way (Row)
    15: {"check": True,  "thr": 0.95},  # Lane Marking - Give Way (Single)
    16: {"check": True,  "thr": 0.30},  # Hatched (Chevron)
    17: {"check": True,  "thr": 0.30},  # Hatched (Diagonal)
    18: {"check": False, "thr": 0.00},  # Lane Marking - Other
    19: {"check": True,  "thr": 0.95},  # Stop Line
    20: {"check": False, "thr": 0.00},  # Symbol (Bicycle)
    21: {"check": False, "thr": 0.00},  # Symbol (Other)
    22: {"check": False, "thr": 0.00},  # Text
}

GLOBAL_MASK_THRESHOLD = 0.30

# -----------------------------
# 외곽선 정리 + 보간
# -----------------------------
def straighten_contour(mask_bin: np.ndarray, epsilon_ratio: float = 0.02, gap_thr: int = 5) -> np.ndarray:
    mask_u8 = mask_bin.astype(np.uint8) * 255
    contours, _ = cv2.findContours(mask_u8, cv2.RETR_EXTERNAL, cv2.CHAIN_APPROX_SIMPLE)
    if not contours:
        return mask_bin

    new_mask = np.zeros_like(mask_u8)
    for cnt in contours:
        if len(cnt) < 3:
            continue
        epsilon = epsilon_ratio * cv2.arcLength(cnt, True)
        approx = cv2.approxPolyDP(cnt, epsilon, True)

        pts = approx.reshape(-1, 2)
        if len(pts) < 3:
            continue

        fixed = [tuple(pts[0])]
        for p in pts[1:]:
            if np.linalg.norm(np.array(p) - np.array(fixed[-1])) > gap_thr:
                fixed.append(tuple(p))
            else:
                fixed.append(tuple(p))
        fixed = np.array(fixed, dtype=np.int32)
        cv2.fillPoly(new_mask, [fixed], 255)

    kernel = cv2.getStructuringElement(cv2.MORPH_RECT, (3, 3))
    new_mask = cv2.morphologyEx(new_mask, cv2.MORPH_CLOSE, kernel, iterations=1)
    return new_mask > 0

def shadow_correct_global(bgr: np.ndarray,
                          v_low_pct: int = 35,
                          s_high_thr: int = 170,
                          alpha: float = 1.35,
                          beta: float = 10.0) -> np.ndarray:
    """전체 이미지에서 그림자 영역을 찾아 V 채널을 승산/가감으로 보정."""
    hsv = cv2.cvtColor(bgr, cv2.COLOR_BGR2HSV)
    H, S, V = [hsv[..., i].astype(np.float32) for i in range(3)]

    v_thr = np.percentile(V, v_low_pct)
    shadow_mask = (V <= v_thr) & (S <= s_high_thr)

    V_corr = V.copy()
    V_corr[shadow_mask] = np.clip(V[shadow_mask] * alpha + beta, 0, 255)

    # 약간의 채도 완화로 색 왜곡 줄이기
    S_corr = S.copy()
    S_corr[shadow_mask] = np.clip(S[shadow_mask] * 0.9, 0, 255)

    hsv_corr = np.stack([H, S_corr, V_corr], axis=-1).astype(np.uint8)
    return cv2.cvtColor(hsv_corr, cv2.COLOR_HSV2BGR)


# -----------------------------
# 페인트(흰/노랑) 분할
# -----------------------------
def infer_paint_mask(bgr: np.ndarray, inst_mask: np.ndarray) -> np.ndarray:
    hsv = cv2.cvtColor(bgr, cv2.COLOR_BGR2HSV)
    lab = cv2.cvtColor(bgr, cv2.COLOR_BGR2LAB)

    H, S, V = [hsv[..., i] for i in range(3)]
    L = lab[..., 0]

    # 화이트 / 옐로우 규칙 (고정 임계)
    white = ((V >= 200) & (S <= 70)) | (L >= 200)
    yellow = (H >= 15) & (H <= 40) & (S >= 60) & (V >= 120)

    paint = (white | yellow) & inst_mask

    paint_u8 = paint.astype(np.uint8) * 255
    kernel = cv2.getStructuringElement(cv2.MORPH_ELLIPSE, (3, 3))
    paint_u8 = cv2.morphologyEx(paint_u8, cv2.MORPH_CLOSE, kernel, iterations=1)
    paint_u8 = cv2.morphologyEx(paint_u8, cv2.MORPH_OPEN,  kernel, iterations=1)
    return paint_u8 > 0

# -----------------------------
# 인스턴스 손상 계산
# -----------------------------
def compute_damage_for_instance(
    bgr: np.ndarray,
    mask_prob: np.ndarray,
    class_id_1based: int,
    corr_factor: float,            # 손상률 보정값
    dmg_threshold: float,          # 손상 판정 임계값
    base_brightness_thr: float = 160.0   # 1차 절대 밝기 기준
) -> Tuple[float, Dict[str, int], bool]:

    # 1) 인스턴스 마스크 필터링 (전역 threshold 사용)
    inst_bin = (mask_prob >= GLOBAL_MASK_THRESHOLD)
    if inst_bin.sum() == 0:
        return 0.0, {"x1": 0, "y1": 0, "x2": 0, "y2": 0}, False

    inst_bin = straighten_contour(inst_bin, epsilon_ratio=0.02, gap_thr=5)
    if inst_bin.sum() == 0:
        return 0.0, {"x1": 0, "y1": 0, "x2": 0, "y2": 0}, False

    # 2) 밝기 점수 계산
    hsv = cv2.cvtColor(bgr, cv2.COLOR_BGR2HSV)
    lab = cv2.cvtColor(bgr, cv2.COLOR_BGR2LAB)
    V = hsv[..., 2].astype(np.float32)
    L = lab[..., 0].astype(np.float32)
    score = 0.6 * V + 0.4 * L

    # 3) 1차 필터: 절대 밝기 기준
    first_candidates = inst_bin & (score >= base_brightness_thr)
    if first_candidates.sum() == 0:
        return 0.0, {"x1": 0, "y1": 0, "x2": 0, "y2": 0}, False

    # 4) 평균 밝기 계산 (1차 후보 기준)
    mean_score = score[first_candidates].mean()

    # 5) 2차 필터: 평균 × 0.6 이상
    ratio = 0.6
    thr_score = mean_score * ratio
    paint_mask = first_candidates & (score >= thr_score)

    # 6) 면적
    mask_area = float(inst_bin.sum())
    paint_area_before = float(first_candidates.sum())
    paint_area_after = float(paint_mask.sum())

    if mask_area == 0:
        return 0.0, {"x1": 0, "y1": 0, "x2": 0, "y2": 0}, False

    # 7) 손상률
    dmg = 1.0 - (paint_area_after / (mask_area * corr_factor))
    dmg = float(np.clip(dmg, 0.0, 1.0))

    # 디버그 출력
    corrected_area = mask_area * corr_factor
    print(
        f"[DamageCalc] class_id={class_id_1based} | "
        f"mask_area={mask_area:.0f}px | "
        f"paint_area_before={paint_area_before:.0f}px | "
        f"paint_area_after={paint_area_after:.0f}px | "
        f"mean_score={mean_score:.2f} | "
        f"thr(score)=mean*{ratio:.2f}={thr_score:.2f} | "
        f"base_brightness_thr={base_brightness_thr} | "
        f"corrected_area={corrected_area:.1f}px | dmg={dmg:.4f}"
    )

    # 8) BBox
    ys, xs = np.where(inst_bin)
    y1, y2 = int(ys.min()), int(ys.max())
    x1, x2 = int(xs.min()), int(xs.max())

    return dmg, {"x1": x1, "y1": y1, "x2": x2, "y2": y2}, (dmg >= dmg_threshold)



# -----------------------------
# YOLACT 추론
# -----------------------------
def yolact_infer_single_image(net, img_bgr: np.ndarray, score_thr: float = 0.0):
    frame = torch.from_numpy(img_bgr).cuda() if torch.cuda.is_available() else torch.from_numpy(img_bgr)
    frame = frame.float()
    with torch.no_grad():
        batch = FastBaseTransform()(frame.unsqueeze(0))
        if torch.cuda.is_available():
            batch = batch.cuda()
        preds = net(batch)

        h, w = img_bgr.shape[:2]
        classes, scores, boxes, masks = postprocess(
            preds, w, h, score_threshold=score_thr
        )

        to_np = lambda x: x.detach().cpu().numpy() if isinstance(x, torch.Tensor) else x
        classes, scores, boxes, masks = map(to_np, (classes, scores, boxes, masks))

        if masks is None:
            return np.array([]), np.array([]), np.zeros((0, h, w), dtype=np.float32)
        if masks.ndim == 3 and masks.shape[0] in (h, w):
            masks = np.transpose(masks, (2, 0, 1))
        elif masks.ndim == 4 and masks.shape[-1] == 1:
            masks = masks[..., 0]

        return classes.astype(np.int32), scores.astype(np.float32), masks.astype(np.float32)

# -----------------------------
# 손상 리스트/시각화
# -----------------------------
def build_damage_list_and_bboxes(
    bgr: np.ndarray,
    class_ids: np.ndarray,   # (N,) 0-based
    scores: np.ndarray,      # (N,)
    masks: np.ndarray,       # (N,H,W)
    score_thr: float,
    dmg_threshold: float
) -> Tuple[Dict[str, List[Dict[str, Any]]], List[Dict[str, Any]]]:
    out = {"box": []}
    instances = []

    if class_ids.size == 0:
        return out, instances

    class_names = getattr(cfg.dataset, "class_names", None)
    num_classes = len(class_names) if class_names is not None else None

    for i in range(len(class_ids)):
        idx0 = int(class_ids[i])  # 0-based from model

        # 방어: class_names 범위 체크
        if num_classes is not None:
            if idx0 < 0 or idx0 >= num_classes:
                continue

        # 정책은 1-based 키를 사용 → 변환
        cid1 = idx0 + 1
        cs = CLASS_SETTINGS.get(cid1, None)
        if cs is None or not cs["check"]:
            # check=False인 클래스는 여기서 즉시 배제 (예: Road, Parking 등)
            continue

        score = float(scores[i])
        if score < score_thr:
            continue

        thr = float(cs["thr"])
        dmg, bbox, is_dmg = compute_damage_for_instance(
            bgr=bgr, mask_prob=masks[i], class_id_1based=cid1, corr_factor=thr, dmg_threshold=dmg_threshold
        )
        
        if not is_dmg:
            continue

        x_c = int((bbox["x1"] + bbox["x2"]) / 2)
        y_c = int((bbox["y1"] + bbox["y2"]) / 2)

        # 이름은 항상 0-based 인덱스로 취득
        if class_names is not None and 0 <= idx0 < len(class_names):
            category_name = class_names[idx0]
        else:
            category_name = f"class_{cid1}"

        out["box"].append({
            "category": category_name,
            "dmg_perc": round(dmg, 3),
            "x": x_c,
            "y": y_c
        })

        instances.append({
            "bbox": [bbox["x1"], bbox["y1"], bbox["x2"], bbox["y2"]],
            "dmg_perc": float(dmg)
        })

    return out, instances

def draw_instance_bboxes(bgr: np.ndarray, instances: List[Dict[str, Any]], color=(0, 0, 255), thickness=2) -> np.ndarray:
    out = bgr.copy()
    for inst in instances:
        x1, y1, x2, y2 = inst["bbox"]
        cv2.rectangle(out, (x1, y1), (x2, y2), color, thickness)
    return out

# -----------------------------
# 메인
# -----------------------------
def main():
    parser = argparse.ArgumentParser()
    parser.add_argument("--weights",    type=str, default="weights/yolact_mapillary_134_150000.pth")
    parser.add_argument("--config",     type=str, default="yolact_resnet50_mapillary_config")
    parser.add_argument("--image",      type=str, default="road.jpg")
    parser.add_argument("--output_dir", type=str, default="output")
    parser.add_argument("--score_thr",  type=float, default=0.5)
    parser.add_argument("--dmg_thr",    type=float, default=0.2)
    parser.add_argument("--no_cuda",    action="store_true", help="CUDA 사용 안 함")
    args = parser.parse_args()

    os.makedirs(args.output_dir, exist_ok=True)

    set_cfg(args.config)
    net = Yolact()
    net.load_weights(args.weights)
    net.eval()
    if not args.no_cuda and torch.cuda.is_available():
        net = net.cuda()
        torch.backends.cudnn.benchmark = True

    # 원본 읽기
    bgr = cv2.imread(args.image)
    if bgr is None:
        raise FileNotFoundError(f"이미지를 찾을 수 없습니다: {args.image}")
    
    # 1) 전역 그림자 보정 (탐지에 쓰지 않고, 색/손상 계산에 사용)
    bgr_corr = shadow_correct_global(bgr)
    
    # 2) 탐지(YOLACT)는 원본으로
    class_ids, scores, masks = yolact_infer_single_image(net, bgr, score_thr=args.score_thr)
    
    # 3) 손상 계산은 보정된 이미지로
    dmg_json, instances = build_damage_list_and_bboxes(
        bgr=bgr_corr,
        class_ids=class_ids,
        scores=scores,
        masks=masks,
        score_thr=args.score_thr,
        dmg_threshold=args.dmg_thr
    )


    json_path = os.path.join(args.output_dir, "damage.json")
    with open(json_path, "w", encoding="utf-8") as f:
        json.dump(dmg_json, f, ensure_ascii=False, indent=2)

    vis = draw_instance_bboxes(bgr, instances, color=(0, 0, 255), thickness=2)
    vis_path = os.path.join(args.output_dir, "vis.jpg")
    cv2.imwrite(vis_path, vis)

    print(f"Saved: {json_path}")
    print(f"Saved: {vis_path}")

if __name__ == "__main__":
    main()
    
    @classmethod
    def get_settings(cls, class_id_1based: int) -> Optional[Dict]:
        """클래스 설정 반환"""
        return cls.SETTINGS.get(class_id_1based)
    
    @classmethod
    def should_check(cls, class_id_1based: int) -> bool:
        """손상률 계산 여부 확인"""
        settings = cls.get_settings(class_id_1based)
        return settings["check"] if settings else False
    
    @classmethod
    def get_correction_factor(cls, class_id_1based: int) -> float:
        """보정값 반환"""
        settings = cls.get_settings(class_id_1based)
        return settings["correction_factor"] if settings else 1.0
    
    @classmethod
    def get_name(cls, class_id_1based: int) -> str:
        """클래스 이름 반환"""
        settings = cls.get_settings(class_id_1based)
        return settings["name"] if settings else f"Unknown_{class_id_1based}"
