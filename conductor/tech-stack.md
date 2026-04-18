# GemmaSight Tech Stack

## Hardware Target
- **Primary:** Pixel 9 Pro XL
- **NPU/TPU:** Tensor G4 (Optimized for MediaPipe/NNAPI)
- **RAM:** 16GB (Enabling INT8/INT4 PaliGemma models)

## AI Models
- **Vision-Language-Audio:** Gemma 4 26B A4B (Mixture-of-Experts / PLE Architecture).
  - *Primary:* 26B A4B for the Pixel 9 Pro XL (optimized for 16GB RAM / Tensor G4; activates ~4B params per token).
  - *Secondary:* E4B for low-power "Ambient Mode."
- **Capabilities:** High-frontier reasoning, native multimodal tokens, extended 128K context window.
- **Quantization:** 4-bit (INT4) highly recommended to fit the ~15GB weights into 16GB RAM (leveraging Tensor G4 memory compression).
- **Object Detection (Lighter):** YOLOv11-tiny (for 60fps tracking).
- **Embedding Model:** Native Gemma 4 26B Embeddings for high-fidelity Visual RAG.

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
