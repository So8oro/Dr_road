#!/usr/bin/env python3
# -*- coding: utf-8 -*-

"""
사용 예:
  python mapillary_to_coco_550.py --base ../ \
      --config ../config_v2.0.json \
      --train_images ../training/images \
      --train_polygons ../training/polygons \
      --val_images ../validation/images \
      --val_polygons ../validation/polygons \
      --num_workers 8
"""

import os
import json
import math
import argparse
from typing import List, Dict, Tuple, Any, Optional

from PIL import Image, ImageDraw
import numpy as np
import cv2
from tqdm import tqdm
from concurrent.futures import ThreadPoolExecutor, as_completed


# ----------------------------- 카테고리 구성 -----------------------------

CROSSWALK_LABEL = "construction--flat--crosswalk-plain"
AMBIGUOUS_LABEL = "marking--discrete--ambiguous"


EXCLUDE_CONSTRUCTION_FLAT_OTHERS = True  # road/parking/crosswalk 외 construction--flat--* 제외

IMG_OUT_SIZE = 550


def load_config_labels(config_path: str) -> Dict[str, Dict[str, Any]]:
    with open(config_path, "r", encoding="utf-8") as f:
        cfg = json.load(f)
    labels = {}
    for item in cfg.get("labels", []):
        nm = item.get("name")
        if nm:
            labels[nm] = item
    return labels


def build_categories(config_labels: Dict[str, Dict[str, Any]]) -> Tuple[Dict[str, Dict[str, Any]], List[Dict[str, Any]], Dict[int, int]]:
    """
    반환:
      - category_map_by_label: {label_name: {"id": int, "name": readable, "supercategory": str, "orig_id": int}}
      - coco_categories: COCO 'categories' 리스트
      - origId_to_newId: { original_mapillary_id: new_category_id }
    규칙:
      1: Crosswalk-plain(instance)
      2+: marking--* (alphabetical by label_name), 단 ambiguous 제외
    """
    category_map_by_label: Dict[str, Dict[str, Any]] = {}
    coco_categories: List[Dict[str, Any]] = []
    origId_to_newId: Dict[int, int] = {}

    def readable_of(lbl: str, default: str) -> str:
        return config_labels.get(lbl, {}).get("readable", default)

    # Base category: Crosswalk only
    base_defs = [
        (CROSSWALK_LABEL, readable_of(CROSSWALK_LABEL, "Crosswalk - Plain"), "construction", 1),
    ]
    next_id = 2
    for lab, disp, supercat, fixed_id in base_defs:
        orig_id = config_labels.get(lab, {}).get("id")
        category_map_by_label[lab] = {
            "id": fixed_id,
            "name": disp,
            "supercategory": supercat,
            "orig_id": orig_id,
        }
        coco_categories.append({
            "id": fixed_id,
            "name": disp,
            "supercategory": supercat,
        })
        if isinstance(orig_id, int):
            origId_to_newId[orig_id] = fixed_id

    # Markings
    marking_labels = sorted([k for k in config_labels.keys() if k.startswith("marking--")])
    for lab in marking_labels:
        if lab == AMBIGUOUS_LABEL:
            continue
        disp = config_labels[lab].get("readable", lab)
        orig_id = config_labels[lab].get("id")
        category_map_by_label[lab] = {
            "id": next_id,
            "name": disp,
            "supercategory": "marking",
            "orig_id": orig_id,
        }
        coco_categories.append({
            "id": next_id,
            "name": disp,
            "supercategory": "marking",
        })
        if isinstance(orig_id, int):
            origId_to_newId[orig_id] = next_id
        next_id += 1

    return category_map_by_label, coco_categories, origId_to_newId



# ----------------------------- 기하/클리핑 유틸 -----------------------------

