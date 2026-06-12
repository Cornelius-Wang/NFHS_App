package com.nfhs.app.iterable

import android.util.Log
import com.nfhs.app.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

/**
 * Triggers an Iterable push campaign via the server API.
 * Supply a valid [recipientEmail] and/or [recipientUserId] — never pass userId as email.
 */
suspend fun triggerIterablePushCampaign(
    campaignId: Long,
    recipientEmail: String? = null,
    recipientUserId: String? = null,
): Result<Int> =
    withContext(Dispatchers.IO) {
        val email = recipientEmail?.takeIf { it.isNotBlank() && it.contains("@") }
        val userId = recipientUserId?.takeIf { it.isNotBlank() }

        if (email == null && userId == null) {
            return@withContext Result.failure(
                IllegalArgumentException("Iterable push/target requires a valid email and/or userId"),
            )
        }

        try {
            val url = URL("https://api.iterable.com/api/push/target")
            val conn = url.openConnection() as HttpURLConnection
            conn.requestMethod = "POST"
            conn.setRequestProperty("Api-Key", BuildConfig.ITERABLE_SERVER_API_KEY)
            conn.setRequestProperty("Content-Type", "application/json; charset=utf-8")
            conn.connectTimeout = 10_000
            conn.readTimeout = 15_000
            conn.doOutput = true

            val payload =
                JSONObject().apply {
                    put("campaignId", campaignId)
                    email?.let { put("recipientEmail", it) }
                    userId?.let { put("recipientUserId", it) }
                    put("dataFields", JSONObject())
                }
            conn.outputStream.bufferedWriter(Charsets.UTF_8).use { it.write(payload.toString()) }

            val code = conn.responseCode
            if (code in 200..299) {
                Result.success(code)
            } else {
                val error = conn.errorStream?.bufferedReader()?.readText() ?: "no body"
                Log.w(TAG, "push/target failed: $code — $error (payload=$payload)")
                Result.failure(IllegalStateException("Iterable push/target HTTP $code: $error"))
            }
        } catch (e: Exception) {
            Log.e(TAG, "push/target error", e)
            Result.failure(e)
        }
    }

private const val TAG = "NfhsPush"
