# convert.py 상단에 추가
import sys
sys.path.insert(0, '/home/j-i13a104/solbin')  # yolact 루트

from torchvision.ops import batched_nms
from yolact.layers.functions.detection import Detect

def custom_call(self, batch_idx, conf_preds, decoded_boxes, mask_data, inst_data):
    """
    Detect.__call__ 을 완전히 덮어써서
    traditional_nms 대신 torchvision.ops.batched_nms 만 사용합니다.
    """
    # 1) score 계산 (softmax → background 제외)
    scores_all = conf_preds[batch_idx].softmax(dim=1)
    scores, classes = scores_all[:, 1:].max(dim=1)

    # 2) 해당 배치의 box, mask 가져오기
    boxes = decoded_boxes[batch_idx]
    masks = mask_data[batch_idx]

    # 3) conf_thresh 이하 제거
    keep = scores > self.conf_thresh
    boxes, masks, scores, classes = (
        boxes[keep], masks[keep], scores[keep], classes[keep]
    )

    # 4) batched_nms
    keep_idx = batched_nms(boxes, scores, classes, self.nms_thresh)

    # 5) 최종 필터링된 결과 리턴
    return boxes[keep_idx], masks[keep_idx], classes[keep_idx], scores[keep_idx]

# monkey‐patch — Detect 객체의 __call__ 자체를 교체
Detect.__call__ = custom_call

import sys
import types
import argparse

import torch
import torch.nn as nn
import torch.onnx

# ---------------------------------------------------
# 0) YOLACT 패키지 루트 경로를 PYTHONPATH에 추가
# ---------------------------------------------------
sys.path.insert(0, '/home/j-i13a104/solbin')

# ---------------------------------------------------
# 1) Cython NMS 모듈을 fake 모듈로 대체
#    (wrapper 를 통해 dets, iou_thresh 시그니처 매칭)
# ---------------------------------------------------
from torchvision.ops import nms as tv_nms
import numpy as np

fake_nms_mod = types.ModuleType("utils.cython_nms")

def nms_wrapper(dets: np.ndarray, iou_thresh: float) -> np.ndarray:
    """
    dets: (N, 5) numpy array [x1, y1, x2, y2, score]
    iou_thresh: NMS IoU threshold
    반환: 유지할 인덱스의 numpy array (int32)
    """
    # 1) numpy → tensor
    dets_t = torch.from_numpy(dets).float().cuda()
    boxes  = dets_t[:, :4]
    scores = dets_t[:, 4]

    # 2) torchvision NMS 호출
    keep = tv_nms(boxes, scores, iou_thresh)

    # 3) tensor → numpy (int32)
    return keep.cpu().numpy().astype(np.int32)

# fake 모듈에 붙이기
fake_nms_mod.nms = nms_wrapper

# sys.modules 에 등록해서 yolact 가 import 할 때 이 모듈을 사용하도록 강제
sys.modules["utils.cython_nms"] = fake_nms_mod
sys.modules["yolact.utils.cython_nms"] = fake_nms_mod

# ---------------------------------------------------
# 2) Detect.detect 을 custom detect 로 교체 (선택)
#    (만약 여전히 detect 단에서 traditional_nms 를 안 쓰고
#     batched_nms 을 돌리고 싶다면 아래와 같이 덮어쓰세요.)
# ---------------------------------------------------
from yolact.layers.functions.detection import Detect
from torchvision.ops import batched_nms

def custom_detect(self, batch_idx, conf_preds, decoded_boxes, mask_data, inst_data):
    scores_all = conf_preds[batch_idx].softmax(dim=1)
    scores, classes = scores_all[:, 1:].max(dim=1)

    boxes = decoded_boxes[batch_idx]
    masks = mask_data[batch_idx]

    keep = scores > self.conf_thresh
    boxes, masks, scores, classes = boxes[keep], masks[keep], scores[keep], classes[keep]

    keep_idx = batched_nms(boxes, scores, classes, self.nms_thresh)
    return boxes[keep_idx], masks[keep_idx], classes[keep_idx], scores[keep_idx]

# monkey‐patch
Detect.detect = custom_detect

# ---------------------------------------------------
# 이하 생략 — YOLACT 모델 로드 및 ONNX export
# ---------------------------------------------------
from yolact.yolact import Yolact
from yolact.data import cfg, set_cfg

class YolactONNXWrapper(nn.Module):
    def __init__(self, net: Yolact):
        super().__init__()
        self.net = net

    def forward(self, x: torch.Tensor):
        pred_outs, proto_out = self.net(x)
        boxes, classes, scores, masks = pred_outs
        return boxes, classes, scores, masks, proto_out

def parse_args():
    parser = argparse.ArgumentParser(
        description='Convert YOLACT .pth to ONNX'
    )
    parser.add_argument(
        '--config', type=str, default='yolact_mapillary_config',
        help='YOLACT config name (data/config.py 내부 정의와 동일)'
    )
    parser.add_argument(
        '--weights', '-w', type=str, required=True,
        help='Path to the .pth checkpoint'
    )
    parser.add_argument(
        '--output', '-o', type=str, default='yolact.onnx',
        help='Output ONNX filename'
    )
    parser.add_argument(
        '--batch_size', type=int, default=1,
        help='Batch size for dummy input'
    )
    parser.add_argument(
        '--input_size', type=int, nargs=2, default=[550, 550],
        metavar=('H', 'W'),
        help='Input resolution: height width'
    )
    return parser.parse_args()

def main():
    args = parse_args()

    # Config 설정
    set_cfg(args.config)

    # YOLACT 모델 생성 및 가중치 로드
    net = Yolact()
    net.load_weights(args.weights)
    net.eval()
    net.cuda()

    # ONNX export 래퍼
    wrapper = YolactONNXWrapper(net)
    wrapper.eval().cuda()

    # 더미 입력
    h, w = args.input_size
    dummy_input = torch.randn(args.batch_size, 3, h, w).cuda()

    # ONNX로 export
    with torch.no_grad():
        torch.onnx.export(
            wrapper,
            dummy_input,
            args.output,
            export_params=True,
            opset_version=12,
            do_constant_folding=True,
            input_names=['input'],
            output_names=['boxes', 'classes', 'scores', 'masks', 'proto'],
            dynamic_axes={
                'input':   {0: 'batch_size'},
                'boxes':   {0: 'batch_size'},
                'classes': {0: 'batch_size'},
                'scores':  {0: 'batch_size'},
                'masks':   {0: 'batch_size'},
                'proto':   {0: 'batch_size'}
            }
        )

    print(f'Successfully exported ONNX model to {args.output}')

if __name__ == '__main__':
    main()
