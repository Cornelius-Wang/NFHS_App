package com.nfhs.app.ui.common

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.nfhs.app.ui.components.NfhsSimpleTopBar
import com.nfhs.app.ui.theme.NfhsNavyDeep
import com.nfhs.app.ui.theme.NfhsTextPrimary
import com.nfhs.app.ui.theme.NfhsTextSecondary

@Composable
fun PlaceholderScreen(
    title: String,
    body: String,
    onOpenAccount: () -> Unit,
) {
    Column(
        modifier =
            Modifier
                .fillMaxSize()
                .background(NfhsNavyDeep),
    ) {
        NfhsSimpleTopBar(title = title, onBack = onOpenAccount)
        Column(modifier = Modifier.padding(20.dp)) {
            Text(
                text = body,
                style = MaterialTheme.typography.bodyLarge,
                color = NfhsTextSecondary,
            )
        }
    }
}
