package com.appboy.sample.activity.compose

import com.braze.Braze
import com.braze.BrazeUser
import com.braze.events.IValueCallback

private const val CURRENT_USER_UNAVAILABLE_MESSAGE = "Failed to get the current user."

/** Shared Braze SDK actions for the Compose sample screens. */
internal object BrazeComposeActions {
    /**
     * Standard way for Compose screens to access the current [BrazeUser].
     *
     * Invokes [onUser] with the current user, or [report] with a failure message if the SDK cannot
     * provide one. The user is fetched on every call, so it is never stale after a user change.
     */
    fun withCurrentUser(
        braze: Braze,
        report: (String) -> Unit,
        onUser: (BrazeUser) -> Unit,
    ) {
        braze.getCurrentUser(
            object : IValueCallback<BrazeUser> {
                override fun onSuccess(value: BrazeUser) = onUser(value)

                override fun onError() = report(CURRENT_USER_UNAVAILABLE_MESSAGE)
            },
        )
    }

    /**
     * Runs [action] and calls [report] with [successMessage] if it returns true, otherwise
     * (or if it throws) with [failureMessage].
     */
    fun reportOutcome(
        report: (String) -> Unit,
        successMessage: String,
        failureMessage: String,
        action: () -> Boolean,
    ) {
        val succeeded = runCatching(action).getOrDefault(false)
        report(if (succeeded) successMessage else failureMessage)
    }
}
