# TRK-008: SocialLens (Multimodal Social Memory) Spec

## Objective
A multimodal social memory assistant that recognizes people and recalls past conversation context to provide real-time social cues and personalized interaction.

## Requirements
- **Hardware:** Pixel 9 Pro XL / Tensor G4.
- **Modality:** Camera (Face Recognition) + Microphone (Voice Context).
- **Model:** Gemma 4 E4B (using "Native Multimodality" for face/voice reasoning).
- **Storage:** TRK-004 Visual RAG (Vector Store) for social history.

## Key Components
1. **The "Social Indexer":** When a new person is seen, Gemma 4 generates a unique "Social Identity" embedding.
2. **Contextual Recall:** When a face is recognized, the manager queries the TRK-004 memory store for the last N interactions with that person.
3. **Ambient Whisper:** Provides a natural language social summary (e.g., "This is Alex. Last time you spoke at the park, he mentioned his dog was sick.") via spatial audio/hearables.
4. **Interaction Logger:** Securely logs the "gist" of the conversation into the local vector database after the interaction ends.

## Interaction Example
- **User:** (Looks at a person at a conference)
- **Model (Thinking):** <thought>Face identified as ID_482. Querying memory. Memory found: Met at GDC 2025. Discussion: On-device VLMs.</thought>
- **Model (Whisper):** "This is Sarah from GDC. You last talked about Gemma on-device performance."
