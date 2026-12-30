# SAQIB XOS Test

Install the **SAQIB-XOS-compat** artifact from the Android debug workflow.
The standalone app uses com.saqib.ai.compat and runs alongside com.saqib.ai.
Build locally with JDK 17 and the SDK described in the root README.

```sh
./gradlew :compat:lintDebug :compat:testDebugUnitTest :compat:assembleDebug
adb install -r compat/build/outputs/apk/debug/compat-debug.apk
```

1. Open SAQIB XOS Test. Review the public metadata for com.sh.smart.caller.
2. If enabled, tap **Open AI Auto-Answer**. Check the page title without changing anything.
3. Return with Back. Confirm whether you saw the expected screen. Use **Copy diagnostic report** to place the results on your local clipboard. Review before sharing.
4. On unsupported devices expect unavailable checks and a disabled launch button.

The action and class names come from a user inspection of Smart Caller V7.3.0.195.
A different version may expose different components. The app restricts navigation
to the expected handler. Metadata visibility does not prove provider access,
assistant state, language selection or custom greeting support. No provider queries,
call handling, analytics, network access or automatic changes are included.

Public references reviewed for greeting text, audio import and independent language controls:
[Infinix XOS](https://www.infinixmobility.com/xos/),
[GT 20 Pro](https://www.infinixmobility.com/gt-20-pro) and
[Transsion](https://www.transsion.com/en).
No third-party configuration contract for these controls was identified there.
