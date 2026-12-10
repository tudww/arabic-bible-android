package com.arabicbible.app.data

import com.google.gson.annotations.SerializedName

/**
 * Data model for the bundled Bible JSON.
 * The text is bundled as one file per book
 * (see assets/books/01-genesis.json … 66-revelation.json);
 * each file is one [Book] object. The single
 * assets/bible.json is the local source of truth for the split
 * (see tools/split_bible_json.py) and is not pushed to GitHub.
 * One flat list of verses per chapter, in canonical order.
 *
 * JSON schema:
 * {
 *   "translation": "Smith-Van Dyck (Van Dyke) 1865",
 *   "language": "ar",
 *   "source": "https://github.com/BibleAquifer/ArabicVanDyckBible",
 *   "license": "Public Domain CC0 (...)",
 *   "books": [ { "id": 1, "code": "GEN", "nameAr": "التكوين",
 *                "nameEn": "Genesis", "testament": "OT",
 *                "chapters": [ ["verse 1", "verse 2", ...], ... ] } ]
 * }
 */
data class BibleData(
    @SerializedName("translation") val translation: String = "",
    @SerializedName("language") val language: String = "ar",
    @SerializedName("source") val source: String = "",
    @SerializedName("license") val license: String = "",
    @SerializedName("books") val books: List<Book> = emptyList()
)

data class Book(
    @SerializedName("id") val id: Int,
    @SerializedName("code") val code: String,
    @SerializedName("nameAr") val nameAr: String,
    @SerializedName("nameEn") val nameEn: String,
    @SerializedName("testament") val testament: String, // "OT" | "NT"
    @SerializedName("chapters") val chapters: List<List<String>>
) {
    val chapterCount: Int get() = chapters.size
    val verseCount: Int get() = chapters.sumOf { it.size }
    fun chapterVerses(chapter: Int): List<String> =
        chapters.getOrNull(chapter - 1) ?: emptyList()
    fun verse(chapter: Int, verse: Int): String? =
        chapters.getOrNull(chapter - 1)?.getOrNull(verse - 1)
}

/** A single verse, addressed the way the UI refers to it everywhere. */
data class VerseRef(
    val bookId: Int,
    val bookNameAr: String,
    val bookNameEn: String,
    val chapter: Int,
    val verse: Int,
    val text: String
) {
    /** e.g. "يوحنا 3:16" */
    val referenceAr: String get() = "$bookNameAr $chapter:$verse"
    val referenceEn: String get() = "$bookNameEn $chapter:$verse"
    /** Text ready to copy / share, with its reference attached. */
    fun shareText(): String = "$text\n— $referenceAr"
}

/** A search hit: the verse plus a short snippet around the match. */
data class SearchResult(
    val ref: VerseRef,
    val snippet: String
)

/**
 * Normalise Arabic for search: strip tashkeel (diacritics), tatweel,
 * and unify alef / yeh / teh-marbuta variants, so a search for
 * "الله" also finds "ٱللهُ" and "اللّه".
 */
fun normalizeArabic(input: String): String {
    var s = input
    // Remove Arabic diacritics (tashkeel) and superscript alef.
    s = s.replace(Regex("[\\u064B-\\u0652\\u0670\\u0640]"), "")
    s = s.replace('أ', 'ا').replace('إ', 'ا').replace('آ', 'ا')
    s = s.replace('ى', 'ي').replace('ة', 'ه')
    s = s.replace('ٱ', 'ا')
    return s.trim()
}

/** Flatten the whole Bible into an ordered list of verses. */
fun BibleData.allVerses(): List<VerseRef> {
    val out = ArrayList<VerseRef>(31_104)
    for (book in books) {
        for ((chapterIndex, chapter) in book.chapters.withIndex()) {
            for ((verseIndex, text) in chapter.withIndex()) {
                out.add(
                    VerseRef(
                        bookId = book.id,
                        bookNameAr = book.nameAr,
                        bookNameEn = book.nameEn,
                        chapter = chapterIndex + 1,
                        verse = verseIndex + 1,
                        text = text
                    )
                )
            }
        }
    }
    return out
}
