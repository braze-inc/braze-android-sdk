package com.appboy.sample.activity.compose

import androidx.compose.runtime.Composable
import com.appboy.sample.activity.compose.screens.BannersScreen
import com.appboy.sample.activity.compose.screens.ContentCardsScreen
import com.appboy.sample.activity.compose.screens.CoreApiScreen
import com.appboy.sample.activity.compose.screens.FeatureFlagsScreen
import com.appboy.sample.activity.compose.screens.JavascriptBridgeScreen
import com.appboy.sample.activity.compose.screens.PushNotificationsScreen

/**
 * A sample screen reachable from the navigation drawer.
 *
 * @property title The label shown in the drawer and used to identify the screen.
 * @property route The unique navigation route of the screen.
 * @property content Renders the screen. Receives a callback that opens the navigation drawer.
 */
data class DrawerScreen(
    val title: String,
    val route: String,
    val content: @Composable (openDrawer: () -> Unit) -> Unit,
)

/**
 * Registry of the screens reachable from the navigation drawer. The drawer and the navigation graph
 * are both built from [all], so adding a screen takes one [drawerScreen] entry in that list. The title
 * is declared once and used by both the drawer item and the screen's top bar.
 */
object DrawerScreens {
    /** Every registered screen, in drawer order. */
    val all: List<DrawerScreen> =
        listOf(
            drawerScreen("Content Cards", "contentcards") { ContentCardsScreen() },
            drawerScreen("Core API", "coreapi") { CoreApiScreen() },
            drawerScreen("Banners", "banners") { BannersScreen() },
            drawerScreen("Push Notifications", "push") { PushNotificationsScreen() },
            drawerScreen("JavaScript Bridge", "javascriptbridge") { JavascriptBridgeScreen() },
            drawerScreen("Feature Flags", "featureflags") { FeatureFlagsScreen() },
        )

    /** The screen shown on launch: the first entry of [all]. */
    val startDestination: DrawerScreen = all.first()

    private fun drawerScreen(
        title: String,
        route: String,
        screenBody: @Composable () -> Unit,
    ): DrawerScreen =
        DrawerScreen(title, route) { openDrawer ->
            ScreenScaffold(title = title, openDrawer = openDrawer, content = screenBody)
        }
}
