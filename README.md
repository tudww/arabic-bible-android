# الكتاب المقدس بالعربي — Arabic Bible

An open-source Android app for reading the Bible in Arabic, **fully
offline**. Kotlin + Jetpack Compose, Material 3, RTL-first.

> **النص:** ترجمة سميث وفاندايك ١٨٦٥ — ملكية عامة (CC0)، كاملة:
> ٦٦ سفرًا، ١١٨٩ إصحاحًا، ٣١٬١٠٤ آية، مضمّنة في التطبيق.
> **Text:** Smith–Van Dyke Arabic Bible (1865) — public domain (CC0),
> complete: 66 books, 1,189 chapters, 31,104 verses, bundled in the app.

## Features

- **📖 Books list** — all 66 books, Old / New Testament, with a
  chapter picker and "continue reading" from where you stopped.
- **📜 Chapter reader** — clean Arabic reading, verse numbers,
  previous / next chapter, reading position saved automatically.
- **🔍 Full-text search** — searches the whole bundled text offline.
  Diacritics and alef variants are ignored, so searching for «الله»
  finds «ٱللهُ».
- **🔖 Bookmarks** — save any verse, see them all in one place.
- **🖍 Highlights** — highlight verses in colour.
- **📝 Notes** — write a note on any verse; notes are listed, edited
  and deleted from the Notes screen.
- **☀️ Daily verse** — a new verse every day, deterministic
  (same verse all day), shareable / copyable.
- **🗓 Reading plans** — 1-year whole-Bible plan, 90-day New
  Testament plan, 30-day Psalms & Proverbs plan, with per-day
  check-off and a progress bar (progress is stored on-device).
- **🎨 Settings** — dark / light / system theme, adjustable font
  size (85–160%), show/hide verse numbers.
- **↗️ Share & copy** — share or copy any verse, or a whole chapter,
  as plain text with its reference (e.g. «يوحنا 3:16»).
- **📥 Import / 📤 Export** — import another `bible.json` file with
  the same schema to replace the text; export bookmarks, highlights
  and notes as JSON.
- **🔒 Offline-first, no account, no ads, no tracking** — the app
  does not request the INTERNET permission at all.

## Screenshots

_Not yet — add screenshots after the first APK build._

## Get the APK

### Option A — GitHub Actions (recommended, no Android Studio needed)

1. Push this repository to GitHub (see "Publishing" below).
2. Open the **Actions** tab → the latest successful
   **"Build debug APK"** run → **Artifacts** →
   **arabic-bible-debug-apk** → download `app-debug.apk`.
3. On your phone, open the APK and allow "Install unknown apps"
   for your browser / Files app once, then install.

The workflow is `.github/workflows/build-apk.yml` — it builds on
every push to `main` and on pull requests, and keeps the APK
artifact for 30 days.

### Option B — Build locally

Prerequisites: Android Studio (Hedgehog or newer) **or** JDK 17 +
Android SDK (API 34, build-tools 34).

```bash
# Android Studio: open the folder, wait for Gradle sync, Run ▶
# Command line:
./gradlew assembleDebug
# APK: app/build/outputs/apk/debug/app-debug.apk
```

> The machine this project was first written on had **no Java and
> no Android SDK installed**, so no APK was built there. The first
> real APK must come from GitHub Actions (Option A) or a local
> Android Studio build (Option B).

## Bible text source & licence

- **Source:** https://github.com/BibleAquifer/ArabicVanDyckBible
  (66 USX files, `arb/usx/`)
