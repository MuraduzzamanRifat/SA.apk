package com.sajdahacademy.app.data

import com.sajdahacademy.app.BuildConfig
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.Auth
import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.postgrest.Postgrest
import io.github.jan.supabase.realtime.Realtime
import io.github.jan.supabase.storage.Storage

/* Single Supabase client for the whole app. The Auth plugin persists
   the session to disk by default (encrypted SharedPreferences on
   Android), so a logged-in student stays logged in across launches
   and the access token auto-refreshes. RLS on the Postgres side does
   all the access enforcement — the anon key here is public-by-design.

   This is created once in SajdahApp.onCreate() and exposed as a
   property so repositories can grab it without DI framework overhead
   (the app is small enough that a hand-rolled service locator beats
   pulling in Hilt). */
object SupabaseModule {

    val client: SupabaseClient by lazy {
        require(BuildConfig.SUPABASE_URL.isNotBlank()) {
            "SUPABASE_URL is empty — set supabase.url in local.properties (see local.properties.example)"
        }
        require(BuildConfig.SUPABASE_ANON_KEY.isNotBlank()) {
            "SUPABASE_ANON_KEY is empty — set supabase.anonKey in local.properties"
        }
        createSupabaseClient(
            supabaseUrl = BuildConfig.SUPABASE_URL,
            supabaseKey = BuildConfig.SUPABASE_ANON_KEY,
        ) {
            // Auth plugin with defaults — session persists to encrypted
            // SharedPreferences on Android and auto-refreshes. Deep-link
            // handling for password-reset/magic-links is left to the
            // manifest intent filter (scheme "sajdah", host "auth") for
            // now; wiring the SDK's deep-link consumer is a v1.x item.
            install(Auth)
            install(Postgrest)
            install(Realtime)
            install(Storage)
        }
    }
}
