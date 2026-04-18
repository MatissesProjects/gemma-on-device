# TRK-004: Visual RAG (Memory) Specification

## Objective
Create a secure, on-device "Visual History" that allows the user to perform semantic searches over things they have previously seen (e.g., "Where are my keys?").

## Requirements
- **Privacy:** 100% on-device. No images or embeddings leave the Pixel 9.
- **Efficiency:** Low-power embedding generation (once per second or per keyframe).
- **Retrieval:** Semantic similarity search with < 200ms latency.

## Key Components
1. **The "Memory Logger":** A service that periodically captures a frame, runs it through the VLM (or a specialized vision encoder like SigLIP), and extracts a semantic description + embedding.
2. **On-Device Vector Store:** A local database (e.g., SQLite with a vector extension or a specialized mobile vector DB like ObjectBox or a custom TFLite embedding index).
3. **Temporal Context Engine:** Tags each entry with GPS, timestamp, and IMU data to provide spatial/temporal context (e.g., "You saw your keys on the kitchen table 2 hours ago").
4. **Natural Language Query Interface:** Uses Gemma 3n to translate a user query (e.g., "Where are my keys?") into a search vector and then summarizes the results.

## Data Flow
1. **Ingest:** Camera Frame -> PaliGemma (Captioning) -> Gemma (Embedding) -> Vector Store.
2. **Query:** User Voice -> Whisper (STT) -> Gemma (Query Vector) -> Vector Store (Search) -> Result -> Gemma (Natural Language Answer).
