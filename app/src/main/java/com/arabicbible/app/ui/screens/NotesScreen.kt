package com.arabicbible.app.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.arabicbible.app.ui.BibleViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/** Notes list: every note the user wrote, newest first. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotesScreen(vm: BibleViewModel, onOpenVerse: (Int, Int) -> Unit) {
    val notes by vm.notes.collectAsState()
    val bible by vm.bibleData.collectAsState()
    val dateFmt = SimpleDateFormat("d MMMM yyyy", Locale("ar"))

    Column(Modifier.fillMaxSize()) {
        TopAppBar(title = { Text("الملاحظات", fontWeight = FontWeight.Bold) })
        if (notes.isEmpty()) {
            Text(
                "لا توجد ملاحظات بعد — اضغط على آية في القارئ ثم أيقونة الملاحظة لإضافة واحدة.",
                Modifier.padding(16.dp)
            )
        }
        LazyColumn(Modifier.fillMaxSize().padding(8.dp)) {
            items(notes) { note ->
                val book = bible?.books?.firstOrNull { it.id == note.bookId }
                Card(Modifier.fillMaxWidth().padding(8.dp).clickable {
                    onOpenVerse(note.bookId, note.chapter)
                }) {
                    Column(Modifier.padding(16.dp)) {
                        Row {
                            Column(Modifier.weight(1f)) {
                                Text(
                                    "${book?.nameAr ?: ""} ${note.chapter}:${note.verse}",
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    dateFmt.format(Date(note.updatedAt)),
                                    style = MaterialTheme.typography.labelSmall
                                )
                            }
                            IconButton(onClick = { vm.deleteNote(note) }) {
                                Icon(Icons.Filled.Delete, contentDescription = "حذف")
                            }
                        }
                        Text(note.text, style = MaterialTheme.typography.bodyLarge)
                    }
                }
            }
        }
    }
}
