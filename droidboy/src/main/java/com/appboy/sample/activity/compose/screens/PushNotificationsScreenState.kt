package com.appboy.sample.activity.compose.screens

import com.braze.enums.BrazePushEventType

internal const val MAX_RECENT_PUSH_EVENTS = 20

internal data class PushRegistrationStatus(
    val notificationsEnabled: Boolean,
    val notificationPermissionLabel: String,
    val tokenStatusLabel: String,
    val registeredPushToken: String?,
)

internal data class PushEventRow(
    val eventType: String,
    val title: String,
    val body: String,
    val deeplink: String?,
)

internal fun pushRegistrationStatus(
    notificationsEnabled: Boolean,
    registeredPushToken: String?,
): PushRegistrationStatus {
    val token = registeredPushToken?.takeIf { it.isNotBlank() }
    val permissionLabel = if (notificationsEnabled) "Notifications enabled" else "Notifications disabled"
    val tokenLabel = if (token == null) "No push token registered" else "Push token registered"
    return PushRegistrationStatus(
        notificationsEnabled = notificationsEnabled,
        notificationPermissionLabel = permissionLabel,
        tokenStatusLabel = tokenLabel,
        registeredPushToken = token,
    )
}

internal fun pushEventRow(
    eventType: BrazePushEventType,
    title: String?,
    body: String?,
    deeplink: String?,
): PushEventRow =
    PushEventRow(
        eventType = eventType.name,
        title = title?.takeIf { it.isNotBlank() } ?: "(no title)",
        body = body?.takeIf { it.isNotBlank() } ?: "(no body)",
        deeplink = deeplink?.takeIf { it.isNotBlank() },
    )

internal fun prependPushEvent(
    existing: List<PushEventRow>,
    row: PushEventRow,
): List<PushEventRow> = (listOf(row) + existing).take(MAX_RECENT_PUSH_EVENTS)
