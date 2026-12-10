package com.arabicbible.app.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.arabicbible.app.ui.BibleViewModel

/**
 * Full-text search over the bundled text. Diacritics and alef
 * variants are ignored (see normalizeArabic), so searching for
 * "الله" finds "ٱللهُ" too.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchScreen(vm: BibleViewModel, onOpenVerse: (Int, Int) -> Unit) {
    val query by vm.searchQuery.collectAsState()
    val results by vm.searchResults.collectAsState()

    Column(Modifier.fillMaxSize()) {
        TopAppBar(title = { Text("بحث", fontWeight = FontWeight.Bold) })
        OutlinedTextField(
            value = query,
            onValueChange = { vm.search(it) },
            label = { Text("ابحث في نص الكتاب المقدس…") },
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            singleLine = true
        )
        if (query.length >= 2 && results.isEmpty()) {
            Text("لا توجد نتائج مطابقة", Modifier.padding(16.dp))
        }
        if (results.isNotEmpty()) {
            Text(
                "${results.size} نتيجة",
                Modifier.padding(horizontal = 16.dp),
                style = MaterialTheme.typography.labelMedium
            )
        }
        LazyColumn(Modifier.fillMaxSize().padding(8.dp)) {
            items(results) { hit ->
                Card(
                    Modifier.fillMaxWidth().padding(8.dp).clickable {
                        onOpenVerse(hit.ref.bookId, hit.ref.chapter)
                    }
                ) {
                    Column(Modifier.padding(16.dp)) {
                        Text(
                            hit.ref.referenceAr,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(hit.ref.text, style = MaterialTheme.typography.bodyLarge)
                    }
                }
            }
        }
    }
}
