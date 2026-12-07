package com.appboy.sample.activity.compose

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.DrawerState
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * The content of the navigation drawer: one item per screen in [DrawerScreens.all]. Back navigation
 * closes the drawer, with predictive back.
 *
 * @param drawerState The state of the drawer that hosts this content.
 * @param currentRoute The route of the visible screen, whose item is highlighted. Null highlights none.
 * @param onScreenSelected Called with the screen whose item was tapped.
 */
@Composable
internal fun DrawerSheetContent(
    drawerState: DrawerState,
    currentRoute: String?,
    onScreenSelected: (DrawerScreen) -> Unit,
) {
    ModalDrawerSheet(drawerState) {
        Text(
            "Droidboy",
            fontSize = 24.sp,
            modifier =
                Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.primary)
                    .padding(16.dp),
        )
        DrawerScreens.all.forEach { screen ->
            HorizontalDivider()
            NavigationDrawerItem(
                label = { Text(text = screen.title) },
                shape = MaterialTheme.shapes.extraSmall,
                selected = currentRoute == screen.route,
                onClick = { onScreenSelected(screen) },
            )
        }
    }
}
