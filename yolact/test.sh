#!/bin/bash

# test_road_marking.sh - Road Marking Damage Detection Test Script

# Colors for output
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
NC='\033[0m' # No Color

# Default values
CONFIG="yolact_mapillary_config"
WEIGHTS="weights/yolact_mapillary_125_124000.pth"
OUTPUT_DIR="output"
SCORE_THRESHOLD=0.3
TOP_K=100
USE_CUDA=True

# Function to print colored messages
print_msg() {
    echo -e "${GREEN}[INFO]${NC} $1"
}

print_error() {
    echo -e "${RED}[ERROR]${NC} $1"
}

print_warning() {
    echo -e "${YELLOW}[WARNING]${NC} $1"
}

# Function to show help
show_help() {
    echo "Usage: $0 [OPTIONS]"
    echo ""
    echo "Options:"
    echo "  -h, --help              Show this help message"
    echo "  -i, --image IMAGE       Input image path (default: road.jpg)"
    echo "  -w, --weights PATH      Model weights path (default: $WEIGHTS)"
    echo "  -o, --output DIR        Output directory (default: $OUTPUT_DIR)"
    echo "  -t, --threshold FLOAT   Score threshold (default: $SCORE_THRESHOLD)"
    echo "  -k, --topk INT          Top K detections (default: $TOP_K)"
    echo "  --no-cuda               Disable CUDA"
    echo "  --batch                 Process multiple images"
    echo "  --interactive           Interactive Python test"
    echo "  --clean                 Clean output directory before running"
    echo ""
    echo "Examples:"
    echo "  $0 -i road.jpg                    # Process single image"
    echo "  $0 --batch                         # Process all images in current directory"
    echo "  $0 -i road.jpg -t 0.4 -o results  # Custom threshold and output"
    echo "  $0 --interactive                   # Interactive Python session"
}

# Parse command line arguments
IMAGE="input/road9.jpg"
BATCH_MODE=false
INTERACTIVE=false
CLEAN=false

while [[ $# -gt 0 ]]; do
    case $1 in
        -h|--help)
            show_help
            exit 0
            ;;
        -i|--image)
            IMAGE="$2"
            shift 2
            ;;
        -w|--weights)
            WEIGHTS="$2"
            shift 2
            ;;
        -o|--output)
            OUTPUT_DIR="$2"
            shift 2
            ;;
        -t|--threshold)
            SCORE_THRESHOLD="$2"
            shift 2
            ;;
        -k|--topk)
            TOP_K="$2"
            shift 2
            ;;
        --no-cuda)
            USE_CUDA=False
            shift
            ;;
        --batch)
            BATCH_MODE=true
            shift
            ;;
        --interactive)
            INTERACTIVE=true
            shift
            ;;
        --clean)
            CLEAN=true
            shift
            ;;
        *)
            print_error "Unknown option: $1"
            show_help
            exit 1
            ;;
    esac
done

# Check if Python is available
if ! command -v python &> /dev/null; then
    print_error "Python is not installed"
    exit 1
fi

# Check Python version
PYTHON_VERSION=$(python -c 'import sys; print(".".join(map(str, sys.version_info[:2])))')
print_msg "Python version: $PYTHON_VERSION"

# Check if evaluator.py exists
if [ ! -f "evaluator.py" ]; then
    print_error "evaluator.py not found in current directory"
    exit 1
fi

# Clean output directory if requested
if [ "$CLEAN" = true ]; then
    print_msg "Cleaning output directory: $OUTPUT_DIR"
    rm -rf "$OUTPUT_DIR"
fi

# Create output directory
mkdir -p "$OUTPUT_DIR"

# Interactive mode
if [ "$INTERACTIVE" = true ]; then
    print_msg "Starting interactive Python session..."
    cat << EOF | python
import sys
print("Python Interactive Test Session")
print("="*50)

