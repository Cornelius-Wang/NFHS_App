package com.nfhs.app

import android.util.Log
import com.google.firebase.messaging.FirebaseMessaging

object FcmTokenLogger {
    fun logToken() {
        FirebaseMessaging.getInstance().token.addOnCompleteListener { task ->
            if (task.isSuccessful) {
                Log.i("NFHS_FCM", "FCM token: ${task.result}")
            } else {
                Log.w("NFHS_FCM", "FCM token fetch failed", task.exception)
            }
        }
    }
}
