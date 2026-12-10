#!/usr/bin/env python3
"""Convert the Van Dyke Arabic Bible (USX files) to the app's bible.json.

Usage:
  1. Download the 66 USX files from
     https://github.com/BibleAquifer/ArabicVanDyckBible
     (directory arb/usx/, files like 01GENAVD.usx) into a folder.
  2. python3 tools/convert_usx_to_json.py <usx-dir> <output-json>
     e.g. python3 tools/convert_usx_to_json.py /tmp/vandyke/usx app/src/main/assets/bible.json

The script parses USX XML (chapter / verse markers), strips footnote
<note> elements, and writes the compact JSON schema the app reads
(see app/src/main/java/com/arabicbible/app/data/BibleModels.kt).

Expected output: 66 books, 1,189 chapters, 31,104 verses.
The source text is public domain (CC0) — see TEXT_SOURCE.md.
"""
import sys
import os, json, re, sys
import xml.etree.ElementTree as ET

USX_DIR = sys.argv[1] if len(sys.argv) > 1 else "/tmp/vandyke/usx"
OUT = sys.argv[2] if len(sys.argv) > 2 else "/tmp/vandyke/bible.json"

# Canonical order: filename prefix 01..66 -> (code, nameAr, nameEn, testament)
BOOKS=[
 ("GEN","التكوين","Genesis","OT"),("EXO","الخروج","Exodus","OT"),("LEV","اللاويين","Leviticus","OT"),
 ("NUM","العدد","Numbers","OT"),("DEU","التثنية","Deuteronomy","OT"),("JOS","يشوع","Joshua","OT"),
 ("JDG","القضاة","Judges","OT"),("RUT","راعوث","Ruth","OT"),("1SA","صموئيل الأول","1 Samuel","OT"),
 ("2SA","صموئيل الثاني","2 Samuel","OT"),("1KI","الملوك الأول","1 Kings","OT"),("2KI","الملوك الثاني","2 Kings","OT"),
 ("1CH","أخبار الأيام الأول","1 Chronicles","OT"),("2CH","أخبار الأيام الثاني","2 Chronicles","OT"),
 ("EZR","عزرا","Ezra","OT"),("NEH","نحميا","Nehemiah","OT"),("EST","أستير","Esther","OT"),
 ("JOB","أيوب","Job","OT"),("PSA","المزامير","Psalms","OT"),("PRO","الأمثال","Proverbs","OT"),
 ("ECC","الجامعة","Ecclesiastes","OT"),("SNG","نشيد الأنشاد","Song of Songs","OT"),("ISA","إشعياء","Isaiah","OT"),
 ("JER","إرميا","Jeremiah","OT"),("LAM","مراثي إرميا","Lamentations","OT"),("EZK","حزقيال","Ezekiel","OT"),
 ("DAN","دانيال","Daniel","OT"),("HOS","هوشع","Hosea","OT"),("JOL","يوئيل","Joel","OT"),
 ("AMO","عاموس","Amos","OT"),("OBA","عوبديا","Obadiah","OT"),("JON","يونان","Jonah","OT"),
 ("MIC","ميخا","Micah","OT"),("NAM","ناحوم","Nahum","OT"),("HAB","حبقوق","Habakkuk","OT"),
 ("ZEP","صفنيا","Zephaniah","OT"),("HAG","حجي","Haggai","OT"),("ZEC","زكريا","Zechariah","OT"),
 ("MAL","ملاخي","Malachi","OT"),("MAT","متى","Matthew","NT"),("MRK","مرقس","Mark","NT"),
 ("LUK","لوقا","Luke","NT"),("JHN","يوحنا","John","NT"),("ACT","أعمال الرسل","Acts","NT"),
 ("ROM","رومية","Romans","NT"),("1CO","كورنثوس الأولى","1 Corinthians","NT"),("2CO","كورنثوس الثانية","2 Corinthians","NT"),
 ("GAL","غلاطية","Galatians","NT"),("EPH","أفسس","Ephesians","NT"),("PHP","فيلبي","Philippians","NT"),
 ("COL","كولوسي","Colossians","NT"),("1TH","تسالونيكي الأولى","1 Thessalonians","NT"),("2TH","تسالونيكي الثانية","2 Thessalonians","NT"),
 ("1TI","تيموثاوس الأولى","1 Timothy","NT"),("2TI","تيموثاوس الثانية","2 Timothy","NT"),("TIT","تيطس","Titus","NT"),
 ("PHM","فليمون","Philemon","NT"),("HEB","العبرانيين","Hebrews","NT"),("JAS","يعقوب","James","NT"),
 ("1PE","بطرس الأولى","1 Peter","NT"),("2PE","بطرس الثانية","2 Peter","NT"),("1JN","يوحنا الأولى","1 John","NT"),
 ("2JN","يوحنا الثانية","2 John","NT"),("3JN","يوحنا الثالثة","3 John","NT"),("JUD","يهوذا","Jude","NT"),
 ("REV","رؤيا يوحنا","Revelation","NT"),
]

