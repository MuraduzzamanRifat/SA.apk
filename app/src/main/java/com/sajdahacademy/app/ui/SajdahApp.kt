package com.sajdahacademy.app.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.sajdahacademy.app.data.AuthRepository
import com.sajdahacademy.app.ui.auth.AuthViewModel
import com.sajdahacademy.app.ui.auth.LoginScreen
import com.sajdahacademy.app.ui.components.LoadingState

/* Root composable. Three phases driven by the Supabase Auth session:
   - Loading    → spinner (the system splash is usually still up)
   - SignedOut  → LoginScreen
   - SignedIn   → SignedInScreen placeholder (the real dashboard/module/
                  attendance/announcement/profile screens come back on
                  top of this once the v0.1 APK is confirmed building)

   `onReady` fires the first time we leave Loading so MainActivity can
   dismiss the splash with no flash. */
@Composable
fun SajdahApp(onReady: () -> Unit) {
    val authVm: AuthViewModel = viewModel()
    val authState by authVm.authState.collectAsStateWithLifecycle()

    LaunchedEffect(authState) {
        if (authState !is AuthRepository.AuthState.Loading) onReady()
    }

    when (val s = authState) {
        is AuthRepository.AuthState.Loading -> LoadingState()
        is AuthRepository.AuthState.SignedOut -> LoginScreen(authVm)
        is AuthRepository.AuthState.SignedIn -> SignedInScreen(email = s.email, onSignOut = authVm::signOut)
    }
}
