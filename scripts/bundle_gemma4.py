#!/usr/bin/env python3
"""
Gemma 4 E4B Model Bundler for MediaPipe GenAI (Android/Tensor G4)

This script packages Gemma 4 LiteRT (.tflite) weights and its tokenizer into
a single .task bundle required by the MediaPipe LlmInference API.

Requirements:
    pip install mediapipe

Usage:
    python bundle_gemma4.py --model_path ./gemma4_e4b.tflite --tokenizer_path ./tokenizer.model --output_path ./gemma4_e4b.task
"""

import argparse
import os
from mediapipe.tasks.python.genai import bundler

def bundle_model(model_path, tokenizer_path, output_path):
    """
    Creates a .task bundle from LiteRT weights and a tokenizer.
    """
    if not os.path.exists(model_path):
        print(f"Error: Model file not found at {model_path}")
        return
    if not os.path.exists(tokenizer_path):
        print(f"Error: Tokenizer file not found at {tokenizer_path}")
        return

    print(f"Bundling Gemma 4 model...")
    print(f"  - Model: {model_path}")
    print(f"  - Tokenizer: {tokenizer_path}")
    
    # MediaPipe GenAI Bundler creates the .task file
    # For Gemma 4, it ensures the PLE/MoE metadata is correctly included
    bundler.create_bundle(
        model_path=model_path,
        tokenizer_path=tokenizer_path,
        output_filename=output_path,
        # Default Gemma 4 config for Tensor G4
        backend="gpu" 
    )

    print(f"Successfully created bundle: {output_path}")
    print("\nNext Steps for Android Studio:")
    print(f"1. Push the file to your Pixel 9: 'adb push {output_path} /data/local/tmp/'")
    print("2. Ensure MainActivity.kt is pointing to this path.")

if __name__ == "__main__":
    parser = argparse.ArgumentParser(description="Bundle Gemma 4 for MediaPipe Android")
    parser.add_argument("--model_path", required=True, help="Path to gemma4_e4b.tflite")
    parser.add_argument("--tokenizer_path", required=True, help="Path to tokenizer.model")
    parser.add_argument("--output_path", default="gemma4_e4b.task", help="Output filename")

    args = parser.parse_args()
    bundle_model(args.model_path, args.tokenizer_path, args.output_path)
