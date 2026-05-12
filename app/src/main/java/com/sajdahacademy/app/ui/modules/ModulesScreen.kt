package com.sajdahacademy.app.ui.modules

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import com.sajdahacademy.app.data.Course
import com.sajdahacademy.app.data.StudentRepository
import com.sajdahacademy.app.ui.common.LoadableViewModel
import com.sajdahacademy.app.ui.common.RefreshableScreen
import com.sajdahacademy.app.ui.components.EmptyState
import com.sajdahacademy.app.ui.theme.BrandBlue500
import com.sajdahacademy.app.ui.theme.BrandGreen
import com.sajdahacademy.app.ui.theme.BrandRed

class ModulesViewModel(
    private val repo: StudentRepository = StudentRepository(),
) : LoadableViewModel<List<Course>>() {
    override suspend fun load() = repo.modules()
}

/* The 6-month curriculum, grouped by the three phases. Read-only — the
   web site has full module detail pages; here we show title, duration,
   summary and topics in a card. Phase accent comes from the logo
   triad: green = Foundation, blue = Understanding, red = Transformation. */
@Composable
fun ModulesScreen(
    contentPadding: PaddingValues,
    vm: ModulesViewModel = viewModel(),
) {
    RefreshableScreen(
        title = "কোর্স মডিউল",
        vm = vm,
        contentPadding = contentPadding,
        emptyCheck = { it.isEmpty() },
        emptyContent = {
            EmptyState("কোনো মডিউল পাওয়া যায়নি", "শীঘ্রই মডিউল যুক্ত হবে।", Icons.Outlined.MenuBook)
        },
    ) { courses ->
        ModulesList(courses)
    }
}

private val PHASE_ORDER = listOf("Foundation", "Understanding", "Transformation")
private val PHASE_BN = mapOf(
    "Foundation" to "ফাউন্ডেশন",
    "Understanding" to "আন্ডারস্ট্যান্ডিং",
    "Transformation" to "ট্রান্সফরমেশন",
)
private val PHASE_COLOR = mapOf(
    "Foundation" to BrandGreen,
    "Understanding" to BrandBlue500,
    "Transformation" to BrandRed,
)

@Composable
private fun ModulesList(courses: List<Course>) {
    val byPhase = courses.groupBy { it.phase }
    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp),
    ) {
        PHASE_ORDER.filter(byPhase::containsKey).forEach { phase ->
            val accent = PHASE_COLOR[phase] ?: BrandBlue500
            item(key = "header-$phase") { PhaseHeader(PHASE_BN[phase] ?: phase, accent) }
            items(byPhase.getValue(phase).sortedBy { it.displayOrder }, key = { it.id }) { course ->
                ModuleCard(course, accent)
            }
        }
    }
}

@Composable
private fun PhaseHeader(label: String, accent: Color) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.padding(end = 10.dp).size(10.dp).clip(CircleShape).background(accent))
        Text(label, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = accent)
    }
}

@Composable
private fun ModuleCard(course: Course, accent: Color) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Top) {
                Text(
                    course.displayTitle,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f),
                )
                course.moduleNumber?.let { n ->
                    Text("মডিউল $n", style = MaterialTheme.typography.labelMedium, color = accent, fontWeight = FontWeight.Bold)
                }
            }
            course.duration?.let { Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant) }
            course.summary?.let { Text(it, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant) }
            if (course.topics.isNotEmpty()) {
                Text(course.topics.joinToString(" · "), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}
