package com.nfhs.app.ui.account

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.util.Log
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.iterable.iterableapi.IterableApi
import com.iterable.iterableapi.forceIterableInAppSync
import com.nfhs.app.BuildConfig
import com.nfhs.app.FcmTokenLogger
import com.nfhs.app.ui.components.NfhsSimpleTopBar
import com.nfhs.app.ui.theme.NfhsBlue
import com.nfhs.app.ui.theme.NfhsCardBorder
import com.nfhs.app.ui.theme.NfhsNavyDeep
import com.nfhs.app.ui.theme.NfhsTextPrimary
import com.nfhs.app.ui.theme.NfhsTextSecondary
import com.nfhs.app.ui.theme.NfhsWhite
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

/**
 * Demo profiles from Demo Builds/PlayOn_Sports/playonsports_user_profiles.json
 */
private data class DemoProfile(
    val displayName: String,
    val subtitle: String,
    val email: String,
    val userId: String,
    val preferredBrands: String,
    val fanType: String,
    val favoriteSport: String,
)

private val DEMO_PROFILES =
    listOf(
        DemoProfile(
            displayName = "Marcus Reed",
            subtitle = "Atlanta, GA · GoFan · Parent",
            email = "cory.wang+playonsports1@iterable.com",
            userId = "playonsports_101",
            preferredBrands = "GoFan",
            fanType = "Parent",
            favoriteSport = "Football",
        ),
        DemoProfile(
            displayName = "Linda Nguyen",
            subtitle = "Tampa, FL · NFHS Network · Grandparent",
            email = "cory.wang+playonsports2@iterable.com",
            userId = "playonsports_102",
            preferredBrands = "NFHS Network",
            fanType = "Grandparent",
            favoriteSport = "Basketball",
        ),
        DemoProfile(
            displayName = "Tyler Brooks",
            subtitle = "Austin, TX · MaxPreps · Student Athlete Family",
            email = "cory.wang+playonsports3@iterable.com",
            userId = "playonsports_103",
            preferredBrands = "MaxPreps",
            fanType = "Student Athlete Family",
            favoriteSport = "Baseball",
        ),
        DemoProfile(
            displayName = "James Whitfield",
            subtitle = "Lawrenceville, GA · GoFan + NFHS · Booster Club Parent",
            email = "cory.wang+playonsports4@iterable.com",
            userId = "playonsports_104",
            preferredBrands = "GoFan,NFHS Network",
            fanType = "Booster Club Parent",
            favoriteSport = "Football",
        ),
        DemoProfile(
            displayName = "Elena Santos",
            subtitle = "San Diego, CA · NFHS + MaxPreps · Coach Family",
            email = "cory.wang+playonsports5@iterable.com",
            userId = "playonsports_105",
            preferredBrands = "NFHS Network,MaxPreps",
            fanType = "Coach Family",
            favoriteSport = "Soccer",
        ),
        DemoProfile(
            displayName = "Patricia Hale",
            subtitle = "Marietta, GA · PlayOn All Access · Super Fan",
            email = "cory.wang+playonsports6@iterable.com",
            userId = "playonsports_106",
            preferredBrands = "GoFan,NFHS Network,MaxPreps",
            fanType = "Super Fan",
            favoriteSport = "Volleyball",
        ),
    )

private data class UserProfile(
    val name: String?,
    val city: String?,
    val region: String?,
    val fanType: String?,
    val favoriteSport: String?,
    val preferredBrands: String?,
    val subscriptionTier: String?,
    val upcomingTeam: String?,
    val upcomingOpponent: String?,
)

