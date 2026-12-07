package com.appboy.sample.activity.compose.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import com.appboy.sample.DroidboyApplication
import com.appboy.sample.activity.compose.SampleScreenHorizontalPadding
import com.appboy.sample.activity.compose.rememberSnackbarReport
import com.braze.Braze

/**
 * Demonstrates the core Braze SDK calls integrators use first: changing the user, adding an alias,
 * logging custom events and purchases, setting attributes, and flushing data. Every action reports
 * its outcome in a snackbar.
 */
@Composable
fun CoreApiScreen() {
    val report = rememberSnackbarReport()
    val application = LocalContext.current.applicationContext as DroidboyApplication
    val braze = Braze.getInstance(application)

    Column(
        modifier =
            Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = SampleScreenHorizontalPadding),
    ) {
        ChangeUserSection(application, report)
        AliasSection(braze, report)
        CustomEventSection(braze, report)
        PurchaseSection(braze, report)
        StandardAttributesSection(braze, report)
        CustomAttributeSection(braze, report)
        DataFlushSection(braze, report)
    }
}
