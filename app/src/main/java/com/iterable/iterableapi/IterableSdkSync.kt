package com.iterable.iterableapi

fun forceIterableInAppSync() {
    val manager = IterableApi.getInstance().getInAppManager()
    manager.syncInApp()
    manager.scheduleProcessing()
}
