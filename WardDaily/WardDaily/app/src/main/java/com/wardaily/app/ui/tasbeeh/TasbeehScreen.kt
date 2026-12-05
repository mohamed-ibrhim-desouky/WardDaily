package com.wardaily.app.ui.tasbeeh

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.wardaily.app.ui.theme.ArabicTextStyle

@Composable
fun TasbeehScreen(vm: TasbeehViewModel = viewModel(factory = TasbeehViewModel.Factory)) {
    val state by vm.uiState.collectAsStateWithLifecycle()
    val haptic = LocalHapticFeedback.current
    var showReset by remember { mutableStateOf(false) }
    var showTarget by remember { mutableStateOf(false) }

    val progress by animateFloatAsState(
        if (state.target > 0) (state.count.toFloat() / state.target).coerceIn(0f, 1f) else 0f,
        label = "tasbeeh"
    )

    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("التسبيح", style = MaterialTheme.typography.titleLarge, modifier = Modifier.fillMaxWidth())

        Row(
            Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            state.options.forEach { task ->
                FilterChip(
                    selected = task.id == state.selected?.id,
                    onClick = { vm.select(task.id) },
                    label = { Text(task.arabicText, style = MaterialTheme.typography.bodyLarge) }
                )
            }
        }

        state.selected?.let { task ->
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
        }

        Box(contentAlignment = Alignment.Center, modifier = Modifier.size(280.dp)) {
            CircularProgressIndicator(
                progress = { progress },
                modifier = Modifier.fillMaxSize(),
                strokeWidth = 10.dp,
                trackColor = MaterialTheme.colorScheme.surfaceVariant
            )
            Box(
                modifier = Modifier
                    .size(230.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primary)
                    .semantics { contentDescription = "زيادة العدّاد، العدد الحالي ${state.count}" }
                    .clickable(enabled = state.selected != null) {
                        if (state.haptics) {
                            val reaching = state.count + 1 == state.target
                            haptic.performHapticFeedback(
                                if (reaching) HapticFeedbackType.LongPress else HapticFeedbackType.TextHandleMove
                            )
                        }
                        vm.increment()
                    },
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        "${state.count}",
                        fontSize = 64.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                    Text(
                        "الهدف: ${state.target}",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                }
            }
        }

        if (state.target > 0 && state.count >= state.target) {
            Text("ما شاء الله، بلغت هدفك. تقبّل الله منك.", style = MaterialTheme.typography.bodyLarge)
        }

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            OutlinedButton(onClick = { showReset = true }, enabled = state.count > 0) { Text("تصفير") }
            OutlinedButton(onClick = { showTarget = true }, enabled = state.selected != null) { Text("تعديل الهدف") }
        }
    }

    if (showReset) {
        AlertDialog(
            onDismissRequest = { showReset = false },
            title = { Text("تصفير العدّاد؟") },
            text = { Text("سيعود عدّاد هذا الذكر إلى صفر لليوم الحالي.") },
            confirmButton = {
                TextButton(onClick = {
                    vm.reset()
                    showReset = false
                }) { Text("تصفير") }
            },
            dismissButton = { TextButton(onClick = { showReset = false }) { Text("إلغاء") } }
        )
    }

    if (showTarget) {
        var text by remember { mutableStateOf(state.target.toString()) }
        val value = text.toIntOrNull()
        AlertDialog(
            onDismissRequest = { showTarget = false },
            title = { Text("الهدف") },
            text = {
                OutlinedTextField(
                    value = text,
                    onValueChange = { text = it.filter(Char::isDigit).take(6) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    isError = value == null || value !in 1..100_000,
                    label = { Text("العدد المستهدف") }
                )
            },
            confirmButton = {
                TextButton(
                    enabled = value != null && value in 1..100_000,
                    onClick = {
                        value?.let { vm.setTarget(it) }
                        showTarget = false
                    }
                ) { Text("حفظ") }
            },
            dismissButton = { TextButton(onClick = { showTarget = false }) { Text("إلغاء") } }
        )
    }
}
