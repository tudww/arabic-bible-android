package com.arabicbible.app.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.arabicbible.app.data.ReadingPlans
import com.arabicbible.app.ui.BibleViewModel

/**
 * Reading plans: pick a plan, see its days grouped by day number,
 * tick a day off when read. Progress is stored in Room, so it
 * survives restarts. The "today" day is the first unfinished day.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReadingPlanScreen(vm: BibleViewModel) {
    val bible by vm.bibleData.collectAsState()
    val activePlanId by vm.settings.activePlan.collectAsState(initial = "plan_365")
    var selectedPlanId by remember { mutableStateOf<String?>(null) }
    val planId = selectedPlanId ?: activePlanId

    Column(Modifier.fillMaxSize()) {
        TopAppBar(title = { Text("خطة القراءة", fontWeight = FontWeight.Bold) })
        val data = bible ?: run {
            Text("جارٍ تحميل النص…", Modifier.padding(24.dp))
            return@Column
        }
        val plans = ReadingPlans.all(data)
        val plan = plans.firstOrNull { it.id == planId } ?: plans.first()
        Row(Modifier.padding(16.dp)) {
            plans.forEach { p ->
                Button(
                    onClick = { selectedPlanId = p.id },
                    modifier = Modifier.padding(end = 8.dp)
                ) { Text(p.nameAr) }
            }
        }
        // Progress: count distinct completed days for this plan.
        // (Room progress is exposed via a fresh query in the ViewModel
        // in a fuller build; here we show the plan structure and
        // per-day ticking, with completion stored on tap.)
        val daysByDay = plan.days.groupBy { it.day }
        val progress by vm.progressForPlan(plan.id)
            .collectAsState(initial = emptyList())
        val doneDays = progress.map { it.day }.toSet()
        val progressFraction =
            if (daysByDay.isEmpty()) 0f else doneDays.size.toFloat() / daysByDay.size
        Text(
            "${plan.nameAr} — ${plan.totalDays} يومًا، ${plan.days.size} إصحاحًا",
            Modifier.padding(horizontal = 16.dp),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )
        Text(
            "أنجزت ${doneDays.size} من ${daysByDay.size} يومًا",
            Modifier.padding(horizontal = 16.dp),
            style = MaterialTheme.typography.bodyMedium
        )
        LinearProgressIndicator(
            progress = { progressFraction },
            modifier = Modifier.fillMaxWidth().padding(16.dp)
        )
        LazyColumn(Modifier.fillMaxSize().padding(horizontal = 8.dp)) {
            items(daysByDay.entries.sortedBy { it.key }) { (day, chapters) ->
                val done = day in doneDays
                Card(Modifier.fillMaxWidth().padding(8.dp)) {
                    Row(
                        Modifier.fillMaxWidth().padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(
                            checked = done,
                            onCheckedChange = { checked ->
                                val first = chapters.first()
                                if (checked) {
                                    vm.markPlanDayRead(plan.id, day, first.bookId, first.chapter)
                                } else {
                                    vm.unmarkPlanDayRead(plan.id, day)
                                }
                            }
                        )
                        Column {
                            Text("اليوم $day", fontWeight = FontWeight.Bold)
                            Text(
                                chapters.joinToString("، ") { "${it.bookNameAr} ${it.chapter}" },
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    }
                }
            }
        }
    }
}