try:
    from evaluator import EvalSession
    print("✓ Successfully imported EvalSession")
    
    # Create session
    print("\nInitializing EvalSession...")
    session = EvalSession(
        config='$CONFIG',
        weights_path='$WEIGHTS',
        cuda=$USE_CUDA
    )
    print("✓ Session created successfully")
    
    # Test inference
    print("\nRunning inference on: $IMAGE")
    result = session.infer_one(
        image_path='$IMAGE',
        score_threshold=$SCORE_THRESHOLD,
        output_dir='$OUTPUT_DIR',
        top_k=$TOP_K
    )
    
    if result == 0:
        print("✓ Inference completed successfully")
        print(f"✓ Results saved to {OUTPUT_DIR}/")
    else:
        print("✗ Inference failed")
        
except Exception as e:
    print(f"✗ Error: {e}")
    import traceback
    traceback.print_exc()
EOF
    exit 0
fi

# Batch mode
if [ "$BATCH_MODE" = true ]; then
    print_msg "Batch processing mode"
    
    # Find all image files
    IMAGE_FILES=$(find . -maxdepth 1 -type f \( -iname "*.jpg" -o -iname "*.jpeg" -o -iname "*.png" \))
    
    if [ -z "$IMAGE_FILES" ]; then
        print_error "No image files found in current directory"
        exit 1
    fi
    
    # Process each image
    for img in $IMAGE_FILES; do
        img_name=$(basename "$img")
        img_base="${img_name%.*}"
        output_subdir="${OUTPUT_DIR}/${img_base}"
        
        print_msg "Processing: $img_name -> $output_subdir"
        
        python evaluator.py \
            --image "$img" \
            --config "$CONFIG" \
            --weights "$WEIGHTS" \
            --output "$output_subdir" \
            --score_threshold "$SCORE_THRESHOLD" \
            --top_k "$TOP_K" \
            --cuda "$USE_CUDA"
        
        if [ $? -eq 0 ]; then
            echo -e "${GREEN}  ✓ Success${NC}"
        else
            echo -e "${RED}  ✗ Failed${NC}"
        fi
    done
    
    print_msg "Batch processing complete"
    exit 0
fi

# Single image mode
print_msg "Processing single image: $IMAGE"

# Check if image exists
if [ ! -f "$IMAGE" ]; then
    print_error "Image file not found: $IMAGE"
    exit 1
fi

# Run detection
print_msg "Running detection with:"
echo "  Config: $CONFIG"
echo "  Weights: $WEIGHTS"
echo "  Output: $OUTPUT_DIR"
echo "  Score threshold: $SCORE_THRESHOLD"
echo "  Top K: $TOP_K"
echo "  CUDA: $USE_CUDA"

python evaluator.py \
    --image "$IMAGE" \
    --config "$CONFIG" \
    --weights "$WEIGHTS" \
    --output "$OUTPUT_DIR" \
    --score_threshold "$SCORE_THRESHOLD" \
    --top_k "$TOP_K" \
    --cuda "$USE_CUDA"

# Check result
if [ $? -eq 0 ]; then
    print_msg "Detection completed successfully!"
    
    # Check output files
    if [ -f "$OUTPUT_DIR/output.json" ]; then
        echo -e "${GREEN}  ✓ output.json created${NC}"
        
        # Display results
        print_msg "Detection results:"
        python -c "
import json
with open('$OUTPUT_DIR/output.json', 'r') as f:
    data = json.load(f)
    if data['box']:
        for item in data['box']:
            print(f\"  - {item['category']}: {item['dmg_perc']*100:.1f}% damage at ({item['x']}, {item['y']})\")
    else:
        print('  No damaged road markings detected')
"
    fi
    
    if [ -f "$OUTPUT_DIR/output.jpg" ]; then
        echo -e "${GREEN}  ✓ output.jpg created${NC}"
    fi
    
    if [ -f "$OUTPUT_DIR/debug.jpg" ]; then
        echo -e "${GREEN}  ✓ debug.jpg created${NC}"
    fi
else
    print_error "Detection failed!"
    exit 1
fi

print_msg "Done!"
