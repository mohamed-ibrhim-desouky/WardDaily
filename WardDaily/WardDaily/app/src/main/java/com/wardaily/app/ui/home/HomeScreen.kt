@file:OptIn(ExperimentalMaterial3Api::class)

package com.wardaily.app.ui.home

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.wardaily.app.data.db.DailyNote
import com.wardaily.app.data.db.DhikrTask
import com.wardaily.app.ui.theme.ArabicTextStyle
import com.wardaily.app.util.DateFormats
import java.time.LocalTime

private fun greeting(): String {
    val h = LocalTime.now().hour
    return when {
        h < 12 -> "صباح الخير"
        h < 17 -> "السلام عليكم ورحمة الله"
        else -> "مساء الخير"
    }
}

@Composable
fun HomeScreen(vm: HomeViewModel = viewModel(factory = HomeViewModel.Factory)) {
    val state by vm.uiState.collectAsStateWithLifecycle()
    var detailsId by remember { mutableStateOf<String?>(null) }
    var showReview by remember { mutableStateOf(false) }
    var showReset by remember { mutableStateOf(false) }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item { HeaderCard(state) }
        item { Text("وردك اليوم", style = MaterialTheme.typography.titleLarge) }
        items(state.items, key = { it.task.id }) { item ->
            TaskCard(
                item = item,
                onToggle = { vm.setDone(item.task.id, it) },
                onOpen = { detailsId = item.task.id }
            )
        }
        item { ReviewCard(state.note) { showReview = true } }
        item {
            OutlinedButton(
                onClick = { showReset = true },
                modifier = Modifier.fillMaxWidth()
            ) { Text("إعادة ضبط تقدّم اليوم") }
        }
    }

    val detail = state.items.firstOrNull { it.task.id == detailsId }
    if (detail != null) {
        TaskDetailsSheet(
            task = detail.task,
            done = detail.done,
            onToggle = { vm.setDone(detail.task.id, !detail.done) },
            onDismiss = { detailsId = null }
        )
    }

    if (showReview) {
        ReviewDialog(
            note = state.note,
            onDismiss = { showReview = false },
            onSave = { c, m, i ->
                vm.saveNote(c, m, i)
                showReview = false
            }
        )
    }

    if (showReset) {
        AlertDialog(
            onDismissRequest = { showReset = false },
            title = { Text("إعادة ضبط اليوم؟") },
            text = { Text("سيتم مسح إنجازات اليوم وعدّادات التسبيح لليوم فقط. سجلات الأيام السابقة لن تتأثر.") },
            confirmButton = {
                TextButton(onClick = {
                    vm.resetToday()
                    showReset = false
                }) { Text("نعم، أعد الضبط") }
            },
            dismissButton = { TextButton(onClick = { showReset = false }) { Text("إلغاء") } }
        )
    }
}

@Composable
private fun HeaderCard(state: HomeUiState) {
    val progress by animateFloatAsState(state.percent / 100f, label = "progress")
    Card(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary
        )
    ) {
        Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(greeting(), style = MaterialTheme.typography.headlineSmall)
            Text(DateFormats.hijri(state.date), style = MaterialTheme.typography.titleMedium)
            Text(DateFormats.gregorian(state.date), style = MaterialTheme.typography.bodyMedium)
            Spacer(Modifier.height(8.dp))
            Text("${state.percent}٪ مكتمل", style = MaterialTheme.typography.titleLarge)
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(10.dp),
                color = MaterialTheme.colorScheme.onPrimary,
                trackColor = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.25f)
            )
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("المنجز: ${state.completed}", style = MaterialTheme.typography.bodyMedium)
                Text("المتبقي: ${state.remaining}", style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}

@Composable
private fun TaskCard(item: TaskItem, onToggle: (Boolean) -> Unit, onOpen: () -> Unit) {
    Card(
        onClick = onOpen,
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (item.done) MaterialTheme.colorScheme.primaryContainer
            else MaterialTheme.colorScheme.surface
        )
    ) {
        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Checkbox(checked = item.done, onCheckedChange = onToggle)
            Spacer(Modifier.width(8.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    item.task.title,
                    style = MaterialTheme.typography.titleMedium,
                    textDecoration = if (item.done) TextDecoration.LineThrough else null
                )
                Text(
                    item.task.countLabel,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun CountBadge(isSunnah: Boolean) {
    Surface(
        shape = RoundedCornerShape(50),
        color = if (isSunnah) MaterialTheme.colorScheme.primaryContainer
        else MaterialTheme.colorScheme.tertiaryContainer
    ) {
        Text(
            if (isSunnah) "العدد وارد في السنة" else "العدد هدف تنظيمي شخصي",
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
            style = MaterialTheme.typography.labelMedium,
            color = if (isSunnah) MaterialTheme.colorScheme.onPrimaryContainer
            else MaterialTheme.colorScheme.onTertiaryContainer
        )
    }
}

@Composable
private fun TaskDetailsSheet(task: DhikrTask, done: Boolean, onToggle: () -> Unit, onDismiss: () -> Unit) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ) {
        Column(
            Modifier
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(task.title, style = MaterialTheme.typography.titleLarge)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                Text(task.countLabel, style = MaterialTheme.typography.bodyMedium)
                CountBadge(task.isSunnahCount)
            }
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
            ) {
                Text(
                    task.arabicText,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    style = ArabicTextStyle,
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.onSecondaryContainer
                )
            }
            Text("المصدر", style = MaterialTheme.typography.titleMedium)
            Text(task.source, style = MaterialTheme.typography.bodyMedium)
            Text("ملاحظة", style = MaterialTheme.typography.titleMedium)
            Text(task.note, style = MaterialTheme.typography.bodyMedium)
            Button(onClick = onToggle, modifier = Modifier.fillMaxWidth()) {
                Text(if (done) "إلغاء الإنجاز" else "تمّ")
            }
        }
    }
}

@Composable
private fun ReviewCard(note: DailyNote?, onOpen: () -> Unit) {
    Card(
        onClick = onOpen,
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text("مراجعة اليوم", style = MaterialTheme.typography.titleMedium)
            val hasNote = note != null &&
                (note.completedText.isNotBlank() || note.missedText.isNotBlank() || note.improveText.isNotBlank())
            Text(
                if (hasNote) "تمت كتابة المراجعة. اضغط للتعديل." else "اكتب ما أنجزته وما فاتك وما ستحسّنه غدًا.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun ReviewDialog(note: DailyNote?, onDismiss: () -> Unit, onSave: (String, String, String) -> Unit) {
    var completed by remember { mutableStateOf(note?.completedText ?: "") }
    var missed by remember { mutableStateOf(note?.missedText ?: "") }
    var improve by remember { mutableStateOf(note?.improveText ?: "") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("مراجعة اليوم") },
        text = {
            Column(
                Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = completed, onValueChange = { completed = it },
                    label = { Text("ماذا أنجزت اليوم؟") },
                    modifier = Modifier.fillMaxWidth(), minLines = 2
                )
                OutlinedTextField(
                    value = missed, onValueChange = { missed = it },
                    label = { Text("ماذا فاتني؟") },
                    modifier = Modifier.fillMaxWidth(), minLines = 2
                )
                OutlinedTextField(
                    value = improve, onValueChange = { improve = it },
                    label = { Text("ماذا يمكنني تحسينه غدًا؟") },
                    modifier = Modifier.fillMaxWidth(), minLines = 2
                )
            }
        },
        confirmButton = { TextButton(onClick = { onSave(completed, missed, improve) }) { Text("حفظ") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("إلغاء") } }
    )
}
