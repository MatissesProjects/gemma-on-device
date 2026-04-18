# Gemini CLI Project Mandates: GemmaSight

## 1. Architectural Integrity
- **Mandate:** You MUST update `ARCHITECTURE.md` immediately following any change to the system's structural design, module boundaries, or core data flows.
- **Goal:** Ensure subsequent agents have an accurate, high-level "Map" of the project without needing to read the entire codebase.

## 2. Rigorous Testing & Validation
- **Mandate:** Every new feature, track implementation, or logic update MUST include a corresponding test suite.
- **Process:**
  1. **Plan:** Define the test cases before implementation.
  2. **Act:** Implement the feature and its tests.
  3. **Validate:** Run all tests and project-specific linting/build commands to ensure success.
- **Finality:** A task is ONLY considered complete when behavioral correctness has been empirically verified.

## 3. Privacy-First Standard
- **Mandate:** Never implement logic that transmits raw sensor data (Video, Audio, GPS) or model embeddings to an external server. 
- **Goal:** Maintain 100% on-device processing to uphold the GemmaSight vision.

## 5. Commit Frequency & Quality
- **Mandate:** Every time a logical chunk of work (e.g., a sub-task, feature, or architectural update) is finished and validated, you MUST commit the changes to the Git repository.
- **Process:** Propose a clear, concise commit message that focuses on the "why" of the change.
- **Goal:** Maintain a granular and readable project history.

## 6. Environment Context (PowerShell)
- **Context:** The user is interacting via a PowerShell terminal. Ensure any suggested commands or scripts are compatible or provide appropriate alternatives for a PowerShell environment where relevant.