def sutherland_hodgman_clip_polygon_to_rect(
    polygon: List[Tuple[float, float]],
    x_min: float, y_min: float, x_max: float, y_max: float
) -> List[Tuple[float, float]]:
    """
    Convex rectangle [x_min, x_max] x [y_min, y_max]에 대해 Sutherland–Hodgman 클리핑
    """
    def clip_edge(points, edge):
        def inside(p):
            x, y = p
            if edge == "left":
                return x >= x_min
            if edge == "right":
                return x <= x_max
            if edge == "top":
                return y >= y_min
            if edge == "bottom":
                return y <= y_max
            return True

        def intersect(p1, p2):
            x1, y1 = p1
            x2, y2 = p2
            if edge in ("left", "right"):
                x_edge = x_min if edge == "left" else x_max
                if x2 != x1:
                    t = (x_edge - x1) / (x2 - x1)
                else:
                    t = 0.0
                t = max(0.0, min(1.0, t))
                return (x_edge, y1 + t * (y2 - y1))
            else:
                y_edge = y_min if edge == "top" else y_max
                if y2 != y1:
                    t = (y_edge - y1) / (y2 - y1)
                else:
                    t = 0.0
                t = max(0.0, min(1.0, t))
                return (x1 + t * (x2 - x1), y_edge)

        if not points:
            return []
        output = []
        S = points[-1]
        for E in points:
            if inside(E):
                if inside(S):
                    output.append(E)
                else:
                    output.append(intersect(S, E))
                    output.append(E)
            else:
                if inside(S):
                    output.append(intersect(S, E))
            S = E
        return output

    pts = polygon
    for edge in ("left", "right", "top", "bottom"):
        pts = clip_edge(pts, edge)
        if len(pts) < 3:
            # 더 이상 유효 폴리곤 없음
            return []
    return pts


def flatten_segmentation(polys: List[List[Tuple[float, float]]]) -> List[List[float]]:
    segms: List[List[float]] = []
    for p in polys:
        if len(p) >= 3:
            flat = []
            for x, y in p:
                flat.extend([float(x), float(y)])
            segms.append(flat)
    return segms


def draw_mask_from_polys(polys: List[List[Tuple[float, float]]], w: int, h: int) -> np.ndarray:
    """
    polys: 각 폴리곤은 [(x,y), ...]
    반환: 0/1 uint8 mask (h, w)
    """
    mask_img = Image.new("L", (w, h), 0)
    draw = ImageDraw.Draw(mask_img)
    for p in polys:
        if len(p) >= 3:
            draw.polygon([tuple(pt) for pt in p], outline=1, fill=1)
    return np.array(mask_img, dtype=np.uint8)


def tight_bbox_from_mask(mask: np.ndarray) -> List[float]:
    ys, xs = np.where(mask > 0)
    if xs.size == 0 or ys.size == 0:
        return [0.0, 0.0, 0.0, 0.0]
    x_min, x_max = float(xs.min()), float(xs.max())
    y_min, y_max = float(ys.min()), float(ys.max())
    # +1로 픽셀 포함하도록 (tight)
    return [x_min, y_min, x_max - x_min + 1.0, y_max - y_min + 1.0]


def contours_from_mask(mask: np.ndarray) -> List[List[float]]:
    """
    stuff(road)용: 외곽 컨투어를 COCO segm으로 추출
    """
    if mask.max() == 0:
        return []
    contours, _ = cv2.findContours(mask, cv2.RETR_EXTERNAL, cv2.CHAIN_APPROX_SIMPLE)
    segms: List[List[float]] = []
    for cnt in contours:
        if cnt.shape[0] < 3:
            continue
        flat = cnt.reshape(-1, 2).astype(np.float32).flatten().tolist()
        if len(flat) >= 6:
            segms.append(flat)
    return segms


# ----------------------------- 파일 처리 -----------------------------

def parse_polygons(obj: Dict[str, Any]) -> List[List[Tuple[float, float]]]:
    """
    Mapillary polygon 형식을 통일
    - 'polygon': [[x,y]...]
    - 'polygons': [ [[x,y]...], ... ]
    """
    out: List[List[Tuple[float, float]]] = []
    if "polygons" in obj and isinstance(obj["polygons"], list):
        for poly in obj["polygons"]:
            if isinstance(poly, list) and len(poly) >= 3:
                pts = [(float(x), float(y)) for x, y in poly]
                out.append(pts)
    elif "polygon" in obj and isinstance(obj["polygon"], list):
        poly = obj["polygon"]
        if len(poly) >= 3:
            pts = [(float(x), float(y)) for x, y in poly]
            out.append(pts)
    return out


EXCLUDED_MARKINGS = {
    AMBIGUOUS_LABEL
}

