package com.sajdahacademy.app.data

import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.postgrest
import io.github.jan.supabase.postgrest.query.Columns
import io.github.jan.supabase.postgrest.query.Order

/* All the read paths the student app needs. Every query is RLS-scoped
   on the Postgres side to the signed-in student (the web app's
   migrations set up "students see only their own rows" policies), so
   we don't re-filter by student_id here for tables that RLS already
   restricts — except where the policy is broader (e.g. announcements
   are visible to a batch, so we still pass batch_id to narrow).

   Repo methods return Result<T> so ViewModels can surface a friendly
   error instead of crashing on a transient network blip. */
class StudentRepository(
    private val supabase: io.github.jan.supabase.SupabaseClient = SupabaseModule.client,
) {

    private suspend fun uid(): String =
        supabase.auth.currentUserOrNull()?.id ?: error("Not signed in")

    suspend fun profile(): Result<Profile> = runCatching {
        supabase.postgrest.from("profiles")
            .select { filter { eq("id", uid()) }; limit(1) }
            .decodeSingle<Profile>()
    }

    suspend fun batch(batchId: String?): Result<Batch?> = runCatching {
        if (batchId.isNullOrBlank()) return@runCatching null
        supabase.postgrest.from("batches")
            .select { filter { eq("id", batchId) }; limit(1) }
            .decodeSingleOrNull<Batch>()
    }

    /** Published curriculum modules, ordered the way the web site shows them. */
    suspend fun modules(): Result<List<Course>> = runCatching {
        supabase.postgrest.from("courses")
            .select {
                filter { eq("is_published", true) }
                order("display_order", Order.ASCENDING)
                order("module_number", Order.ASCENDING)
            }
            .decodeList<Course>()
    }

    /** Announcements targeted at 'all' or at the student's batch. */
    suspend fun announcements(batchId: String?): Result<List<Announcement>> = runCatching {
        val rows = supabase.postgrest.from("announcements")
            .select {
                filter { eq("is_published", true) }
                order("published_at", Order.DESCENDING, nullsFirst = false)
                limit(50)
            }
            .decodeList<Announcement>()
        // RLS may already do this, but belt-and-suspenders: only show
        // 'all'/'public' or this student's batch.
        rows.filter { a ->
            a.audience == "all" || a.audience == "public" ||
                (batchId != null && a.audience == "batch:$batchId")
        }
    }

    suspend fun attendance(): Result<List<AttendanceRow>> = runCatching {
        supabase.postgrest.from("attendance")
            .select {
                filter { eq("student_id", uid()) }
                order("date", Order.DESCENDING)
                limit(200)
            }
            .decodeList<AttendanceRow>()
    }

    suspend fun attendanceSummary(): Result<AttendanceSummary> = attendance().map { rows ->
        AttendanceSummary(
            total = rows.size,
            present = rows.count { it.state == "present" },
            late = rows.count { it.state == "late" },
            absent = rows.count { it.state == "absent" },
            excused = rows.count { it.state == "excused" },
        )
    }

    /** Upcoming schedule events for the student's batch (next 30 days-ish). */
    suspend fun upcomingSchedule(batchId: String?, limit: Long = 20): Result<List<ScheduleEvent>> = runCatching {
        if (batchId.isNullOrBlank()) return@runCatching emptyList()
        val nowIso = java.time.Instant.now().toString()
        supabase.postgrest.from("schedule_events")
            .select {
                filter {
                    eq("batch_id", batchId)
                    gte("starts_at", nowIso)
                }
                order("starts_at", Order.ASCENDING)
                limit(limit)
            }
            .decodeList<ScheduleEvent>()
    }

    suspend fun grades(): Result<List<Grade>> = runCatching {
        supabase.postgrest.from("grades")
            .select { filter { eq("student_id", uid()) } }
            .decodeList<Grade>()
    }

    suspend fun assignments(batchId: String?): Result<List<Assignment>> = runCatching {
        if (batchId.isNullOrBlank()) return@runCatching emptyList()
        supabase.postgrest.from("assignments")
            .select {
                filter {
                    eq("is_published", true)
                    eq("batch_id", batchId)
                }
                order("due_at", Order.ASCENDING, nullsFirst = false)
            }
            .decodeList<Assignment>()
    }
}
