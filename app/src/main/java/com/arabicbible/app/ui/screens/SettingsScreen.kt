package com.arabicbible.app.ui.screens

import android.content.Intent
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.arabicbible.app.data.ExportUtils
import com.arabicbible.app.ui.BibleViewModel
import java.io.File
import kotlinx.coroutines.launch

/**
 * Settings: dark mode, font size, verse numbers, reading plan,
 * text source & licence, import a full bible.json, export data.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(vm: BibleViewModel, onOpenPlan: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val darkMode by vm.settings.darkMode.collectAsState(initial = "system")
    val fontScale by vm.settings.fontScale.collectAsState(initial = 1.0f)
    val showNumbers by vm.settings.showVerseNumbers.collectAsState(initial = true)
    val bible by vm.bibleData.collectAsState()

    // Import a bible.json file (same schema as assets/bible.json).
    val importLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        scope.launch {
            val tmp = File(context.cacheDir, "imported_bible.json")
            context.contentResolver.openInputStream(uri)?.use { input ->
                tmp.outputStream().use { input.copyTo(it) }
            }
            // Repository import runs on IO; its result is reported here.
            val app = context.applicationContext as com.arabicbible.app.BibleApp
            val result = app.repository.importBibleFile(tmp)
            val msg = result.fold(
                onSuccess = { "تم استيراد النص: ${it.books.size} سفرًا" },
                onFailure = { "فشل الاستيراد: ${it.message}" }
            )
            Toast.makeText(context, msg, Toast.LENGTH_LONG).show()
        }
    }

    LazyColumn(Modifier.fillMaxSize()) {
        item {
            TopAppBar(title = { Text("الإعدادات", fontWeight = FontWeight.Bold) })
        }
        item {
            Text("المظهر", Modifier.padding(16.dp), fontWeight = FontWeight.Bold)
            for ((mode, label) in listOf(
                "system" to "حسب النظام",
                "dark" to "داكن",
                "light" to "فاتح"
            )) {
                Row(
                    Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RadioButton(
                        selected = darkMode == mode,
                        onClick = { scope.launch { vm.settings.setDarkMode(mode) } }
                    )
                    Text(label)
                }
            }
        }
        item {
            Text(
                "حجم الخط: ${(fontScale * 100).toInt()}٪",
                Modifier.padding(16.dp),
                fontWeight = FontWeight.Bold
            )
            Slider(
                value = fontScale,
                onValueChange = { scope.launch { vm.settings.setFontScale(it) } },
                valueRange = 0.85f..1.6f,
                steps = 14,
                modifier = Modifier.padding(horizontal = 16.dp)
            )
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("إظهار أرقام الآيات", Modifier.weight(1f))
                Switch(
                    checked = showNumbers,
                    onCheckedChange = { scope.launch { vm.settings.setShowVerseNumbers(it) } }
                )
            }
        }
        item {
            Text("خطة القراءة", Modifier.padding(16.dp), fontWeight = FontWeight.Bold)
            Button(
                onClick = onOpenPlan,
                modifier = Modifier.padding(horizontal = 16.dp)
            ) { Text("فتح خطة القراءة") }
        }
        item {
            Text("النص", Modifier.padding(16.dp), fontWeight = FontWeight.Bold)
            val data = bible
            Text(
                "الترجمة: ${data?.translation ?: "ترجمة سميث وفاندايك ١٨٦٥"}\n" +
                    "الأسفار: ${data?.books?.size ?: 66} • الإصحاحات: " +
                    "${data?.books?.sumOf { it.chapterCount } ?: 1189} • الآيات: " +
                    "${data?.books?.sumOf { it.verseCount } ?: 31104}\n" +
                    "المصدر: github.com/BibleAquifer/ArabicVanDyckBible\n" +
                    "الترخيص: ملكية عامة CC0",
                Modifier.padding(horizontal = 16.dp),
                style = MaterialTheme.typography.bodyMedium
            )
            Row(Modifier.padding(16.dp)) {
                OutlinedButton(onClick = { importLauncher.launch("application/json") }) {
                    Text("استيراد نص كامل (JSON)")
                }
            }
            OutlinedButton(
                onClick = {
                    scope.launch {
                        val bookmarks = vm.bookmarks.value
                        val highlights = vm.highlights.value
                        val notes = vm.notes.value
                        val file = ExportUtils.exportToFile(
                            context,
                            ExportUtils.ExportData(bookmarks, highlights, notes)
                        )
                        val share = Intent(Intent.ACTION_SEND).apply {
                            type = "application/json"
                            putExtra(
                                Intent.EXTRA_STREAM,
                                androidx.core.content.FileProvider.getUriForFile(
                                    context,
                                    "${context.packageName}.fileprovider",
                                    file
                                )
                            )
                            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                        }
                        context.startActivity(Intent.createChooser(share, "تصدير البيانات"))
                    }
                },
                modifier = Modifier.padding(horizontal = 16.dp)
            ) { Text("تصدير الإشارات والملاحظات") }
            Text(
                "يُحفظ ملف التصدير في التخزين الداخلي للتطبيق ويُشارك عبر " +
                    "FileProvider المُعلن في AndroidManifest.xml.",
                Modifier.padding(16.dp),
                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}
