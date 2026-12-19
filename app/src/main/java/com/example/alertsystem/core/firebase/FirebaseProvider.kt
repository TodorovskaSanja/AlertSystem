package com.example.alertsystem.core.firebase

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

/**
 * Single access point for the Firebase services used by the app.
 *
 * Every team (auth/roles, notifications, ...) should get its Firebase instances from here
 * instead of calling FirebaseAuth.getInstance() / FirebaseFirestore.getInstance() directly,
 * so there is one place to change things like emulator config or Firestore settings.
 *
 * Firebase itself is initialised automatically at app start by the google-services plugin
 * (it reads app/google-services.json), so no Application class is needed.
 */
object FirebaseProvider {
    val auth: FirebaseAuth by lazy { FirebaseAuth.getInstance() }
    val firestore: FirebaseFirestore by lazy { FirebaseFirestore.getInstance() }
}
