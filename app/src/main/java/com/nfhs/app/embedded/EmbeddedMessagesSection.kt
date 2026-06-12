package com.nfhs.app.embedded

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.iterable.iterableapi.EmbeddedMessageElementsButton
import com.iterable.iterableapi.IterableApi
import com.iterable.iterableapi.IterableEmbeddedMessage
import com.nfhs.app.ui.theme.NfhsBlue
import com.nfhs.app.ui.theme.NfhsCardBorder
import com.nfhs.app.ui.theme.NfhsNavyCard
import com.nfhs.app.ui.theme.NfhsNavyDeep
import com.nfhs.app.ui.theme.NfhsTextPrimary
import com.nfhs.app.ui.theme.NfhsTextSecondary
import com.nfhs.app.ui.theme.NfhsWhite

enum class EmbeddedPlacementStyle {
    Banner,
    TileCard,
}

@Composable
fun EmbeddedMessagesSection(
    viewModel: EmbeddedPlacementViewModel,
    style: EmbeddedPlacementStyle,
    modifier: Modifier = Modifier,
    onIdentifyClick: () -> Unit = {},
) {
    val messages by viewModel.messages.collectAsStateWithLifecycle()
    val isIdentified =
        !IterableApi.getInstance().email.isNullOrBlank() ||
            !IterableApi.getInstance().userId.isNullOrBlank()

    if (messages.isEmpty()) {
        if (style == EmbeddedPlacementStyle.Banner) {
            EmbeddedEmptyBanner(
                isIdentified = isIdentified,
                onIdentifyClick = onIdentifyClick,
                onRefresh = { viewModel.syncEmbeddedFromNetwork() },
            )
        }
        return
    }

    val sectionModifier =
        when (style) {
            EmbeddedPlacementStyle.Banner -> modifier.fillMaxWidth()
            EmbeddedPlacementStyle.TileCard -> modifier.padding(horizontal = 16.dp)
        }

    Column(
        modifier = sectionModifier,
        verticalArrangement = Arrangement.spacedBy(if (style == EmbeddedPlacementStyle.Banner) 0.dp else 12.dp),
    ) {
        messages.forEach { message ->
            key(message.metadata.messageId) {
                when (style) {
                    EmbeddedPlacementStyle.Banner -> EmbeddedBannerCard(message = message)
                    EmbeddedPlacementStyle.TileCard -> EmbeddedTileCard(message = message)
                }
            }
        }
    }
}

@Composable
private fun EmbeddedEmptyBanner(
    isIdentified: Boolean,
    onIdentifyClick: () -> Unit,
    onRefresh: () -> Unit,
) {
    Box(
        modifier =
            Modifier
                .fillMaxWidth()
                .height(180.dp)
                .background(NfhsNavyCard),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text =
                    if (isIdentified) {
                        "No banner messages for this profile yet."
                    } else {
                        "Identify a PlayOn Sports profile to load embedded banners."
                    },
                style = MaterialTheme.typography.bodyMedium,
                color = NfhsTextSecondary,
                textAlign = TextAlign.Center,
            )
            Spacer(modifier = Modifier.height(12.dp))
            Button(
                onClick = if (isIdentified) onRefresh else onIdentifyClick,
                colors =
                    ButtonDefaults.buttonColors(
                        containerColor = NfhsBlue,
                        contentColor = NfhsWhite,
                    ),
                shape = RoundedCornerShape(6.dp),
            ) {
                Text(if (isIdentified) "Refresh" else "Identify profile")
            }
        }
    }
}

@Composable
private fun EmbeddedBannerCard(message: IterableEmbeddedMessage) {
    val elements = message.elements
    TrackImpression(message)

    Box(
        modifier =
            Modifier
                .fillMaxWidth()
                .height(220.dp),
    ) {
        val media = elements?.mediaURL
        if (!media.isNullOrBlank()) {
            AsyncImage(
                model = media,
                contentDescription = null,
                modifier = Modifier.matchParentSize(),
                contentScale = ContentScale.Crop,
            )
        } else {
            Box(
                modifier =
                    Modifier
                        .matchParentSize()
                        .background(
                            Brush.horizontalGradient(
                                listOf(NfhsNavyCard, NfhsNavyDeep),
                            ),
                        ),
            )
        }

        // Dark scrim so title/body stay readable on any image
        Box(
            modifier =
                Modifier
                    .matchParentSize()
                    .background(
                        Brush.verticalGradient(
                            colorStops =
                                arrayOf(
                                    0.0f to Color.Black.copy(alpha = 0.35f),
                                    0.45f to Color.Black.copy(alpha = 0.5f),
                                    1.0f to Color.Black.copy(alpha = 0.82f),
                                ),
                        ),
                    ),
        )

        Column(
            modifier =
                Modifier
                    .align(Alignment.BottomStart)
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 20.dp),
        ) {
            elements?.title?.takeIf { it.isNotBlank() }?.let { title ->
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = NfhsWhite,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            elements?.body?.takeIf { it.isNotBlank() }?.let { body ->
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = body,
                    style = MaterialTheme.typography.bodyMedium,
                    color = NfhsWhite.copy(alpha = 0.92f),
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis,
                    lineHeight = 20.sp,
                )
            }
            val buttons = elements?.buttons.orEmpty()
            if (buttons.isNotEmpty()) {
                Spacer(modifier = Modifier.height(14.dp))
                EmbeddedBannerButton(message = message, button = buttons.first())
            }
        }
    }
}

