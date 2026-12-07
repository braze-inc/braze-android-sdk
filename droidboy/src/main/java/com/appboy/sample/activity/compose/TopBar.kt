package com.appboy.sample.activity.compose

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.vectorResource
import com.appboy.sample.DroidboyApplication
import com.appboy.sample.R
import com.braze.enums.BrazeDateFormat
import com.braze.support.formatDate
import java.util.Date

private const val OPEN_DRAWER_DESCRIPTION = "Open navigation drawer"

/**
 * Top app bar of a sample screen, with a button that opens the navigation drawer and an overflow menu
 * that can switch to a random user ID.
 *
 * @param title The screen title.
 * @param openDrawer Called when the navigation button is tapped.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun TopBar(
    title: String,
    openDrawer: () -> Unit,
) {
    TopAppBar(
        windowInsets = WindowInsets(0),
        title = { Text(text = title) },
        navigationIcon = {
            IconButton(onClick = openDrawer) {
                Icon(ImageVector.vectorResource(R.drawable.ic_menu), contentDescription = OPEN_DRAWER_DESCRIPTION)
            }
        },
        colors =
            TopAppBarDefaults.topAppBarColors(
                containerColor = MaterialTheme.colorScheme.primaryContainer,
                titleContentColor = MaterialTheme.colorScheme.primary,
            ),
        actions = { ChangeUserOverflowMenu() },
    )
}

@Composable
private fun ChangeUserOverflowMenu() {
    var isExpanded by remember { mutableStateOf(false) }
    val application = LocalContext.current.applicationContext as DroidboyApplication
    val report = rememberSnackbarReport()

    Box {
        IconButton(onClick = { isExpanded = true }) {
            Icon(ImageVector.vectorResource(R.drawable.ic_more_vert), contentDescription = "More options")
        }
        DropdownMenu(expanded = isExpanded, onDismissRequest = { isExpanded = false }) {
            DropdownMenuItem(
                text = { Text("Change to random user ID") },
                onClick = {
                    isExpanded = false
                    val newUserId = "droidboy-${Date().formatDate(BrazeDateFormat.SHORT)}-${(1000..9999).random()}"
                    application.changeUserWithNewSdkAuthToken(newUserId)
                    report("Changed user to $newUserId.")
                },
            )
        }
    }
}
