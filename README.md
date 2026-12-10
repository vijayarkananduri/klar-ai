# KLAR — German practice, one conversation at a time

KLAR is an Android companion for learning German with AI chat, everyday situations, and short practice. Bring a phrase you want to use, ask why a sentence works, or try a small conversation at your level.

## A little practice that fits your day

- **Chat in your own words.** Write in English or German, ask questions, and get replies shaped by your learning settings.
- **Practice with a starting point.** Open a story, explanation, recall round, or conversation scene. Edit its draft prompt before you send it.
- **Keep a useful record.** Chats and learning notes stay in the app on your phone. Export them to a JSON file when you want a backup.
- **Set your own pace.** Choose a teaching style and learning settings. You can also turn on a local daily reminder and choose its time.

KLAR does not have its own account system or AI service. You bring an API key from a supported provider. When you send a message, KLAR sends your prompt and relevant learning notes to that provider. The provider sets its own privacy terms, model access, and usage charges.

## Get KLAR for Android

Download the [KLAR v1.1.0 testing preview](https://github.com/vijayarkananduri/klar-ai/releases/tag/v1.1.0-preview.1) from GitHub Releases. It contains an installable debug APK for testing. You can also find build artifacts on the public [Actions page](https://github.com/vijayarkananduri/klar-ai/actions).

For setup, practice ideas, privacy details, reminders, and troubleshooting, read the [KLAR field guide](metabasis-guide.html). Debug APKs are intended for testing. Android may ask you to allow installation from the source you used.

## Website status

The [KLAR website](https://vijayarkananduri.github.io/klar-ai/) is live on GitHub Pages. Its source consists of `index.html`, `metabasis-guide.html`, `metabasis-updates.html`, and `styles.css`.

GitHub Pages publishes the site from the `main` branch. Changes to the website files update the live page automatically.

## Build the Android app

Open the project in Android Studio with JDK 17 and Android SDK 35, or run:

```bash
gradle --no-daemon assembleDebug
```

GitHub Actions builds a debug APK for changes to `main` and pull requests. A version tag publishes an installable debug APK as a testing pre-release. It is not signed for production or the Play Store. Provider access and any model charges remain subject to the provider’s terms.
