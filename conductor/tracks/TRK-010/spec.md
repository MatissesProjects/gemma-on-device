# TRK-010: Biometric Co-Pilot Spec

## Objective
A health and wellness assistant that fuses real-time biometric data (Heart Rate, HRV, Stress) with visual environmental context to provide proactive, situational interventions.

## Requirements
- **Hardware:** Pixel 9 Pro XL + Connected Wearable (Smart Watch/Ring via Bluetooth LE).
- **Modality:** Camera (Scene Context) + BLE (Biometric Data) + Microphone (Voice Stress Analysis).
- **Model:** Gemma 4 E4B (using "Thinking Mode" for physiological reasoning).

## Key Components
1. **The "Pulse Streamer":** Connects to external health sensors via BLE and provides a high-frequency biometric state flow.
2. **Contextual Stress Analysis:** When a biometric spike is detected (e.g., HR > 100bpm), the assistant captures a visual frame to analyze the trigger (e.g., "Public speaking," "Intense workout," "Traffic jam").
3. **Adaptive Intervention:** Provides a whisper-mode suggestion or AR HUD update (e.g., "I see you're in a high-stress meeting. Take a deep breath; I've put your notes on the HUD.").
4. **Vocal Biomarker Monitor:** Analyzes user's voice for tremors or fatigue to cross-validate physiological stress.

## Use Case
- **Public Speaking Assistant:** Tracks stress during a presentation and provides visual pacing cues in AR.
- **Cognitive Load Monitor:** Notices when a user is overwhelmed by a complex repair task and suggests a 5-minute break.
