package com.example.perfumestockmanager.data.auth

import android.content.Context
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

/**
 * Central access point for Firebase services.
 *
 * Firebase configuration is supplied by app/google-services.json and processed by
 * the Google Services Gradle plugin. No custom firebase.properties file is needed.
 */
object FirebaseProvider {

    fun initialize(context: Context): Boolean {
        if (FirebaseApp.getApps(context).isEmpty()) {
            FirebaseApp.initializeApp(context)
        }
        return FirebaseApp.getApps(context).isNotEmpty()
    }

    fun auth(context: Context): FirebaseAuth? =
        if (initialize(context)) FirebaseAuth.getInstance() else null

    fun firestore(context: Context): FirebaseFirestore? =
        if (initialize(context)) FirebaseFirestore.getInstance() else null

    val isConfigured: Boolean
        get() = try {
            FirebaseApp.getInstance()
            true
        } catch (_: IllegalStateException) {
            false
        }
}