EXCLUDE_PREFIXES = (
    "human--",
    "object--vehicle--",
    "marking--discrete--symbol--",
    "marking--symbol--"
)

def filter_label(label: str) -> Optional[str]:
    """
    포함 대상:
      - CROSSWALK_LABEL
      - marking--* (단 EXCLUDED_MARKINGS 제외)
    """
    if not isinstance(label, str) or not label:
        return None
    if label.startswith(EXCLUDE_PREFIXES):
        return None
    if label.startswith("construction--flat--"):
        if label == CROSSWALK_LABEL:
            return label
        return None
    if label.startswith("marking--"):
        if label in EXCLUDED_MARKINGS:
            return None
        return label
    return None




def process_image_and_annotations(
    json_path: str,
    images_root: str,
    out_img_path: str,
    category_map_by_label: Dict[str, Dict[str, Any]],
    image_id: int,
) -> Tuple[Optional[Dict[str, Any]], List[Dict[str, Any]]]:

    
    with open(json_path, "r", encoding="utf-8") as f:
        data = json.load(f)

    # 이미지 파일명
    if "image" in data and isinstance(data["image"], dict) and "filename" in data["image"]:
        img_name = data["image"]["filename"]
    else:
        base = os.path.splitext(os.path.basename(json_path))[0]
        img_name = base + ".jpg"

    src_img_path = os.path.join(images_root, img_name)
    if not os.path.isfile(src_img_path):
        return None, []

    # 원본 로드, 하단 1/3 크롭, 550x550 리사이즈
    with Image.open(src_img_path) as im:
        im = im.convert("RGB")
        W, H = im.size
        cut_y = int(math.floor(H * (1.0 / 2.0)))
        bottom = im.crop((0, cut_y, W, H))
        cropped_h = H - cut_y
        resized = bottom.resize((IMG_OUT_SIZE, IMG_OUT_SIZE), resample=Image.BILINEAR)
        os.makedirs(os.path.dirname(out_img_path), exist_ok=True)
        resized.save(out_img_path, quality=95)

    # 스케일 (550 기준)
    sx = IMG_OUT_SIZE / float(W)
    sy = IMG_OUT_SIZE / float(cropped_h if cropped_h > 0 else 1)

    # 이미지 정보
    image_info = {
        "id": image_id,
        "file_name": os.path.basename(out_img_path),
        "width": IMG_OUT_SIZE,
        "height": IMG_OUT_SIZE,
    }

    objects = data.get("objects", [])
    annos: List[Dict[str, Any]] = []
    next_ann_local = 1

    # 클리핑 영역 (원본 좌표계)
    x_min, y_min = 0.0, float(cut_y)
    x_max, y_max = float(W), float(H)

    for obj in objects:
        raw_label = obj.get("label") or obj.get("category") or ""
        label = filter_label(raw_label)
        if not label:
            continue

        polys = parse_polygons(obj)
        if not polys:
            continue

        # 1) 하단 1/3 직사각형으로 클리핑
        clipped_polys: List[List[Tuple[float, float]]] = []
        for poly in polys:
            cp = sutherland_hodgman_clip_polygon_to_rect(poly, x_min, y_min, x_max, y_max)
            if len(cp) >= 3:
                clipped_polys.append(cp)
        if not clipped_polys:
            continue

        # 2) (x, y - cut_y) 평행이동 -> 3) (sx, sy) 스케일
        def transform(p):
            return ((p[0]) * sx, (p[1] - y_min) * sy)

        transformed_polys: List[List[Tuple[float, float]]] = []
        for cp in clipped_polys:
            tp = [transform(pt) for pt in cp]
            tp = [
                (min(max(0.0, x), IMG_OUT_SIZE - 1e-3), min(max(0.0, y), IMG_OUT_SIZE - 1e-3))
                for x, y in tp
            ]
            if len(tp) >= 3:
                transformed_polys.append(tp)
        if not transformed_polys:
            continue

        # 카테고리 매핑
        cat_info = category_map_by_label.get(label)
        if not cat_info:
            continue

        # 마스크/면적/타이트 bbox
        mask = draw_mask_from_polys(transformed_polys, IMG_OUT_SIZE, IMG_OUT_SIZE)
        if mask.sum() <= 0:
            continue
        bbox = tight_bbox_from_mask(mask)
        segm = flatten_segmentation(transformed_polys)
        area = float(mask.sum())

        annos.append({
            "id": next_ann_local,
            "image_id": image_id,
            "category_id": cat_info["id"],
            "segmentation": segm,
            "area": area,
            "bbox": bbox,
            "iscrowd": 0,
        })
        next_ann_local += 1

    return image_info, annos



