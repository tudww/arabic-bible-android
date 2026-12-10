package com.arabicbible.app.data

import android.content.Context
import android.content.Intent
import com.google.gson.GsonBuilder
import java.io.File

/** Share / copy / export helpers — all offline, no account needed. */
object ShareUtils {

    /** Android share sheet for one verse (text + reference). */
    fun shareVerse(context: Context, ref: VerseRef) {
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, ref.shareText())
        }
        context.startActivity(
            Intent.createChooser(intent, ref.referenceAr)
        )
    }

    /** Share a whole chapter as plain text. */
    fun shareChapter(context: Context, book: Book, chapter: Int) {
        val verses = book.chapterVerses(chapter)
        val text = buildString {
            appendLine("${book.nameAr} $chapter")
            appendLine()
            verses.forEachIndexed { i, v -> appendLine("${i + 1}  $v") }
        }
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, text)
        }
        context.startActivity(
            Intent.createChooser(intent, "${book.nameAr} $chapter")
        )
    }
}

/** Export the user's bookmarks / highlights / notes as a JSON file. */
object ExportUtils {
    data class ExportData(
        val bookmarks: List<Bookmark>,
        val highlights: List<Highlight>,
        val notes: List<Note>
    )

    fun exportToFile(context: Context, data: ExportData): File {
        val gson = GsonBuilder().setPrettyPrinting().create()
        val file = File(context.filesDir, "arabic_bible_export.json")
        file.writeText(gson.toJson(data), Charsets.UTF_8)
        return file
    }
}
