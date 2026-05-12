package com.sajdahacademy.app.ui.dashboard

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.sajdahacademy.app.data.Announcement
import com.sajdahacademy.app.data.AttendanceSummary
import com.sajdahacademy.app.data.Batch
import com.sajdahacademy.app.data.Profile
import com.sajdahacademy.app.data.ScheduleEvent
import com.sajdahacademy.app.data.StudentRepository
import com.sajdahacademy.app.ui.common.LoadableViewModel
import com.sajdahacademy.app.ui.common.UiState
import com.sajdahacademy.app.ui.common.formatIsoDateTime
import com.sajdahacademy.app.ui.components.ErrorState
import com.sajdahacademy.app.ui.components.LoadingState
import com.sajdahacademy.app.ui.components.LogoBar
import com.sajdahacademy.app.ui.navigation.TopDestination
import com.sajdahacademy.app.ui.theme.StateLate
import com.sajdahacademy.app.ui.theme.StatePresent

data class DashboardData(
    val profile: Profile,
    val batch: Batch?,
    val attendance: AttendanceSummary,
    val upcoming: List<ScheduleEvent>,
    val recentAnnouncements: List<Announcement>,
)

class DashboardViewModel(
    private val repo: StudentRepository = StudentRepository(),
) : LoadableViewModel<DashboardData>() {
    override suspend fun load(): Result<DashboardData> = runCatching {
        val profile = repo.profile().getOrThrow()
        DashboardData(
            profile = profile,
            batch = repo.batch(profile.batchId).getOrNull(),
            attendance = repo.attendanceSummary().getOrElse { AttendanceSummary(0, 0, 0, 0, 0) },
            upcoming = repo.upcomingSchedule(profile.batchId, limit = 3).getOrElse { emptyList() },
            recentAnnouncements = repo.announcements(profile.batchId).getOrElse { emptyList() }.take(3),
        )
    }
}

/* Home screen — a glanceable summary: greeting, attendance bar, next
   1-3 classes, latest 1-3 announcements. Section headers are tappable
   (≥48dp) and jump to the full screen via the bottom nav. Pull-to-
   refresh re-runs the whole load. TopAppBar/Scaffold insets are zeroed
   because the parent nav-shell already applied system insets via the
   contentPadding handed in here. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    contentPadding: PaddingValues,
    onNavigate: (TopDestination) -> Unit,
    vm: DashboardViewModel = viewModel(),
) {
    val state by vm.state.collectAsStateWithLifecycle()
    Scaffold(
        topBar = { TopAppBar(title = { LogoBar() }, windowInsets = WindowInsets(0, 0, 0, 0)) },
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        modifier = Modifier.padding(contentPadding),
    ) { inner ->
        Surface(Modifier.fillMaxSize().padding(inner), color = MaterialTheme.colorScheme.background) {
            PullToRefreshBox(
                isRefreshing = state is UiState.Loading,
                onRefresh = vm::reload,
                modifier = Modifier.fillMaxSize(),
            ) {
                when (val s = state) {
                    is UiState.Loading -> LoadingState()
                    is UiState.Error -> ErrorState(s.message, onRetry = vm::reload)
                    is UiState.Success -> DashboardContent(s.data, onNavigate)
                }
            }
        }
    }
}

@Composable
private fun DashboardContent(data: DashboardData, onNavigate: (TopDestination) -> Unit) {
    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        item("greeting") { GreetingCard(data.profile, data.batch) }
        item("attendance") { AttendanceMiniCard(data.attendance) { onNavigate(TopDestination.Attendance) } }
        if (data.upcoming.isNotEmpty()) {
            item("schedule") { UpcomingScheduleCard(data.upcoming) }
        }
        item("ann-header") { SectionHeader("সাম্প্রতিক ঘোষণা") { onNavigate(TopDestination.Announcements) } }
        if (data.recentAnnouncements.isEmpty()) {
            item("ann-empty") {
                Text("কোনো ঘোষণা নেই।", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        } else {
            data.recentAnnouncements.forEach { a -> item("ann-${a.id}") { MiniAnnouncementRow(a) } }
        }
    }
}

@Composable
private fun GreetingCard(profile: Profile, batch: Batch?) {
    Card(
        Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary),
    ) {
        Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text("আসসালামু আলাইকুম,", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.85f))
            Text(profile.displayName, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onPrimary)
            val sub = listOfNotNull(profile.studentId, batch?.name).joinToString(" · ")
            if (sub.isNotBlank()) {
                Text(sub, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.85f))
            }
        }
    }
}

@Composable
private fun AttendanceMiniCard(s: AttendanceSummary, onOpen: () -> Unit) {
    Card(
        Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        onClick = onOpen,
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Bottom) {
                Text("উপস্থিতি", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                Text(
                    if (s.total == 0) "—" else "${s.attendedPct}%",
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
            Text(
                if (s.total == 0) "এখনো কোনো ক্লাস রেকর্ড নেই" else "${s.present + s.late} / ${s.total} ক্লাসে উপস্থিত",
                style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun UpcomingScheduleCard(events: List<ScheduleEvent>) {
    Card(
        Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("পরবর্তী ক্লাস", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
            events.forEach { e ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(8.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primary))
                    Column(Modifier.padding(start = 10.dp)) {
                        Text(e.title, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurface)
                        Text(
                            buildString {
                                append(formatIsoDateTime(e.startsAt))
                                e.location?.let { append(" · ").append(it) }
                            },
                            style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SectionHeader(title: String, onSeeAll: () -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)            // touch target ≥ 48dp
            .clickable(onClick = onSeeAll)
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground)
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("সব দেখুন", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
            Icon(
                Icons.AutoMirrored.Outlined.ArrowForward,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(start = 4.dp).size(16.dp),
            )
        }
    }
}

@Composable
private fun MiniAnnouncementRow(a: Announcement) {
    Card(
        Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
    ) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(a.title, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface, maxLines = 1)
            Text(a.body, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 2)
            Text(formatIsoDateTime(a.publishedAt ?: a.createdAt), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
        }
    }
}
