# TRK-001: Core Vision Engine Specification

## Objective
Establish a high-performance, on-device visual reasoning engine using the MediaPipe GenAI Tasks and Google's latest lightweight VLMs (Gemma 3n / PaliGemma 2).

## Requirements
- **Hardware:** Pixel 9 Pro XL (Tensor G4).
- **Latency:** < 1.5s for initial frame analysis; 8-15 tokens/sec for 26B A4B generation on TPU.
- **Multimodality:** Native Text + Image + Audio support (Gemma 4).
- **Quantization:** 4-bit (INT4) required for RAM management.

## Key Components
1. **Model Bundler:** Python script using `mediapipe.tasks.python.genai.bundler` to convert Gemma 4 26B weights into `.task` files.
2. **Inference Wrapper:** Kotlin/Android library wrapping the `LlmInference` API, optimized for 26B MoE parameter switching.
3. **Frame Processor:** Module to downsample camera frames to Gemma 4's preferred input resolution (e.g., 448x448).

## Target Models
- **Primary:** Gemma 4 26B A4B (Frontier-level reasoning on-device).
- **Secondary:** Gemma 4 E4B (Balanced performance).
