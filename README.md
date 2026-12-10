# KLAR

KLAR is a local-first Android companion for learning German through conversation, short stories, and small practice prompts. The app is built with Kotlin and Jetpack Compose.

## App features

- Phone-first screens with three compact bottom-navigation icons, a label for the active screen, and a Settings button in the top bar.
- Optional LARP vocabulary across the primary navigation: Home becomes Base, Chat becomes Tavern, and Learn becomes Questbook.
- Daily local reminders with a user-selected time and an opt-in Android notification permission.
- Onboarding for Gemini, Groq, OpenAI, Grok, NVIDIA, and OpenAI-compatible providers.
- Local chat history and lightweight learning memory, with JSON export and import.
- API keys encrypted with Android Keystore.

## Privacy model

KLAR has no KLAR account or KLAR backend. The selected provider receives a prompt only when the user sends a message. The API key, chat history, learning notes, interface preferences, and reminder schedule are stored on the device. Provider terms and usage charges are set by the provider.

The repository also retains old Metabasis design experiments under `assets/`, `themes/`, and `docs/step-counter-design.md`. They are not used by KLAR and are excluded from the Pages site artifact.

## Website

The static landing page, field guide, and build page are deployed with GitHub Pages from the `main` branch. The Pages workflow stages only those pages, their stylesheet, the KLAR logo, and local font files. It does not include the Android source tree in the public site artifact.

## Build the Android app

Open this project in Android Studio with JDK 17 and Android SDK 35, or run:

```bash
gradle --no-daemon assembleDebug
```

GitHub Actions builds the debug APK for changes to `main` and pull requests. A version tag builds and attaches a release APK. The `klar-debug-apk` artifact is available from a successful workflow run.
