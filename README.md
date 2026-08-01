# Smart Device AI Agent Framework

An autonomous, multimodal AI Agent framework designed for smartphones, tablets, and smart home IoT ecosystems. It bridges local Android accessibility control with cloud/local Large Language Models (LLMs) and smart home automation hubs (Home Assistant).

---

## 🌟 Advanced Key Features

1. **Multimodal Perception & Set-of-Mark (SoM) Grounding**:
   - **Visual Mode**: Captures live device frames via `MediaProjection`.
   - **SoM Grounding**: Automatically overlays numbered red bounding-box badges onto interactive UI elements to boost VLM click accuracy to over 90%.
   - **Structural Mode**: Compacts Android UI node trees (`AccessibilityNodeInfo`) into token-efficient JSON with normalized `[0..1000]` coordinates.

2. **Voice-First Interface (STT & TTS)**:
   - **Speech-to-Text**: Built-in `VoiceInputManager` utilizing Android's `SpeechRecognizer` for hands-free acoustic commands.
   - **Text-to-Speech**: `VoiceOutputManager` for real-time speech synthesis and agent feedback.

3. **Semantic Vector Memory**:
   - Implements lightweight on-device vector embedding and cosine similarity search (`SemanticVectorMemory`) over past task executions to enable contextual learning and preference recall.

4. **Self-Healing Orchestrator**:
   - Built-in verification loop: after every tap or gesture, the agent inspects the UI state delta. If a tap fails to trigger a change, it automatically retries with dynamic offset adjustments.

5. **Security Hierarchy & Biometrics**:
   - **LOCKED**: Read-only vision and advisory mode.
   - **PROTECTED**: Standard navigation with mandatory PIN/Biometric verification.
   - **UNRESTRICTED**: Full background autonomous execution guarded by Android's `BiometricPrompt`.

6. **Remote Web Dashboard Companion**:
   - Embedded lightweight HTTP server (`AgentWebServer` via NanoHTTPD) providing live device status and UI tree inspection directly through a browser.

7. **Universal IoT Bridging**:
   - Python & Kotlin clients to seamlessly coordinate device UI automation with Home Assistant APIs (e.g. thermostat adjustments, lighting controls).

---

## 🔮 Roadmap & Future Features

Here are the upcoming capabilities planned for future releases of the framework:

1. **On-Device Small Language Model (SLM) Integration**:
   - Integrating **MLC-LLM** or **llama.cpp-android** to execute sub-tasks (such as UI classification and intent parsing) entirely on-device without cloud round-trips, ensuring zero-latency and complete privacy.

2. **Decentralized Multi-Agent Mesh**:
   - Enabling peer-to-peer communication between multiple smart devices (e.g., an Android tablet coordinating with an Android phone or smart speaker over local Wi-Fi / Bluetooth Low Energy) to divide complex multi-app tasks.

3. **Advanced Shadow-Mode & Behavioral Cloning**:
   - A passive background recording mode that logs user interactions to build personalized execution graphs, allowing the agent to pre-train custom workflows tailored to individual user habits.

4. **End-to-End Encrypted Cloud Sync**:
   - Secure synchronization of the agent's semantic memory vector database across multiple user-owned devices via zero-knowledge encrypted cloud relays.

5. **Augmented Reality (AR) Overlay HUD**:
   - Leveraging CameraX and Jetpack Compose to project real-time agent bounding boxes, visual feedback, and decision trees directly onto the device screen through a transparent system overlay.

---

## 📂 Project Architecture

```text
smart-device-ai-agent/
├── app/src/main/java/com/agent/framework/
│   ├── action/         # Low-level gesture execution (Tap, Swipe, Back, Home)
│   ├── memory/         # Rolling task history & Semantic Vector Memory (Cosine similarity)
│   ├── model/          # Multi-model client (OpenAI, Claude, Ollama) & XML action parser
│   ├── orchestration/  # Self-healing loop & cross-domain workflow logic
│   ├── perception/     # Screen capturer, accessibility tree dumper, & SoM Visual Grounding
│   ├── security/       # BiometricGuard and secure operating paths
│   ├── server/         # NanoHTTPD AgentWebServer companion dashboard
│   ├── service/        # AgentAccessibilityService & ModeController
│   └── voice/          # STT (SpeechRecognizer) & TTS (TextToSpeech) managers
├── iot_bridge/         # Home Assistant REST Client & test suites (Voice, SoM, Vector, Server)
└── .github/workflows/  # CI/CD pipeline for automated testing and builds
```

---

## 🚀 Getting Started & Building the APK

### Prerequisites
- Android Studio Iguana / Koala or newer
- JDK 17
- Android SDK (Compile SDK 34, Min SDK 26)

### Building the Debug APK
You can compile the APK directly from the terminal using the Gradle wrapper:

```bash
git clone https://github.com/slab1/smart-device-ai-agent.git
cd smart-device-ai-agent
chmod +x gradlew
./gradlew assembleDebug
```

The resulting binary will be available at:
`app/build/outputs/apk/debug/app-debug.apk`

---

## 📱 Device Installation & Permissions

1. Install `app-debug.apk` onto your target Android device (Android 8.0+).
2. Go to **Settings > Accessibility** and enable **SmartDeviceAgent**.
3. Grant **Screen Recording**, **Microphone**, and **Foreground Service** permissions when prompted.
4. Launch the app to open the **Security Dashboard** and select your desired operational path (`USER_OBSERVED`, `RELIABILITY`, or `PERSONALIZED`).

---

## 🛡️ CI/CD Pipeline
This repository includes a GitHub Actions workflow (`.github/workflows/android.yml`) that runs unit tests and verifies Python IoT bridge logic on every push.
