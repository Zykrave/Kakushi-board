<p align="center">
  <img src="app/src/main/res/mipmap-xxxhdpi/ic_launcher.webp" width="96" alt="Kakushi-board icon">
</p>

<h1 align="center">Kakushi-board</h1>

<p align="center">
  An expressive, privacy-conscious Android keyboard built with Kotlin, Jetpack Compose, and Material 3 Expressive components.
</p>

Kakushi-board is a fork of [Expressive-Keyboard](https://github.com/kotlalipopus/Expressive-Keyboard) focused on a clean **Cream Ink** default design, faster toolbar workflows, animated canvas backgrounds, and Avro-style Bangla phonetic typing — without a JavaScript/mod runtime.

<!-- Add screenshots here, for example:
<p align="center">
  <img src="screenshots/keyboard.png" width="240" alt="Keyboard">
  <img src="screenshots/tools.png" width="240" alt="Tools menu">
  <img src="screenshots/settings.png" width="240" alt="Settings">
</p>
-->

## What is different from upstream

- **Cream Ink default theme:** Warm paper light palette, soft charcoal dark palette, true-black AMOLED palette, and **Manrope** typography (`app/src/main/res/font/manrope_*.ttf`).
- **Streamlined key gestures & popups:** Subtle hint symbols on keys, a 2×8 symbol grid on period (`.`) long-press, and quick actions (Settings, Emoji, One-handed mode) on comma (`,`) long-press.
- **Tools menu & editable top bar:** A 2-column Tools grid, drag-and-drop top bar customization (up to 5 pinned tools), and an inline **Resize** panel directly over the live keyboard.
- **Stickers & animated backgrounds:** GIPHY sticker panel (using your own GIPHY API key) and four lightweight Compose Canvas animated backgrounds (*Petals*, *Rain*, *Moon*, *Ink*) that pause when hidden or in battery saver mode.
- **Avro-style Bangla phonetic layout (`বাংলা (ফোনেটিক)`):** Powered by the ported Bangla phonetic engine from Jolpai Keyboard (Apache-2.0) and the `AvroPhonetic.json` grammar from OpenBangla `rupantor-rs` (MPL-2.0).
- **No JavaScript/plugin script engine:** QuickJS and the JS mod runtime were removed to keep the keyboard leaner and reduce attack surface; JSON skins and themes remain supported.

## Download & Installation

1. Download the latest APK from [Releases](https://github.com/Zykrave/Kakushi-board/releases/latest).
2. Install the APK on Android 8.0 (API 26) or newer.
3. Open **Kakushi-board** and enable it in **System Settings → Languages & input**.
4. Select **Kakushi-board** as your active input method.

## Permissions

| Permission | Why it is requested |
|---|---|
| `INTERNET` | Optional online features: translator, GIF/sticker search, downloading suggestion dictionaries, LanguageTool, AI rewrite, and checking GitHub releases for updates. |
| `RECORD_AUDIO` | Voice input via the Android speech recognition service. |
| `VIBRATE` | Haptic feedback on key presses. |
| `READ_MEDIA_IMAGES` / `READ_MEDIA_VISUAL_USER_SELECTED` / `READ_EXTERNAL_STORAGE` (≤ API 32) | Optional screenshot chip in clipboard history (requested during onboarding; can be skipped or disabled). |
| `REQUEST_INSTALL_PACKAGES` | Opening the downloaded APK installer when you update from **About → Check for updates**. |

## Privacy & Network Disclosures

Kakushi-board has **no analytics and no telemetry**. Your typed text is **not** sent anywhere on its own. Network requests only happen when you explicitly invoke or enable an online feature:

- **Translator:** Sends the text you choose to translate to third-party endpoints (Google Translate endpoints and MyMemory) unless you configure a custom translation provider.
- **GIFs & Stickers:** GIF search (KLIPY) and sticker search (GIPHY) use **your own API key** entered in Settings. Without a key, GIFs use a built-in fallback set and sticker search prompts you to add a key.
- **AI text cleanup / rewrite:** Only runs when you explicitly trigger it and provide **your own API key** or custom OpenAI-compatible provider.
- **LanguageTool:** Grammar checking only sends text if you enable and select LanguageTool.
- **Dictionary downloads & OTA updates:** Downloading extra suggestion dictionaries or checking for app updates connects directly to GitHub (`Zykrave/Kakushi-board`).
- **Incognito & password fields:** Learning, suggestions, and clipboard auto-capture respect password fields and incognito mode.

## Building from source

Requires **JDK 17** and **Android SDK 35** (`compileSdk 35`, AGP 8.7, `material3:1.5.0-alpha13`).

```bash
git clone https://github.com/Zykrave/Kakushi-board.git
cd Kakushi-board
./gradlew assembleDebug
```

The debug APK is written to `app/build/outputs/apk/debug/`.

For a signed release build, copy `keystore.properties.example` to `keystore.properties` (never commit `keystore.properties`) and run:

```bash
./gradlew assembleRelease
```

To run local JVM unit tests (including the Avro phonetic corpus tests):

```bash
./gradlew testDebugUnitTest
```

## Credits & Licenses

Kakushi-board is licensed under the [MIT License](LICENSE). Third-party code, fonts (**Manrope**, **Pixelify Sans**, **Courier Prime**, **Playfair Display**, and **Caveat**, all under SIL OFL 1.1), grammars, and language datasets remain under their respective licenses — see [THIRD_PARTY_NOTICES.md](THIRD_PARTY_NOTICES.md) for the full list, commit hashes, and license texts.
