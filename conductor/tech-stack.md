# GemmaSight Tech Stack

## Hardware Target
- **Primary:** Pixel 9 Pro XL
- **NPU/TPU:** Tensor G4 (Optimized for MediaPipe/NNAPI)
- **RAM:** 16GB (Enabling INT8/INT4 PaliGemma models)

## AI Models
- **Vision-Language-Audio:** Gemma 4 E4B (Effective 4B, MoE/PLE Architecture).
  - *Primary:* E4B for the Pixel 9 Pro XL (optimized for 16GB RAM / Tensor G4).
  - *Secondary:* E2B for ultra-low latency or low-power "Ambient Mode."
- **Capabilities:** Native multimodal tokens (Text, Image, Audio), "Thinking Mode" for complex reasoning.
- **Quantization:** 4-bit (INT4) for maximum NPU performance (~3GB RAM footprint).
- **Object Detection (Lighter):** YOLOv11-tiny (for 60fps tracking between Gemma frames).
- **Embedding Model:** Native Gemma 4 Embeddings for Visual RAG.

## Software Infrastructure
- **Development Environment:** Android Studio (Kotlin)
- **ML Framework:** MediaPipe Tasks (Android) & TensorFlow Lite
- **AR Framework:** ARCore (for pathfinding and object labeling overlays)
- **Database:** SQLite/Room with Vector Extension (or specialized local vector store) for Visual Memory

## Pipeline Strategy
1. **The "Keyframe" Loop:** Capture frames at 30fps.
2. **Heavy Inference:** Send 1 frame per second to PaliGemma for deep semantic analysis.
3. **Light Tracking:** Use YOLOv8/MediaPipe Object Tracking for 30fps positional updates of identified objects.
4. **Feedback:** ARCore overlay + Text-to-Speech via Android TTS.
