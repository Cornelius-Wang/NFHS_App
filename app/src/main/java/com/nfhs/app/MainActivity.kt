package com.nfhs.app

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Event
import androidx.compose.material.icons.outlined.Menu
import androidx.compose.material.icons.outlined.School
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.viewmodel.compose.viewModel
import com.iterable.iterableapi.IterableApi
import com.iterable.iterableapi.forceIterableInAppSync
import com.nfhs.app.embedded.EmbeddedPlacementViewModel
import com.nfhs.app.ui.account.AccountScreen
import com.nfhs.app.ui.events.EventsScreen
import com.nfhs.app.ui.schools.SchoolsScreen
import com.nfhs.app.ui.theme.NfhsBlue
import com.nfhs.app.ui.theme.NfhsNavyDeep
import com.nfhs.app.ui.theme.NfhsTextSecondary
import com.nfhs.app.ui.theme.NFHSTheme

private enum class MainTab(
    val label: String,
    val icon: ImageVector,
) {
    Events("Events", Icons.Outlined.Event),
    Schools("Schools", Icons.Outlined.School),
    More("More", Icons.Outlined.Menu),
}

class MainActivity : FragmentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        IterableApi.setContext(this)
        enableEdgeToEdge()

        setContent {
            NFHSTheme {
                NFHSApp()
            }
        }
    }

    override fun onResume() {
        super.onResume()
        val api = IterableApi.getInstance()
        if (!api.email.isNullOrBlank() || !api.userId.isNullOrBlank()) {
            forceIterableInAppSync()
            api.embeddedManager.syncMessages()
        }
    }
}

@Composable
private fun NFHSApp() {
    var tabIndex by rememberSaveable { mutableIntStateOf(MainTab.Events.ordinal) }
    val tabs = MainTab.entries.toTypedArray()

    val tilecardVm: EmbeddedPlacementViewModel =
        viewModel(
            key = "embedded_tilecard_${BuildConfig.TILECARD_EMBEDDED_PLACEMENT_ID}",
            factory = EmbeddedPlacementViewModel.factory(BuildConfig.TILECARD_EMBEDDED_PLACEMENT_ID),
        )
    val bannerVm: EmbeddedPlacementViewModel =
        viewModel(
            key = "embedded_banner_${BuildConfig.BANNER_EMBEDDED_PLACEMENT_ID}",
            factory = EmbeddedPlacementViewModel.factory(BuildConfig.BANNER_EMBEDDED_PLACEMENT_ID),
        )

    Scaffold(
        containerColor = NfhsNavyDeep,
        bottomBar = {
            NavigationBar(containerColor = NfhsNavyDeep) {
                tabs.forEachIndexed { index, tab ->
                    NavigationBarItem(
                        selected = tabIndex == index,
                        onClick = { tabIndex = index },
                        icon = {
                            Icon(
                                imageVector = tab.icon,
                                contentDescription = tab.label,
                            )
                        },
                        label = { Text(tab.label, maxLines = 1) },
                        colors =
                            NavigationBarItemDefaults.colors(
                                selectedIconColor = NfhsBlue,
                                selectedTextColor = NfhsBlue,
                                unselectedIconColor = NfhsTextSecondary,
                                unselectedTextColor = NfhsTextSecondary,
                                indicatorColor = NfhsBlue.copy(alpha = 0.15f),
                            ),
                    )
                }
            }
        },
    ) { padding ->
        val openAccount = {
            tabIndex = MainTab.More.ordinal
        }
        Box(Modifier.padding(padding)) {
            when (tabs[tabIndex]) {
                MainTab.Events ->
                    EventsScreen(
                        onOpenAccount = openAccount,
                        tilecardVm = tilecardVm,
                        bannerVm = bannerVm,
                    )
                MainTab.Schools -> SchoolsScreen(onOpenAccount = openAccount)
                MainTab.More ->
                    AccountScreen(
                        onBack = { tabIndex = MainTab.Events.ordinal },
                    )
            }
        }
    }
}
