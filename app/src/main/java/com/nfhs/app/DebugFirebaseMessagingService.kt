package com.nfhs.app

import android.util.Log
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import com.iterable.iterableapi.IterableFirebaseMessagingService

class DebugFirebaseMessagingService : FirebaseMessagingService() {
    override fun onMessageReceived(message: RemoteMessage) {
        Log.d(TAG, "FCM from=${message.from} data=${message.data}")
        IterableFirebaseMessagingService.handleMessageReceived(this, message)
    }

    override fun onNewToken(token: String) {
        Log.d(TAG, "FCM new token=$token")
        IterableFirebaseMessagingService.handleTokenRefresh()
    }

    companion object {
        private const val TAG = "NFHS_FCM"
    }
}
