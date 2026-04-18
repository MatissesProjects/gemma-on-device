# TRK-004: Visual RAG (Memory) Implementation Plan

## Phase 1: Embedding Exploration
1. [ ] Test lightweight vision encoders (SigLIP-tiny or MobileNet-embeddings) for fast feature extraction.
2. [ ] Evaluate `ObjectBox` vs. `SQLite-Vector` for Android performance.

## Phase 2: The Ingestion Pipeline
1. [ ] Implement a background service that triggers every ~1 minute (or when motion stops).
2. [ ] Generate a text caption for the frame using the TRK-001 Vision Engine.
3. [ ] Store the (Caption, Embedding, Timestamp, GPS) tuple in the local store.

## Phase 3: Semantic Search
1. [ ] Implement a search function that takes a text query and finds the top-k most similar frames.
2. [ ] Integrate Gemma 3n to "narrate" the search results (e.g., "I found your keys in the living room; here is a photo from 10:30 AM").

## Phase 4: Privacy & Cleanup
1. [ ] Implement an auto-deletion policy (e.g., "Forget everything older than 7 days").
2. [ ] Ensure all data is stored in the app's encrypted internal storage.
