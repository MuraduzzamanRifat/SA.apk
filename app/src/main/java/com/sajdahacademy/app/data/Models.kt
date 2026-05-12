package com.sajdahacademy.app.data

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/* Wire models — these mirror the Postgres columns the student app reads.
   Field names use @SerialName to match snake_case columns. Nullable
   everywhere a column is nullable in the schema; the UI layer is
   responsible for sensible fallbacks. We deliberately model only the
   subset of columns the app touches — adding a column to the DB doesn't
   break deserialization because Postgrest returns selected columns only
   and kotlinx.serialization ignores unknown keys by default. */

@Serializable
data class Profile(
    val id: String,
    val email: String,
    @SerialName("full_name") val fullName: String? = null,
    @SerialName("full_name_bn") val fullNameBn: String? = null,
    val phone: String? = null,
    val whatsapp: String? = null,
    val city: String? = null,
    @SerialName("avatar_url") val avatarUrl: String? = null,
    val role: String = "student",
    @SerialName("student_id") val studentId: String? = null,
    @SerialName("batch_id") val batchId: String? = null,
    val status: String = "pending",          // active | pending | inactive | graduated
    @SerialName("joined_at") val joinedAt: String? = null,
) {
    val displayName: String get() = fullNameBn?.takeIf { it.isNotBlank() }
        ?: fullName?.takeIf { it.isNotBlank() }
        ?: email.substringBefore("@")
}

@Serializable
data class Batch(
    val id: String,
    val code: String,
    val name: String,
    val status: String = "open",             // open | running | completed | cancelled
    @SerialName("starts_at") val startsAt: String? = null,
    @SerialName("ends_at") val endsAt: String? = null,
    val location: String? = null,
)

@Serializable
data class Course(
    val id: String,
    val slug: String,
    val title: String,
    @SerialName("title_bn") val titleBn: String? = null,
    val phase: String,                       // Foundation | Understanding | Transformation
    val duration: String? = null,
    val summary: String? = null,
    @SerialName("module_number") val moduleNumber: Int? = null,
    @SerialName("learning_outcomes") val learningOutcomes: List<String> = emptyList(),
    val topics: List<String> = emptyList(),
    @SerialName("display_order") val displayOrder: Int = 0,
) {
    val displayTitle: String get() = titleBn?.takeIf { it.isNotBlank() } ?: title
}

@Serializable
data class Announcement(
    val id: String,
    val title: String,
    val body: String,
    val audience: String = "all",
    @SerialName("published_at") val publishedAt: String? = null,
    @SerialName("created_at") val createdAt: String? = null,
)

@Serializable
data class AttendanceRow(
    val id: String,
    @SerialName("student_id") val studentId: String? = null,
    @SerialName("batch_id") val batchId: String? = null,
    @SerialName("class_label") val classLabel: String? = null,
    val date: String,
    val state: String = "absent",            // present | late | absent | excused
    val notes: String? = null,
)

@Serializable
data class ScheduleEvent(
    val id: String,
    @SerialName("batch_id") val batchId: String? = null,
    @SerialName("course_id") val courseId: String? = null,
    val title: String,
    @SerialName("starts_at") val startsAt: String,
    @SerialName("ends_at") val endsAt: String? = null,
    val location: String? = null,
    val color: String = "emerald",
    val notes: String? = null,
)

@Serializable
data class Grade(
    val id: String,
    @SerialName("student_id") val studentId: String? = null,
    @SerialName("course_id") val courseId: String? = null,
    @SerialName("batch_id") val batchId: String? = null,
    @SerialName("quiz_scores") val quizScores: List<Int> = emptyList(),
    val midterm: Int? = null,
    // Column is `final`; the property is `finalScore` to avoid a
    // backtick-escaped Kotlin keyword in serialization-generated code.
    @SerialName("final") val finalScore: Int? = null,
    val composite: Double? = null,
    val letter: String? = null,
)

@Serializable
data class Assignment(
    val id: String,
    @SerialName("course_id") val courseId: String? = null,
    @SerialName("batch_id") val batchId: String? = null,
    val title: String,
    val description: String? = null,
    val kind: String? = null,                // Audio | Essay | Online quiz | ...
    @SerialName("due_at") val dueAt: String? = null,
    @SerialName("total_points") val totalPoints: Int = 100,
)

/* Computed attendance summary — derived in the repo, not a DB row. */
data class AttendanceSummary(
    val total: Int,
    val present: Int,
    val late: Int,
    val absent: Int,
    val excused: Int,
) {
    val attendedPct: Int get() = if (total == 0) 0
        else ((present + late).toDouble() / total * 100).toInt()
}
