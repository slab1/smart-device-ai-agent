# Master Expansion Plan: Advanced Smart Device AI Agent

> **For Hermes:** Use subagent-driven-development or direct implementation following this blueprint.

**Goal:** Transform the Smart Device AI Agent framework into an enterprise-grade, voice-controlled, visually-grounded, semantically-remembered, and remotely-managed assistant.

---

## Phase 11: Voice-First Interface (STT & TTS)
* **Goal**: Enable hands-free acoustic interaction.
* **Tasks**:
  1. Integrate Android's `SpeechRecognizer` API for real-time local Speech-to-Text (Whisper fallback via OpenAI API).
  2. Implement Android `TextToSpeech` (TTS) manager to read out agent feedback and status updates.
  3. Create a floating "Wake Word / Listen" microphone trigger overlay.

## Phase 12: Set-of-Mark (SoM) Visual Grounding
* **Goal**: Increase VLM tap precision from ~55% to over 90%.
* **Tasks**:
  1. Write a Kotlin Bitmap processor that overlays numbered red bounding boxes onto interactive UI nodes from `TreeDumper`.
  2. Update the VLM prompt template to expect element indices (`Tap element [N]`) instead of raw pixel coordinates.
  3. Map selected index back to screen coordinates inside `GestureDispatcher`.

## Phase 13: Encrypted Local Vector Database for Memory
* **Goal**: Enable semantic recall of past tasks and user preferences.
* **Tasks**:
  1. Integrate a lightweight local embedding pipeline or use SQLite with structured metadata indexing.
  2. Upgrade `AgentMemory.kt` to perform similarity search over historical task JSON logs.
  3. Inject top-k relevant past memories into the system prompt dynamically.

## Phase 14: Remote Web Dashboard Companion
* **Goal**: Desktop-to-device remote control and live monitoring.
* **Tasks**:
  1. Embed a lightweight HTTP server (e.g., NanoHTTPD or Ktor server) inside the Android Foreground Service.
  2. Serve a responsive HTML5 dashboard displaying live screen-streaming and real-time execution logs via WebSockets.
  3. Implement remote command dispatching from the web browser to the device.

---

## 🛠️ Execution Strategy
Since this covers all 4 advanced features, we will build them modularly so each component remains testable and secure.

Shall I begin implementing **Phase 11 (Voice-First Interface - STT & TTS)**?
