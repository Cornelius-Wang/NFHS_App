package com.nfhs.app.ui.schools

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nfhs.app.ui.components.NfhsSimpleTopBar
import com.nfhs.app.ui.theme.NfhsBlue
import com.nfhs.app.ui.theme.NfhsCardBorder
import com.nfhs.app.ui.theme.NfhsHeroMaroon
import com.nfhs.app.ui.theme.NfhsHeroRed
import com.nfhs.app.ui.theme.NfhsNavyCard
import com.nfhs.app.ui.theme.NfhsNavyDeep
import com.nfhs.app.ui.theme.NfhsTextPrimary
import com.nfhs.app.ui.theme.NfhsTextSecondary
import com.nfhs.app.ui.theme.NfhsWhite

@Composable
fun SchoolsScreen(onOpenAccount: () -> Unit) {
    Column(modifier = Modifier.fillMaxSize().background(NfhsNavyDeep)) {
        NfhsSimpleTopBar(title = "Fremont", onBack = { })

        Column(
            modifier =
                Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(bottom = 24.dp),
        ) {
            SchoolHero()

            SubscriptionPanel(onSubscribe = onOpenAccount)

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = "LIVE NOW",
                style = MaterialTheme.typography.labelLarge,
                color = NfhsTextSecondary,
                letterSpacing = 1.5.sp,
                modifier = Modifier.padding(horizontal = 16.dp),
            )
            Spacer(modifier = Modifier.height(10.dp))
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

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "UPCOMING",
                style = MaterialTheme.typography.labelLarge,
                color = NfhsTextSecondary,
                letterSpacing = 1.5.sp,
                modifier = Modifier.padding(horizontal = 16.dp),
            )
            Spacer(modifier = Modifier.height(10.dp))
            Column(
                modifier =
                    Modifier
                        .padding(horizontal = 16.dp)
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .border(1.dp, NfhsCardBorder, RoundedCornerShape(8.dp))
                        .background(NfhsNavyCard)
                        .padding(16.dp),
            ) {
                Text(
                    text = "Varsity Field Hockey",
                    style = MaterialTheme.typography.titleSmall,
                    color = NfhsTextPrimary,
                    fontWeight = FontWeight.SemiBold,
                )
            }
        }
    }
}

@Composable
private fun SchoolHero() {
    Box(
        modifier =
            Modifier
                .fillMaxWidth()
                .height(220.dp)
                .background(
                    Brush.verticalGradient(
                        listOf(NfhsHeroRed, NfhsHeroMaroon, NfhsNavyDeep),
                    ),
                ),
        contentAlignment = Alignment.Center,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                modifier =
                    Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(NfhsWhite.copy(alpha = 0.15f))
                        .padding(horizontal = 20.dp, vertical = 12.dp),
            ) {
                Text(
                    text = "F",
                    style = MaterialTheme.typography.displaySmall,
                    color = NfhsWhite,
                    fontWeight = FontWeight.Bold,
                )
            }
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "Fremont High School",
                style = MaterialTheme.typography.headlineMedium,
                color = NfhsWhite,
                fontWeight = FontWeight.Bold,
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Sunnyvale, CA",
                style = MaterialTheme.typography.bodyLarge,
                color = NfhsTextSecondary,
            )
        }
    }
}

@Composable
private fun SubscriptionPanel(onSubscribe: () -> Unit) {
    Column(
        modifier =
            Modifier
                .fillMaxWidth()
                .background(NfhsNavyCard)
                .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text =
                "Subscribe for access to watch this schools live and upcoming events.",
            style = MaterialTheme.typography.bodyMedium,
            color = NfhsTextSecondary,
            textAlign = TextAlign.Center,
            lineHeight = 22.sp,
        )
        Spacer(modifier = Modifier.height(16.dp))
        Button(
            onClick = onSubscribe,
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
            Text("SUBSCRIBE NOW!", letterSpacing = 1.sp, fontWeight = FontWeight.Bold)
        }
    }
}
