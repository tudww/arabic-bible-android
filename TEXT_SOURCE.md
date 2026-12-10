# Bible text source & licence — verification notes

## The text in this app

- **Translation:** Smith–Van Dyke Arabic Bible, 1865
  (ترجمة سميث وفاندايك ١٨٦٥)
- **Contents:** 66 books, 1,189 chapters, **31,104 verses**
  (Old Testament 39 books, New Testament 27 books)
- **Bundled file:** `app/src/main/assets/bible.json` (7.2 MB) —
  kept locally as the source of truth. The app bundles the same
  text split into one file per book under
  `app/src/main/assets/books/` (`01-genesis.json` …
  `66-revelation.json`, largest ≈ 390 KB), because the single
  7.2 MB file is too large for the GitHub Contents API (HTTP 413).
  Reproduce the split with `tools/split_bible_json.py` — it
  verifies the split is lossless (66 / 1,189 / 31,104).
- **Format in the app:** one JSON object — `books[]`, each with
  `id`, `code`, `nameAr`, `nameEn`, `testament`, and `chapters`
  (a list of chapters, each a list of verse strings, in order).

## Primary source (verified 2026-12-10)

- **Repository:** https://github.com/BibleAquifer/ArabicVanDyckBible
- **What it is:** an Aquifer resource repository with the Van Dyke
  text in USX format — 66 files under `arb/usx/`
  (e.g. `01GENAVD.usx`, `19PSAAVD.usx`, `66REVAVD.usx`),
  10,427,303 bytes in total, downloaded and parsed on 2026-12-10.
- **Licence, quoted verbatim from that repository's README**
  (fetched via the GitHub API / raw file on 2026-12-10):

  > _Van Dyck Bible_ © None [Public Domain]
  >
  > This resource is licensed under the
  > [Public Domain CC0](https://creativecommons.org/public-domain/cc0/)
  > license.

- **Verification steps performed:**
  1. `GET https://api.github.com/repos/BibleAquifer/ArabicVanDyckBible`
     — repository exists, is public, owned by the `BibleAquifer`
     organisation.
  2. `GET` its `README.md` (raw) — the CC0 statement above.
  3. Listed the full git tree (`?recursive=1`) — 66 `.usx` files,
     no `.usfm` files in this repo (the format is USX, not USFM).
  4. Downloaded all 66 USX files and converted them with
     `tools/convert_usx_to_json.py` — the conversion produced
     **66 books / 1,189 chapters / 31,104 verses**, exactly the
     count documented for this translation in independent sources.
  5. Spot-checked verses against the known Van Dyke text:
     - Genesis 1:1 — «فِي ٱلْبَدْءِ خَلَقَ ٱللهُ ٱلسَّمَاوَاتِ وَٱلْأَرْضَ.»
     - John 1:1 — «فِي ٱلْبَدْءِ كَانَ ٱلْكَلِمَةُ، وَٱلْكَلِمَةُ كَانَ عِنْدَ ٱللهِ، وَكَانَ ٱلْكَلِمَةُ ٱللهَ.»
     - John 3:16 — «لِأَنَّهُ هَكَذَا أَحَبَّ ٱللهُ ٱلْعَالَمَ…»
     - Revelation 22:21 — «نِعْمَةُ رَبِّنَا يَسُوعَ ٱلْمَسِيحِ مَعَ جَمِيعِكُمْ. آمِينَ.»

## Why this is public domain (two independent reasons)

1. **Age:** the translation was published in 1865 (Eli Smith,
   completed under Cornelius Van Dyck). It is long out of copyright.
2. **Explicit declaration:** the source repository licences the
   digital text CC0 (public domain dedication).

## Corroborating sources (also checked 2026-12-10)

- **Brill, Polyglot Bible Online** —
  https://scholarlyeditions.platforms-dev.cloud.brill.com/bpbo/arabic-vandyck/
  — "The text of this Van Dyck Version is in the public domain."
- **Hugging Face, `k-mktr/arabic_smith_vandyck_ar`** —
  https://huggingface.co/datasets/k-mktr/arabic_smith_vandyck_ar —
  a per-verse dataset of the same translation; its Genesis 1:1–6
  matches the text bundled here character-for-character (including
  diacritics).
- **Hugging Face, `glossa-uk/glossa-registry`** —
  https://huggingface.co/datasets/glossa-uk/glossa-registry —
  lists `avd | Arabic Van Dyck | 1865 | Arabic | 31,104 | public domain`.
- **Ad Fontes Library** — https://adfonteslibrary.org/bible —
  "Arabic Van Dyck Bible — 1865 (Smith-Van Dyck) · Full Bible ·
  66 books · 1,189 chapters · 31,104 verses", verified public domain.

## What was NOT used

- No modern Arabic translation was used (e.g. the New Arabic
  Version / NAV, the Jesuit Bible, or any commercial edition) —
  those are copyrighted and were deliberately avoided.
- No verses were invented. Every verse string in `bible.json`
  comes from the USX files above, with only these mechanical
  normalisations: footnote `<note>` elements removed, whitespace
  collapsed, and spaces before Arabic punctuation removed.
  The converter is `tools/convert_usx_to_json.py` — re-run it to
  reproduce `bible.json` from the upstream USX files.

## Known source quirks

- **Psalm headings:** in the USX source, some psalm headings are
  part of verse 1 itself (e.g. Psalm 23:1 begins
  «مَزْمُورٌ لِدَاوُدَ; ٱلرَّبُّ رَاعِيَّ…»). That is faithful to
  the source file, not a parsing bug.
- **Diacritics:** the Van Dyke text is fully vocalised (tashkeel).
  Search in the app strips diacritics when matching, so a search
  for «الله» finds «ٱللهُ».

## If you re-derive the text

```bash
# 1. Download the 66 USX files into a folder (see the converter header)
# 2. Convert:
python3 tools/convert_usx_to_json.py /path/to/usx app/src/main/assets/bible.json
# 3. Expected output: TOTAL books=66 chapters=1189 verses=31104
# 4. Split into per-book files for the app / GitHub:
python3 tools/split_bible_json.py app/src/main/assets/bible.json app/src/main/assets/books
# 5. Expected output: TOTAL books=66 chapters=1189 verses=31104, OK — split is lossless
```

## Licence summary

- **App code:** MIT — see `LICENSE`.
- **Bible text:** public domain, CC0 — see the source README above.
  No attribution is legally required, but the app credits the
  source in Settings → "النص" (text source & licence).
