# TRK-003: AR Overlay System Implementation Plan

## Phase 1: ARCore Scaffolding
1. [ ] Set up `ArSceneView` or a custom OpenGL renderer in the Android project.
2. [ ] Implement robust plane detection (floors, tables, walls).

## Phase 2: Coordinate Projection
1. [ ] Implement the math to project 2D image coordinates (from the VLM) into 3D world space.
2. [ ] Create a "Sticky Anchor" system to keep labels attached to moving or stationary objects.

## Phase 3: Pathfinding Visualization
1. [ ] Implement a 3D path renderer (e.g., a "breadcrumb" or "glowing ribbon" effect).
2. [ ] Link path rendering to the TRK-002 navigation logic.

## Phase 4: UI Polish & Feedback
1. [ ] Design high-visibility AR labels (optimized for sunlight/outdoor use).
2. [ ] Add subtle animations (pulsing, scaling) to draw attention to hazards or targets.
