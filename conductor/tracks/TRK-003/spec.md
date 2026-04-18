# TRK-003: AR Overlay System Specification

## Objective
Provide a low-latency, visually intuitive interface that projects AI-generated data (pathfinding, object labels, instructions) directly onto the user's view of the physical world.

## Requirements
- **Engine:** ARCore (Google's Augmented Reality SDK).
- **Latency:** < 50ms motion-to-photon for overlays.
- **Visuals:** High-contrast, accessibility-focused UI (Vanilla CSS/OpenGL shaders).

## Key Components
1. **ARCore Session Manager:** Handles surface detection, lighting estimation, and camera-to-world anchoring.
2. **The "Gemma Anchor":** Converts pixel-space coordinates (from Gemma 4 bounding boxes) into AR world-space coordinates.
3. **Dynamic Path Renderer:** Draws a glowing, ground-locked path for navigation using Splines/Lines.
4. **Interactive Floating Tags:** Renderable UI elements that hover over objects and expand when tapped or looked at.

## Interaction Model
- **Look-at Trigger:** Information expands when the user centers an object in their view.
- **Voice-Gaze Sync:** "What is *that*?" (User looks at an object, model identifies the object in focus).
