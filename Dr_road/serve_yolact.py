#!/usr/bin/env python3
# serve_yolact.py
import sys, json, os
sys.path.append(os.path.dirname(__file__))  # yolact/ ¾È¿¡¼­ ½ÇÇà °¡Á¤

from data import set_cfg
from yolact import Yolact
import torch

def load_model(weights:str, cfg_name:str, use_cuda=True):
    set_cfg(cfg_name)
    net = Yolact()
    net.load_weights(weights)
    net.eval()
    if use_cuda and torch.cuda.is_available():
        net = net.cuda()
        torch.backends.cudnn.benchmark = True
    torch.set_grad_enabled(False)
    return net

def infer_image(net:'Yolact', in_path:str, out_path:str):
    """
    ¿©±â¼­ ³× eval.py¿¡ ÀÖ´Â ÀÌ¹ÌÁö Ãß·Ð ÇÔ¼ö¸¦ Àç»ç¿ëÇØµµ µË´Ï´Ù.
    ¿¹: from eval import evalimage; evalimage(net, in_path, out_path, score_threshold=0.4)
    ¶Ç´Â net.forward + postprocess¸¦ Á÷Á¢ È£Ãâ.
    ¹ÝÈ¯°ªÀº °ËÃâ °³¼ö Á¤µµ¸¸ ³Ö¾îÁÝ½Ã´Ù.
    """
    from eval import evalimage  # <= ³× ¸®Æ÷¿¡ ÀÖ´ÂÁö È®ÀÎ
    n = evalimage(net, in_path, out_path, score_threshold=0.4)  # ÇÊ¿äÇÏ¸é ÀÎÀÚ Á¶Á¤
    return int(n) if n is not None else -1

def main():
    weights = os.environ.get("YOLACT_WEIGHTS")
    cfgname = os.environ.get("YOLACT_CONFIG", "yolact_mapillary_config")
    use_cuda = os.environ.get("YOLACT_CUDA", "1") == "1"

    if not weights:
        print(json.dumps({"ok":False,"err":"no WEIGHTS"}), flush=True)
        return

    net = load_model(weights, cfgname, use_cuda=use_cuda)

    # (¼±ÅÃ) Warmup
    try:
        import numpy as np, cv2
        dummy = (np.random.rand(480,640,3)*255).astype('uint8')
        tmp = "/tmp/_yolact_warmup.jpg"
        cv2.imwrite(tmp, dummy)
        infer_image(net, tmp, "/tmp/_yolact_warmup_out.jpg")
    except Exception as e:
        pass

    # ¿äÃ» ·çÇÁ: ÇÑ ÁÙ¿¡ {"in": "...jpg", "out": "...jpg"}
    for line in sys.stdin:
        line = line.strip()
        if not line:
            continue
        if line == "QUIT":
            break
        try:
            req = json.loads(line)
            in_path = req["in"]
            out_path = req.get("out", in_path + ".out.jpg")
            n = infer_image(net, in_path, out_path)
            print(json.dumps({"ok":True,"out":out_path,"n":n}), flush=True)
        except Exception as e:
            print(json.dumps({"ok":False,"err":str(e)}), flush=True)

if __name__ == "__main__":
    main()
