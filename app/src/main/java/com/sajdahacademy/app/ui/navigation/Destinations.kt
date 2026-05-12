package com.sajdahacademy.app.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Campaign
import androidx.compose.material.icons.outlined.LibraryBooks
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Home
import androidx.compose.ui.graphics.vector.ImageVector

/* The five bottom-nav destinations for v1. Order matches the rail
   left-to-right. `route` strings are the NavHost route IDs.

   Out of scope for v1 (the web dashboard has these; phone in later
   releases): assignments, grades, messages, certificates, library
   resources. Some of those are surfaced read-only as cards on the
   Dashboard for now. */
enum class TopDestination(
    val route: String,
    val labelBn: String,
    val icon: ImageVector,
) {
    Dashboard("dashboard", "হোম", Icons.Outlined.Home),
    Modules("modules", "মডিউল", Icons.Outlined.LibraryBooks),
    Attendance("attendance", "উপস্থিতি", Icons.Outlined.CalendarMonth),
    Announcements("announcements", "ঘোষণা", Icons.Outlined.Campaign),
    Profile("profile", "প্রোফাইল", Icons.Outlined.Person),
    ;

    companion object {
        val START: TopDestination = Dashboard
        fun fromRoute(route: String?): TopDestination? = entries.firstOrNull { it.route == route }
    }
}
