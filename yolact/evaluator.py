import torch
import torch.backends.cudnn as cudnn
import numpy as np
import cv2
import json
import os
from pathlib import Path
import argparse

from yolact import Yolact
from utils.augmentations import FastBaseTransform
from layers.output_utils import postprocess
from data import cfg, set_cfg


class EvalSession:
    """Session class for C++ integration - handles model loading and inference"""
    
    def __init__(self, config='yolact_mapillary_config', 
                 weights_path='weights/yolact_mapillary_153_150000.pth', cuda=True):
        """
        Initialize the evaluation session and load the model
        
        Args:
            config: Configuration name for YOLACT
            weights_path: Path to trained model weights
            cuda: Use CUDA for inference
        """
        self.cuda = cuda and torch.cuda.is_available()
        self.config = config
        self.weights_path = weights_path
        
        # Class configuration
        self.class_names = { 
            1: "Continuous",
            2: "Dashed", 
            3: "Zebra",
            4: "Text"
        }
        
        # Whether to check damage for each class
        self.check_damage = {
            1: True,   # Continuous
            2: True,   # Dashed
            3: True,   # Zebra
            4: True    # Text - check damage
        }
        
        # Damage threshold
        self.damage_threshold = 0.10
        
        # Border exclusion distance (pixels)
        self.border_exclusion_distance = 5
        
        # Set configuration
        set_cfg(config)
        
        # Set CUDA settings
        if self.cuda:
            cudnn.fastest = True
            torch.set_default_dtype(torch.float32)
        else:
            torch.set_default_dtype(torch.float32)
            
        # Initialize transform
        self.transform = FastBaseTransform()
        
        # Load model during initialization
        print(f'Loading model from {weights_path}...', end='')
        self.net = Yolact()
        self.net.load_weights(weights_path)
        self.net.eval()
        
        if self.cuda:
            self.net = self.net.cuda()
        
        print(' Done.')
        print(f"EvalSession initialized with config: {config}, CUDA: {self.cuda}")
    
    def load_model(self, weights_path):
        """
        Load model weights
        
        Args:
            weights_path: Path to trained model weights
        """
        print(f'Loading model from {weights_path}...', end='')
        self.net = Yolact()
        self.net.load_weights(weights_path)
        self.net.eval()
        
        if self.cuda:
            self.net = self.net.cuda()
        
        print(' Done.')
    
    def infer_one(self, image_path='road.jpg', score_threshold=0.3, 
                  output_dir='output', top_k=100):
        """
        Perform complete inference pipeline on a single image - callable from C++
        Includes detection, paint area inference, damage detection, and output generation
        
        Args:
            image_path: Path to input image
            score_threshold: Minimum score for detections
            output_dir: Directory for output files
            top_k: Maximum number of detections
            
        Returns:
            int: 0 for success, -1 for error
        """
        try:
            # Create output directory
            os.makedirs(output_dir, exist_ok=True)
            
            # Load original image
            img_original = cv2.imread(image_path)
            if img_original is None:
                print(f"Error: Could not load image: {image_path}")
                return -1
            
            original_h, original_w = img_original.shape[:2]
            
            # Prepare input for model
            frame = torch.from_numpy(img_original).float()
            if self.cuda:
                frame = frame.cuda()
            
            batch = self.transform(frame.unsqueeze(0))
            
            # Run inference
            with torch.no_grad():
                preds = self.net(batch)
            
            # Postprocess at original resolution
            classes, scores, boxes, masks = postprocess(
                preds, original_w, original_h,
                crop_masks=True,
                score_threshold=score_threshold
            )
            
            # Filter top_k
            idx = scores.argsort(0, descending=True)[:top_k]
            
            classes = classes[idx].cpu().numpy()
            scores = scores[idx].cpu().numpy()
            boxes = boxes[idx].cpu().numpy()
            masks = masks[idx].cpu().numpy()
            
            # Ensure masks are in the right shape
            if len(masks.shape) == 4:
                masks = masks.squeeze(1)
            
            # Resize everything to 720x480
            target_w, target_h = 720, 480
            img_resized = cv2.resize(img_original, (target_w, target_h))
            
            # Scale boxes and masks
            scale_w = target_w / original_w
            scale_h = target_h / original_h
            
            masks_resized = []
            for mask in masks:
                mask_resized = cv2.resize(mask, (target_w, target_h), interpolation=cv2.INTER_LINEAR)
                masks_resized.append(mask_resized)
            masks_resized = np.array(masks_resized) if len(masks_resized) > 0 else masks
            
            boxes_scaled = boxes.copy().astype(np.float32)
            boxes_scaled[:, [0, 2]] *= scale_w
            boxes_scaled[:, [1, 3]] *= scale_h
            
            # Initialize output data
            damage_list = []
            
            # Initialize visualization images (both at 720x480)
            output_img = img_resized.copy()
            debug_img = img_resized.copy()
            
            # Process each detection
            for i in range(len(classes)):
                class_id = classes[i] + 1  # Adjust for 1-indexed classes
                
                if class_id not in self.class_names:
                    continue
                
                class_name = self.class_names[class_id]
                
                # Get binary mask with threshold
                if len(masks_resized[i].shape) == 2:
                    mask = (masks_resized[i] > 0.2).astype(np.uint8) * 255
                else:
                    mask = (masks_resized[i].squeeze() > 0.2).astype(np.uint8) * 255
                
                # Draw original mask on debug image (green, alpha=0.3)
                mask_color = np.zeros_like(img_resized)
                mask_color[:,:,1] = mask  # Green channel
                debug_img = cv2.addWeighted(debug_img, 1.0, mask_color, 0.3, 0)
                
                # Skip damage detection if not needed
                if not self.check_damage.get(class_id, False):
                    continue
                
                # Detect paint area
                paint_mask = self.detect_paint_area(img_resized, mask, class_id)
                
                # Draw paint contours on debug image (blue, alpha=0.8)
                contours, _ = cv2.findContours(paint_mask, cv2.RETR_EXTERNAL, cv2.CHAIN_APPROX_SIMPLE)
                cv2.drawContours(debug_img, contours, -1, (255, 0, 0), 2)  # Blue
                
                # Detect damage (with border exclusion)
                damage_mask, damage_ratio = self.detect_damage(img_resized, paint_mask)
                
                # Draw damage on debug image (red, fully opaque)
                if np.sum(damage_mask) > 0:
                    # Set red color directly where damage mask is true
                    debug_img[damage_mask > 0] = [0, 0, 255]  # BGR format - pure red
                
                # Add to damage list if above threshold
                if damage_ratio >= self.damage_threshold:
                    x1, y1, x2, y2 = boxes_scaled[i]
                    cx = int((x1 + x2) / 2)
                    cy = int((y1 + y2) / 2)
                    
                    damage_list.append({
                        "category": class_name,
                        "dmg_perc": round(damage_ratio, 3),
                        "x": cx,
                        "y": cy
                    })
                    
                    # Draw bbox on output image
                    cv2.rectangle(output_img, (int(x1), int(y1)), (int(x2), int(y2)), (0, 0, 255), 2)
                    
                    # Add damage percentage label
                    label = f"dmg_perc = {damage_ratio*100:.1f}%"
                    
                    # Calculate label position and background
                    font = cv2.FONT_HERSHEY_SIMPLEX
                    font_scale = 0.5
                    font_thickness = 1
                    (label_w, label_h), baseline = cv2.getTextSize(label, font, font_scale, font_thickness)
                    
                    # Position label above the bounding box
                    label_x = int(x1)
                    label_y = int(y1) - 5
                    
                    # Make sure label stays within image bounds
                    if label_y - label_h < 0:
                        label_y = int(y1) + label_h + 5
                    
                    # Draw white background for better visibility
                    cv2.rectangle(output_img, 
                                (label_x, label_y - label_h - 2), 
                                (label_x + label_w, label_y + 2),
                                (255, 255, 255), -1)
                    
                    # Draw text
                    cv2.putText(output_img, label, (label_x, label_y), 
                              font, font_scale, (0, 0, 255), font_thickness, cv2.LINE_AA)
            
            # Save outputs
            output_json = {"box": damage_list}
            
            # Save JSON
            with open(os.path.join(output_dir, 'output.json'), 'w') as f:
                json.dump(output_json, f, indent=2)
            
            # Save images (both at 720x480)
            cv2.imwrite(os.path.join(output_dir, 'output.jpg'), output_img)
            cv2.imwrite(os.path.join(output_dir, 'debug.jpg'), debug_img)
            
            print(f"Detection complete for {image_path}")
            print(f"Found {len(damage_list)} damaged road markings")
            print(f"Results saved to {output_dir}/")
            
            return 0  # Success
            
        except Exception as e:
            print(f"Error during inference: {str(e)}")
            import traceback
            traceback.print_exc()
            return -1  # Error
    
    def detect_paint_area(self, img, mask, class_id):
        mask_u8 = mask.astype(np.uint8)
    
        # Apply mask to image
        masked_img = cv2.bitwise_and(img, img, mask=mask_u8)
    
        # Convert to HSV for color detection
        hsv = cv2.cvtColor(masked_img, cv2.COLOR_BGR2HSV)
    
        # ---- Adaptive V lower bound from masked region ----
        # Use only pixels inside instance mask
        v = hsv[:, :, 2]
        v_in_mask = v[mask_u8 > 0]
    
        # If mask is empty, early return
        if v_in_mask.size == 0:
            return np.zeros_like(mask_u8, dtype=np.uint8)
    
        # Take top-k brightest (k <= 100), then the minimum among them
        k = min(30, v_in_mask.size)
        # np.partition is O(n) and avoids full sort
        topk = np.partition(v_in_mask, -k)[-k:]
        v_lower_adaptive = int(max(np.min(topk) - 70, 0))  # clamp to [0, 255]
        # (Upper bound stays 255; no need to clamp upper)
    
        # ---- Color ranges with adaptive V lower bound ----
        # White: broad H, low S, adaptive V lower
        white_lower = np.array([0,   0,   v_lower_adaptive], dtype=np.uint8)
        white_upper = np.array([180, 50,  255], dtype=np.uint8)
    
        # Yellow: typical H range for road paint, adaptive V lower
        yellow_lower = np.array([10,  50,  v_lower_adaptive], dtype=np.uint8)
        yellow_upper = np.array([40,  255, 255], dtype=np.uint8)
    
        # Create masks
        white_mask = cv2.inRange(hsv, white_lower, white_upper)
        yellow_mask = cv2.inRange(hsv, yellow_lower, yellow_upper)
    
        # Combine masks
        paint_mask = cv2.bitwise_or(white_mask, yellow_mask)
    
        # Apply original instance mask to restrict region
        paint_mask = cv2.bitwise_and(paint_mask, mask_u8)
    
        # Morphological operations to clean up
        kernel = np.ones((3, 3), np.uint8)
        paint_mask = cv2.morphologyEx(paint_mask, cv2.MORPH_CLOSE, kernel, iterations=2)
        paint_mask = cv2.morphologyEx(paint_mask, cv2.MORPH_OPEN,  kernel, iterations=1)
    
        # Interpolation based on class type
        if class_id == 3:      # Zebra
            paint_mask = self.interpolate_zebra_mask(paint_mask)
        elif class_id == 4:    # Text
            paint_mask = self.interpolate_with_linear_regression(paint_mask, connection_distance=3)
        else:                  # Continuous/Dashed
            paint_mask = self.interpolate_with_linear_regression(paint_mask)
    
        # Keep only within original mask
        paint_mask = cv2.bitwise_and(paint_mask, mask_u8)
    
        return paint_mask
    
    def interpolate_zebra_mask(self, mask):
        """Apply convex hull to each polygon separately for Zebra class"""
        # Find all contours (each stripe of the crosswalk)
        contours, _ = cv2.findContours(mask, cv2.RETR_EXTERNAL, cv2.CHAIN_APPROX_SIMPLE)
        
        if len(contours) == 0:
            return mask
        
        # Create result mask
        result_mask = np.zeros_like(mask)
        
        # Apply convex hull to each contour separately
        for contour in contours:
            # Skip very small noise
            if cv2.contourArea(contour) < 30:
                continue
            
            # Get convex hull for this individual polygon
            hull = cv2.convexHull(contour)
            
            # Draw the convex hull
            cv2.drawContours(result_mask, [hull], -1, 255, -1)
        
        # Light final smoothing to clean edges
        kernel_final = np.ones((2, 2), np.uint8)
        result_mask = cv2.morphologyEx(result_mask, cv2.MORPH_CLOSE, kernel_final, iterations=1)
        
        return result_mask
    
    def interpolate_text_mask(self, mask):
        """Apply very weak interpolation for Text class"""
        connection_distance = 3
        min_contour_area = 20
        
        contours, _ = cv2.findContours(mask, cv2.RETR_EXTERNAL, cv2.CHAIN_APPROX_SIMPLE)
        
        if len(contours) == 0:
            return mask
        
        result_mask = np.zeros_like(mask)
        
        for contour in contours:
            if cv2.contourArea(contour) >= min_contour_area:
                epsilon = 0.001 * cv2.arcLength(contour, True)
                smoothed = cv2.approxPolyDP(contour, epsilon, True)
                cv2.drawContours(result_mask, [smoothed], -1, 255, -1)
            else:
                cv2.drawContours(result_mask, [contour], -1, 255, -1)
        
        if len(contours) > 1:
            for i, cont1 in enumerate(contours):
                for j, cont2 in enumerate(contours):
                    if i >= j:
                        continue
                    
                    min_dist = float('inf')
                    closest_pts = None
                    
                    step = max(1, len(cont1) // 5)
                    for pt1 in cont1[::step].reshape(-1, 2):
                        for pt2 in cont2[::step].reshape(-1, 2):
                            dist = np.linalg.norm(pt1 - pt2)
                            if dist < min_dist:
                                min_dist = dist
                                closest_pts = (pt1, pt2)
                    
                    if min_dist <= connection_distance and closest_pts:
                        pt1, pt2 = closest_pts
                        cv2.line(result_mask, 
                               tuple(pt1.astype(int)), 
                               tuple(pt2.astype(int)), 
                               255, 1)
        
        kernel_final = np.ones((2, 2), np.uint8)
        result_mask = cv2.morphologyEx(result_mask, cv2.MORPH_CLOSE, kernel_final, iterations=1)
        
        return result_mask
    
    def interpolate_with_linear_regression(self, mask,connection_distance = 5):
        min_contour_area = 50
        
        contours, _ = cv2.findContours(mask, cv2.RETR_EXTERNAL, cv2.CHAIN_APPROX_SIMPLE)
        
        if len(contours) <= 1:
            return mask
        
        valid_contours = []
        for contour in contours:
            if cv2.contourArea(contour) >= min_contour_area:
                epsilon = 0.002 * cv2.arcLength(contour, True)
                smoothed = cv2.approxPolyDP(contour, epsilon, True)
                valid_contours.append(smoothed)
        
        if len(valid_contours) <= 1:
            result_mask = np.zeros_like(mask)
            cv2.drawContours(result_mask, valid_contours, -1, 255, -1)
            return result_mask
        
        result_mask = np.zeros_like(mask)
        cv2.drawContours(result_mask, valid_contours, -1, 255, -1)
        
        for i, cont1 in enumerate(valid_contours):
            for j, cont2 in enumerate(valid_contours):
                if i >= j:
                    continue
                
                min_dist = float('inf')
                closest_pts = None
                
                step = max(1, len(cont1) // 10)
                for pt1 in cont1[::step].reshape(-1, 2):
                    for pt2 in cont2[::step].reshape(-1, 2):
                        dist = np.linalg.norm(pt1 - pt2)
                        if dist < min_dist:
                            min_dist = dist
                            closest_pts = (pt1, pt2)
                
                if min_dist <= connection_distance and closest_pts:
                    pt1, pt2 = closest_pts
                    num_points = int(min_dist / 2) + 2
                    if num_points > 2:
                        x_interp = np.linspace(pt1[0], pt2[0], num_points).astype(int)
                        y_interp = np.linspace(pt1[1], pt2[1], num_points).astype(int)
                        
                        thickness = 3
                        for k in range(len(x_interp) - 1):
                            cv2.line(result_mask, 
                                   (x_interp[k], y_interp[k]), 
                                   (x_interp[k+1], y_interp[k+1]), 
                                   255, thickness)
        
        kernel_final = np.ones((2, 2), np.uint8)
        result_mask = cv2.morphologyEx(result_mask, cv2.MORPH_CLOSE, kernel_final, iterations=1)
        
        return result_mask
    
    def create_border_exclusion_mask(self, paint_mask, distance=5):
        """
        Create a mask that excludes pixels within 'distance' pixels from the border of paint_mask
        
        Args:
            paint_mask: Binary mask of paint area
            distance: Distance in pixels from border to exclude
            
        Returns:
            Binary mask where True means the pixel should be excluded from damage detection
        """
        if np.sum(paint_mask) == 0:
            return np.zeros_like(paint_mask, dtype=bool)
        
        # Create distance transform from the edges
        # First, get the inverted mask (background)
        inverted_mask = 255 - paint_mask
        
        # Calculate distance transform from the background
        dist_transform = cv2.distanceTransform(paint_mask, cv2.DIST_L2, 5)
        
        # Create exclusion mask: exclude pixels within 'distance' from border
        border_exclusion_mask = dist_transform <= distance
        
        return border_exclusion_mask
    
    def detect_damage(self, img, paint_mask):
        """Detect damaged areas within painted region, excluding border areas"""
        if np.sum(paint_mask) == 0:
            return np.zeros_like(paint_mask), 0.0
        
        # Create border exclusion mask
        border_exclusion_mask = self.create_border_exclusion_mask(
            paint_mask, self.border_exclusion_distance
        )
        
        masked_img = cv2.bitwise_and(img, img, mask=paint_mask)
        
        hsv = cv2.cvtColor(masked_img, cv2.COLOR_BGR2HSV)
        h, s, v = cv2.split(hsv)
        
        gray = cv2.cvtColor(masked_img, cv2.COLOR_BGR2GRAY)
        
        # Calculate brightness threshold using only non-border pixels
        paint_pixels_mask = (paint_mask > 0) & (~border_exclusion_mask)
        
        if np.sum(paint_pixels_mask) == 0:
            # If all pixels are near border, fall back to original logic
            paint_pixels_mask = paint_mask > 0
        
        bright_mask = paint_pixels_mask & (v >= 50)
        bright_pixels = gray[bright_mask]
        
        if len(bright_pixels) == 0:
            paint_pixels = gray[paint_pixels_mask]
            if len(paint_pixels) == 0:
                return np.zeros_like(paint_mask), 0.0
            mean_brightness = np.mean(paint_pixels)
        else:
            mean_brightness = np.mean(bright_pixels)
        
        threshold = mean_brightness * 0.8
        
        # Detect damage pixels
        potential_damage_mask = (paint_mask > 0) & (gray < threshold)
        
        # Exclude border pixels from damage detection
        damage_mask = np.zeros_like(paint_mask)
        damage_mask[potential_damage_mask & (~border_exclusion_mask)] = 255
        
        # Calculate damage ratio excluding border area
        valid_paint_area = np.sum(paint_pixels_mask)
        damage_area = np.sum(damage_mask > 0)
        damage_ratio = damage_area / valid_paint_area if valid_paint_area > 0 else 0.0
        damage_ratio = max(0.0, min(1.0, damage_ratio))
        
        return damage_mask, damage_ratio

def main():
    """Main function for standalone Python execution"""
    parser = argparse.ArgumentParser(description='Road Marking Damage Detection using YOLACT')
    parser.add_argument('--image', default='road.jpg', type=str,
                        help='Path to input image')
    parser.add_argument('--config', default='yolact_mapillary_config', type=str,
                        help='Config to use')
    parser.add_argument('--weights', default='weights/yolact_mapillary_153_150000.pth', type=str,
                        help='Path to model weights')
    parser.add_argument('--output', default='output', type=str,
                        help='Output directory')
    parser.add_argument('--score_threshold', default=0.3, type=float,
                        help='Detection score threshold')
    parser.add_argument('--top_k', default=100, type=int,
                        help='Maximum number of detections')
    parser.add_argument('--cuda', default=True, type=bool,
                        help='Use CUDA for inference')
    
    args = parser.parse_args()
    
    # Create EvalSession with model loading in __init__
    session = EvalSession(config=args.config, 
                         weights_path=args.weights,
                         cuda=args.cuda)
    
    # Run inference (updated parameter order)
    result = session.infer_one(
        image_path=args.image,
        score_threshold=args.score_threshold,
        output_dir=args.output,
        top_k=args.top_k
    )
    
    if result == 0:
        print("Inference completed successfully")
    else:
        print("Inference failed")
        
    return result


# For C++ integration
def create_session(config='yolact_mapillary_config', 
                  weights_path='weights/yolact_mapillary_153_150000.pth',
                  cuda=True):
    """Create and return an EvalSession instance for C++ use"""
    return EvalSession(config=config, weights_path=weights_path, cuda=cuda)


if __name__ == '__main__':
    main()