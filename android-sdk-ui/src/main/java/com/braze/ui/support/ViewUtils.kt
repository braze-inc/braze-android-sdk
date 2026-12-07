@file:JvmName("ViewUtils")
@file:Suppress("TooManyFunctions")

package com.braze.ui.support

import android.app.Activity
import android.content.Context
import android.content.res.Configuration
import android.view.View
import android.view.ViewGroup
import androidx.core.view.WindowInsetsCompat
import com.braze.enums.inappmessage.Orientation
import com.braze.support.BrazeLogger.Priority.D
import com.braze.support.BrazeLogger.Priority.E
import com.braze.support.BrazeLogger.brazelog
import com.braze.support.logging.LogCategory
import kotlin.math.max

private const val TABLET_SMALLEST_WIDTH_DP = 600

fun View?.removeViewFromParent() {
    try {
        if (this == null) {
            brazelog(LogCategory.BRAZE, D) { "View passed in is null. Not removing from parent." }
        }
        if (this?.parent is ViewGroup) {
            val parent = this.parent as ViewGroup
            parent.removeView(this)
            brazelog(LogCategory.BRAZE, D) { "Removed view: $this\nfrom parent: $parent" }
        }
    } catch (e: Exception) {
        brazelog(LogCategory.BRAZE, E, e) {
            "Caught exception while removing view from parent."
        }
    }
}

/**
 * Cancels any [android.view.animation.Animation] attached to this [View] without notifying its
 * [android.view.animation.Animation.AnimationListener], then removes the [View] from its parent.
 *
 * [ViewGroup.removeView] keeps a [View] with an attached animation as a disappearing child and only
 * detaches it once that animation finishes drawing. If the animation is cleared before that happens
 * (for example by an `onAnimationEnd` callback), the [View] is never detached and remains drawn.
 */
fun View?.removeViewFromParentAfterCancelingAnimation() {
    try {
        this?.animation?.setAnimationListener(null)
        this?.clearAnimation()
    } catch (e: Exception) {
        brazelog(LogCategory.BRAZE, E, e) {
            "Caught exception while canceling view animation before removing view from parent."
        }
    }
    removeViewFromParent()
}

fun View.setFocusableInTouchModeAndRequestFocus() {
    try {
        this.isFocusableInTouchMode = true
        this.requestFocus()
    } catch (e: Exception) {
        brazelog(LogCategory.BRAZE, E, e) {
            "Caught exception while setting view to focusable in touch mode and requesting focus."
        }
    }
}

fun convertDpToPixels(
    context: Context,
    valueInDp: Double,
): Double {
    val density =
        context.resources.displayMetrics.density
            .toDouble()
    return valueInDp * density
}

fun Activity.isRunningOnTablet(): Boolean = this.resources.configuration.smallestScreenWidthDp >= TABLET_SMALLEST_WIDTH_DP

/**
 * Safely calls [Activity.setRequestedOrientation].
 */
fun Activity.setActivityRequestedOrientation(requestedOrientation: Int) {
    try {
        this.requestedOrientation = requestedOrientation
    } catch (e: Exception) {
        brazelog(LogCategory.BRAZE, E, e) {
            "Failed to set requested orientation $requestedOrientation for activity class: ${this.localClassName}"
        }
    }
}

fun setHeightOnViewLayoutParams(
    view: View,
    height: Int,
) {
    val layoutParams = view.layoutParams
    layoutParams.height = height
    view.layoutParams = layoutParams
}

/**
 * Runs [action] exactly once, as soon as this [View] has been laid out with a height greater than 0.
 *
 * [action] is always posted, never run on the caller's stack. It is posted right away when the [View]
 * is already laid out with such a height, and otherwise once a layout pass gives the [View] such a
 * height. Unlike calling [View.post] up front, this does not depend on the relative timing of the
 * first layout pass, which can be skipped or delayed (for example while the window of a resuming
 * Activity is not yet drawn).
 *
 * The action is posted instead of run inline because the caller or the layout callback can be inside
 * a layout pass. The framework clears the pending layout request of the [View] after its layout
 * listeners run, which would discard any [View.requestLayout] made by [action].
 *
 * @param action Invoked on the UI thread, after the layout pass that gave this [View] a height.
 */
