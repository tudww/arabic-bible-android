package com.arabicbible.app.ui.screens

import android.widget.Toast
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.ClipEntry
import androidx.compose.ui.platform.LocalClipboard
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.arabicbible.app.data.ShareUtils
import com.arabicbible.app.ui.BibleViewModel
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlinx.coroutines.launch

/**
 * Verse of the day. Deterministic: the same verse all day,
 * a new one tomorrow (see BibleRepository.dailyVerse).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DailyVerseScreen(vm: BibleViewModel) {
    val verse by vm.dailyVerse.collectAsState()
    val context = LocalContext.current
    val clipboard = LocalClipboard.current
    val scope = rememberCoroutineScope()
    val today = LocalDate.now().format(
        DateTimeFormatter.ofPattern("EEEE، d MMMM yyyy", Locale("ar"))
    )

    Column(Modifier.fillMaxSize()) {
        TopAppBar(title = { Text("آية اليوم", fontWeight = FontWeight.Bold) })
        val v = verse
        if (v == null) {
            CircularProgressIndicator(Modifier.padding(24.dp))
            return@Column
        }
        Text(today, Modifier.padding(16.dp), style = MaterialTheme.typography.labelLarge)
        Card(Modifier.padding(16.dp)) {
            Column(Modifier.padding(24.dp)) {
                Text(
                    v.text,
                    fontSize = 24.sp,
                    lineHeight = 36.sp,
                    fontWeight = FontWeight.Medium
                )
                Spacer(Modifier.height(16.dp))
                Text(
                    v.referenceAr,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )
                Row {
                    IconButton(onClick = {
                        scope.launch {
                            clipboard.setClipEntry(
                                ClipEntry(buildAnnotatedString { append(v.shareText()) })
                            )
                            Toast.makeText(context, "تم نسخ الآية", Toast.LENGTH_SHORT).show()
                        }
                    }) { Icon(Icons.Filled.ContentCopy, contentDescription = "نسخ") }
                    IconButton(onClick = { ShareUtils.shareVerse(context, v) }) {
                        Icon(Icons.Filled.Share, contentDescription = "مشاركة")
                    }
                }
            }
        }
        Button(
            onClick = { /* a fresh verse is picked automatically tomorrow */ },
            modifier = Modifier.padding(horizontal = 16.dp),
            enabled = false
        ) { Text("آية جديدة كل يوم تلقائيًا") }
    }
}
