package com.appboy.sample.activity.compose.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import com.appboy.sample.activity.compose.SampleScreenHorizontalPadding
import com.braze.Braze
import com.braze.featureFlagsEventsFlow
import com.braze.models.FeatureFlag
import com.braze.support.getPrettyPrintedString

/**
 * Lists Feature Flags from the event stream and refreshes them on demand.
 *
 * Subscribes with [com.braze.featureFlagsEventsFlow] while the screen is at least started. Each new
 * subscription starts with a cache replay, so the list is current after returning to the app.
 * [com.braze.IBraze.refreshFeatureFlags] runs when Refresh is tapped.
 */
@Composable
fun FeatureFlagsScreen() {
    val context = LocalContext.current
    var screenState by remember { mutableStateOf(FeatureFlagsScreenState()) }

    val lifecycleOwner = LocalLifecycleOwner.current
    LaunchedEffect(context, lifecycleOwner) {
        lifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
            Braze.getInstance(context).featureFlagsEventsFlow().collect { event ->
                screenState = screenState.onEvent(event)
            }
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        Button(
            onClick = { Braze.getInstance(context).refreshFeatureFlags() },
            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
        ) {
            Text("Refresh Feature Flags")
        }
        Text(
            text = screenState.status,
            modifier = Modifier.padding(horizontal = SampleScreenHorizontalPadding, vertical = 8.dp),
        )
        if (screenState.featureFlags.isEmpty()) {
            Text(
                text = "No Feature Flags in cache.",
                modifier = Modifier.padding(horizontal = SampleScreenHorizontalPadding, vertical = 8.dp),
            )
        } else {
            LazyColumn(modifier = Modifier.weight(1f)) {
                items(items = screenState.featureFlags) { flag ->
                    FeatureFlagRow(flag)
                }
            }
        }
    }
}

@Composable
private fun FeatureFlagRow(flag: FeatureFlag) {
    val propertyCount = flag.properties.length()
    val enabledLabel = if (flag.enabled) "ON" else "OFF"
    Column(
        modifier =
            Modifier
                .fillMaxWidth()
                .padding(horizontal = SampleScreenHorizontalPadding, vertical = 8.dp),
    ) {
        Text(text = flag.id, style = MaterialTheme.typography.titleMedium)
        Text(text = "$enabledLabel · $propertyCount properties")
        if (propertyCount > 0) {
            Text(
                text = flag.properties.getPrettyPrintedString(),
                style = MaterialTheme.typography.bodySmall,
            )
        }
    }
    HorizontalDivider()
}
