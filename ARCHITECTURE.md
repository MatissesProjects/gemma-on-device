# GemmaSight: Advanced On-Device Cognitive Architecture

## 1. System Overview
GemmaSight is a privacy-first, multimodal perception layer for the Pixel 9 Pro XL. It fuses visual (CameraX), auditory (AudioRecord), and spatial (GPS/IMU) data into a unified "World Model" powered by **Gemma 4 E4B**.

## 2. Core Tech Stack
- **Compute:** Google Tensor G4 (TPU-accelerated NPU).
- **Inference:** MediaPipe GenAI Tasks (LLM Inference API v0.10.27+).
- **Primary Model:** Gemma 4 E4B (PLE/MoE Architecture, Native Multimodal Tokens).
- **Spatial:** ARCore (3D Anchoring), Android Spatial Audio (HRTF-based panning).
- **Memory:** ObjectBox 4.0 (Native HNSW Vector Search).

## 3. Modular Track System
The system is partitioned into independent "Tracks" coordinated by the `MainActivity` and specialized Managers:

### Infrastructure Layer
- **TRK-001 (Core Vision Engine):** Managed by `GemmaInferenceManager`. Handles model lifecycle and multimodal (Image/Text/Audio) reasoning.
- **TRK-002 (Sensor Fusion):** Managed by `SpatialManager`. Synchronizes 6-axis IMU, Magnetometer, and Fused Location (GPS) into a prompt-ready context string.
- **TRK-003 (AR Overlay):** Managed by `ArOverlayManager`. Transforms 2D AI detections into 3D persistent world-space anchors via ARCore.
- **TTS Engine:** Managed by `TtsManager`. Provides verbal feedback and guidance for interactive tracks.

### Intelligence & Memory Layer
- **TRK-004 (Visual RAG):** Managed by `MemoryRepository`. Uses an abstraction (`IVectorStore`) to decouple semantic storage from the underlying database (ObjectBox for production, InMemory for testing).

### Multimodal Application Tracks
- **TRK-005 (GuidedHand):** `RepairAssistantManager`. Interactive task guidance using vision + "Acoustic Diagnostics" (hearing mechanical failure). Maintains a step-by-step state machine with verbal repetition support.
- **TRK-006 (AcousticBeacon):** `AcousticBeaconManager`. Sonifies the physical world via 3D audio pings for accessibility navigation.
- **TRK-007 (Contextual Sentinel):** `ContextualSentinelManager`. Low-power ambient monitor that wakes the camera for visual verification upon detecting acoustic anomalies (e.g., glass breaking). Triggers "Safety Scans" with TTS feedback.
- **TRK-008 (SocialLens):** `SocialLensManager`. Multimodal social memory. Recognizes faces via embeddings and recalls past interaction context from the local vector store. Supports "Remember X" voice commands to log interaction gists.
- **TRK-009 (VLA Smart Bridge):** `MatterActionManager`. Vision-Language-Action pipeline for controlling Matter-enabled physical devices (lights, locks) via gaze and voice.
- **TRK-010 (Biometric Co-Pilot):** `BiometricManager`. Fuses health data (HR, Stress) with visual context for real-time wellness interventions and adaptive AR HUD updates.
- **TRK-011 (Collective Intel):** `FederatedLearningManager`. Decentralized layer for sharing semantic knowledge signatures without compromising privacy or raw data.
- **TRK-012 (Cognitive Offloading):** `CognitiveHandoverManager`. Manages persistent AI session state across devices, adapting modalities (Visual, Haptic, Audio) to the available hardware.

## 4. Unified Data Flow (The "Cognitive Loop")
1. **Perception:** `CameraManager` and `SpatialManager` stream raw data at high frequency.
2. **Trigger:** An event (e.g., a timer, a user voice command, or an acoustic anomaly from TRK-007) triggers a "Cognitive Frame."
3. **Reasoning:** A multimodal prompt (Image + Spatial Context + User Intent) is sent to `GemmaInferenceManager`.
4. **Action:**
   - **Visualization:** `ArOverlayManager` projects a 3D anchor/path.
   - **Sonification:** `AcousticBeaconManager` generates a 3D audio ping.
   - **Retention:** `MemoryRepository` indexes the interaction for future RAG retrieval.

## 5. Security & Privacy Mandates
- **Local-Only:** No raw sensor data or embeddings leave the device's encrypted internal storage.
- **Ephemeral Processing:** Verification frames (e.g., for Track 7) are deleted immediately after reasoning.
- **Privacy Masking:** Track 8 (SocialLens) only recalls social data when the user is actively looking at a person (Gaze-based trigger).

## 6. Testing Strategy
- **Decoupled RAG:** All memory logic is tested against the `InMemoryVectorStore` to ensure 100% self-contained validation.
- **Manager-Level Unit Tests:** Each manager (Inference, Spatial, Repair, etc.) has its own test suite for state-machine validation.
- **Verification Mandate:** No track is considered complete without behavioral verification via an automated test suite.
