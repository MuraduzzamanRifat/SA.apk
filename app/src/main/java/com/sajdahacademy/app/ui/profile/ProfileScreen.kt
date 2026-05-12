package com.sajdahacademy.app.ui.profile

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.sajdahacademy.app.data.Batch
import com.sajdahacademy.app.data.Profile
import com.sajdahacademy.app.data.StudentRepository
import com.sajdahacademy.app.ui.common.LoadableViewModel
import com.sajdahacademy.app.ui.common.RefreshableScreen
import com.sajdahacademy.app.ui.common.formatIsoDate

data class ProfileData(val profile: Profile, val batch: Batch?)

class ProfileViewModel(
    private val repo: StudentRepository = StudentRepository(),
) : LoadableViewModel<ProfileData>() {
    override suspend fun load(): Result<ProfileData> = runCatching {
        val p = repo.profile().getOrThrow()
        ProfileData(p, repo.batch(p.batchId).getOrNull())
    }
}

@Composable
fun ProfileScreen(
    contentPadding: PaddingValues,
    onSignOut: () -> Unit,
    vm: ProfileViewModel = viewModel(),
) {
    RefreshableScreen(
        title = "প্রোফাইল",
        vm = vm,
        contentPadding = contentPadding,
    ) { data ->
        ProfileContent(data, onSignOut)
    }
}

@Composable
private fun ProfileContent(data: ProfileData, onSignOut: () -> Unit) {
    val p = data.profile
    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        item("header") { ProfileHeader(p) }
        item("details") {
            Card(
                Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
            ) {
                Column(Modifier.padding(16.dp)) {
                    DetailRow("স্টুডেন্ট আইডি", p.studentId ?: "—")
                    HorizontalDivider(Modifier.padding(vertical = 4.dp), color = MaterialTheme.colorScheme.outlineVariant)
                    DetailRow("ব্যাচ", data.batch?.let { "${it.name} (${it.code})" } ?: "এখনো বরাদ্দ হয়নি")
                    HorizontalDivider(Modifier.padding(vertical = 4.dp), color = MaterialTheme.colorScheme.outlineVariant)
                    DetailRow("স্ট্যাটাস", statusBn(p.status))
                    HorizontalDivider(Modifier.padding(vertical = 4.dp), color = MaterialTheme.colorScheme.outlineVariant)
                    DetailRow("ইমেইল", p.email)
                    p.phone?.let {
                        HorizontalDivider(Modifier.padding(vertical = 4.dp), color = MaterialTheme.colorScheme.outlineVariant)
                        DetailRow("ফোন", it)
                    }
                    p.city?.let {
                        HorizontalDivider(Modifier.padding(vertical = 4.dp), color = MaterialTheme.colorScheme.outlineVariant)
                        DetailRow("শহর", it)
                    }
                    p.joinedAt?.let {
                        HorizontalDivider(Modifier.padding(vertical = 4.dp), color = MaterialTheme.colorScheme.outlineVariant)
                        DetailRow("যোগদান", formatIsoDate(it))
                    }
                }
            }
        }
        item("signout") {
            OutlinedButton(
                onClick = onSignOut,
                modifier = Modifier.fillMaxWidth().heightIn(min = 50.dp),
            ) {
                Icon(Icons.AutoMirrored.Outlined.Logout, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.size(8.dp))
                Text("সাইন আউট")
            }
        }
        item("footer") {
            Text(
                "Sijdah Academy · ছাত্র অ্যাপ v1.0",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
            )
        }
    }
}

@Composable
private fun ProfileHeader(p: Profile) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            Modifier.size(64.dp).clip(CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            if (!p.avatarUrl.isNullOrBlank()) {
                AsyncImage(
                    model = p.avatarUrl,
                    contentDescription = null,
                    modifier = Modifier.size(64.dp).clip(CircleShape),
                )
            } else {
                Box(
                    Modifier.size(64.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primaryContainer),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        initialsOf(p.displayName),
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                    )
                }
            }
        }
        Column(Modifier.padding(start = 16.dp)) {
            Text(p.displayName, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground)
            p.fullName?.takeIf { it != p.displayName }?.let {
                Text(it, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
private fun DetailRow(label: String, value: String) {
    Row(Modifier.fillMaxWidth().padding(vertical = 8.dp), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium, color = MaterialTheme.colorScheme.onSurface)
    }
}

private fun statusBn(status: String): String = when (status) {
    "active" -> "সক্রিয়"
    "pending" -> "অপেক্ষমাণ"
    "inactive" -> "নিষ্ক্রিয়"
    "graduated" -> "গ্র‍্যাজুয়েট"
    else -> status
}

private fun initialsOf(name: String): String {
    val parts = name.trim().split(Regex("\\s+")).filter { it.isNotBlank() }
    return when {
        parts.isEmpty() -> "?"
        parts.size == 1 -> parts[0].take(2).uppercase()
        else -> (parts.first().take(1) + parts.last().take(1)).uppercase()
    }
}
