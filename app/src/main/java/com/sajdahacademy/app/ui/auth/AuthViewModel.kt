package com.sajdahacademy.app.ui.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sajdahacademy.app.data.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/* Owns the login form state + the app-wide auth state stream.
   The auth state itself comes from the Supabase Auth plugin's
   sessionStatus (persisted across launches), so this ViewModel is
   mostly about the *form*: in-progress flag, error text, reset-sent
   confirmation.

   `auth` is a property initializer, not a constructor parameter, so
   the class has a true no-arg constructor — androidx's default
   ViewModel factory (used by `viewModel()`) needs that; Kotlin won't
   synthesize one just because a ctor param has a default. */
class AuthViewModel : ViewModel() {

    private val auth = AuthRepository()

    val authState: StateFlow<AuthRepository.AuthState> = auth.state.stateIn(
        scope = viewModelScope,
        started = SharingStarted.Eagerly,
        initialValue = AuthRepository.AuthState.Loading,
    )

    data class FormState(
        val email: String = "",
        val password: String = "",
        val submitting: Boolean = false,
        val error: String? = null,
        val resetSentTo: String? = null,
    )

    private val _form = MutableStateFlow(FormState())
    val form: StateFlow<FormState> = _form.asStateFlow()

    fun onEmailChange(v: String) { _form.value = _form.value.copy(email = v, error = null) }
    fun onPasswordChange(v: String) { _form.value = _form.value.copy(password = v, error = null) }
    fun dismissResetConfirmation() { _form.value = _form.value.copy(resetSentTo = null) }

    fun signIn() {
        val f = _form.value
        if (f.submitting) return
        if (f.email.isBlank() || f.password.isBlank()) {
            _form.value = f.copy(error = "ইমেইল ও পাসওয়ার্ড দুটোই দিন।")
            return
        }
        _form.value = f.copy(submitting = true, error = null)
        viewModelScope.launch {
            val result = auth.signIn(f.email, f.password)
            _form.value = _form.value.copy(
                submitting = false,
                error = result.exceptionOrNull()?.message,
            )
            // On success, authState flips to SignedIn and the root
            // composable navigates away — nothing more to do here.
        }
    }

    fun sendPasswordReset() {
        val email = _form.value.email.trim()
        if (email.isBlank()) {
            _form.value = _form.value.copy(error = "প্রথমে আপনার ইমেইল লিখুন।")
            return
        }
        viewModelScope.launch {
            auth.resetPassword(email)
            // Don't reveal whether the email exists (enumeration-safe):
            // always show the same confirmation.
            _form.value = _form.value.copy(resetSentTo = email, error = null)
        }
    }

    fun signOut() {
        viewModelScope.launch { auth.signOut() }
    }
}