files=sorted(os.listdir(USX_DIR))
assert len(files)==66, files
state={}
def parse_file(path, book_idx):
    tree=ET.parse(path)
    root=tree.getroot()
    code=root.find("book").get("code") if root.find("book") is not None else None
    chapters={}  # chapter -> {verse_no: text}
    cur_ch=None
    cur_v=None
    buf=[]
    def flush():
        nonlocal cur_v, buf
        if cur_v is not None and cur_ch is not None:
            text=" ".join("".join(buf).split())
            # remove spaces before punctuation? keep simple: collapse, fix space before ، . ؟ « »
            text=re.sub(r"\s+([،؛:.؟!])", r"\1", text)
            text=re.sub(r"«\s+", "«", text)
            text=re.sub(r"\s+»", "»", text)
            chapters.setdefault(cur_ch, {})[cur_v]=text
        buf=[]
    def walk(node):
        nonlocal cur_ch, cur_v
        # node.text belongs to this node, before children
        if node.tag=="chapter":
            if node.get("number") is None:
                return
            flush()
            cur_ch=int(node.get("number")); cur_v=None
        elif node.tag=="verse":
            if "sid" in node.attrib:
                flush()
                # verse number may be like "1" 
                try: cur_v=int(node.get("number"))
                except: cur_v=node.get("number")
            elif "eid" in node.attrib:
                flush(); cur_v=None
        elif node.tag=="note":
            # skip subtree, but tail handled by caller
            return
        # text of this node
        if node.text and cur_v is not None:
            buf.append(node.text)
        for child in list(node):
            walk(child)
            if child.tail and cur_v is not None and child.tag!="note":
                buf.append(child.tail)
            elif child.tag=="note" and child.tail and cur_v is not None:
                buf.append(child.tail)
        # tail of this node is handled by parent, not here
    walk(root)
    flush()
    # convert to list of chapters, each list of verse strings in verse order
    ch_list=[]
    for cn in sorted(chapters):
        verses=chapters[cn]
        # verse numbers should be 1..N contiguous; sort numerically
        ordered=[verses[k] for k in sorted(verses, key=lambda x: int(x) if str(x).isdigit() else 999)]
        ch_list.append(ordered)
    return code, ch_list

books_out=[]
total_verses=0
total_chapters=0
for i, fname in enumerate(files):
    code_expected, name_ar, name_en, test = BOOKS[i]
    code, ch_list = parse_file(os.path.join(USX_DIR, fname), i)
    if code != code_expected:
        print(f"WARNING {fname}: code {code} != expected {code_expected}", file=sys.stderr)
    nv=sum(len(c) for c in ch_list)
    total_verses+=nv; total_chapters+=len(ch_list)
    print(f"{i+1:02d} {code} {name_ar} chapters={len(ch_list)} verses={nv}")
    books_out.append({"id": i+1, "code": code_expected, "nameAr": name_ar, "nameEn": name_en, "testament": test, "chapters": ch_list})

data={
 "translation": "Smith-Van Dyck (Van Dyke) 1865",
 "translationAr": "ترجمة سميث وفاندايك ١٨٦٥",
 "language": "ar",
 "source": "https://github.com/BibleAquifer/ArabicVanDyckBible",
 "license": "Public Domain CC0 (https://creativecommons.org/public-domain/cc0/)",
 "books": books_out
}
with open(OUT,"w",encoding="utf-8") as f:
    json.dump(data,f,ensure_ascii=False,separators=(",",":"))
print(f"TOTAL books={len(books_out)} chapters={total_chapters} verses={total_verses}")
print("bible.json bytes", os.path.getsize(OUT))
# samples
def verse(book_code, ch, v):
    b=next(b for b in books_out if b["code"]==book_code)
    return b["chapters"][ch-1][v-1]
print("Gen 1:1 =", verse("GEN",1,1))
print("Gen 1:2 =", verse("GEN",1,2))
print("Ps 23:1 =", verse("PSA",23,1))
print("Ps 23:4 =", verse("PSA",23,4))
print("John 1:1 =", verse("JHN",1,1))
print("John 3:16 =", verse("JHN",3,16))
print("Rev 22:21 =", verse("REV",22,21))
