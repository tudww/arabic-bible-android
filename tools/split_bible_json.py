#!/usr/bin/env python3
"""Split the bundled bible.json into one file per book.

Why: the single app/src/main/assets/bible.json is 7.2 MB, too large
for the GitHub Contents API (HTTP 413). Per-book files are each well
under 1 MB, so they can be pushed one by one.

Usage:
    python3 tools/split_bible_json.py [input-json] [output-dir]
    defaults: app/src/main/assets/bible.json
              app/src/main/assets/books/

Each output file is exactly one Book object, with the same schema
as the "books" entries in bible.json:
    {"id": 1, "code": "GEN", "nameAr": "...", "nameEn": "Genesis",
     "testament": "OT", "chapters": [["verse 1", ...], ...]}
Filenames are zero-padded so alphabetical order is canonical order:
    01-genesis.json, 02-exodus.json, ..., 66-revelation.json
The header fields (translation / source / license) live only in
bible.json; the app loader embeds the same constants (see
BibleRepository.kt) when it assembles the 66 books into a BibleData.

The split is lossless: it is verified by re-reading every output
file and checking books == 66, chapters == 1,189, verses == 31,104
and that every verse string is identical to the source.
Do NOT delete bible.json after splitting — it stays locally as the
source of truth; it is simply not pushed to GitHub.
"""
import json
import os
import re
import sys

SRC = sys.argv[1] if len(sys.argv) > 1 else "app/src/main/assets/bible.json"
OUT_DIR = sys.argv[2] if len(sys.argv) > 2 else "app/src/main/assets/books"


def slug(name_en: str) -> str:
    s = name_en.lower()
    s = re.sub(r"[^a-z0-9]+", "-", s).strip("-")
    return s


def main() -> None:
    with open(SRC, encoding="utf-8") as f:
        data = json.load(f)

    books = data["books"]
    assert len(books) == 66, f"expected 66 books, got {len(books)}"
    os.makedirs(OUT_DIR, exist_ok=True)

    total_chapters = 0
    total_verses = 0
    written = []
    for book in books:
        fname = f"{book['id']:02d}-{slug(book['nameEn'])}.json"
        path = os.path.join(OUT_DIR, fname)
        with open(path, "w", encoding="utf-8") as f:
            json.dump(book, f, ensure_ascii=False, separators=(",", ":"))
        n_ch = len(book["chapters"])
        n_v = sum(len(c) for c in book["chapters"])
        total_chapters += n_ch
        total_verses += n_v
        written.append((fname, os.path.getsize(path), n_ch, n_v))
        print(f"{fname}  {os.path.getsize(path):>7} bytes  chapters={n_ch} verses={n_v}")

    # Lossless verification: re-read every output file and compare
    # verse-by-verse against the source.
    reloaded = []
    for fname, _size, _ch, _v in written:
        with open(os.path.join(OUT_DIR, fname), encoding="utf-8") as f:
            reloaded.append(json.load(f))
    assert reloaded == books, "split files do not round-trip to the source books"
    assert total_chapters == 1189, f"chapters {total_chapters} != 1189"
    assert total_verses == 31104, f"verses {total_verses} != 31104"

    def verse(code, ch, v):
        b = next(b for b in reloaded if b["code"] == code)
        return b["chapters"][ch - 1][v - 1]

    print(f"TOTAL books={len(reloaded)} chapters={total_chapters} verses={total_verses}")
    print(f"largest file: {max(written, key=lambda w: w[1])[0]} "
          f"({max(w[1] for w in written)} bytes)")
    print("Gen 1:1 =", verse("GEN", 1, 1))
    print("John 3:16 =", verse("JHN", 3, 16))
    print("OK — split is lossless")


if __name__ == "__main__":
    main()
