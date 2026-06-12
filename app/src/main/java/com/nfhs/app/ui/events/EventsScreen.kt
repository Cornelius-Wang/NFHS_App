package com.nfhs.app.ui.events

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.SportsFootball
import androidx.compose.material.icons.filled.SportsSoccer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.iterable.iterableapi.IterableApi
import com.iterable.iterableapi.forceIterableInAppSync
import com.nfhs.app.BuildConfig
import com.nfhs.app.embedded.EmbeddedMessagesSection
import com.nfhs.app.embedded.EmbeddedPlacementStyle
import com.nfhs.app.embedded.EmbeddedPlacementViewModel
import com.nfhs.app.iterable.PlayOnSportsDemoProfiles
import com.nfhs.app.iterable.triggerIterablePushCampaign
import com.nfhs.app.ui.components.NfhsEventsTopBar
import com.nfhs.app.ui.theme.NfhsBlue
import com.nfhs.app.ui.theme.NfhsCardBorder
import com.nfhs.app.ui.theme.NfhsNavyCard
import com.nfhs.app.ui.theme.NfhsNavyDeep
import com.nfhs.app.ui.theme.NfhsRed
import com.nfhs.app.ui.theme.NfhsTextMuted
import com.nfhs.app.ui.theme.NfhsTextPrimary
import com.nfhs.app.ui.theme.NfhsTextSecondary
import com.nfhs.app.ui.theme.NfhsWhite
import kotlinx.coroutines.launch
import org.json.JSONObject

private enum class EventsTab(val label: String) {
    MyEvents("MY EVENTS"),
    AllEvents("ALL EVENTS"),
    Playoffs("PLAYOFFS"),
}

private object SchoolLogos {
    const val COOPER = "https://dunsondesign.com/wp-content/uploads/2023/07/Cooper.png"
    const val BURNS = "https://dunsondesign.com/wp-content/uploads/2024/07/wf-burns-ram-mark-full-color-rgb-1080px-w-300ppi.png"
    const val WHITE_KNIGHT = "https://scarletknights.com/images/2020/9/30/WhiteKnight.png?width=1000"
    const val LINCOLN = "https://i.pinimg.com/236x/dd/57/a9/dd57a902fdb12e9b12b9fc1b3f1134cc.jpg"
    const val CENTRAL = "https://i.pinimg.com/236x/d3/68/43/d3684364b10cf6f19cf056727c4e9891.jpg"
    const val EAGLE_VALLEY = "https://thumbs.dreamstime.com/b/eagle-head-mascot-sports-team-logo-template-design-icon-127619308.jpg"
}

private const val STREAM_PREVIEW_IMAGE =
    "https://media.istockphoto.com/id/1603700869/photo/browsing-movie-on-streaming-media-service.jpg?s=612x612&w=0&k=20&c=qWhZMmWJHJSuMn1_bh3ow38AZmlyeMMfHyYGchbq5u0="

private data class EventCardData(
    val sportLabel: String,
    val sportIcon: ImageVector,
    val homeTeam: String,
    val awayTeam: String,
    val homeLogoUrl: String,
    val awayLogoUrl: String,
    val dateTime: String,
    val location: String,
    val publisher: String,
    val isLive: Boolean = false,
    val imageUrl: String? = null,
)

