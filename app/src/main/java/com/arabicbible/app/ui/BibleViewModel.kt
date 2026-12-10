package com.arabicbible.app.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.arabicbible.app.BibleApp
import com.arabicbible.app.data.BibleData
import com.arabicbible.app.data.Bookmark
import com.arabicbible.app.data.Highlight
import com.arabicbible.app.data.Note
import com.arabicbible.app.data.ReadingProgress
import com.arabicbible.app.data.SearchResult
import com.arabicbible.app.data.VerseRef
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/**
 * Single ViewModel for the whole app. The Bible text is loaded once
 * here; bookmarks / highlights / notes / progress come from Room as
 * Flows, so every screen stays in sync without manual refreshes.
 */
class BibleViewModel(application: Application) : AndroidViewModel(application) {

    private val app = application as BibleApp
    private val repo = app.repository
    private val dao = app.database.dao()
    val settings = app.settings

    private val _loading = MutableStateFlow(true)
    val loading: StateFlow<Boolean> = _loading.asStateFlow()

    private val _bibleData = MutableStateFlow<BibleData?>(null)
    val bibleData: StateFlow<BibleData?> = _bibleData.asStateFlow()

    private val _searchResults = MutableStateFlow<List<SearchResult>>(emptyList())
    val searchResults: StateFlow<List<SearchResult>> = _searchResults.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _dailyVerse = MutableStateFlow<VerseRef?>(null)
    val dailyVerse: StateFlow<VerseRef?> = _dailyVerse.asStateFlow()

    val bookmarks = dao.bookmarks()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
    val highlights = dao.highlights()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
    val notes = dao.notes()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    init {
        viewModelScope.launch {
            _bibleData.value = repo.load()
            _dailyVerse.value = repo.dailyVerse()
            _loading.value = false
        }
    }

    fun bookById(id: Int) = repo.bookById(id)

    fun search(query: String) {
        _searchQuery.value = query
        viewModelScope.launch {
            _searchResults.value = if (query.length < 2) emptyList()
            else repo.search(query)
        }
    }

    fun clearSearch() {
        _searchQuery.value = ""
        _searchResults.value = emptyList()
    }

    // --- Bookmarks ---
    fun toggleBookmark(bookId: Int, chapter: Int, verse: Int) {
        viewModelScope.launch {
            val existing = dao.bookmarkFor(bookId, chapter, verse)
            if (existing != null) dao.removeBookmark(bookId, chapter, verse)
            else dao.addBookmark(Bookmark(bookId = bookId, chapter = chapter, verse = verse))
        }
    }

    suspend fun isBookmarked(bookId: Int, chapter: Int, verse: Int): Boolean =
        dao.bookmarkFor(bookId, chapter, verse) != null

    // --- Highlights ---
    fun highlightVerse(bookId: Int, chapter: Int, verse: Int, color: Int) {
        viewModelScope.launch {
            dao.addHighlight(
                Highlight(bookId = bookId, chapter = chapter, verse = verse, color = color)
            )
        }
    }

    fun removeHighlight(highlight: Highlight) {
        viewModelScope.launch { dao.removeHighlight(highlight) }
    }

    // --- Notes ---
    fun saveNote(bookId: Int, chapter: Int, verse: Int, text: String) {
        if (text.isBlank()) return
        viewModelScope.launch {
            dao.upsertNote(
                Note(bookId = bookId, chapter = chapter, verse = verse, text = text.trim())
            )
        }
    }

    fun deleteNote(note: Note) {
        viewModelScope.launch { dao.deleteNote(note) }
    }

    // --- Reading progress ---
    fun progressForPlan(planId: String) = dao.progressForPlan(planId)

    fun markPlanDayRead(planId: String, day: Int, bookId: Int, chapter: Int) {
        viewModelScope.launch {
            dao.markChapterRead(
                ReadingProgress(planId = planId, day = day, bookId = bookId, chapter = chapter)
            )
        }
    }

    fun unmarkPlanDayRead(planId: String, day: Int) {
        viewModelScope.launch { dao.unmarkChapterRead(planId, day) }
    }

    fun setLastRead(bookId: Int, chapter: Int) {
        viewModelScope.launch { settings.setLastRead(bookId, chapter) }
    }
}
