package com.arabicbible.app.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.arabicbible.app.ui.BibleViewModel

/**
 * Saved items: bookmarks and highlights, with a shortcut to notes.
 * Tapping an item opens its chapter in the reader.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BookmarksScreen(
    vm: BibleViewModel,
    onOpenVerse: (Int, Int) -> Unit,
    onOpenNotes: () -> Unit
) {
    val bookmarks by vm.bookmarks.collectAsState()
    val highlights by vm.highlights.collectAsState()
    val bible by vm.bibleData.collectAsState()
    var tab by remember { mutableIntStateOf(0) }

    Column(Modifier.fillMaxSize()) {
        TopAppBar(title = { Text("المحفوظات", fontWeight = FontWeight.Bold) })
        TabRow(selectedTabIndex = tab) {
            Tab(selected = tab == 0, onClick = { tab = 0 }, text = { Text("الإشارات (${bookmarks.size})") })
            Tab(selected = tab == 1, onClick = { tab = 1 }, text = { Text("التظليل (${highlights.size})") })
        }
        Button(
            onClick = onOpenNotes,
            modifier = Modifier.fillMaxWidth().padding(16.dp)
        ) { Text("عرض الملاحظات") }
        LazyColumn(Modifier.fillMaxSize().padding(horizontal = 8.dp)) {
            if (tab == 0) {
                if (bookmarks.isEmpty()) {
                    item { Text("لا توجد إشارات مرجعية بعد — اضغط على آية في القارئ لحفظها.", Modifier.padding(16.dp)) }
                }
                items(bookmarks) { bm ->
                    val book = bible?.books?.firstOrNull { it.id == bm.bookId }
                    val text = book?.verse(bm.chapter, bm.verse) ?: ""
                    Card(Modifier.fillMaxWidth().padding(8.dp).clickable {
                        onOpenVerse(bm.bookId, bm.chapter)
                    }) {
                        Column(Modifier.padding(16.dp)) {
                            Text(
                                "${book?.nameAr ?: ""} ${bm.chapter}:${bm.verse}",
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(text)
                        }
                    }
                }
            } else {
                if (highlights.isEmpty()) {
                    item { Text("لا يوجد تظليل بعد.", Modifier.padding(16.dp)) }
                }
                items(highlights) { hl ->
                    val book = bible?.books?.firstOrNull { it.id == hl.bookId }
                    val text = book?.verse(hl.chapter, hl.verse) ?: ""
                    Card(Modifier.fillMaxWidth().padding(8.dp).clickable {
                        onOpenVerse(hl.bookId, hl.chapter)
                    }) {
                        Column(Modifier.padding(16.dp)) {
                            Text(
                                "${book?.nameAr ?: ""} ${hl.chapter}:${hl.verse}",
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(text)
                        }
                    }
                }
            }
        }
    }
}
