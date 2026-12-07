package com.appboy.sample.activity

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.navigation.NavController
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.appboy.sample.activity.compose.DrawerScreen
import com.appboy.sample.activity.compose.DrawerScreens
import com.appboy.sample.activity.compose.DrawerSheetContent
import com.appboy.sample.activity.compose.LocalSnackbarHostState
import kotlinx.coroutines.launch

/** Hosts the Compose sample: a navigation drawer that switches between the screens in [DrawerScreens]. */
class ComposeActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        setContent {
            Surface(
                modifier = Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.systemBars),
                color = MaterialTheme.colorScheme.background,
            ) {
                DrawerNavigationContent()
            }
        }
    }
}

@Composable
private fun DrawerNavigationContent() {
    val navController = rememberNavController()
    val snackbarHostState = remember { SnackbarHostState() }
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    val currentRoute =
        navController
            .currentBackStackEntryAsState()
            .value
            ?.destination
            ?.route

    Scaffold(snackbarHost = { SnackbarHost(hostState = snackbarHostState) }) { innerPadding ->
        ModalNavigationDrawer(
            modifier = Modifier.padding(innerPadding),
            drawerState = drawerState,
            drawerContent = {
                DrawerSheetContent(drawerState, currentRoute) { screen ->
                    scope.launch { drawerState.close() }
                    navController.navigateToDrawerScreen(screen)
                }
            },
        ) {
            CompositionLocalProvider(LocalSnackbarHostState provides snackbarHostState) {
                DrawerScreensNavHost(navController) { scope.launch { drawerState.open() } }
            }
        }
    }
}

@Composable
private fun DrawerScreensNavHost(
    navController: NavHostController,
    openDrawer: () -> Unit,
) {
    NavHost(
        navController = navController,
        startDestination = DrawerScreens.startDestination.route,
    ) {
        DrawerScreens.all.forEach { screen ->
            composable(screen.route) { screen.content(openDrawer) }
        }
    }
}

private fun NavController.navigateToDrawerScreen(screen: DrawerScreen) {
    navigate(screen.route) {
        // Pop up to the start destination of the graph to avoid building up a large stack of
        // destinations on the back stack as users select items
        popUpTo(graph.findStartDestination().id) { saveState = true }
        // Avoid multiple copies of the same destination when reselecting the same item
        launchSingleTop = true
        // Restore state when reselecting a previously selected item
        restoreState = true
    }
}
