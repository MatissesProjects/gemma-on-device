# TRK-005: GuidedHand (Interactive Repair & Instruction) Spec

## Objective
A hands-free, multimodal assistant that helps users perform complex physical tasks (e.g., changing a car filter, assembling furniture, fixing a leaky faucet) by combining vision, voice, and reasoning.

## Requirements
- **Hardware:** Pixel 9 Pro XL / Tensor G4.
- **Modality:** Camera (Video) + Microphone (Voice) + AR Overlay.
- **Model:** Gemma 4 E4B (using "Thinking Mode" for sequential reasoning).

## Key Components
1. **The "Parts Parser":** Identifies all visible tools and parts (e.g., "M6 bolt," "10mm wrench").
2. **Sequential Reasoner:** Uses Gemma 4 to compare the current scene to a digital manual or historical data to determine the "Next Step."
3. **AR Pointer:** Projects a 3D arrow onto the exact part the user needs to interact with.
4. **Audio Guard:** Listens for "struggle sounds" (e.g., grinding metal, heavy breathing) and offers verbal advice (e.g., "Don't force it; try turning it counter-clockwise first").

## Example Interaction
- **User:** "Where does this small red wire go?"
- **Model (Thinking):** <thought>User is holding a 22AWG red wire. Looking at the circuit board. There is an empty terminal labeled VCC-1.</thought>
- **Model (Action):** "Connect it to the terminal labeled VCC-1 in the upper left corner. I've highlighted it for you." (AR highlight appears).
