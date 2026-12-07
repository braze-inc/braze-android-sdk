package com.appboy.sample.activity.compose.screens

import com.braze.BrazeUser
import com.braze.enums.BrazeDateFormat
import java.math.BigDecimal
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone

private const val MILLIS_PER_SECOND = 1000L

/** The custom attribute types the Core API screen can set. */
internal enum class CustomAttributeType(
    val label: String,
    val inputHint: String,
) {
    STRING("String", "Any text"),
    NUMBER("Number", "42 or 3.5"),
    BOOLEAN("Boolean", "true or false"),
    DATE("Date", "${BrazeDateFormat.SHORT.format} (UTC)"),
    ARRAY("Array", "Comma-separated values"),
}

/** A custom attribute value parsed from user input, ready to send to Braze. */
internal sealed interface CustomAttributeValue {
    data class Text(
        val value: String,
    ) : CustomAttributeValue

    data class WholeNumber(
        val value: Long,
    ) : CustomAttributeValue

    data class DecimalNumber(
        val value: Double,
    ) : CustomAttributeValue

    data class Flag(
        val value: Boolean,
    ) : CustomAttributeValue

    data class Timestamp(
        val secondsFromEpoch: Long,
    ) : CustomAttributeValue

    data class TextArray(
        val values: List<String>,
    ) : CustomAttributeValue
}

/** The standard user attributes the Core API screen can set. Blank fields are not set. */
internal data class StandardAttributesInput(
    val firstName: String,
    val lastName: String,
    val email: String,
) {
    fun isEmpty(): Boolean = listOf(firstName, lastName, email).all { it.isBlank() }

    /**
     * Sets every non-blank field on [user].
     *
     * @return whether the SDK accepted all of them.
     */
    fun applyTo(user: BrazeUser): Boolean =
        listOf(
            firstName.isBlank() || user.setFirstName(firstName.trim()),
            lastName.isBlank() || user.setLastName(lastName.trim()),
            email.isBlank() || user.setEmail(email.trim()),
        ).all { it }
}

internal fun parseCustomAttributeValue(
    type: CustomAttributeType,
    rawValue: String,
): CustomAttributeValue? {
    val trimmed = rawValue.trim()
    if (trimmed.isEmpty()) return null
    return when (type) {
        CustomAttributeType.STRING -> CustomAttributeValue.Text(rawValue)
        CustomAttributeType.NUMBER -> parseNumber(trimmed)
        CustomAttributeType.BOOLEAN -> parseBoolean(trimmed)
        CustomAttributeType.DATE -> parseUtcDate(trimmed)
        CustomAttributeType.ARRAY -> parseTextArray(trimmed)
    }
}

internal fun parsePurchasePrice(rawPrice: String): BigDecimal? = rawPrice.trim().toBigDecimalOrNull()

/**
 * Sets this value as the custom attribute [key] on [user].
 *
 * @return whether the SDK accepted the attribute.
 */
internal fun CustomAttributeValue.applyTo(
    user: BrazeUser,
    key: String,
): Boolean =
    when (this) {
        is CustomAttributeValue.Text -> user.setCustomUserAttribute(key, value)
        is CustomAttributeValue.WholeNumber -> user.setCustomUserAttribute(key, value)
        is CustomAttributeValue.DecimalNumber -> user.setCustomUserAttribute(key, value)
        is CustomAttributeValue.Flag -> user.setCustomUserAttribute(key, value)
        is CustomAttributeValue.Timestamp -> user.setCustomUserAttributeToSecondsFromEpoch(key, secondsFromEpoch)
        is CustomAttributeValue.TextArray -> user.setCustomAttributeArray(key, Array<String?>(values.size) { values[it] })
    }

private fun parseNumber(trimmed: String): CustomAttributeValue? {
    trimmed.toLongOrNull()?.let { return CustomAttributeValue.WholeNumber(it) }
    val decimal = trimmed.toDoubleOrNull()?.takeIf { it.isFinite() } ?: return null
    return CustomAttributeValue.DecimalNumber(decimal)
}

private fun parseBoolean(trimmed: String): CustomAttributeValue? =
    when (trimmed.lowercase(Locale.US)) {
        "true" -> CustomAttributeValue.Flag(true)
        "false" -> CustomAttributeValue.Flag(false)
        else -> null
    }

private fun parseUtcDate(trimmed: String): CustomAttributeValue? {
    val format =
        SimpleDateFormat(BrazeDateFormat.SHORT.format, Locale.US).apply {
            timeZone = TimeZone.getTimeZone("UTC")
            isLenient = false
        }
    val date = runCatching { format.parse(trimmed) }.getOrNull() ?: return null
    // SimpleDateFormat accepts partial matches such as "2024-1-2"; only an exact round trip is valid.
    if (format.format(date) != trimmed) return null
    return CustomAttributeValue.Timestamp(date.time / MILLIS_PER_SECOND)
}

private fun parseTextArray(trimmed: String): CustomAttributeValue? {
    val values = trimmed.split(",").map { it.trim() }.filter { it.isNotEmpty() }
    return values.takeIf { it.isNotEmpty() }?.let { CustomAttributeValue.TextArray(it) }
}
