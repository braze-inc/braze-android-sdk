package com.appboy.sample.activity.compose.screens

import android.Manifest
import android.content.Context
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.app.NotificationManagerCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import com.appboy.sample.activity.compose.SampleScreenHorizontalPadding
import com.appboy.sample.activity.compose.SampleSection
import com.braze.Braze
import com.braze.events.BrazePushEvent
import com.braze.events.IEventSubscriber
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/**
 * Shows whether this device has a registered push token and lists recent push
 * events from [com.braze.IBraze.subscribeToPushNotificationEvents].
 */
@Composable
fun PushNotificationsScreen() {
    val appContext = LocalContext.current.applicationContext
    var registrationStatus by remember { mutableStateOf(readPushRegistrationStatus(appContext)) }
    var recentEvents by remember { mutableStateOf(emptyList<PushEventRow>()) }

    val refreshRegistrationStatus = { registrationStatus = readPushRegistrationStatus(appContext) }
    val permissionLauncher =
        rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {
            refreshRegistrationStatus()
        }

    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { refreshRegistrationStatus() }
    PushEventSubscriptionEffect(appContext) { row -> recentEvents = prependPushEvent(recentEvents, row) }

    Column(
        modifier =
            Modifier
                .fillMaxSize()
                .padding(horizontal = SampleScreenHorizontalPadding),
    ) {
        Text(
            text =
                "Registration status refreshes when this screen resumes. " +
                    "Push events received, opened, or deleted while it is open are listed below.",
            modifier = Modifier.padding(vertical = 8.dp),
        )
        val requestPermission: (() -> Unit)? =
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !registrationStatus.notificationsEnabled) {
                { permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS) }
            } else {
                null
            }
        SampleSection("Registration status") { PushRegistrationStatusContent(registrationStatus, requestPermission) }
        SampleSection("Recent push events") { PushEventList(recentEvents) }
    }
}

private fun readPushRegistrationStatus(appContext: Context): PushRegistrationStatus =
    pushRegistrationStatus(
        notificationsEnabled = NotificationManagerCompat.from(appContext).areNotificationsEnabled(),
        registeredPushToken = Braze.getInstance(appContext).registeredPushToken,
    )

/** Subscribes to Braze push events while composed and calls [onPushEvent] on the main thread. */
@Composable
private fun PushEventSubscriptionEffect(
    appContext: Context,
    onPushEvent: (PushEventRow) -> Unit,
) {
    val uiScope = rememberCoroutineScope()
    val currentOnPushEvent by rememberUpdatedState(onPushEvent)
    DisposableEffect(appContext) {
        val braze = Braze.getInstance(appContext)
        val subscriber = pushEventSubscriber(uiScope) { row -> currentOnPushEvent(row) }
        braze.subscribeToPushNotificationEvents(subscriber)
        onDispose { braze.removeSingleSubscription(subscriber, BrazePushEvent::class.java) }
    }
}

private fun pushEventSubscriber(
    uiScope: CoroutineScope,
    onPushEvent: (PushEventRow) -> Unit,
): IEventSubscriber<BrazePushEvent> =
    IEventSubscriber { event ->
        val payload = event.notificationPayload
        val row =
            pushEventRow(
                eventType = event.eventType,
                title = payload.titleText,
                body = payload.contentText,
                deeplink = payload.deeplink,
            )
        uiScope.launch(Dispatchers.Main.immediate) { onPushEvent(row) }
    }

/**
 * Shows the notification permission and push token status, then the permission request button.
 *
 * @param onRequestPermission Requests the notification permission. Null hides the request button.
 */
@Composable
private fun PushRegistrationStatusContent(
    status: PushRegistrationStatus,
    onRequestPermission: (() -> Unit)?,
) {
    Text(text = status.notificationPermissionLabel)
    Text(text = status.tokenStatusLabel)
    status.registeredPushToken?.let { token ->
        SelectionContainer { Text(text = token) }
    }
    if (onRequestPermission != null) {
        Button(onClick = onRequestPermission) {
            Text("Request notification permission")
        }
    }
}

@Composable
private fun PushEventList(events: List<PushEventRow>) {
    if (events.isEmpty()) {
        Text(text = "No push events yet.")
        return
    }
    LazyColumn(modifier = Modifier.fillMaxWidth()) {
        items(items = events) { row -> PushEventRowItem(row) }
    }
}

@Composable
private fun PushEventRowItem(row: PushEventRow) {
    Column(modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
        Text(text = row.eventType)
        Text(text = row.title)
        Text(text = row.body)
        row.deeplink?.let { deeplink ->
            Text(text = deeplink)
        }
    }
    HorizontalDivider()
}
