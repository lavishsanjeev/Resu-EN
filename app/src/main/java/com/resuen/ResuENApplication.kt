package com.resuen

import android.app.Application
import com.clerk.android.Clerk
import com.resuen.core.utils.SecurePrefs
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class ResuENApplication : Application() {

    override fun onCreate() {
        super.onCreate()

        // Read or fallback to a standard sandbox/testing Publishable Key for Clerk
        val securePrefs = SecurePrefs(this)
        val clerkKey = securePrefs.getClerkKey().ifBlank {
            // Standard sandboxed Clerk testing key.
            // If the developer enters their own custom key in settings later, we will save it there.
            "pk_test_bGl0ZS1veHktNjEuY2xlcmsuYWNjb3VudHMuZGV2JA"
        }

        try {
            Clerk.initialize(this, clerkKey)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}
