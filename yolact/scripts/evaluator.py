# evaluator.py
# YOLACT eval.py를 세션 형태로 감싸는 래퍼
from types import SimpleNamespace
from pathlib import Path
import os
import torch
import torch.backends.cudnn as cudnn

# eval.py 내부 API 가져오기
import detect as E
from data import cfg, set_cfg
from utils.functions import SavePath
from yolact import Yolact
from utils.augmentations import FastBaseTransform  # (간접 의존성 방지용 가짜 사용)
from layers.output_utils import postprocess
import cv2
import numpy as np

class EvalSession:
    """
    한 번만 모델 로드하고, 여러 번 infer_dir() 호출할 수 있는 세션.
    C++ PyEvaluator가 import 해서 사용.
    """
    def __init__(self, weight_path: str, score_thresh: float):
        weight_path = str(weight_path)
        score_thresh = float(score_thresh)

        # ---- eval.py가 기대하는 전역 args를 구성 (최소 필수) ----
        # eval.py 곳곳에서 E.args.* 를 참조하므로, 필요한 필드만 채워줍니다.
        E.args = SimpleNamespace(
            # NMS/디스플레이 관련
            fast_nms=True,
            cross_class_nms=False,
            display_masks=True,
            display_bboxes=True,
            display_text=True,
            display_scores=True,
            display_lincomb=False,
            crop=True,
            display_fps=False,

            # 처리 개수 / 임계치
            top_k=5,
            score_threshold=score_thresh,

            # 런타임 모드
            display=False,
            benchmark=False,
            no_bar=True,
            no_sort=False,
            shuffle=False,
            no_hash=False,
            mask_proto_debug=False,
            emulate_playback=False,

            # 데이터/입출력 관련 (여긴 infer_dir에서 매번 바꿔치기)
            image=None,
            images=None,
            video=None,
            video_multiframe=1,

            # COCO json 출력 비활성화
            output_coco_json=False,
            output_web_json=False,
            web_det_path="web/dets/",
            ap_data_file="results/ap_data.pkl",
            bbox_det_file="results/bbox_detections.json",
            mask_det_file="results/mask_detections.json",

            # 기타
            seed=None,
            cuda=torch.cuda.is_available(),
            config=None,
            dataset=None,
            resume=False
        )

        # ---- config 추론 (eval.py의 __main__ 로직 일부 이식) ----
        # config이 명시 안된 경우, weight 파일명에서 모델명 파싱
        
        E.args.config = 'yolact_mapillary_config'
        set_cfg(E.args.config)
        
        # ---- 장치/텐서 타입 설정 ----
        if E.args.cuda:
            cudnn.fastest = True
            torch.set_default_tensor_type('torch.cuda.FloatTensor')
        else:
            torch.set_default_tensor_type('torch.FloatTensor')

        # ---- 모델 로드 (1회) ----
        self.net = Yolact()
        self.net.load_weights(weight_path)
        self.net.eval()
        if E.args.cuda:
            self.net = self.net.cuda()

        # Yolact 후처리 옵션 반영
        self.net.detect.use_fast_nms = E.args.fast_nms
        self.net.detect.use_cross_class_nms = E.args.cross_class_nms

        # 결과 폴더 보장
        os.makedirs('results', exist_ok=True)

        # 세션 준비 완료
        self.score_thresh = score_thresh


    def infer_one(self, image_path: str, output_dir: str):
        import os, cv2, numpy as np, torch, traceback
        from utils.augmentations import FastBaseTransform
        from layers.output_utils import postprocess
        import eval as E
        try:
            os.makedirs(output_dir, exist_ok=True)

            frame = cv2.imread(image_path)
            if frame is None:
                return ""  # 읽기 실패 = 미검출 취급

            h, w = frame.shape[:2]
            device = torch.device('cuda') if E.args.cuda else torch.device('cpu')

            with torch.no_grad():
                img_t = torch.from_numpy(frame).to(device).float()   # HxWxC
                batch = FastBaseTransform()(img_t.unsqueeze(0))      # 1xCxHxW
                preds = self.net(batch)

                t = postprocess(
                    preds, w, h,
                    visualize_lincomb=E.args.display_lincomb,
                    crop_masks=E.args.crop,
                    score_threshold=E.args.score_threshold
                )

                # t: (classes, scores, boxes, masks[, ...])
                classes_t = t[0] if len(t) > 0 else torch.empty(0, dtype=torch.long, device=device)

                # scores는 텐서 or [box_scores, mask_scores] 리스트 → 안전 처리
                if isinstance(t[1], list):
                    scores_t = t[1][0] if len(t[1]) > 0 else torch.empty(0, device=device)
                else:
                    scores_t = t[1]

                # 길이 최소치로 정합성 맞추기
                n = min(int(classes_t.numel()), int(scores_t.numel()))
                if n == 0:
                    return ""

                classes_t = classes_t[:n]
                scores_t  = scores_t[:n]

                # Road 제거(이름 기반, 대소문자 무시)
                from data import cfg
                name_to_id = {str(nm).lower(): i for i, nm in enumerate(cfg.dataset.class_names)}
                road_id = name_to_id.get('road', None)
                if road_id is not None and classes_t.numel() > 0:
                    keep = classes_t != int(road_id)
                    if keep.numel() and not bool(keep.all()):
                        classes_t = classes_t[keep]
                        scores_t  = scores_t[keep]

                # 임계치 통과 개수
                if classes_t.numel() == 0 or scores_t.numel() == 0:
                    return ""
                num_kept = int((scores_t >= E.args.score_threshold).sum().item())
                if num_kept <= 0:
                    return ""

            # 검출 있음 → 결과 저장(박스/마스크 그려서)
            base = os.path.basename(image_path)
            name = '.'.join(base.split('.')[:-1]) + '.png'
            out_path = os.path.join(output_dir, name)
            with torch.no_grad():
                E.evalimage(self.net, image_path, out_path)
            return out_path

        except Exception:
            # C++ 쪽에서 내용 보이게 스택트레이스 포함
            raise RuntimeError(traceback.format_exc())

