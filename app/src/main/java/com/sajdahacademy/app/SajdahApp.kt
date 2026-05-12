package com.sajdahacademy.app

import android.app.Application
import com.sajdahacademy.app.data.SupabaseModule

class SajdahApp : Application() {
    override fun onCreate() {
        super.onCreate()
        // Eagerly construct the Supabase client so the Auth plugin starts
        // restoring the persisted session immediately — by the time the
        // first screen needs to know "are we logged in?", it's resolved.
        SupabaseModule.client
    }
}
