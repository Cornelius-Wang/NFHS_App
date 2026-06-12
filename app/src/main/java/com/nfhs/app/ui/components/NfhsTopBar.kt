package com.nfhs.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.FilterList
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.nfhs.app.ui.theme.NfhsNavyDeep
import com.nfhs.app.ui.theme.NfhsTextPrimary
import com.nfhs.app.ui.theme.NfhsTextSecondary

@Composable
fun NfhsEventsTopBar(
    title: String = "Events",
    modifier: Modifier = Modifier,
) {
    Row(
        modifier =
            modifier
                .fillMaxWidth()
                .background(NfhsNavyDeep)
                .padding(horizontal = 8.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            color = NfhsTextPrimary,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.weight(1f).padding(start = 8.dp),
        )
        IconButton(onClick = { }) {
            Icon(
                imageVector = Icons.Outlined.Search,
                contentDescription = "Search",
                tint = NfhsTextSecondary,
                modifier = Modifier.size(24.dp),
            )
        }
        IconButton(onClick = { }) {
            Icon(
                imageVector = Icons.Outlined.FilterList,
                contentDescription = "Filter",
                tint = NfhsTextSecondary,
                modifier = Modifier.size(24.dp),
            )
        }
    }
}

@Composable
fun NfhsSimpleTopBar(
    title: String,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier =
            modifier
                .fillMaxWidth()
                .background(NfhsNavyDeep)
                .padding(horizontal = 8.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = "←",
            style = MaterialTheme.typography.titleLarge,
            color = NfhsTextPrimary,
            modifier =
                Modifier
                    .clickable(onClick = onBack)
                    .padding(end = 8.dp)
                    .padding(8.dp),
        )
        Box(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = NfhsTextPrimary,
                fontWeight = FontWeight.Bold,
            )
        }
    }
}
