package com.appboy.sample.activity.compose.screens

import com.appboy.sample.channelevents.ChannelEventRowMapper
import com.braze.events.FeatureFlagsCacheSnapshot
import com.braze.events.FeatureFlagsEvent
import com.braze.models.FeatureFlag

/**
 * Feature Flags shown by [FeatureFlagsScreen].
 *
 * Snapshot events replace [featureFlags]. Impression and error events leave the list unchanged.
 *
 * @property featureFlags Flags from the latest cache snapshot.
 * @property status Latest subscription status, safe to show on the sample screen.
 */
internal data class FeatureFlagsScreenState(
    val featureFlags: List<FeatureFlag> = emptyList(),
    val status: String = "Subscribing to Feature Flags",
) {
    /**
     * Returns the state after applying one [FeatureFlagsEvent].
     *
     * Count and error labels come from [ChannelEventRowMapper]. This screen only chooses the sentence.
     */
    fun onEvent(event: FeatureFlagsEvent): FeatureFlagsScreenState {
        val row = ChannelEventRowMapper.from(event, timestampMillis = 0L)
        return when (event) {
            is FeatureFlagsEvent.CacheReplay -> withSnapshot("Cache replay", event.cacheSnapshot, row.summary)
            is FeatureFlagsEvent.CacheLoad -> withSnapshot("Cache load", event.cacheSnapshot, row.summary)
            is FeatureFlagsEvent.DataUpdated -> withSnapshot("Updated ${row.reason}", event.cacheSnapshot, row.summary)
            is FeatureFlagsEvent.ImpressionEvent -> copy(status = "Impression ${row.action} ${row.id}")
            is FeatureFlagsEvent.ErrorEvent -> copy(status = "Error ${row.reason} ${row.retryState}")
        }
    }

    private fun withSnapshot(
        label: String,
        snapshot: FeatureFlagsCacheSnapshot,
        countLabel: String,
    ): FeatureFlagsScreenState =
        copy(
            featureFlags = snapshot.featureFlags,
            status = "$label: $countLabel, lastSyncAt ${snapshot.lastSyncAt}",
        )
}
