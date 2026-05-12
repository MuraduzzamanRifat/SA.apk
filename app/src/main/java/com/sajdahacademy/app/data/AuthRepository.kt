package com.sajdahacademy.app.data

import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.providers.builtin.Email
import io.github.jan.supabase.auth.status.SessionStatus
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/* Minimal auth wrapper for the v0.1 build: sign in / reset / sign out
   + an observable session-state stream. Role verification ("bounce
   non-students") and every data read were stripped from this build to
   ship a known-good APK; they come back screen-by-screen on top of it.

   The session-state mapping only matches the two SessionStatus variants
   that are certain to exist (Initializing, Authenticated) and treats
   everything else as signed-out — keeps it robust against SDK variant
   churn. */
class AuthRepository(
    private val supabase: SupabaseClient = SupabaseModule.client,
) {
    sealed interface AuthState {
        data object Loading : AuthState
        data object SignedOut : AuthState
        data class SignedIn(val userId: String, val email: String) : AuthState
    }

    /* Only matches Authenticated (certain to exist) + else. Everything
       else — the initial loading state, NotAuthenticated, refresh
       failures — maps to SignedOut. Trades a brief login-screen flash
       on cold start (before the persisted session restores) for being
       immune to SessionStatus variant renames across SDK versions. */
    val state: Flow<AuthState> = supabase.auth.sessionStatus.map { status ->
        when (status) {
            is SessionStatus.Authenticated -> {
                val u = status.session.user
                if (u != null) AuthState.SignedIn(u.id, u.email ?: "") else AuthState.SignedOut
            }
            else -> AuthState.SignedOut
        }
    }

    suspend fun signIn(email: String, password: String): Result<Unit> = runCatching {
        supabase.auth.signInWith(Email) {
            this.email = email.trim()
            this.password = password
        }
        Unit
    }.recoverCatching {
        val msg = it.message?.lowercase().orEmpty()
        throw IllegalStateException(
            when {
                "invalid login" in msg || "invalid credentials" in msg -> "ইমেইল বা পাসওয়ার্ড ভুল।"
                "email not confirmed" in msg -> "ইমেইল এখনো নিশ্চিত করা হয়নি। ইনবক্স চেক করুন।"
                "network" in msg || "timeout" in msg || "unable to resolve host" in msg ->
                    "ইন্টারনেট সংযোগে সমস্যা। আবার চেষ্টা করুন।"
                else -> it.message ?: "সাইন ইন ব্যর্থ — আবার চেষ্টা করুন।"
            }
        )
    }

    suspend fun resetPassword(email: String): Result<Unit> = runCatching {
        supabase.auth.resetPasswordForEmail(email.trim())
    }

    suspend fun signOut() {
        runCatching { supabase.auth.signOut() }
    }
}
