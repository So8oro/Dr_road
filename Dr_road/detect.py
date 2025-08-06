# This Python file uses the following encoding: utf-8

# if __name__ == "__main__":
#     pass
def detect(image_path):
    import cv2
    img = cv2.imread(image_path)
    gray = cv2.cvtColor(img, cv2.COLOR_BGR2GRAY)
    if gray.mean() < 100:  # ´Ü¼ø ¹à±â ±âÁØ
        return "defect"
    return "ok"
