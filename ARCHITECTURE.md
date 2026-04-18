# GemmaSight Architecture

## Overview
GemmaSight is a privacy-first, on-device "Cognitive Layer" for the Pixel 9 Pro XL. It transforms raw visual, auditory, and spatial sensor data into actionable intelligence using the **Gemma 4 E4B** multimodal model.

## Core Tech Stack
- **Device:** Pixel 9 Pro XL (Tensor G4 / 16GB RAM).
- **Inference:** MediaPipe GenAI Tasks (using `.task` bundles).
- **Models:** Gemma 4 E4B (Primary) / Gemma 4 E2B (Low-latency).
- **Sensing:** ARCore (Vision/Spatial), Android Spatial Audio (HRTF), GNSS (GPS), 6-axis IMU.
- **Storage:** Local Vector Store (ObjectBox/SQLite-Vector) for Visual RAG.

## The 7-Track System
The project is modularized into specialized "Tracks" to allow for parallel development and isolated testing:
1. **TRK-001 (Core Vision Engine):** Multimodal inference pipeline (Gemma 4).
2. **TRK-002 (Sensor Fusion):** Real-time GPS/IMU/Mag synchronization.
3. **TRK-003 (AR Overlay):** Visualizing data via ARCore anchors.
4. **TRK-004 (Visual RAG):** On-device semantic memory and search.
5. **TRK-005 (GuidedHand):** Interactive repair/instruction assistant with acoustic diagnostics (detecting mechanical faults via sound).
6. **TRK-006 (AcousticBeacon):** Spatial audio navigation for accessibility.
7. **TRK-007 (Contextual Sentinel):** Multimodal safety monitor.
8. **TRK-008 (SocialLens):** Multimodal social memory and interaction assistant (Face + Voice context).

## Data Flow
1. **Ingest:** High-frequency polling of Camera (Video), Microphone (Audio), and IMU (Spatial).
2. **Reasoning:** Every ~1s (or on-trigger), a multimodal prompt is sent to Gemma 4 E4B on the TPU.
3. **Action:** Output tokens are parsed into:
   - **Visuals:** AR highlights/paths in TRK-003.
   - **Audio:** Voice feedback or 3D "beacons" in TRK-006.
   - **Storage:** Semantic indexing in TRK-004.

## Module Boundaries
- **App Module:** Main Android application and UI.
- **Inference Module:** Wraps MediaPipe and model lifecycle.
- **Spatial Module:** Manages ARCore and Sensor Fusion.
- **Memory Module:** Handles local vector DB operations.
