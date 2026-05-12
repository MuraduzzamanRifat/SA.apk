package com.sajdahacademy.app.ui.attendance

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.EventBusy
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.sajdahacademy.app.data.AttendanceRow
import com.sajdahacademy.app.data.AttendanceSummary
import com.sajdahacademy.app.data.StudentRepository
import com.sajdahacademy.app.ui.common.LoadableViewModel
import com.sajdahacademy.app.ui.common.RefreshableScreen
import com.sajdahacademy.app.ui.common.formatIsoDate
import com.sajdahacademy.app.ui.common.isoDayOfWeek
import com.sajdahacademy.app.ui.components.EmptyState
import com.sajdahacademy.app.ui.theme.StateAbsent
import com.sajdahacademy.app.ui.theme.StateExcused
import com.sajdahacademy.app.ui.theme.StateLate
import com.sajdahacademy.app.ui.theme.StatePresent

data class AttendanceData(val summary: AttendanceSummary, val rows: List<AttendanceRow>)

class AttendanceViewModel(
    private val repo: StudentRepository = StudentRepository(),
) : LoadableViewModel<AttendanceData>() {
    override suspend fun load(): Result<AttendanceData> = runCatching {
        val rows = repo.attendance().getOrThrow()
        AttendanceData(
            summary = AttendanceSummary(
                total = rows.size,
                present = rows.count { it.state == "present" },
                late = rows.count { it.state == "late" },
                absent = rows.count { it.state == "absent" },
                excused = rows.count { it.state == "excused" },
            ),
            rows = rows,
        )
    }
}

@Composable
fun AttendanceScreen(
    contentPadding: PaddingValues,
    vm: AttendanceViewModel = viewModel(),
) {
    RefreshableScreen(
        title = "উপস্থিতি",
        vm = vm,
        contentPadding = contentPadding,
        emptyCheck = { it.rows.isEmpty() },
        emptyContent = {
            EmptyState("কোনো উপস্থিতি রেকর্ড নেই", "ক্লাস শুরু হলে রেকর্ড দেখা যাবে।", Icons.Outlined.EventBusy)
        },
    ) { data ->
        LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            item(key = "summary") { SummaryCard(data.summary) }
            items(data.rows, key = { it.id }) { AttendanceItem(it) }
        }
    }
}

@Composable
private fun SummaryCard(s: AttendanceSummary) {
    Card(
        Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Bottom) {
                Text("উপস্থিতির হার", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                Text(
                    "${s.attendedPct}%",
                    style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold,
                    color = if (s.attendedPct >= 75) StatePresent else StateLate,
                )
            }
            LinearProgressIndicator(
                progress = { (s.attendedPct / 100f).coerceIn(0f, 1f) },
                modifier = Modifier.fillMaxWidth().height(8.dp).clip(CircleShape),
                color = if (s.attendedPct >= 75) StatePresent else StateLate,
                trackColor = MaterialTheme.colorScheme.surfaceVariant,
            )
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                StatPill("উপস্থিত", s.present, StatePresent)
                StatPill("দেরি", s.late, StateLate)
                StatPill("অনুপস্থিত", s.absent, StateAbsent)
                StatPill("ছাড়", s.excused, StateExcused)
            }
        }
    }
}

@Composable
private fun StatPill(label: String, count: Int, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text("$count", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = color)
        Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun AttendanceItem(row: AttendanceRow) {
    val (color, labelBn) = stateStyle(row.state)
    Card(
        Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
    ) {
        Row(Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(10.dp).clip(CircleShape).background(color))
            Column(Modifier.weight(1f).padding(start = 12.dp)) {
                Text(
                    row.classLabel?.takeIf { it.isNotBlank() } ?: "ক্লাস",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    "${isoDayOfWeek(row.date)} · ${formatIsoDate(row.date)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Text(labelBn, style = MaterialTheme.typography.labelLarge, color = color, fontWeight = FontWeight.SemiBold)
        }
    }
}

private fun stateStyle(state: String): Pair<Color, String> = when (state) {
    "present" -> StatePresent to "উপস্থিত"
    "late" -> StateLate to "দেরিতে"
    "excused" -> StateExcused to "ছাড়প্রাপ্ত"
    else -> StateAbsent to "অনুপস্থিত"
}
