package com.appboy.sample.activity.compose.screens

import androidx.compose.runtime.Composable

private const val JAVASCRIPT_BRIDGE_PLACEMENT_ID = "custom_html"

/** Shows the HTML Banner of the [JAVASCRIPT_BRIDGE_PLACEMENT_ID] placement, which uses the JavaScript bridge. */
@Composable
fun JavascriptBridgeScreen() {
    BannerPlacementPreview(placementId = JAVASCRIPT_BRIDGE_PLACEMENT_ID)
}
