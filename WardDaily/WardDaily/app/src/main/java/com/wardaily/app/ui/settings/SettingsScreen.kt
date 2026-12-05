package com.wardaily.app.ui.settings

import android.Manifest
import android.app.TimePickerDialog
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.wardaily.app.data.prefs.KIND_EVENING
import com.wardaily.app.data.prefs.KIND_MORNING
import com.wardaily.app.notifications.Notifier
import java.util.Locale

@Composable
fun SettingsScreen(vm: SettingsViewModel = viewModel(factory = SettingsViewModel.Factory)) {
    val s by vm.settings.collectAsStateWithLifecycle()
    val context = LocalContext.current
    var granted by remember { mutableStateOf(Notifier.hasPermission(context)) }
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted = it }

    fun toggle(kind: Int, on: Boolean) {
        if (on && !granted && Build.VERSION.SDK_INT >= 33) {
            launcher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
        vm.setReminderEnabled(kind, on)
    }

    fun pickTime(kind: Int) {
        TimePickerDialog(
            context,
            { _, h, m -> vm.setReminderTime(kind, h, m) },
            s.hour(kind), s.minute(kind), true
        ).show()
    }

    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("الإعدادات", style = MaterialTheme.typography.titleLarge)

        SectionCard("التذكيرات") {
            ReminderRow(
                "تذكير الصباح", s.morningEnabled, s.morningHour, s.morningMinute,
                onEnabled = { toggle(KIND_MORNING, it) }, onPickTime = { pickTime(KIND_MORNING) }
            )
            ReminderRow(
                "تذكير المساء", s.eveningEnabled, s.eveningHour, s.eveningMinute,
                onEnabled = { toggle(KIND_EVENING, it) }, onPickTime = { pickTime(KIND_EVENING) }
            )
            if ((s.morningEnabled || s.eveningEnabled) && !granted) {
                Text(
                    "إذن الإشعارات غير مفعّل؛ فعّله من إعدادات النظام ليصلك التذكير.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.error
                )
            }
            Text(
                "قد يتأخر وصول التذكير بضع دقائق حسب توفير الطاقة في جهازك.",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        SectionCard("التسبيح") {
            Row(
                Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("اهتزاز عند العدّ", style = MaterialTheme.typography.bodyLarge)
                Switch(checked = s.haptics, onCheckedChange = vm::setHaptics)
            }
        }

        SectionCard("عن التطبيق والمصادر") {
            Text(
                "وردي اليومي يعمل دون إنترنت ودون حساب، وتُحفظ بياناتك على جهازك فقط.",
                style = MaterialTheme.typography.bodyMedium
            )
            Text(
                "الأعداد المنسوبة إلى السنة في التطبيق هي ما ورد في الأحاديث الصحيحة المذكورة في تفاصيل كل ذكر " +
                    "(سيد الاستغفار مرة، وسبحان الله وبحمده مائة مرة). أما بقية الأعداد فهي أهداف تنظيمية شخصية " +
                    "لا يُدَّعى أنها محددة في السنة.",
                style = MaterialTheme.typography.bodyMedium
            )
            Text(
                "التاريخ الهجري محسوب بتقويم أم القرى وقد يختلف يومًا عن الرؤية المحلية. " +
                    "يُنصح بمراجعة النصوص والمراجع مع أهل العلم.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun SectionCard(title: String, content: @Composable () -> Unit) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            content()
        }
    }
}

@Composable
private fun ReminderRow(
    label: String,
    enabled: Boolean,
    hour: Int,
    minute: Int,
    onEnabled: (Boolean) -> Unit,
    onPickTime: () -> Unit
) {
    Column {
        Row(
            Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(label, style = MaterialTheme.typography.bodyLarge)
            Switch(checked = enabled, onCheckedChange = onEnabled)
        }
        TextButton(onClick = onPickTime, enabled = enabled) {
            Text("الوقت: " + String.format(Locale.US, "%02d:%02d", hour, minute))
        }
    }
}
