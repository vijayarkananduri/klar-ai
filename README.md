# KLAR — German for the life you’re already living

Try everyday conversations, ask why a phrase works, and build confidence one small exchange at a time. KLAR is an Android companion for practising German through chat, everyday situations, short prompts, and explanations shaped around your learning preferences.

## Practise in small, useful steps

- Chat in English or German. Ask questions, try a phrase, or request a gentle correction.
- Start from a story, explanation, recall round, or conversation scene. Edit each prompt before sending it.
- Return to saved chats and local learning notes on your phone.
- Choose a teaching style, turn on LARP labels, and set a local daily reminder.
- Read the [field guide](guide.html) for setup, practice ideas, chat history, backups, privacy, and troubleshooting.

## Provider keys and privacy

KLAR has no account system, KLAR backend, or bundled AI service. You bring an API key from a supported provider. The app currently lists Gemini, Groq, OpenAI, Grok, NVIDIA, and OpenAI-compatible endpoints. Provider plans may charge for use, and providers set their own model access, privacy, and retention terms.

Your key, chats, learning notes, preferences, and reminder times are stored in app-private storage on your phone. Android Keystore encrypts the provider key. When you send a message, KLAR sends your prompt and relevant learning notes to the provider you selected. Export chats and notes as JSON to keep a backup or move them to another installation. Avoid sending passwords or other sensitive information in prompts.

## Try the Android preview

Download the latest preview from [GitHub Releases](https://github.com/vijayarkananduri/klar-ai/releases). The release contains a debug testing build, not a Play Store or production-signed release. Android may refuse to update an existing installation if its signing certificate differs. Export chats before replacing a build. Uninstalling removes local chats, notes, and the saved provider key.

For installation steps and setup help, read the [KLAR field guide](guide.html) or visit the [download page](download.html). You can also find temporary build artifacts on the public [Actions page](https://github.com/vijayarkananduri/klar-ai/actions).

## Website

The [KLAR website](https://vijayarkananduri.github.io/klar-ai/) is published with GitHub Pages from the `main` branch. Its source pages are `index.html`, `guide.html`, and `download.html`; each page embeds its styles, mirrored from the canonical `styles.css`. The site uses the vector mark at `assets/klar-mark.svg`.

## Contributors and builds

Contributions are welcome. Read the [contribution guide](CONTRIBUTING.md) before making a substantial change. Do not include API keys or private chat content in issues.

To build the Android app, open the project in Android Studio with JDK 17 and Android SDK 35, or run:

```bash
gradle --no-daemon assembleDebug
```

GitHub Actions builds a debug APK for changes to `main` and pull requests. A version tag publishes an installable debug APK as a testing pre-release. It is not signed for production or the Play Store. Provider access and model charges remain subject to the provider’s terms.
