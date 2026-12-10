package com.arabicbible.app.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.arabicbible.app.data.Book
import com.arabicbible.app.ui.BibleViewModel

/** Books list: Old Testament (39) then New Testament (27). */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BooksScreen(vm: BibleViewModel, onOpenChapter: (Int, Int) -> Unit) {
    val bible by vm.bibleData.collectAsState()
    var pickedBook by remember { mutableStateOf<Book?>(null) }
    val lastBook by vm.settings.lastBook.collectAsState(initial = 1)
    val lastChapter by vm.settings.lastChapter.collectAsState(initial = 1)

    Column(Modifier.fillMaxSize()) {
        TopAppBar(title = { Text("الكتاب المقدس", fontWeight = FontWeight.Bold) })
        val data = bible
        if (data == null) {
            CircularProgressIndicator(Modifier.padding(24.dp))
            return@Column
        }
        val last = data.books.firstOrNull { it.id == lastBook }
        if (last != null) {
            Card(
                modifier = Modifier.fillMaxWidth().padding(16.dp).clickable {
                    onOpenChapter(last.id, lastChapter)
                }
            ) {
                Column(Modifier.padding(16.dp)) {
                    Text("متابعة القراءة", style = MaterialTheme.typography.labelMedium)
                    Text(
                        "${last.nameAr} $lastChapter",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
        LazyColumn(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            for ((testament, title) in listOf("OT" to "العهد القديم", "NT" to "العهد الجديد")) {
                item {
                    Text(
                        title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(vertical = 8.dp)
                    )
                }
                items(data.books.filter { it.testament == testament }) { book ->
                    Card(Modifier.fillMaxWidth().clickable { pickedBook = book }) {
                        Row(
                            Modifier.fillMaxWidth().padding(16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(book.nameAr, style = MaterialTheme.typography.titleMedium)
                            Text(
                                "${book.chapterCount} إصحاحًا • ${book.verseCount} آية",
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    }
                }
            }
            item { Spacer(Modifier.height(16.dp)) }
        }
    }

    pickedBook?.let { book ->
        AlertDialog(
            onDismissRequest = { pickedBook = null },
            title = { Text(book.nameAr) },
            text = {
                LazyVerticalGrid(
                    columns = GridCells.Adaptive(minSize = 56.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items((1..book.chapterCount).toList()) { ch ->
                        Card(Modifier.clickable {
                            pickedBook = null
                            onOpenChapter(book.id, ch)
                        }) {
                            Text(
                                "$ch",
                                Modifier.padding(12.dp),
                                style = MaterialTheme.typography.titleMedium
                            )
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { pickedBook = null }) { Text("إغلاق") }
            }
        )
    }
}
