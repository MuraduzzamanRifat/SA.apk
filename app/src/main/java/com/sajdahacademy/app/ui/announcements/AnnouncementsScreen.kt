package com.sajdahacademy.app.ui.announcements

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Campaign
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.sajdahacademy.app.data.Announcement
import com.sajdahacademy.app.data.StudentRepository
import com.sajdahacademy.app.ui.common.LoadableViewModel
import com.sajdahacademy.app.ui.common.RefreshableScreen
import com.sajdahacademy.app.ui.common.formatIsoDateTime
import com.sajdahacademy.app.ui.components.EmptyState

class AnnouncementsViewModel(
    private val repo: StudentRepository = StudentRepository(),
) : LoadableViewModel<List<Announcement>>() {
    override suspend fun load(): Result<List<Announcement>> = runCatching {
        // Need the student's batch first so batch-targeted announcements show.
        val profile = repo.profile().getOrThrow()
        repo.announcements(profile.batchId).getOrThrow()
    }
}

/* Reverse-chron feed of published announcements targeted at 'all',
   'public', or the student's batch. Body is plain text in the schema. */
@Composable
fun AnnouncementsScreen(
    contentPadding: PaddingValues,
    vm: AnnouncementsViewModel = viewModel(),
) {
    RefreshableScreen(
        title = "ঘোষণা",
        vm = vm,
        contentPadding = contentPadding,
        emptyCheck = { it.isEmpty() },
        emptyContent = {
            EmptyState("কোনো ঘোষণা নেই", "নতুন ঘোষণা এলে এখানে দেখা যাবে।", Icons.Outlined.Campaign)
        },
    ) { announcements ->
        LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            items(announcements, key = { it.id }) { AnnouncementCard(it) }
        }
    }
}

@Composable
private fun AnnouncementCard(a: Announcement) {
    Card(
        Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(a.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface)
            Text(formatIsoDateTime(a.publishedAt ?: a.createdAt), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
            Text(a.body, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