@Composable
private fun EmbeddedBannerButton(
    message: IterableEmbeddedMessage,
    button: EmbeddedMessageElementsButton,
) {
    Button(
        onClick = {
            val url = button.action?.data
            IterableApi.getInstance().embeddedManager.handleEmbeddedClick(message, button.id, url)
            IterableApi.getInstance().trackEmbeddedClick(message, button.id, url)
        },
        modifier =
            Modifier
                .fillMaxWidth()
                .height(44.dp),
        colors =
            ButtonDefaults.buttonColors(
                containerColor = NfhsWhite,
                contentColor = NfhsNavyDeep,
            ),
        shape = RoundedCornerShape(6.dp),
    ) {
        Text(
            text = button.title.orEmpty().uppercase(),
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.sp,
            style = MaterialTheme.typography.labelLarge,
        )
    }
}

@Composable
private fun EmbeddedTileCard(message: IterableEmbeddedMessage) {
    val elements = message.elements
    TrackImpression(message)

    Column(
        modifier =
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(8.dp))
                .border(1.dp, NfhsCardBorder, RoundedCornerShape(8.dp))
                .background(NfhsNavyCard),
    ) {
        Box(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .height(140.dp),
        ) {
            val media = elements?.mediaURL
            if (!media.isNullOrBlank()) {
                AsyncImage(
                    model = media,
                    contentDescription = null,
                    modifier = Modifier.matchParentSize(),
                    contentScale = ContentScale.Crop,
                )
            } else {
                Box(
                    modifier =
                        Modifier
                            .matchParentSize()
                            .background(
                                Brush.verticalGradient(
                                    listOf(NfhsNavyCard, NfhsNavyDeep),
                                ),
                            ),
                )
            }
            Box(
                modifier =
                    Modifier
                        .matchParentSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(Color.Transparent, NfhsNavyDeep.copy(alpha = 0.85f)),
                                startY = 60f,
                            ),
                        ),
            )
        }

        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp)) {
            elements?.title?.takeIf { it.isNotBlank() }?.let { title ->
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = NfhsTextPrimary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            elements?.body?.takeIf { it.isNotBlank() }?.let { body ->
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = body,
                    style = MaterialTheme.typography.bodyMedium,
                    color = NfhsTextSecondary,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            val buttons = elements?.buttons.orEmpty()
            if (buttons.isNotEmpty()) {
                Spacer(modifier = Modifier.height(14.dp))
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    buttons.forEach { btn ->
                        EmbeddedButton(message = message, button = btn)
                    }
                }
            }
        }
    }
}

@Composable
private fun EmbeddedButton(
    message: IterableEmbeddedMessage,
    button: EmbeddedMessageElementsButton,
    compact: Boolean = false,
) {
    Button(
        onClick = {
            val url = button.action?.data
            IterableApi.getInstance().embeddedManager.handleEmbeddedClick(message, button.id, url)
            IterableApi.getInstance().trackEmbeddedClick(message, button.id, url)
        },
        modifier =
            Modifier
                .fillMaxWidth()
                .height(if (compact) 36.dp else 44.dp),
        colors =
            ButtonDefaults.buttonColors(
                containerColor = NfhsBlue,
                contentColor = NfhsWhite,
            ),
        shape = RoundedCornerShape(6.dp),
    ) {
        Text(
            text = button.title.orEmpty().uppercase(),
            fontWeight = FontWeight.Bold,
            letterSpacing = if (compact) 0.5.sp else 1.sp,
            style = if (compact) MaterialTheme.typography.labelLarge else MaterialTheme.typography.titleSmall,
        )
    }
}

@Composable
private fun TrackImpression(message: IterableEmbeddedMessage) {
    DisposableEffect(message.metadata.messageId) {
        val session = IterableApi.getInstance().embeddedManager.getEmbeddedSessionManager()
        session.startImpression(message.metadata.messageId, message.metadata.placementId)
        onDispose { session.pauseImpression(message.metadata.messageId) }
    }
}
