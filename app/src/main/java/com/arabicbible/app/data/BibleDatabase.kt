package com.arabicbible.app.data

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Delete
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import kotlinx.coroutines.flow.Flow

/**
 * Room database — everything the user creates on the device:
 * bookmarks, highlights, notes and reading progress.
 * The Bible text itself is NOT in Room; it lives in assets/books/
 * (one JSON file per book) and is loaded by [BibleRepository]. That keeps the database small
 * and the text replaceable (see [BibleRepository.importBibleFile]).
 */

// One row per bookmarked verse. bookId/chapter/verse address the verse.
@Entity(tableName = "bookmarks")
data class Bookmark(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val bookId: Int,
    val chapter: Int,
    val verse: Int,
    val createdAt: Long = System.currentTimeMillis()
)

// One row per highlighted verse, with a colour (ARGB int).
@Entity(tableName = "highlights")
data class Highlight(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val bookId: Int,
    val chapter: Int,
    val verse: Int,
    val color: Int, // e.g. 0xFFFFFF00 yellow
    val createdAt: Long = System.currentTimeMillis()
)

// One row per user note, attached to a verse (or to a whole chapter
// when verse == 0).
@Entity(tableName = "notes")
data class Note(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val bookId: Int,
    val chapter: Int,
    val verse: Int,
    val text: String,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

// One row per chapter the user finished in a reading plan.
@Entity(tableName = "reading_progress")
data class ReadingProgress(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val planId: String, // e.g. "plan_365"
    val day: Int,        // day number inside the plan
    val bookId: Int,
    val chapter: Int,
    val completedAt: Long = System.currentTimeMillis()
)

@Dao
interface BibleDao {
    // --- Bookmarks ---
    @Query("SELECT * FROM bookmarks ORDER BY createdAt DESC")
    fun bookmarks(): Flow<List<Bookmark>>

    @Query("SELECT * FROM bookmarks WHERE bookId=:bookId AND chapter=:chapter AND verse=:verse LIMIT 1")
    suspend fun bookmarkFor(bookId: Int, chapter: Int, verse: Int): Bookmark?

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun addBookmark(bookmark: Bookmark): Long

    @Query("DELETE FROM bookmarks WHERE bookId=:bookId AND chapter=:chapter AND verse=:verse")
    suspend fun removeBookmark(bookId: Int, chapter: Int, verse: Int)

    // --- Highlights ---
    @Query("SELECT * FROM highlights ORDER BY createdAt DESC")
    fun highlights(): Flow<List<Highlight>>

    @Query("SELECT * FROM highlights WHERE bookId=:bookId AND chapter=:chapter")
    fun highlightsForChapter(bookId: Int, chapter: Int): Flow<List<Highlight>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun addHighlight(highlight: Highlight): Long

    @Delete
    suspend fun removeHighlight(highlight: Highlight)

    // --- Notes ---
    @Query("SELECT * FROM notes ORDER BY updatedAt DESC")
    fun notes(): Flow<List<Note>>

    @Query("SELECT * FROM notes WHERE bookId=:bookId AND chapter=:chapter AND verse=:verse ORDER BY updatedAt DESC")
    fun notesForVerse(bookId: Int, chapter: Int, verse: Int): Flow<List<Note>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertNote(note: Note): Long

    @Delete
    suspend fun deleteNote(note: Note)

    // --- Reading progress ---
    @Query("SELECT * FROM reading_progress WHERE planId=:planId ORDER BY day")
    fun progressForPlan(planId: String): Flow<List<ReadingProgress>>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun markChapterRead(progress: ReadingProgress): Long

    @Query("DELETE FROM reading_progress WHERE planId=:planId AND day=:day")
    suspend fun unmarkChapterRead(planId: String, day: Int)
}

@Database(
    entities = [Bookmark::class, Highlight::class, Note::class, ReadingProgress::class],
    version = 1,
    exportSchema = false
)
abstract class BibleDatabase : RoomDatabase() {
    abstract fun dao(): BibleDao

    companion object {
        @Volatile
        private var INSTANCE: BibleDatabase? = null

        fun getInstance(context: Context): BibleDatabase =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    BibleDatabase::class.java,
                    "arabic_bible.db"
                ).build().also { INSTANCE = it }
            }
    }
}
