package com.appboy.sample.activity.compose.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.appboy.sample.activity.compose.SampleScreenHorizontalPadding
import com.braze.jetpackcompose.banners.Banner

private const val BANNER_PLACEMENT_ID = "sdk-test-1"

/** Shows the Banner for the [BANNER_PLACEMENT_ID] placement with the [Banner] composable. */
@Composable
fun BannersScreen() {
    BannerPlacementPreview(placementId = BANNER_PLACEMENT_ID)
}

/**
 * Shows the placement ID, then the Banner for that placement. The Banner area stays empty until the
 * user is eligible for a Banner in [placementId].
 *
 * @param placementId The Banner placement to show.
 */
@Composable
internal fun BannerPlacementPreview(placementId: String) {
    Column(
        modifier =
            Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = SampleScreenHorizontalPadding),
    ) {
        Text(
            text = "Placement: $placementId",
            modifier = Modifier.padding(vertical = 8.dp),
        )
        Banner(placementId = placementId)
    }
}