private suspend fun fetchUserProfile(apiKey: String, email: String): UserProfile =
    withContext(Dispatchers.IO) {
        try {
            val encoded = URLEncoder.encode(email, "UTF-8")
            val url = URL("https://api.iterable.com/api/users/getByEmail?email=$encoded")
            val conn = url.openConnection() as HttpURLConnection
            conn.requestMethod = "GET"
            conn.setRequestProperty("Api-Key", apiKey)
            conn.connectTimeout = 5000
            conn.readTimeout = 5000

            if (conn.responseCode == 200) {
                val body = conn.inputStream.bufferedReader().readText()
                val dataFields = JSONObject(body).optJSONObject("user")?.optJSONObject("dataFields")
                val first = dataFields?.optString("firstName", "") ?: ""
                val last = dataFields?.optString("lastName", "") ?: ""
                val name = listOf(first, last).filter { it.isNotBlank() }.joinToString(" ").ifBlank { null }
                val city = dataFields?.optString("city", "")?.ifBlank { null }
                val region = dataFields?.optString("region", "")?.ifBlank { null }
                val fanType = dataFields?.optString("fanType", "")?.ifBlank { null }
                val favoriteSport = dataFields?.optString("favoriteSport", "")?.ifBlank { null }
                val preferredBrands = dataFields?.optString("preferredBrands", "")?.ifBlank { null }
                val subscriptionTier =
                    dataFields
                        ?.optJSONObject("subscription")
                        ?.optString("subscriptionTier", "")
                        ?.ifBlank { null }
                val upcoming = dataFields?.optJSONObject("upcomingGame")
                val team = upcoming?.optString("team", "")?.ifBlank { null }
                val opponent = upcoming?.optString("opponent", "")?.ifBlank { null }
                UserProfile(name, city, region, fanType, favoriteSport, preferredBrands, subscriptionTier, team, opponent)
            } else {
                Log.w("AccountScreen", "Iterable user fetch failed: ${conn.responseCode}")
                UserProfile(null, null, null, null, null, null, null, null, null)
            }
        } catch (e: Exception) {
            Log.w("AccountScreen", "Iterable user fetch error", e)
            UserProfile(null, null, null, null, null, null, null, null, null)
        }
    }

