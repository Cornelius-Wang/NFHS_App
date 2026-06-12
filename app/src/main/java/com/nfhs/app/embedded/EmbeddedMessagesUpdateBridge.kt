package com.nfhs.app.embedded

import com.iterable.iterableapi.IterableEmbeddedUpdateHandler

class EmbeddedMessagesUpdateBridge(
    private val onMessagesUpdatedAction: () -> Unit,
    private val onDisabledAction: () -> Unit,
) : IterableEmbeddedUpdateHandler {
    override fun onMessagesUpdated() {
        onMessagesUpdatedAction()
    }

    override fun onEmbeddedMessagingDisabled() {
        onDisabledAction()
    }
}