@Composable
fun EventsScreen(
    onOpenAccount: () -> Unit,
    tilecardVm: EmbeddedPlacementViewModel,
    bannerVm: EmbeddedPlacementViewModel,
) {
    var selectedTab by rememberSaveable { mutableIntStateOf(EventsTab.MyEvents.ordinal) }
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    val identifiedEmail = IterableApi.getInstance().email

    LaunchedEffect(identifiedEmail) {
        forceIterableInAppSync()
        if (!identifiedEmail.isNullOrBlank()) {
            tilecardVm.syncEmbeddedFromNetwork()
            bannerVm.syncEmbeddedFromNetwork()
        }
    }

    val liveEvents =
        when (selectedTab) {
            EventsTab.Playoffs.ordinal ->
                listOf(
                    EventCardData(
                        sportLabel = "2026 Girls Soccer Regional",
                        sportIcon = Icons.Filled.SportsSoccer,
                        homeTeam = "Cooper High School",
                        awayTeam = "Burns High School",
                        homeLogoUrl = SchoolLogos.COOPER,
                        awayLogoUrl = SchoolLogos.BURNS,
                        dateTime = "MAY 27, 2026  3:00 PM",
                        location = "Bedford, VA",
                        publisher = "Pub. by Cooper",
                        isLive = true,
                        imageUrl = "https://images.unsplash.com/photo-1574629810360-7efbbe195018?w=800&q=80",
                    ),
                    EventCardData(
                        sportLabel = "2026 VHSL Boys Soccer Regional",
                        sportIcon = Icons.Filled.SportsSoccer,
                        homeTeam = "White Knight High School",
                        awayTeam = "Eagle Valley High School",
                        homeLogoUrl = SchoolLogos.WHITE_KNIGHT,
                        awayLogoUrl = SchoolLogos.EAGLE_VALLEY,
                        dateTime = "MAY 27, 2026  3:00 PM",
                        location = "Riner, VA",
                        publisher = "Pub. by Eagle Valley",
                        isLive = true,
                        imageUrl = "https://images.unsplash.com/photo-1431324155629-1a6deb1dec8d?w=800&q=80",
                    ),
                )
            else -> emptyList()
        }

    val upcomingEvents =
        listOf(
            EventCardData(
                sportLabel = "Junior Varsity Football",
                sportIcon = Icons.Filled.SportsFootball,
                homeTeam = "Cooper High School",
                awayTeam = "Lincoln High School",
                homeLogoUrl = SchoolLogos.COOPER,
                awayLogoUrl = SchoolLogos.LINCOLN,
                dateTime = "SEP 04, 2026  4:00 PM",
                location = "Sunnyvale, CA",
                publisher = "Pub. by Cooper",
            ),
            EventCardData(
                sportLabel = "Varsity Football",
                sportIcon = Icons.Filled.SportsFootball,
                homeTeam = "Burns High School",
                awayTeam = "Central High School",
                homeLogoUrl = SchoolLogos.BURNS,
                awayLogoUrl = SchoolLogos.CENTRAL,
                dateTime = "SEP 11, 2026  7:00 PM",
                location = "Sunnyvale, CA",
                publisher = "Pub. by Burns",
            ),
            EventCardData(
                sportLabel = "Varsity Field Hockey",
                sportIcon = Icons.Filled.SportsSoccer,
                homeTeam = "White Knight High School",
                awayTeam = "Eagle Valley High School",
                homeLogoUrl = SchoolLogos.WHITE_KNIGHT,
                awayLogoUrl = SchoolLogos.EAGLE_VALLEY,
                dateTime = "SEP 06, 2026  4:30 PM",
                location = "Sunnyvale, CA",
                publisher = "Pub. by White Knight",
            ),
        )

    Column(modifier = Modifier.fillMaxSize().background(NfhsNavyDeep)) {
        NfhsEventsTopBar()

        EventsTabRow(
            tabs = EventsTab.entries,
            selectedIndex = selectedTab,
            onTabSelected = { selectedTab = it },
        )

        Column(
            modifier =
                Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(bottom = 24.dp),
        ) {
            SectionHeader("LIVE NOW")
            Spacer(modifier = Modifier.height(10.dp))

            if (liveEvents.isEmpty()) {
                EmptyLiveState()
            } else {
                liveEvents.forEach { event ->
                    Spacer(modifier = Modifier.height(12.dp))
                    EventCard(event = event)
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            EmbeddedMessagesSection(
                viewModel = bannerVm,
                style = EmbeddedPlacementStyle.Banner,
                onIdentifyClick = onOpenAccount,
            )

            Spacer(modifier = Modifier.height(20.dp))

            StreamPreviewCard(
                onWatchPreview = {
                    val api = IterableApi.getInstance()
                    val email = api.email
                    val userId = api.userId
                    if (email.isNullOrBlank() && userId.isNullOrBlank()) {
                        Toast.makeText(
                            ctx,
                            "Open More and identify a PlayOn Sports profile first.",
                            Toast.LENGTH_LONG,
                        ).show()
                        return@StreamPreviewCard
                    }

                    val eventData =
                        JSONObject().apply {
                            put("campaignId", BuildConfig.STREAM_PREVIEW_PUSH_CAMPAIGN_ID)
                            put("source", "nfhs_app_stream_preview")
                        }
                    IterableApi.getInstance().track("streamPreviewRequested", eventData)

                    scope.launch {
                        val targetEmail =
                            PlayOnSportsDemoProfiles.resolveEmail(
                                sdkEmail = email,
                                sdkUserId = userId,
                            )
                        val targetUserId =
                            PlayOnSportsDemoProfiles.resolveUserId(
                                sdkUserId = userId,
                                email = targetEmail,
                            )
                        if (targetEmail == null && targetUserId == null) {
                            Toast.makeText(
                                ctx,
                                "Could not resolve a PlayOn Sports email for this profile.",
                                Toast.LENGTH_LONG,
                            ).show()
                            return@launch
                        }
                        val result =
                            triggerIterablePushCampaign(
                                campaignId = BuildConfig.STREAM_PREVIEW_PUSH_CAMPAIGN_ID,
                                recipientEmail = targetEmail,
                                recipientUserId = targetUserId,
                            )
                        result.fold(
                            onSuccess = {
                                val label = targetEmail ?: targetUserId ?: "profile"
                                Toast.makeText(
                                    ctx,
                                    "Stream preview push sent to $label",
                                    Toast.LENGTH_SHORT,
                                ).show()
                            },
                            onFailure = { error ->
                                Toast.makeText(
                                    ctx,
                                    "Push request failed: ${error.message}",
                                    Toast.LENGTH_LONG,
                                ).show()
                            },
                        )
                    }
                },
            )

            Spacer(modifier = Modifier.height(24.dp))

            SectionHeader("UPCOMING")
            Spacer(modifier = Modifier.height(10.dp))

            EmbeddedMessagesSection(
                viewModel = tilecardVm,
                style = EmbeddedPlacementStyle.TileCard,
                onIdentifyClick = onOpenAccount,
            )

            Spacer(modifier = Modifier.height(12.dp))

            upcomingEvents.forEach { event ->
                Spacer(modifier = Modifier.height(12.dp))
                EventCard(event = event)
            }
        }
    }
}

@Composable
private fun EventsTabRow(
    tabs: List<EventsTab>,
    selectedIndex: Int,
    onTabSelected: (Int) -> Unit,
) {
    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .background(NfhsNavyDeep)
                .padding(horizontal = 8.dp),
    ) {
        tabs.forEachIndexed { index, tab ->
            Column(
                modifier =
                    Modifier
                        .weight(1f)
                        .clickable { onTabSelected(index) }
                        .padding(vertical = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    text = tab.label,
                    style = MaterialTheme.typography.labelLarge,
                    color = if (index == selectedIndex) NfhsTextPrimary else NfhsTextMuted,
                    letterSpacing = 0.8.sp,
                )
                Spacer(modifier = Modifier.height(8.dp))
                Box(
                    modifier =
                        Modifier
                            .width(48.dp)
                            .height(3.dp)
                            .clip(RoundedCornerShape(2.dp))
                            .background(
                                if (index == selectedIndex) NfhsBlue else Color.Transparent,
                            ),
                )
            }
        }
    }
    HorizontalDivider(color = NfhsCardBorder, thickness = 1.dp)
}

@Composable
private fun SectionHeader(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.labelLarge,
        color = NfhsTextSecondary,
        letterSpacing = 1.5.sp,
        modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
    )
}

