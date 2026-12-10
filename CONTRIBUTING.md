# Contributing to KLAR

KLAR is an Android companion for practising German through everyday conversation. Contributions should keep the app useful, clear, accessible, and private by default.

Before making a large change, open an issue with the problem you want to solve. For a smaller change, a pull request with a short explanation is welcome. Include screenshots for UI changes and the Android version and device used when reporting native behavior. Do not include API keys, private messages, or personal chat exports.

For Android work, use JDK 17 and Android SDK 35. Build a debug APK with:

```bash
gradle --no-daemon assembleDebug
```

For website work, keep pages semantic, responsive, keyboard-accessible, and aligned with the KLAR palette and vector mark. Check internal links and confirm the field guide and download instructions match the app’s current behavior.

KLAR does not provide an AI backend. Do not add code that sends keys, chats, analytics, or usage data to an unapproved service. Keep provider requests explicit and explain any new data flow in the pull request.
