package com.nfhs.app.iterable

/**
 * Maps PlayOn Sports demo userIds to Iterable emails from
 * Demo Builds/PlayOn_Sports/playonsports_user_profiles.json
 */
object PlayOnSportsDemoProfiles {
    private val userIdToEmail =
        mapOf(
            "playonsports_101" to "cory.wang+playonsports1@iterable.com",
            "playonsports_102" to "cory.wang+playonsports2@iterable.com",
            "playonsports_103" to "cory.wang+playonsports3@iterable.com",
            "playonsports_104" to "cory.wang+playonsports4@iterable.com",
            "playonsports_105" to "cory.wang+playonsports5@iterable.com",
            "playonsports_106" to "cory.wang+playonsports6@iterable.com",
        )

    fun resolveEmail(sdkEmail: String?, sdkUserId: String?): String? {
        sdkEmail?.takeIf { it.isNotBlank() && it.contains("@") }?.let { return it }
        return userIdToEmail[sdkUserId?.trim()]
    }

    fun resolveUserId(sdkUserId: String?, email: String?): String? {
        sdkUserId?.takeIf { it.isNotBlank() }?.let { return it }
        return userIdToEmail.entries.firstOrNull { it.value.equals(email, ignoreCase = true) }?.key
    }
}
