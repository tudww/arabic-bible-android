package com.arabicbible.app.ui.screens

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.NoteAdd
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.ClipEntry
import androidx.compose.ui.platform.Clipboard
import androidx.compose.ui.platform.LocalClipboard
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.arabicbible.app.data.ShareUtils
import com.arabicbible.app.data.VerseRef
import com.arabicbible.app.ui.BibleViewModel
import kotlinx.coroutines.launch

/**
 * Chapter reader. Tap a verse to select it, then copy / share /
 * bookmark / highlight / add a note. Prev / next chapter buttons
 * at the bottom, and the reading position is saved automatically.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReaderScreen(
    vm: BibleViewModel,
    bookId: Int,
    chapter: Int,
    onBack: () -> Unit,
    onOpenChapter: (Int, Int) -> Unit,
    onOpenPlan: () -> Unit
) {
    val context = LocalContext.current
    val clipboard = LocalClipboard.current
    val scope = rememberCoroutineScope()
    val bible by vm.bibleData.collectAsState()
    val fontScale by vm.settings.fontScale.collectAsState(initial = 1.0f)
    val showNumbers by vm.settings.showVerseNumbers.collectAsState(initial = true)
    val highlights by vm.highlights.collectAsState()
    var selected by remember { mutableStateOf<Int?>(null) }
    var noteVerse by remember { mutableStateOf<Int?>(null) }
    var noteText by remember { mutableStateOf("") }
    var bookmarked by remember { mutableStateOf(false) }

    val book = bible?.books?.firstOrNull { it.id == bookId }
    LaunchedEffect(bookId, chapter) {
        vm.setLastRead(bookId, chapter)
        bookmarked = false
    }

    Column(Modifier.fillMaxSize()) {
        TopAppBar(
            title = { Text("${book?.nameAr ?: ""} $chapter") },
            navigationIcon = {
                IconButton(onClick = onBack) {
                    Icon(Icons.Filled.ArrowBack, contentDescription = "رجوع")
                }
            }
        )
        if (book == null) {
            Text("جارٍ تحميل النص…", Modifier.padding(24.dp))
            return@Column
        }
        val verses = book.chapterVerses(chapter)
        val chapterHighlights = highlights.filter {
            it.bookId == bookId && it.chapter == chapter
        }
        LazyColumn(Modifier.weight(1f).padding(horizontal = 16.dp)) {
            itemsIndexed(verses) { index, text ->
                val verseNo = index + 1
                val hl = chapterHighlights.firstOrNull { it.verse == verseNo }
                val bg = when {
                    selected == verseNo -> MaterialTheme.colorScheme.primaryContainer
                    hl != null -> Color(hl.color).copy(alpha = 0.35f)
                    else -> Color.Transparent
                }
                Row(
                    Modifier.fillMaxWidth()
                        .background(bg)
                        .clickable { selected = if (selected == verseNo) null else verseNo }
                        .padding(vertical = 6.dp)
                ) {
                    if (showNumbers) {
                        Text(
                            "$verseNo ",
                            fontSize = (14 * fontScale).sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    Text(
                        text,
                        fontSize = (19 * fontScale).sp,
                        lineHeight = (30 * fontScale).sp
                    )
                }
            }
            item { Spacer(Modifier.height(16.dp)) }
        }

        // Verse actions for the selected verse.
        selected?.let { verseNo ->
            val ref = VerseRef(
                bookId = bookId, bookNameAr = book.nameAr, bookNameEn = book.nameEn,
                chapter = chapter, verse = verseNo,
                text = verses.getOrNull(verseNo - 1) ?: ""
            )
            Row(
                Modifier.fillMaxWidth().padding(8.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                IconButton(onClick = {
                    scope.launch {
                        clipboard.setClipEntry(ClipEntry(buildAnnotatedString { append(ref.shareText()) }))
                        Toast.makeText(context, "تم نسخ الآية", Toast.LENGTH_SHORT).show()
                    }
                }) { Icon(Icons.Filled.ContentCopy, contentDescription = "نسخ") }
                IconButton(onClick = { ShareUtils.shareVerse(context, ref) }) {
                    Icon(Icons.Filled.Share, contentDescription = "مشاركة")
                }
                IconButton(onClick = {
                    vm.toggleBookmark(bookId, chapter, verseNo)
                    bookmarked = !bookmarked
                }) {
                    Icon(
                        if (bookmarked) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder,
                        contentDescription = "إشارة مرجعية"
                    )
                }
                IconButton(onClick = { vm.highlightVerse(bookId, chapter, verseNo, 0xFFFFFF00.toInt()) }) {
                    Text("🖍", fontSize = 20.sp)
                }
                IconButton(onClick = { noteVerse = verseNo; noteText = "" }) {
                    Icon(Icons.Filled.NoteAdd, contentDescription = "ملاحظة")
                }
            }
        }

        Row(
            Modifier.fillMaxWidth().padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Button(
                onClick = {
                    if (chapter > 1) onOpenChapter(bookId, chapter - 1)
                    else if (bookId > 1) onOpenChapter(bookId - 1, 1)
                },
                enabled = chapter > 1 || bookId > 1
            ) { Text("السابق") }
            Button(onClick = onOpenPlan) { Text("خطة القراءة") }
            Button(
                onClick = {
                    if (chapter < book.chapterCount) onOpenChapter(bookId, chapter + 1)
                    else if (bookId < 66) onOpenChapter(bookId + 1, 1)
                },
                enabled = chapter < book.chapterCount || bookId < 66
            ) { Text("التالي") }
        }
    }

    noteVerse?.let { verseNo ->
        AlertDialog(
            onDismissRequest = { noteVerse = null },
            title = { Text("ملاحظة — ${book?.nameAr} $chapter:$verseNo") },
            text = {
                OutlinedTextField(
                    value = noteText,
                    onValueChange = { noteText = it },
                    label = { Text("اكتب ملاحظتك…") },
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    vm.saveNote(bookId, chapter, verseNo, noteText)
                    noteVerse = null
                    selected = null
                }) { Text("حفظ") }
            },
            dismissButton = {
                TextButton(onClick = { noteVerse = null }) { Text("إلغاء") }
            }
        )
    }
}
