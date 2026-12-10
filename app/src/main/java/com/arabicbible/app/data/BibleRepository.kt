package com.arabicbible.app.data

import android.content.Context
import com.google.gson.Gson
import java.io.File
import java.io.FileReader
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Loads the Bible text. Offline-first:
 *
 * 1. On first launch, `assets/bible.json` (the full Van Dyke text,
 *    66 books / 1,189 chapters / 31,104 verses) is parsed once and
 *    cached in memory for the lifetime of the process.
 * 2. If the user imports another `bible.json` file with the same
 *    schema (see [BibleImporter]), that file — stored in internal
 *    storage as `imported_bible.json` — takes precedence, so the
 *    text can be replaced / updated without rebuilding the app.
 *
 * No network is used anywhere in this class.
 */
class BibleRepository(private val context: Context) {

    private val gson = Gson()
    private var cached: BibleData? = null
    private var cachedVerses: List<VerseRef>? = null

    companion object {
        const val ASSET_FILE = "bible.json"
        const val IMPORTED_FILE = "imported_bible.json"
    }

    /** Load (or return the cached) Bible data. Suspends on IO. */
    suspend fun load(): BibleData = withContext(Dispatchers.IO) {
        cached?.let { return@withContext it }
        val imported = File(context.filesDir, IMPORTED_FILE)
        val data: BibleData = if (imported.exists()) {
            FileReader(imported).use { gson.fromJson(it, BibleData::class.java) }
        } else {
            context.assets.open(ASSET_FILE).bufferedReader(Charsets.UTF_8).use {
                gson.fromJson(it, BibleData::class.java)
            }
        }
        cached = data
        data
    }

    /** All verses, flattened in canonical order. Cached after first build. */
    suspend fun allVerses(): List<VerseRef> {
        cachedVerses?.let { return it }
        val verses = load().allVerses()
        cachedVerses = verses
        return verses
    }

    fun bookById(id: Int): Book? = cached?.books?.firstOrNull { it.id == id }

    /** Verse of the day: deterministic — same verse all day, a new one tomorrow. */
    suspend fun dailyVerse(date: java.time.LocalDate = java.time.LocalDate.now()): VerseRef {
        val verses = allVerses()
        // Day-of-year + year, so the cycle does not repeat on the same
        // date next year and covers the whole Bible over ~85 years.
        val seed = date.dayOfYear + date.year * 366L
        val index = (seed % verses.size).toInt()
        return verses[index]
    }

    /**
     * Full-text search. The query and every verse are normalised
     * (see [normalizeArabic]) so diacritics and alef variants do
     * not block a match. Returns at most [limit] hits, in
     * canonical order.
     */
    suspend fun search(query: String, limit: Int = 200): List<SearchResult> {
        val needle = normalizeArabic(query)
        if (needle.length < 2) return emptyList()
        val verses = allVerses()
        val results = ArrayList<SearchResult>()
        for (verse in verses) {
            val haystack = normalizeArabic(verse.text)
            val at = haystack.indexOf(needle)
            if (at >= 0) {
                val start = maxOf(0, at - 30)
                val end = minOf(haystack.length, at + needle.length + 30)
                val snippet = "…" + verse.text.substring(
                    start.coerceAtMost(verse.text.length),
                    end.coerceAtMost(verse.text.length)
                ) + "…"
                results.add(SearchResult(verse, snippet))
                if (results.size >= limit) break
            }
        }
        return results
    }

    /** Replace the bundled text with an imported bible.json file. */
    suspend fun importBibleFile(source: File): Result<BibleData> =
        withContext(Dispatchers.IO) {
            runCatching {
                val data = FileReader(source).use {
                    gson.fromJson(it, BibleData::class.java)
                }
                require(data.books.size == 66) {
                    "Expected 66 books, found ${data.books.size}"
                }
                require(data.allVerses().size > 30_000) {
                    "Imported file looks incomplete"
                }
                source.copyTo(File(context.filesDir, IMPORTED_FILE), overwrite = true)
                cached = data
                cachedVerses = null
                data
            }
        }

    /** Forget an imported text and go back to the bundled one. */
    fun clearImported() {
        File(context.filesDir, IMPORTED_FILE).delete()
        cached = null
        cachedVerses = null
    }
}
