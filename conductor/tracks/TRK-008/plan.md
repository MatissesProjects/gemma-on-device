# TRK-008: SocialLens Implementation Plan

## Phase 1: Identity Embedding
1. [ ] Implement face detection and alignment using MediaPipe Face Stylizer/Landmarker.
2. [ ] Use Gemma 4 E4B to generate a high-dimensional "Social Identity" embedding from the aligned face.

## Phase 2: Social Vector Store
1. [ ] Create a specialized `SocialEntity` in ObjectBox with (Identity Embedding, Last Interaction Summary, Timestamp).
2. [ ] Implement a `SocialRepository` for storing and retrieving these identities.

## Phase 3: Conversation Summarization
1. [ ] Implement a post-interaction summarizer that uses Gemma 4 to distill a 5-minute conversation into a 1-sentence "Social Gist."
2. [ ] Store the "Social Gist" linked to the identified face.

## Phase 4: Ambient Feedback
1. [ ] Integrate with TRK-006 (AcousticBeacon) to whisper the social summary via spatial audio.
2. [ ] Implement "Privacy Masking" to ensure social data is only recalled when the user is looking directly at the person.
