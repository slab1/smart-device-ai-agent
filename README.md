# Smart Device AI Agent Framework

An autonomous, multimodal AI Agent framework designed for smartphones, tablets, and smart home IoT ecosystems. It bridges local Android accessibility control with cloud/local Large Language Models (LLMs) and smart home automation hubs (Home Assistant).

---

## 🌟 Key Features

1. **Multimodal Perception Engine**:
   - **Visual Mode**: Captures live device frames via `MediaProjection` for deep VLM reasoning (GPT-4o, Claude 3.5, Gemini, Qwen-VL).
   - **Structural Mode**: Compacts Android UI node trees (`AccessibilityNodeInfo`) into token-efficient JSON with normalized `[0..1000]` coordinates.

2. **Self-Healing Orchestrator**:
   - Built-in verification loop: after every tap or gesture, the agent inspects the UI state delta. If a tap fails to trigger a change, it automatically retries with dynamic offset adjustments.

3. **Security Hierarchy & Biometrics**:
   - **LOCKED**: Read-only vision and advisory mode.
   - **PROTECTED**: Standard navigation with mandatory PIN/Biometric verification for sensitive steps.
   - **UNRESTRICTED**: Full background autonomous execution guarded by Android's `BiometricPrompt`.

4. **Task-Summary Semantic Memory**:
   - A local rolling memory buffer (`AgentMemory`) saves past task logs, allowing the agent to learn from prior errors and avoid repeating mistakes.

5. **Universal IoT Bridging**:
   - Python & Kotlin clients to seamlessly coordinate device UI automation with Home Assistant APIs (e.g. thermostat adjustments, lighting controls).

---

## 📂 Project Architecture

```text
smart-device-ai-agent/
├── app/src/main/java/com/agent/framework/
│   ├── action/         # Low-level gesture execution (Tap, Swipe, Back, Home)
│   ├── memory/         # Rolling task history & semantic logs
│   ├── model/          # Multi-model client (OpenAI, Claude, Ollama) & XML action parser
│   ├── orchestration/  # Self-healing loop & cross-domain workflow logic
│   ├── perception/     # Screen capturer and accessibility tree dumper
│   ├── security/       # BiometricGuard and secure operating paths
│   └── service/        # AgentAccessibilityService & ModeController
├── iot_bridge/         # Home Assistant REST Client & simulation tests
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
3. Grant **Screen Recording** and **Foreground Service** permissions when prompted.
4. Launch the app to open the **Security Dashboard** and select your desired operational path (`USER_OBSERVED`, `RELIABILITY`, or `PERSONALIZED`).

---

## 🛡️ CI/CD Pipeline
This repository includes a GitHub Actions workflow (`.github/workflows/android.yml`) that runs unit tests (`TreeDumperTest`, `ActionParserTest`) and verifies Python IoT bridge logic on every push.
