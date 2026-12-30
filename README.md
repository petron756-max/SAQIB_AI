# SAQIB AI

A native Android chat demo for Android 8.0 and later, targeting Android 16 (API 36).
The app runs offline. Every assistant reply is labeled **Simulated** and comes from
a local rule. Try “Help me plan my day” or “Give me a creative idea”.
Messages stay in memory while the view model lives. No accounts or API keys are needed.

## Install a debug build

1. Open [Android debug runs](https://github.com/petron756-max/SAQIB_AI/actions/workflows/generate-wrapper.yml) while signed into GitHub.
2. Choose a successful run for the desired branch or pull request. Under Artifacts,
   download **SAQIB-AI-debug** and extract the ZIP.
3. On your Infinix GT 20 Pro, open the extracted app-debug.apk and follow Android’s
   installation prompts. Alternatively, with Android platform tools and an authorized
   USB debugging connection, run `adb install -r app-debug.apk`.
4. Launch **SAQIB AI**. Send a message and check the simulated reply. Rotate the
   device and check that the conversation remains visible.

Debug builds use the build machine’s generated debug key. Different runners can
sign with different keys. If Android reports an incompatible signature, uninstall
the previous debug build before reinstalling. Uninstalling clears app data.

## Build from source

Install JDK 17 and the Android SDK. Set JAVA_HOME and ANDROID_HOME to those
installations, then run from the repository root with the SDK tools on PATH:

```sh
sdkmanager "platforms;android-36" "build-tools;35.0.0" "platform-tools"
echo "81a82aaea5abcc8ff68b3dfcb58b3c3c429378efd98e7433460610fecd7ae45f  gradle/wrapper/gradle-wrapper.jar" | sha256sum --check
./gradlew :app:lintDebug :app:testDebugUnitTest :app:assembleDebug
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

On Windows use gradlew.bat and verify the JAR with Get-FileHash.
The first build needs internet access. The wrapper verifies Gradle 8.13 against
the SHA-256 in gradle-wrapper.properties. The project uses AGP 8.11.1, Kotlin
and Compose compiler 2.2.10, Compose BOM 2025.09.01 and Material 3.

The launcher package is `com.saqib.ai`. CI runs the same Gradle tasks with
read-only repository permissions and uploads the APK only after all checks pass.
