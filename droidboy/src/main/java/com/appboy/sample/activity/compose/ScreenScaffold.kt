package com.appboy.sample.activity.compose

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

/** Horizontal padding of the body of a sample screen. */
internal val SampleScreenHorizontalPadding = 16.dp

/**
 * The layout shared by every sample screen: a top bar that opens the navigation drawer, then [content].
 *
 * @param title The screen title shown in the top bar.
 * @param openDrawer Called when the navigation button is tapped.
 * @param content The body of the screen, laid out below the top bar.
 */
@Composable
internal fun ScreenScaffold(
    title: String,
    openDrawer: () -> Unit,
    content: @Composable () -> Unit,
) {
    Column(modifier = Modifier.fillMaxSize()) {
        TopBar(title = title, openDrawer = openDrawer)
        content()
    }
}
