# KLAR

KLAR is a private, local-first AI companion for Android. It uses Kotlin and Jetpack Compose, keeps API keys encrypted with Android Keystore, stores conversations and personal memory on the device, and sends requests directly to the provider selected by the user.

## Included

- Phone-first Material 3 UI with a floating bottom navigation bar.
- KLAR-inspired dark warm palette with orange, deep red, mustard, glass surfaces, and custom typography.
- Onboarding that asks for the user name, provider, model, and API key.
- Direct provider adapters for Gemini, Groq, OpenAI, Grok, NVIDIA, and OpenAI-compatible custom providers.
- Local chat history and lightweight personal memory retrieval.
- Local privacy controls and personalized notification preference.
- GitHub Actions APK compilation.

## Privacy model

KLAR has no KLAR account or KLAR backend. The provider key is encrypted with Android Keystore and stored in app-private storage. Conversation history and memory are stored locally. When the user sends a message, KLAR connects directly to the selected provider using the user’s key.

## Build

Open the project in Android Studio with JDK 17 and Android SDK 35, or run:

```bash
gradle --no-daemon assembleDebug
```

The GitHub Actions workflow uploads `klar-debug-apk` for pushes and pull requests. A version tag builds and attaches a release APK.
