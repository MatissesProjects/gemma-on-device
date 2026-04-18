# TRK-007: Contextual Sentinel Implementation Plan

## Phase 1: Low-Power Monitor
1. [ ] Implement an always-on audio buffer using the "Android SoundPool" or similar low-power API.
2. [ ] Configure triggers for specific acoustic frequencies (Breaking glass, screaming).

## Phase 2: Event Verification
1. [ ] Implement the "Wake-up Camera" logic when a sound trigger is met.
2. [ ] Run a fast, 1-frame "Scene Gist" analysis using Gemma 4 E2B.

## Phase 3: Reasoning & Escalation
1. [ ] Implement the "Sentinel Report" logic (summarizing the event in one sentence).
2. [ ] Build the emergency notification system (sending a summary + cropped image to a contact).

## Phase 4: Battery & Privacy Optimization
1. [ ] Optimize the TPU/NPU wake-up cycles to ensure minimal battery drain.
2. [ ] Ensure all verification frames are deleted immediately after the event is processed.