# ----------------------------- COCO 생성 파이프라인 -----------------------------

def ensure_dirs(base_out: str):
    os.makedirs(os.path.join(base_out, "images", "train2017"), exist_ok=True)
    os.makedirs(os.path.join(base_out, "images", "val2017"), exist_ok=True)
    os.makedirs(os.path.join(base_out, "annotations"), exist_ok=True)


def write_class_txt(
    class_txt_path: str,
    coco_categories: List[Dict[str, Any]],
    category_map_by_label: Dict[str, Dict[str, Any]],
):
    # 카테고리 id 기준 정렬
    cats_sorted = sorted(coco_categories, key=lambda c: c["id"])
    class_names = tuple(c["name"] for c in cats_sorted)

    # Mapillary 원본 id -> 새 id 매핑
    label_orig_to_new: Dict[int, int] = {}
    for lab, info in category_map_by_label.items():
        orig = info.get("orig_id")
        new = info.get("id")
        if isinstance(orig, int):
            label_orig_to_new[orig] = new

    # 파일 작성 (예시 포맷 준수)
    with open(class_txt_path, "w", encoding="utf-8") as f:
        f.write("# Mapillary category names in order of their “id” fields\n")
        f.write("MAPILLARY_CLASSES = (\n")
        for name in class_names:
            f.write(f'    "{name}",\n')
        f.write(")\n\n")
        f.write("# Mapping from original Mapillary category ID to the zero-based index into MAPILLARY_CLASSES (plus 1 for one-based)\n")
        f.write("MAPILLARY_LABEL_MAP = {\n")
        for k in sorted(label_orig_to_new.keys()):
            f.write(f"    {k}: {label_orig_to_new[k]},\n")
        f.write("}\n")


def _worker_process_one(
    task: Tuple[int, str, str],
    images_root: str,
    category_map_by_label: Dict[str, Dict[str, Any]],
) -> Tuple[int, Optional[Dict[str, Any]], List[Dict[str, Any]]]:
    """
    멀티스레드 워커: (image_id, json_path, out_img_path) -> (image_id, image_info, anns)
    """
    image_id, json_path, out_img_path = task
    image_info, anns = process_image_and_annotations(
        json_path=json_path,
        images_root=images_root,
        out_img_path=out_img_path,
        category_map_by_label=category_map_by_label,
        image_id=image_id,
    )
    return image_id, image_info, anns