- **Translation:** Smith–Van Dyke, 1865 — public domain by age.
- **Licence of the digital text:** **Public Domain CC0**
  (https://creativecommons.org/public-domain/cc0/), as stated in
  that repository's README.
- Full verification notes, verse-count check (66 / 1,189 / 31,104)
  and spot-checks: see [`TEXT_SOURCE.md`](TEXT_SOURCE.md).
- The converter that produced `app/src/main/assets/bible.json`
  from the upstream USX files: [`tools/convert_usx_to_json.py`](tools/convert_usx_to_json.py).
  The app itself does not bundle that single 7.2 MB file — it is
  split into one file per book under `app/src/main/assets/books/`
  (`01-genesis.json` … `66-revelation.json`, largest ≈ 390 KB),
  because the single file is too large for the GitHub Contents API.
  Reproduce the split with
  [`tools/split_bible_json.py`](tools/split_bible_json.py);
  `bible.json` is kept locally as the source of truth and is not
  pushed to GitHub (see `.gitignore`).

**App code is MIT** (see [`LICENSE`](LICENSE)); the **Bible text
is public domain / CC0** (separate licence, see `LICENSE`).

## Project structure

```
arabic-bible-android/
├── README.md / LICENSE / TEXT_SOURCE.md
├── settings.gradle.kts / build.gradle.kts / gradle.properties
├── .github/workflows/build-apk.yml   # debug APK on every push
├── tools/convert_usx_to_json.py     # USX → bible.json converter
├── tools/split_bible_json.py       # bible.json → assets/books/*.json
└── app/
    ├── build.gradle.kts
    ├── proguard-rules.pro
    └── src/main/
        ├── AndroidManifest.xml       # no INTERNET permission, RTL, FileProvider
        ├── assets/books/           # Van Dyke text, one file per book
        │   ├── 01-genesis.json … 66-revelation.json (66 files, ≈7.3 MB total)
        ├── res/values/strings.xml    # Arabic UI strings (default)
        ├── res/values-en/strings.xml # English fallback strings
        ├── res/xml/file_paths.xml    # FileProvider paths (export)
        └── java/com/arabicbible/app/
            ├── MainActivity.kt       # NavHost + bottom navigation, RTL
            ├── BibleApp.kt           # Application singletons
            ├── data/
            │   ├── BibleModels.kt    # Book / VerseRef / search normalisation
            │   ├── BibleRepository.kt# loads assets/books/*.json, search, daily verse, import
            │   ├── BibleDatabase.kt  # Room: bookmarks, highlights, notes, progress
            │   ├── ReadingPlan.kt    # 365 / 90 / 30-day plans
            │   ├── SettingsStore.kt  # DataStore preferences
            │   └── ShareUtils.kt     # share chapter/verse, export JSON
            └── ui/
                ├── BibleViewModel.kt
                ├── theme/Theme.kt
                └── screens/
                    ├── BooksScreen.kt / ReaderScreen.kt / SearchScreen.kt
                    ├── DailyVerseScreen.kt / BookmarksScreen.kt
                    ├── NotesScreen.kt / ReadingPlanScreen.kt
                    └── SettingsScreen.kt
```

## Tech

- Kotlin 2.0.20, AGP 8.5.2, Gradle 8.7, Java 17
- Jetpack Compose (BOM 2024.09.00), Material 3, Navigation Compose
- Room 2.6.1 (bookmarks / highlights / notes / progress)
- DataStore Preferences (theme, font size, last read, plan)
- Gson (bundled per-book JSON parsing)
- minSdk 26 (Android 8.0), targetSdk 34

## Publishing (for the repo owner)

1. Create a **new public repository on GitHub** (e.g.
   `arabic-bible-android`), with no README / .gitignore / licence
   added by GitHub (this folder already has them).
2. From this folder:
   ```bash
   git init
   git add .
   git commit -m "Arabic Bible (Van Dyke 1865) — offline Android app, v1.0.0"
   git branch -M main
   git remote add origin https://github.com/<you>/arabic-bible-android.git
   git push -u origin main
   ```
3. Wait for the **"Build debug APK"** Actions run to finish, then
   download the APK from its Artifacts as in Option A above.
4. Optional: add a release (`Releases → Draft a new release`,
   tag `v1.0.0`) and attach the APK so others can download it
   without opening Actions.

## Contributing

Issues and pull requests are welcome. Please keep the Bible text
to public-domain translations only — do not submit a copyrighted
modern translation.

## Known limitations (v1.0.0)

- No audio / text-to-speech yet (planned: Android TTS for Arabic).
- No cross-references, footnotes, or Strong's numbers — the USX
  source's `<note>` footnotes are stripped during conversion.
- Some psalm headings are part of verse 1 in the source text
  (e.g. Psalm 23:1 starts «مَزْمُورٌ لِدَاوُدَ; …») — faithful to
  the source, see `TEXT_SOURCE.md`.
- Search is in-memory over the bundled JSON (fast enough at
  31k verses, but there is no FTS index yet).
- The app has not yet been compiled — no local Android SDK was
  available when it was written, so the first build must run on
  GitHub Actions or in Android Studio. See "Get the APK".
