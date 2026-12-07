package com.appboy.sample.activity.compose.screens

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.appboy.sample.DroidboyApplication
import com.appboy.sample.activity.compose.BrazeComposeActions
import com.appboy.sample.activity.compose.SampleSection
import com.appboy.sample.activity.compose.SampleTextField
import com.braze.Braze

private const val PURCHASE_CURRENCY_CODE = "USD"

@Composable
internal fun ChangeUserSection(
    application: DroidboyApplication,
    report: (String) -> Unit,
) {
    var userId by rememberSaveable { mutableStateOf("") }
    SampleSection("Change user") {
        SampleTextField(userId, "User ID") { userId = it }
        Button(onClick = {
            if (userId.isBlank()) return@Button report("Enter a user ID.")
            BrazeComposeActions.reportOutcome(report, "Changed user to ${userId.trim()}.", "Failed to change user.") {
                application.changeUserWithNewSdkAuthToken(userId.trim())
                true
            }
        }) { Text("Change user") }
    }
}

@Composable
internal fun AliasSection(
    braze: Braze,
    report: (String) -> Unit,
) {
    var alias by rememberSaveable { mutableStateOf("") }
    var label by rememberSaveable { mutableStateOf("") }
    SampleSection("User alias") {
        SampleTextField(alias, "Alias") { alias = it }
        SampleTextField(label, "Alias label") { label = it }
        Button(onClick = {
            if (alias.isBlank() || label.isBlank()) return@Button report("Enter an alias and a label.")
            BrazeComposeActions.withCurrentUser(braze, report) { user ->
                BrazeComposeActions.reportOutcome(report, "Added alias $alias.", "Failed to add alias.") {
                    user.addAlias(alias.trim(), label.trim())
                }
            }
        }) { Text("Add alias") }
    }
}

@Composable
internal fun CustomEventSection(
    braze: Braze,
    report: (String) -> Unit,
) {
    var eventName by rememberSaveable { mutableStateOf("") }
    SampleSection("Custom event") {
        SampleTextField(eventName, "Event name") { eventName = it }
        Button(onClick = {
            if (eventName.isBlank()) return@Button report("Enter an event name.")
            BrazeComposeActions.reportOutcome(report, "Logged custom event ${eventName.trim()}.", "Failed to log custom event.") {
                braze.logCustomEvent(eventName.trim())
                true
            }
        }) { Text("Log custom event") }
    }
}

@Composable
internal fun PurchaseSection(
    braze: Braze,
    report: (String) -> Unit,
) {
    var productId by rememberSaveable { mutableStateOf("") }
    var price by rememberSaveable { mutableStateOf("9.99") }
    SampleSection("Purchase ($PURCHASE_CURRENCY_CODE)") {
        SampleTextField(productId, "Product ID") { productId = it }
        SampleTextField(price, "Price") { price = it }
        Button(onClick = {
            val parsedPrice = parsePurchasePrice(price)
            if (productId.isBlank() || parsedPrice == null) return@Button report("Enter a product ID and a valid price.")
            BrazeComposeActions.reportOutcome(report, "Logged purchase ${productId.trim()}.", "Failed to log purchase.") {
                braze.logPurchase(productId.trim(), PURCHASE_CURRENCY_CODE, parsedPrice)
                true
            }
        }) { Text("Log purchase") }
    }
}

@Composable
internal fun StandardAttributesSection(
    braze: Braze,
    report: (String) -> Unit,
) {
    var firstName by rememberSaveable { mutableStateOf("") }
    var lastName by rememberSaveable { mutableStateOf("") }
    var email by rememberSaveable { mutableStateOf("") }
    SampleSection("Standard attributes") {
        SampleTextField(firstName, "First name") { firstName = it }
        SampleTextField(lastName, "Last name") { lastName = it }
        SampleTextField(email, "Email") { email = it }
        Button(onClick = {
            val attributes = StandardAttributesInput(firstName, lastName, email)
            if (attributes.isEmpty()) return@Button report("Enter at least one attribute.")
            BrazeComposeActions.withCurrentUser(braze, report) { user ->
                BrazeComposeActions.reportOutcome(report, "Set standard attributes.", "Failed to set standard attributes.") {
                    attributes.applyTo(user)
                }
            }
        }) { Text("Set standard attributes") }
    }
}

@Composable
internal fun CustomAttributeSection(
    braze: Braze,
    report: (String) -> Unit,
) {
    var key by rememberSaveable { mutableStateOf("") }
    var type by rememberSaveable { mutableStateOf(CustomAttributeType.STRING) }
    var rawValue by rememberSaveable { mutableStateOf("") }
    SampleSection("Custom attribute") {
        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            CustomAttributeType.entries.forEach { option ->
                FilterChip(selected = option == type, onClick = { type = option }, label = { Text(option.label) })
            }
        }
        SampleTextField(key, "Attribute key") { key = it }
        SampleTextField(rawValue, "Value (${type.inputHint})") { rawValue = it }
        Button(onClick = {
            val value = parseCustomAttributeValue(type, rawValue)
            if (key.isBlank() || value == null) return@Button report("Enter a key and a valid ${type.label} value.")
            BrazeComposeActions.withCurrentUser(braze, report) { user ->
                BrazeComposeActions.reportOutcome(report, "Set ${type.label} attribute ${key.trim()}.", "Failed to set attribute.") {
                    value.applyTo(user, key.trim())
                }
            }
        }) { Text("Set custom attribute") }
    }
}

@Composable
internal fun DataFlushSection(
    braze: Braze,
    report: (String) -> Unit,
) {
    SampleSection("Data flush") {
        Button(onClick = {
            BrazeComposeActions.reportOutcome(report, "Requested data flush.", "Failed to request data flush.") {
                braze.requestImmediateDataFlush()
                true
            }
        }) { Text("Request immediate data flush") }
    }
}