@Composable
fun AccountScreen(onBack: () -> Unit) {
    val existingEmail = IterableApi.getInstance().email
    var email by rememberSaveable { mutableStateOf("") }
    var isIdentified by rememberSaveable { mutableStateOf(existingEmail != null) }
    var identifiedEmail by rememberSaveable { mutableStateOf(existingEmail ?: "") }
    var userName by rememberSaveable { mutableStateOf<String?>(null) }
    var city by rememberSaveable { mutableStateOf<String?>(null) }
    var region by rememberSaveable { mutableStateOf<String?>(null) }
    var fanType by rememberSaveable { mutableStateOf<String?>(null) }
    var favoriteSport by rememberSaveable { mutableStateOf<String?>(null) }
    var preferredBrands by rememberSaveable { mutableStateOf<String?>(null) }
    var subscriptionTier by rememberSaveable { mutableStateOf<String?>(null) }
    var upcomingTeam by rememberSaveable { mutableStateOf<String?>(null) }
    var upcomingOpponent by rememberSaveable { mutableStateOf<String?>(null) }
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    LaunchedEffect(isIdentified) {
        if (isIdentified && userName == null && identifiedEmail.isNotBlank()) {
            val serverKey = BuildConfig.ITERABLE_SERVER_API_KEY
            if (serverKey.isNotBlank()) {
                val profile = fetchUserProfile(serverKey, identifiedEmail)
                userName = profile.name
                city = profile.city
                region = profile.region
                fanType = profile.fanType
                favoriteSport = profile.favoriteSport
                preferredBrands = profile.preferredBrands
                subscriptionTier = profile.subscriptionTier
                upcomingTeam = profile.upcomingTeam
                upcomingOpponent = profile.upcomingOpponent
            }
        }
    }

    val permissionLauncher =
        rememberLauncherForActivityResult(
            contract = ActivityResultContracts.RequestPermission(),
        ) { granted ->
            if (granted) {
                IterableApi.getInstance().registerForPush()
            }
            FcmTokenLogger.logToken()
        }

    fun registerPushPipeline() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            when {
                ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.POST_NOTIFICATIONS,
                ) == PackageManager.PERMISSION_GRANTED -> {
                    IterableApi.getInstance().registerForPush()
                    FcmTokenLogger.logToken()
                }
                else -> permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        } else {
            IterableApi.getInstance().registerForPush()
            FcmTokenLogger.logToken()
        }
    }

    fun applyProfileFields(profile: UserProfile) {
        userName = profile.name
        city = profile.city
        region = profile.region
        fanType = profile.fanType
        favoriteSport = profile.favoriteSport
        preferredBrands = profile.preferredBrands
        subscriptionTier = profile.subscriptionTier
        upcomingTeam = profile.upcomingTeam
        upcomingOpponent = profile.upcomingOpponent
    }

    fun completeIdentification(fetchedEmail: String) {
        registerPushPipeline()
        IterableApi.getInstance().embeddedManager.syncMessages()
        forceIterableInAppSync()

        identifiedEmail = fetchedEmail
        isIdentified = true

        scope.launch {
            val serverKey = BuildConfig.ITERABLE_SERVER_API_KEY
            if (serverKey.isNotBlank()) {
                applyProfileFields(fetchUserProfile(serverKey, fetchedEmail))
            }
        }
    }

    fun saveAndIdentify() {
        if (email.isBlank()) return
        IterableApi.getInstance().setEmail(email)
        completeIdentification(email.trim())
    }

    fun identifyDemo(profile: DemoProfile) {
        email = profile.email
        // Email is the primary Iterable identifier for PlayOn Sports profiles.
        // setUserId after setEmail can leave the SDK in userId-only mode and clear email.
        IterableApi.getInstance().setUserId(null)
        IterableApi.getInstance().setEmail(profile.email)
        completeIdentification(profile.email)
    }

    fun logout() {
        IterableApi.getInstance().setEmail(null)
        IterableApi.getInstance().setUserId(null)
        email = ""
        identifiedEmail = ""
        userName = null
        city = null
        region = null
        fanType = null
        favoriteSport = null
        preferredBrands = null
        subscriptionTier = null
        upcomingTeam = null
        upcomingOpponent = null
        isIdentified = false
    }

    Column(
        modifier =
            Modifier
                .fillMaxSize()
                .background(NfhsNavyDeep)
                .verticalScroll(rememberScrollState()),
    ) {
        NfhsSimpleTopBar(title = "Profile", onBack = onBack)

        Column(modifier = Modifier.padding(16.dp)) {
            if (isIdentified) {
                Text(
                    text = "Identified fan",
                    style = MaterialTheme.typography.titleLarge,
                    color = NfhsBlue,
                )
                Spacer(modifier = Modifier.height(20.dp))

                if (userName != null) {
                    Text(
                        text = userName!!,
                        style = MaterialTheme.typography.headlineSmall,
                        color = NfhsTextPrimary,
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                }

                Text(
                    text = identifiedEmail,
                    style = MaterialTheme.typography.bodyLarge,
                    color = NfhsTextPrimary.copy(alpha = 0.85f),
                )

                if (city != null || region != null) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = listOfNotNull(city, region).joinToString(", "),
                        style = MaterialTheme.typography.bodyMedium,
                        color = NfhsTextSecondary,
                    )
                }

                fanType?.let {
                    Spacer(modifier = Modifier.height(16.dp))
                    ProfileField(label = "Fan type", value = it)
                }
                favoriteSport?.let {
                    Spacer(modifier = Modifier.height(12.dp))
                    ProfileField(label = "Favorite sport", value = it)
                }
                preferredBrands?.let {
                    Spacer(modifier = Modifier.height(12.dp))
                    ProfileField(label = "Preferred brands", value = it)
                }
                subscriptionTier?.let {
                    Spacer(modifier = Modifier.height(12.dp))
                    ProfileField(label = "Subscription", value = it)
                }
                if (upcomingTeam != null && upcomingOpponent != null) {
                    Spacer(modifier = Modifier.height(12.dp))
                    ProfileField(
                        label = "Upcoming game",
                        value = "$upcomingTeam vs $upcomingOpponent",
                    )
                }

                Spacer(modifier = Modifier.height(32.dp))
                HorizontalDivider(color = NfhsCardBorder)
                Spacer(modifier = Modifier.height(32.dp))

                Button(
                    onClick = { logout() },
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .height(48.dp),
                    colors =
                        ButtonDefaults.buttonColors(
                            containerColor = NfhsBlue,
                            contentColor = Color.White,
                        ),
                    shape = RoundedCornerShape(8.dp),
                ) {
                    Text("Sign out")
                }
            } else {
                Text(
                    text = "Identify this install",
                    style = MaterialTheme.typography.titleLarge,
                    color = NfhsBlue,
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text =
                        "Choose a PlayOn Sports demo fan from your Iterable sandbox so embedded " +
                            "messages, stream previews, and push campaigns can target the right profile.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = NfhsTextSecondary,
                )
                Spacer(modifier = Modifier.height(18.dp))

                Text(
                    text = "PlayOn Sports demo profiles",
                    style = MaterialTheme.typography.titleMedium,
                    color = NfhsTextPrimary,
                )
                Spacer(modifier = Modifier.height(10.dp))
                DEMO_PROFILES.forEach { demo ->
                    OutlinedButton(
                        onClick = { identifyDemo(demo) },
                        modifier =
                            Modifier
                                .fillMaxWidth()
                                .padding(bottom = 8.dp),
                        shape = RoundedCornerShape(8.dp),
                        colors =
                            ButtonDefaults.outlinedButtonColors(
                                contentColor = NfhsTextPrimary,
                            ),
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(2.dp),
                        ) {
                            Text(demo.displayName, style = MaterialTheme.typography.titleSmall)
                            Text(
                                demo.subtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = NfhsTextSecondary,
                            )
                            Text(
                                "${demo.favoriteSport} · ${demo.email}",
                                style = MaterialTheme.typography.labelSmall,
                                color = NfhsBlue,
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))
                HorizontalDivider(color = NfhsCardBorder)
                Spacer(modifier = Modifier.height(20.dp))

                Text(
                    text = "Custom email",
                    style = MaterialTheme.typography.titleMedium,
                    color = NfhsTextPrimary,
                )
                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it.trim() },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Iterable email profile") },
                    placeholder = { Text("you+fan@iterable.com") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                    shape = RoundedCornerShape(8.dp),
                    colors =
                        androidx.compose.material3.OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = NfhsBlue,
                            unfocusedBorderColor = NfhsTextSecondary.copy(alpha = 0.4f),
                            focusedLabelColor = NfhsBlue,
                            cursorColor = NfhsBlue,
                            focusedTextColor = NfhsTextPrimary,
                            unfocusedTextColor = NfhsTextPrimary,
                        ),
                )
                Spacer(modifier = Modifier.height(14.dp))
                Button(
                    onClick = { saveAndIdentify() },
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .height(48.dp),
                    colors =
                        ButtonDefaults.buttonColors(
                            containerColor = NfhsBlue,
                            contentColor = NfhsWhite,
                        ),
                    shape = RoundedCornerShape(8.dp),
                ) {
                    Text("Identify via email")
                }
            }
        }
    }
}

@Composable
private fun ProfileField(label: String, value: String) {
    Text(
        text = label.uppercase(),
        style = MaterialTheme.typography.labelLarge,
        color = NfhsTextSecondary,
    )
    Spacer(modifier = Modifier.height(4.dp))
    Text(
        text = value,
        style = MaterialTheme.typography.titleMedium,
        color = NfhsTextPrimary,
    )
}