internal fun View.doOnceLaidOutWithPositiveHeight(action: () -> Unit) {
    if (isLaidOut && !isLayoutRequested && height > 0) {
        post(action)
        return
    }
    addOnLayoutChangeListener(
        object : View.OnLayoutChangeListener {
            override fun onLayoutChange(
                view: View,
                left: Int,
                top: Int,
                right: Int,
                bottom: Int,
                oldLeft: Int,
                oldTop: Int,
                oldRight: Int,
                oldBottom: Int,
            ) {
                if (view.height <= 0) {
                    return
                }
                view.removeOnLayoutChangeListener(this)
                view.post(action)
            }
        },
    )
}

/**
 * Checks if the device is in night mode. In Android 10+, this corresponds
 * to "Dark Theme" being enabled by the user.
 */
fun isDeviceInNightMode(context: Context): Boolean {
    val nightModeFlags = context.resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK
    return nightModeFlags == Configuration.UI_MODE_NIGHT_YES
}

/**
 * @return Whether the current screen orientation (e.g. [Configuration.ORIENTATION_LANDSCAPE])
 * matches the preferred orientation (e.g. [Orientation.LANDSCAPE].
 */
fun isCurrentOrientationValid(
    currentScreenOrientation: Int,
    preferredOrientation: Orientation,
): Boolean =
    if (currentScreenOrientation == Configuration.ORIENTATION_LANDSCAPE &&
        preferredOrientation === Orientation.LANDSCAPE
    ) {
        brazelog(LogCategory.BRAZE, D) { "Current and preferred orientation are landscape." }
        true
    } else if (currentScreenOrientation == Configuration.ORIENTATION_PORTRAIT &&
        preferredOrientation === Orientation.PORTRAIT
    ) {
        brazelog(LogCategory.BRAZE, D) { "Current and preferred orientation are portrait." }
        true
    } else {
        brazelog(LogCategory.BRAZE, D) {
            "Current orientation $currentScreenOrientation" +
                " and preferred orientation $preferredOrientation don't match"
        }
        false
    }

/**
 * @return The maximum of the display cutout left inset and the system window left inset.
 */
fun getMaxSafeLeftInset(windowInsets: WindowInsetsCompat): Int =
    max(
        windowInsets.displayCutout?.safeInsetLeft ?: 0,
        windowInsets.getInsets(WindowInsetsCompat.Type.systemBars()).left,
    )

/**
 * @return The maximum of the display cutout right inset and the system window right inset.
 */
fun getMaxSafeRightInset(windowInsets: WindowInsetsCompat): Int =
    max(
        windowInsets.displayCutout?.safeInsetRight ?: 0,
        windowInsets.getInsets(WindowInsetsCompat.Type.systemBars()).right,
    )

/**
 * @return The maximum of the display cutout top inset and the system window top inset.
 */
fun getMaxSafeTopInset(windowInsets: WindowInsetsCompat): Int =
    max(
        windowInsets.displayCutout?.safeInsetTop ?: 0,
        windowInsets.getInsets(WindowInsetsCompat.Type.systemBars()).top,
    )

/**
 * @return The maximum of the display cutout bottom inset and the system window bottom inset.
 */
fun getMaxSafeBottomInset(windowInsets: WindowInsetsCompat): Int =
    max(
        windowInsets.displayCutout?.safeInsetBottom ?: 0,
        windowInsets.getInsets(WindowInsetsCompat.Type.systemBars()).bottom,
    )

/**
 * Detects if this device is currently in touch mode given a [View].
 */
fun isDeviceNotInTouchMode(view: View) = !view.isInTouchMode

fun getStatusBarHeight(context: Context): Int {
    // We can't access this directly with android.R.dimen.status_bar_height, so we must get it this way.
    val resourceId = context.resources.getIdentifier("status_bar_height", "dimen", "android")
    return if (resourceId > 0) {
        context.resources.getDimensionPixelSize(resourceId)
    } else {
        0
    }
}
