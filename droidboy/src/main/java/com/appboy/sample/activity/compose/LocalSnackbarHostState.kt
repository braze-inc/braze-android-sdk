package com.appboy.sample.activity.compose

import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.staticCompositionLocalOf
import kotlinx.coroutines.launch

/**
 * The [SnackbarHostState] of the sample activity's `Scaffold`. Screens read it to report results
 * without taking it as a parameter. It is provided by `ComposeActivity`; reading it elsewhere fails fast.
 */
val LocalSnackbarHostState =
    staticCompositionLocalOf<SnackbarHostState> {
        error("No SnackbarHostState provided. Wrap the screen in CompositionLocalProvider(LocalSnackbarHostState provides ...).")
    }

/**
 * Standard way for sample screens to report the outcome of an action.
 *
 * @return A function that shows its message in the [LocalSnackbarHostState] snackbar. A new message
 * replaces the one currently shown.
 */
@Composable
fun rememberSnackbarReport(): (String) -> Unit {
    val scope = rememberCoroutineScope()
    val snackbarHostState = LocalSnackbarHostState.current
    return remember(scope, snackbarHostState) {
        val report: (String) -> Unit = { message ->
            scope.launch {
                snackbarHostState.currentSnackbarData?.dismiss()
                snackbarHostState.showSnackbar(message)
            }
        }
        report
    }
}
