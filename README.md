<p align="center">
  <img src="app/src/main/ic_launcher-playstore.png" alt="Kakushi-board icon" width="128">
</p>

<h1 align="center">Kakushi board</h1>

<p align="center">
  An expressive, privacy-conscious Android keyboard built with Kotlin, Jetpack Compose, and Material 3 Expressive components.
</p>

Kakushi board is a fork of [Expressive-Keyboard](https://github.com/kotlalipopus/Expressive-Keyboard) focused on a clean **Cream Ink** default design, rich theme customization, faster toolbar & media workflows, and Avro-style Bangla phonetic typing — without a JavaScript/mod runtime.

## Screenshots

<table>
  <tr>
    <td align="center" width="33%"><img src="screenshots/appearance_home.jpg" width="100%" alt="Appearance Settings"><br><sub><b>Appearance</b></sub></td>
    <td align="center" width="33%"><img src="screenshots/themes_all.jpg" width="100%" alt="Themes Gallery"><br><sub><b>Themes Gallery</b></sub></td>
    <td align="center" width="33%"><img src="screenshots/themes_essentials.jpg" width="100%" alt="Essentials Themes"><br><sub><b>Essentials</b></sub></td>
  </tr>
  <tr>
    <td align="center" width="33%"><img src="screenshots/themes_tactile_glass.jpg" width="100%" alt="Tactile &amp; Glass Themes"><br><sub><b>Tactile &amp; Glass</b></sub></td>
    <td align="center" width="33%"><img src="screenshots/themes_print_craft.jpg" width="100%" alt="Print &amp; Craft Themes"><br><sub><b>Print &amp; Craft</b></sub></td>
    <td align="center" width="33%"><img src="screenshots/themes_expressive.jpg" width="100%" alt="Expressive Themes"><br><sub><b>Expressive</b></sub></td>
  </tr>
</table>

## What is different from upstream

- **Cream Ink UI & 30+ themes:** Warm paper light, soft charcoal dark, and true-black AMOLED palettes with **Manrope** typography, plus a categorized theme gallery featuring **Liquid Glass** (live Android 12+ cross-window blur), **Glassmorphism**, and 21 design-movement themes (Minimalism, Swiss Design, Neo-Brutalism, Bento Grid, Claymorphism, Synthwave, Cybercore, Pixel Art, Classic Typewriter, Wabi-Sabi, and more).
- **Streamlined shortcuts & key gestures:** PixelBoard/Gboard-style corner symbol hints (`1–0`, `@ # $ _ & - + ( )`, `* " ' : ; ! ?`), touch-and-hold or flick-down to enter hinted symbols, long-press spacebar for Trackpad, auto-switch back to letters after apostrophes, and Shift case-cycling (`lowercase` → `Title Case` → `UPPERCASE`) on selected text.
- **Unified Emoji, GIF & Stickers panel:** Single bottom-tabbed media panel (`ABC` | `Emoji` | `GIF` | `Stickers` | `⌫`) powered by **GifSnap** out of the box, with optional **KLIPY** and **GIPHY** API key support in Settings.
- **Rich Clipboard with Undo:** Swipe left/right to delete clips, quick **Clear** for unpinned items, and a 4-second **Undo** button to restore deleted or cleared clips.
- **Tools menu, editable top bar & Share APK:** Clean top bar (`More`, `Emoji`, `Translate`, `Clipboard`, `Settings`), a 2-column Tools grid, live keyboard resizing, and **Share app APK** in Settings → About.
- **Avro-style Bangla phonetic layout (`বাংলা (ফোনেটিক)`):** Powered by the ported Bangla phonetic engine from Jolpai Keyboard (Apache-2.0) and the `AvroPhonetic.json` grammar from OpenBangla `rupantor-rs` (MPL-2.0).
- **No JavaScript/plugin script engine:** QuickJS and the JS mod runtime were removed to keep the keyboard leaner and reduce attack surface; JSON skins and themes remain supported.

## Download & Installation

1. Download the latest APK from [Releases](https://github.com/Zykrave/Kakushi-board/releases/latest) or via [Orion Store](https://rookieenough.github.io/Orion-Data/app/?id=kakushi-board).
2. Install the APK on Android 8.0 (API 26) or newer.
3. Open **Kakushi board** and enable it in **System Settings → Languages & input**.
4. Select **Kakushi board** as your active input method.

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
- **GIFs & Stickers:** Uses the anonymous **GifSnap** API by default so GIFs and stickers work with zero setup; you can also configure your own **KLIPY** or **GIPHY** API key in Settings.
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

Kakushi board is licensed under the [MIT License](LICENSE).

- **Original Forked App:** [Expressive-Keyboard](https://github.com/kotlalipopus/Expressive-Keyboard) (and upstream [PythonEather](https://github.com/PythonEather)) — MIT License
- **Inspiration & Integrated Projects:**
  - [PixelBoard](https://github.com/Akshayykadam/PixelBoard) — inspiration for Shortcuts, Shift case-cycle on selected text, clipboard undo, and APK sharing
  - [gifsnap-android](https://github.com/rowixgroup/gifsnap-android) — MIT License (GIF & sticker catalog integration)
  - **Jolpai Keyboard** (Apache-2.0) & **OpenBangla `rupantor-rs`** (MPL-2.0) — Bangla phonetic engine & `AvroPhonetic.json` grammar
- **Fonts & Datasets:** **Manrope**, **Pixelify Sans**, **Courier Prime**, **Playfair Display**, and **Caveat** (SIL OFL 1.1), emoji and language datasets, and the bundled 50k Bangla frequency word list (`app/src/main/assets/dict/bn.txt`, filtered from `content/2018/bn/bn_full.txt` in [hermitdave/FrequencyWords](https://github.com/hermitdave/FrequencyWords)).

See [THIRD_PARTY_NOTICES.md](THIRD_PARTY_NOTICES.md) for the full list, commit hashes, and license texts.


<div align="center"> This project supports palestine 🇵🇸 
