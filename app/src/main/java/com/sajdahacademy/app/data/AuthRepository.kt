package com.sajdahacademy.app.data

import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.providers.builtin.Email
import io.github.jan.supabase.auth.status.SessionStatus
import io.github.jan.supabase.postgrest.postgrest
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/* Auth + "who am I" in one place. The Supabase Auth plugin already
   persists the session; this wrapper exposes a Compose-friendly
   Flow<AuthState> and the imperative sign-in/out calls. Mirrors the
   web app's rule: a valid session is only legitimate if a matching
   profiles row exists AND its role is 'student' — admins/instructors
   use the web panel, not this app. */
class AuthRepository(
    private val supabase: io.github.jan.supabase.SupabaseClient = SupabaseModule.client,
) {

    sealed interface AuthState {
        data object Loading : AuthState
        data object SignedOut : AuthState
        data class SignedIn(val userId: String, val email: String) : AuthState
    }

    val state: Flow<AuthState> = supabase.auth.sessionStatus.map { status ->
        when (status) {
            is SessionStatus.Initializing -> AuthState.Loading
            is SessionStatus.Authenticated -> {
                val u = status.session.user
                if (u != null) AuthState.SignedIn(u.id, u.email ?: "") else AuthState.SignedOut
            }
            is SessionStatus.NotAuthenticated -> AuthState.SignedOut
            is SessionStatus.RefreshFailure -> AuthState.SignedOut
        }
    }

    /** @return Result.success on a successful sign-in, Result.failure with a
     *  user-presentable message otherwise. Also verifies the account is a
     *  student — bounces non-students with a clear message (and signs them
     *  back out so the session doesn't linger). */
    suspend fun signIn(email: String, password: String): Result<Unit> = runCatching {
        supabase.auth.signInWith(Email) {
            this.email = email.trim()
            this.password = password
        }
        val uid = supabase.auth.currentUserOrNull()?.id
            ?: error("সাইন ইন ব্যর্থ — আবার চেষ্টা করুন।")

        val role = runCatching {
            supabase.postgrest.from("profiles")
                .select {
                    filter { eq("id", uid) }
                    limit(1)
                }
                .decodeSingleOrNull<RoleOnly>()
                ?.role
        }.getOrNull()

        when {
            role == null -> {
                supabase.auth.signOut()
                error("অ্যাকাউন্টের প্রোফাইল রেকর্ড পাওয়া যায়নি। সাপোর্টে যোগাযোগ করুন।")
            }
            role != "student" -> {
                supabase.auth.signOut()
                error("এই অ্যাপটি ছাত্রদের জন্য। অ্যাডমিন প্যানেল ব্যবহার করুন: api.sijdahacademy.com")
            }
        }
    }.recoverCatching { e ->
        // Normalize Supabase's English errors into something the student can act on.
        val msg = e.message?.lowercase().orEmpty()
        throw IllegalStateException(
            when {
                msg.contains("invalid login") || msg.contains("invalid credentials") ->
                    "ইমেইল বা পাসওয়ার্ড ভুল।"
                msg.contains("email not confirmed") ->
                    "ইমেইল এখনো নিশ্চিত করা হয়নি। ইনবক্স চেক করুন।"
                msg.contains("network") || msg.contains("timeout") ->
                    "ইন্টারনেট সংযোগে সমস্যা। আবার চেষ্টা করুন।"
                else -> e.message ?: "সাইন ইন ব্যর্থ — আবার চেষ্টা করুন।"
            }
        )
    }

    suspend fun resetPassword(email: String): Result<Unit> = runCatching {
        supabase.auth.resetPasswordForEmail(email.trim())
    }

    suspend fun signOut() {
        runCatching { supabase.auth.signOut() }
    }

    fun currentUserId(): String? = supabase.auth.currentUserOrNull()?.id

    @kotlinx.serialization.Serializable
    private data class RoleOnly(val role: String)
}