def convert_split(
    split_name: str,
    images_root: str,
    polygons_root: str,
    base_out: str,
    category_map_by_label: Dict[str, Dict[str, Any]],
    coco_categories: List[Dict[str, Any]],
    start_image_id: int,
    start_ann_id: int,
    num_workers: int = 1,
) -> Tuple[int, int, Dict[str, Any]]:
    """
    split_name: "train2017" or "val2017"
    반환: (next_image_id, next_ann_id, coco_partial)
    """
    img_out_dir = os.path.join(base_out, "images", split_name)
    ann_out_path = os.path.join(base_out, "annotations", f"instances_{split_name}.json")

    # COCO 구조
    coco = {
        "info": {},
        "licenses": [],
        "images": [],
        "annotations": [],
        "categories": coco_categories,
    }

    # JSON 목록
    json_files = sorted([os.path.join(polygons_root, f) for f in os.listdir(polygons_root) if f.endswith(".json")])

    # 태스크 준비: image_id 미리 할당
    tasks: List[Tuple[int, str, str]] = []
    image_id = start_image_id
    for jp in json_files:
        base = os.path.splitext(os.path.basename(jp))[0]
        out_img_path = os.path.join(img_out_dir, base + ".jpg")
        tasks.append((image_id, jp, out_img_path))
        image_id += 1

    # 실행: 멀티스레딩
    results: List[Tuple[int, Optional[Dict[str, Any]], List[Dict[str, Any]]]] = []

    if num_workers is None or num_workers < 1:
        num_workers = 1

    if num_workers == 1:
        # 순차 처리 (기존 방식과 동일)
        pbar = tqdm(tasks, desc=f"[{split_name}]", total=len(tasks))
        for t in pbar:
            results.append(_worker_process_one(t, images_root, category_map_by_label))
    else:
        with ThreadPoolExecutor(max_workers=num_workers) as ex:
            futures = {
                ex.submit(_worker_process_one, t, images_root, category_map_by_label): t[0]
                for t in tasks
            }
            for _ in tqdm(as_completed(futures), total=len(futures), desc=f"[{split_name}]"):
                pass  # just for progress
            # 수집 (as_completed에서 결과를 바로 모아도 되지만, 한 번 더 안전하게 결과 추출)
            for fut in futures:
                results.append(fut.result())

    # 결과 정렬: image_id 기준 (deterministic)
    results.sort(key=lambda x: x[0])

    # ann_id 재할당 및 COCO 채우기
    ann_id = start_ann_id
    valid_image_count = 0
    total_ann_count = 0

    for _img_id, image_info, anns in results:
        if image_info is None:
            continue
        # 글로벌 id 재할당
        for a in anns:
            a["id"] = ann_id
            ann_id += 1
        coco["images"].append(image_info)
        coco["annotations"].extend(anns)
        valid_image_count += 1
        total_ann_count += len(anns)

    # 저장
    with open(ann_out_path, "w", encoding="utf-8") as f:
        json.dump(coco, f, indent=2, ensure_ascii=False)

    next_image_id = start_image_id + len(json_files)
    next_ann_id = ann_id

    return next_image_id, next_ann_id, coco


def main():
    ap = argparse.ArgumentParser(description="Mapillary -> COCO (550x550, bottom 1/2 crop, markings+crosswalk only, no road/parking, multithreaded)")
    ap.add_argument("--base", type=str, default="../", help="Base directory (for output root 550/coco)")
    ap.add_argument("--config", type=str, default="../config_v2.0.json", help="Path to config_v2.0.json")
    ap.add_argument("--train_images", type=str, default="../training/images", help="Path to training/images")
    ap.add_argument("--train_polygons", type=str, default="../training/polygons", help="Path to training/polygons")
    ap.add_argument("--val_images", type=str, default="../validation/images", help="Path to validation/images")
    ap.add_argument("--val_polygons", type=str, default="../validation/polygons", help="Path to validation/polygons")
    ap.add_argument("--num_workers", type=int, default=16, help="Number of worker threads for parallel processing (>=1)")
    args = ap.parse_args()

    base_out = os.path.join(args.base, "550", "coco")
    ensure_dirs(base_out)

    cfg_labels = load_config_labels(args.config)
    category_map_by_label, coco_categories, _orig_to_new = build_categories(cfg_labels)

    next_img_id, next_ann_id, coco_train = convert_split(
        split_name="train2017",
        images_root=args.train_images,
        polygons_root=args.train_polygons,
        base_out=base_out,
        category_map_by_label=category_map_by_label,
        coco_categories=coco_categories,
        start_image_id=1,
        start_ann_id=1,
        num_workers=args.num_workers,
    )

    _, _, coco_val = convert_split(
        split_name="val2017",
        images_root=args.val_images,
        polygons_root=args.val_polygons,
        base_out=base_out,
        category_map_by_label=category_map_by_label,
        coco_categories=coco_categories,
        start_image_id=next_img_id,
        start_ann_id=next_ann_id,
        num_workers=args.num_workers,
    )

    class_txt_path = os.path.join(base_out, "annotations", "class.txt")
    write_class_txt(
        class_txt_path=class_txt_path,
        coco_categories=coco_categories,
        category_map_by_label=category_map_by_label,
    )

    print("Done.")
    print(f"- Train images/anns: {len(coco_train['images'])} / {len(coco_train['annotations'])}")
    print(f"- Val images/anns  : {len(coco_val['images'])} / {len(coco_val['annotations'])}")
    print(f"- Output root      : {base_out}")



if __name__ == "__main__":
    main()
