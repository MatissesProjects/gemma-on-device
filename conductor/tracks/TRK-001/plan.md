# TRK-001: Core Vision Engine Implementation Plan

## Phase 1: Environment Setup
1. [ ] Configure Android Studio with MediaPipe GenAI dependencies.
2. [ ] Set up a Python environment for model bundling.
3. [ ] Download Gemma 3n (E2B) LiteRT weights from Kaggle/Hugging Face.

## Phase 2: Model Preparation
1. [ ] Create a `scripts/bundle_model.py` to generate the `.task` file.
2. [ ] Quantize the model to INT4.
3. [ ] Verify the `.task` file using MediaPipe Studio.

## Phase 3: Android Scaffolding
1. [ ] Implement a basic CameraX preview.
2. [ ] Create the `LlmInference` manager in Kotlin.
3. [ ] Implement "Keyframe Capture" (capturing a single frame on-demand or at 1Hz).

## Phase 4: Integration & Optimization
1. [ ] Link the CameraX frames to the `LlmInference` engine.
2. [ ] Optimize memory by pre-allocating buffers.
3. [ ] Benchmark TPU vs. GPU performance on the Tensor G4.
