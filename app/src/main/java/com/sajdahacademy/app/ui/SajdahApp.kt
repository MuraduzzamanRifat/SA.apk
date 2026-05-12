package com.sajdahacademy.app.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.sajdahacademy.app.R
import com.sajdahacademy.app.data.AuthRepository
import com.sajdahacademy.app.ui.announcements.AnnouncementsScreen
import com.sajdahacademy.app.ui.attendance.AttendanceScreen
import com.sajdahacademy.app.ui.auth.AuthViewModel
import com.sajdahacademy.app.ui.auth.LoginScreen
import com.sajdahacademy.app.ui.dashboard.DashboardScreen
import com.sajdahacademy.app.ui.modules.ModulesScreen
import com.sajdahacademy.app.ui.navigation.TopDestination
import com.sajdahacademy.app.ui.profile.ProfileScreen

/* Root composable. Three phases driven by the Supabase Auth session:
   - Loading    → render nothing; the system splash is still up
   - SignedOut  → LoginScreen
   - SignedIn   → the bottom-nav shell with the five student screens

   `onReady` is called the first time we leave the Loading phase so
   MainActivity can dismiss the splash with no flash. */
@Composable
fun SajdahApp(onReady: () -> Unit) {
    val authVm: AuthViewModel = viewModel()
    val authState by authVm.authState.collectAsStateWithLifecycle()

    LaunchedEffect(authState) {
        if (authState !is AuthRepository.AuthState.Loading) onReady()
    }

    when (authState) {
        is AuthRepository.AuthState.Loading -> Unit // splash still showing
        is AuthRepository.AuthState.SignedOut -> LoginScreen(authVm)
        is AuthRepository.AuthState.SignedIn -> SignedInShell(onSignOut = authVm::signOut)
    }
}

@Composable
private fun SignedInShell(onSignOut: () -> Unit) {
    val nav = rememberNavController()
    val backStackEntry by nav.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    Scaffold(
        bottomBar = {
            NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
                TopDestination.entries.forEach { dest ->
                    val selected = backStackEntry?.destination?.hierarchy?.any { it.route == dest.route } == true
                    NavigationBarItem(
                        selected = selected,
                        onClick = {
                            if (currentRoute == dest.route) return@NavigationBarItem
                            nav.navigate(dest.route) {
                                popUpTo(nav.graph.findStartDestination().id) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        icon = { Icon(dest.icon, contentDescription = dest.labelBn) },
                        label = { Text(dest.labelBn, style = MaterialTheme.typography.labelMedium) },
                    )
                }
            }
        },
    ) { padding ->
        NavHost(
            navController = nav,
            startDestination = TopDestination.START.route,
            modifier = Modifier,
        ) {
            composable(TopDestination.Dashboard.route) {
                DashboardScreen(contentPadding = padding, onNavigate = { nav.navigate(it.route) })
            }
            composable(TopDestination.Modules.route) {
                ModulesScreen(contentPadding = padding)
            }
            composable(TopDestination.Attendance.route) {
                AttendanceScreen(contentPadding = padding)
            }
            composable(TopDestination.Announcements.route) {
                AnnouncementsScreen(contentPadding = padding)
            }
            composable(TopDestination.Profile.route) {
                ProfileScreen(contentPadding = padding, onSignOut = onSignOut)
            }
        }
    }
}
