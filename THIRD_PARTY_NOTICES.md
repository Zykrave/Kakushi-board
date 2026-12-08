# Third-Party Notices and Credits

Kakushi-board is licensed under the [MIT License](LICENSE). It incorporates or builds upon the following third-party projects, fonts, grammars, and datasets.

## Upstream Project

- **Expressive-Keyboard** — MIT License  
  Authors: `kotlalipopus`, `PythonEather`  
  Source: https://github.com/kotlalipopus/Expressive-Keyboard

## Fonts

- **Manrope** — SIL Open Font License 1.1 (`app/src/main/res/raw/ofl_manrope.txt`)  
  Bundled in `app/src/main/res/font/manrope_*.ttf`.
- **Pixelify Sans** (`pixelify.ttf`) — SIL Open Font License 1.1 *(license version not verified in repo headers; bundled from upstream)*.
- **Courier Prime** — SIL Open Font License 1.1 (`third_party/fonts/CourierPrime-OFL.txt`)  
  Bundled in `app/src/main/res/font/courier_prime_regular.ttf` and `courier_prime_bold.ttf` (used by the *Classic Typewriter* theme).
- **Playfair Display** — SIL Open Font License 1.1 (`third_party/fonts/PlayfairDisplay-OFL.txt`)  
  Bundled in `app/src/main/res/font/playfair_display.ttf` (used by *Editorial Design*, *Luxury Typography*, and *Victorian* themes).
- **Caveat** — SIL Open Font License 1.1 (`third_party/fonts/Caveat-OFL.txt`)  
  Bundled in `app/src/main/res/font/caveat.ttf` (used by *Conceptual Sketch* and *Scrapbook* themes).

## Bangla Avro Phonetic Engine & Grammar

- **Jolpai Keyboard** (`bangla-engine`) — Apache License 2.0  
  Author: Yeamin Talukder  
  Source: https://github.com/Yeamin-Talukder/jolpai-keyboard  
  Commit: `1cdf4a01069d42ca535a562e35ab1b6051cd87cc`  
  Files adapted into `app/src/main/java/com/expressive/keyboard/bangla/` (`PhoneticEngine.kt`, `AvroGrammar.kt`) and `app/src/test/java/com/expressive/keyboard/bangla/` (`PhoneticEngineTest.kt`, `AvroCorpusTest.kt`).  
  Full license and notice: `third_party/jolpai/LICENSE`, `third_party/jolpai/NOTICE.txt`.

- **OpenBangla `rupantor-rs`** (`src/AvroPhonetic.json` and `rupantor-corpus.tsv`) — Mozilla Public License 2.0 (MPL-2.0)  
  Source: https://github.com/OpenBangla/rupantor-rs  
  Commit: `92902e31fe43a385df25d66e05437b74069dbd06`  
  Origin: Avro Phonetic by OmicronLab (Mehdi Hasan Khan), ported by the OpenBangla project.  
  `app/src/main/assets/avro/AvroPhonetic.json` is a byte-for-byte unmodified copy with `LICENSE-MPL-2.0.txt` beside it. Under MPL-2.0, those files remain under MPL-2.0; the rest of Kakushi-board is not affected.  
  Full license and notice: `third_party/rupantor/LICENSE-MPL-2.0.txt`, `third_party/rupantor/NOTICE.txt`.

## Emoji & Annotations

Verified from `tools/emoji/build_emoji.py`:
- **Twemoji** (Twitter / jdecked) — CC-BY 4.0
- **Noto Emoji** & **Blobmoji** (Google) — Apache License 2.0
- **OpenMoji** 15.1 (HfG Schwäbisch Gmünd) — CC BY-SA 4.0
- **Unicode CLDR** annotations (`ann_*.json`, `der_*.json`) — Unicode License *(per upstream attribution; license file not bundled in `tools/emoji/`)*
- **emoji-datasource** 15.1.2 — *(license not verified in repo headers)*

## GIF & Sticker Search

- **GifSnap Android** — MIT License  
  Source: https://github.com/rowixgroup/gifsnap-android  
  Anonymous public GIF and sticker search/trending API client integrated into `GifCatalog` (`KeyboardData.kt`).

## Dictionaries & Language Data

Verified from `tools/ngrams/` and `tools/zh/build_pinyin.py`:
- **Google Books Ngrams** (version `20200217`) — CC BY 3.0 (`tools/ngrams/build_bigrams.py`, `tools/ngrams/build_corpus_lm.py`)
- **Leipzig Corpora Collection** (web 2019, news 2023, Wikipedia 2021, Amharic community 2017) — CC BY 4.0 (`tools/ngrams/build_corpus_lm.py`, `tools/ngrams/build_wordlist.py`)
- **FrequencyWords** (`hermitdave/FrequencyWords`) — MIT License (`tools/zh/build_pinyin.py`)
- **pinyin-data** & **phrase-pinyin-data** (`mozillazg/pinyin-data`, `mozillazg/phrase-pinyin-data`) — MIT License (`tools/zh/build_pinyin.py`)
- **OpenCC** (`BYVoid/OpenCC`, `TSCharacters.txt`) — Apache License 2.0 (`tools/zh/build_pinyin.py`)
- **OpenSubtitles 2018** (OPUS, P. Lison & J. Tiedemann) — *(license not verified in repo headers; attributed in upstream `AboutContent`)*
- **Peter Norvig `count_1w` / `count_2w`** (from Google Web 1T) — *(license not verified in repo headers; attributed in upstream `AboutContent`)*