@Composable
private fun EmptyLiveState() {
    Column(
        modifier =
            Modifier
                .padding(horizontal = 16.dp)
                .fillMaxWidth()
                .clip(RoundedCornerShape(8.dp))
                .border(1.dp, NfhsCardBorder, RoundedCornerShape(8.dp))
                .background(NfhsNavyCard)
                .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text =
                "No live events at this time. Find events and follow your school(s) " +
                    "using the navigation below.",
            style = MaterialTheme.typography.bodyMedium,
            color = NfhsTextSecondary,
            textAlign = TextAlign.Center,
            lineHeight = 22.sp,
        )
    }
}

@Composable
private fun StreamPreviewCard(onWatchPreview: () -> Unit) {
    Column(
        modifier =
            Modifier
                .padding(horizontal = 16.dp)
                .fillMaxWidth()
                .clip(RoundedCornerShape(8.dp))
                .border(1.dp, NfhsCardBorder, RoundedCornerShape(8.dp))
                .background(NfhsNavyCard),
    ) {
        Box(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .height(160.dp),
        ) {
            AsyncImage(
                model = STREAM_PREVIEW_IMAGE,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.matchParentSize(),
            )
            Box(
                modifier =
                    Modifier
                        .matchParentSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(Color.Transparent, NfhsNavyDeep.copy(alpha = 0.9f)),
                                startY = 40f,
                            ),
                        ),
            )
            Box(
                modifier =
                    Modifier
                        .align(Alignment.Center)
                        .size(56.dp)
                        .clip(CircleShape)
                        .background(NfhsBlue.copy(alpha = 0.85f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Filled.PlayArrow,
                    contentDescription = "Preview stream",
                    tint = NfhsWhite,
                    modifier = Modifier.size(32.dp),
                )
            }
        }

        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Preview tonight's stream",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = NfhsTextPrimary,
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text =
                    "Watch a free preview clip, then subscribe to catch the full live broadcast " +
                        "on NFHS Network.",
                style = MaterialTheme.typography.bodyMedium,
                color = NfhsTextSecondary,
            )
            Spacer(modifier = Modifier.height(14.dp))
            Button(
                onClick = onWatchPreview,
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                colors =
                    ButtonDefaults.buttonColors(
                        containerColor = NfhsBlue,
                        contentColor = NfhsWhite,
                    ),
                shape = RoundedCornerShape(6.dp),
            ) {
                Text("WATCH PREVIEW", letterSpacing = 1.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun EventCard(event: EventCardData) {
    Column(
        modifier =
            Modifier
                .padding(horizontal = 16.dp)
                .fillMaxWidth()
                .clip(RoundedCornerShape(8.dp))
                .border(1.dp, NfhsCardBorder, RoundedCornerShape(8.dp))
                .background(NfhsNavyCard),
    ) {
        if (event.isLive && event.imageUrl != null) {
            Box(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .height(120.dp),
            ) {
                AsyncImage(
                    model = event.imageUrl,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.matchParentSize(),
                )
                Box(
                    modifier =
                        Modifier
                            .matchParentSize()
                            .background(
                                Brush.verticalGradient(
                                    listOf(Color.Transparent, NfhsNavyCard),
                                    startY = 40f,
                                ),
                            ),
                )
            }
        }

        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = event.sportIcon,
                    contentDescription = null,
                    tint = NfhsTextSecondary,
                    modifier = Modifier.size(16.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = event.sportLabel,
                    style = MaterialTheme.typography.bodySmall,
                    color = NfhsTextSecondary,
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            TeamRow(teamName = event.homeTeam, logoUrl = event.homeLogoUrl)
            Spacer(modifier = Modifier.height(8.dp))
            TeamRow(teamName = event.awayTeam, logoUrl = event.awayLogoUrl)

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (event.isLive) {
                        LiveBadge()
                        Spacer(modifier = Modifier.width(10.dp))
                    }
                    Text(
                        text = event.dateTime,
                        style = MaterialTheme.typography.bodySmall,
                        color = NfhsTextSecondary,
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = event.location,
                    style = MaterialTheme.typography.bodySmall,
                    color = NfhsTextMuted,
                )
                Text(
                    text = event.publisher,
                    style = MaterialTheme.typography.bodySmall,
                    color = NfhsTextMuted,
                )
            }
        }
    }
}

@Composable
private fun TeamRow(teamName: String, logoUrl: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        AsyncImage(
            model = logoUrl,
            contentDescription = "$teamName logo",
            contentScale = ContentScale.Fit,
            modifier =
                Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(NfhsCardBorder),
        )
        Spacer(modifier = Modifier.width(10.dp))
        Text(
            text = teamName,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = NfhsTextPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun LiveBadge() {
    Box(
        modifier =
            Modifier
                .clip(RoundedCornerShape(4.dp))
                .background(NfhsRed)
                .padding(horizontal = 8.dp, vertical = 3.dp),
    ) {
        Text(
            text = "LIVE",
            style = MaterialTheme.typography.labelLarge,
            color = NfhsWhite,
            fontSize = 10.sp,
            letterSpacing = 1.sp,
        )
    }
}
