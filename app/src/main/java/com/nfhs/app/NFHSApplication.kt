package com.nfhs.app

import android.app.Application
import android.net.Uri
import com.iterable.iterableapi.IterableAction
import com.iterable.iterableapi.IterableActionContext
import com.iterable.iterableapi.IterableApi
import com.iterable.iterableapi.IterableConfig
import com.iterable.iterableapi.IterableCustomActionHandler
import com.iterable.iterableapi.IterableInAppHandler
import com.iterable.iterableapi.IterableInAppMessage
import com.iterable.iterableapi.IterableUrlHandler

class NFHSApplication :
    Application(),
    IterableUrlHandler,
    IterableCustomActionHandler {

    override fun onCreate() {
        super.onCreate()

        val config =
            IterableConfig.Builder()
                .setUrlHandler(this)
                .setCustomActionHandler(this)
                .setEnableEmbeddedMessaging(true)
                .setAllowedProtocols(arrayOf("https", "http"))
                .setInAppDisplayInterval(1.0)
                .setLogLevel(android.util.Log.VERBOSE)
                .setInAppHandler(
                    object : IterableInAppHandler {
                        override fun onNewInApp(message: IterableInAppMessage): IterableInAppHandler.InAppResponse {
                            return if (message.isInboxMessage) {
                                IterableInAppHandler.InAppResponse.SKIP
                            } else {
                                IterableInAppHandler.InAppResponse.SHOW
                            }
                        }
                    },
                ).build()

        IterableApi.initializeInBackground(this, BuildConfig.ITERABLE_API_KEY, config) { }
    }

    override fun handleIterableURL(uri: Uri, actionContext: IterableActionContext): Boolean = false

    override fun handleIterableCustomAction(
        action: IterableAction,
        actionContext: IterableActionContext,
    ): Boolean = false
}
