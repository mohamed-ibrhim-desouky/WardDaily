@file:OptIn(ExperimentalMaterial3Api::class)

package com.wardaily.app.ui.history

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.wardaily.app.domain.HistoryStats
import com.wardaily.app.util.DateFormats
import java.time.LocalDate

@Composable
fun HistoryScreen(vm: HistoryViewModel = viewModel(factory = HistoryViewModel.Factory)) {
    val state by vm.uiState.collectAsStateWithLifecycle()
    var expanded by remember { mutableStateOf<LocalDate?>(null) }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item { Text("السجل", style = MaterialTheme.typography.titleLarge) }
        item { StatsSection(state.stats) }
        item { Text("الأيام السابقة", style = MaterialTheme.typography.titleLarge) }
        if (state.days.isEmpty()) {
            item { Text("لا توجد سجلات بعد.", style = MaterialTheme.typography.bodyMedium) }
        }
        items(state.days, key = { it.date.toString() }) { day ->
            DayCard(day, expanded = expanded == day.date) {
                expanded = if (expanded == day.date) null else day.date
            }
        }
    }
}

@Composable
private fun StatsSection(s: HistoryStats) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            StatCard("أفضل سلسلة", "${s.bestStreak} يوم", "أيام متتالية أُنجزت كاملة", Modifier.weight(1f))
            StatCard("السلسلة الحالية", "${s.currentStreak} يوم", "", Modifier.weight(1f))
        }
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            StatCard("آخر ٧ أيام", "${s.weekAveragePercent}٪", "متوسط، ${s.weekCompleteDays} أيام كاملة", Modifier.weight(1f))
            StatCard("آخر ٣٠ يومًا", "${s.monthAveragePercent}٪", "متوسط، ${s.monthCompleteDays} أيام كاملة", Modifier.weight(1f))
        }
    }
}

@Composable
private fun StatCard(title: String, value: String, caption: String, modifier: Modifier) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
    ) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(title, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onPrimaryContainer)
            Text(value, style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onPrimaryContainer)
            if (caption.isNotEmpty()) {
                Text(caption, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onPrimaryContainer)
            }
        }
    }
}

@Composable
private fun DayCard(day: DayItem, expanded: Boolean, onClick: () -> Unit) {
    Card(
        onClick = onClick,
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Column(Modifier.weight(1f)) {
                    Text(DateFormats.gregorian(day.date), style = MaterialTheme.typography.titleMedium)
                    Text(
                        DateFormats.hijri(day.date),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Text("${day.percent}٪", style = MaterialTheme.typography.titleLarge)
            }
            LinearProgressIndicator(
                progress = { day.percent / 100f },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
            )
            if (expanded) {
                if (day.completedTitles.isNotEmpty()) {
                    Text("المنجز", style = MaterialTheme.typography.titleMedium)
                    day.completedTitles.forEach { Text("• $it", style = MaterialTheme.typography.bodyMedium) }
                }
                if (day.missedTitles.isNotEmpty()) {
                    Text("غير المنجز", style = MaterialTheme.typography.titleMedium)
                    day.missedTitles.forEach { Text("• $it", style = MaterialTheme.typography.bodyMedium) }
                }
                val n = day.note
                if (n != null) {
                    if (n.completedText.isNotBlank()) {
                        Text("ما أنجزته", style = MaterialTheme.typography.titleMedium)
                        Text(n.completedText, style = MaterialTheme.typography.bodyMedium)
                    }
                    if (n.missedText.isNotBlank()) {
                        Text("ما فاتني", style = MaterialTheme.typography.titleMedium)
                        Text(n.missedText, style = MaterialTheme.typography.bodyMedium)
                    }
                    if (n.improveText.isNotBlank()) {
                        Text("للتحسين غدًا", style = MaterialTheme.typography.titleMedium)
                        Text(n.improveText, style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
        }
    }
}
