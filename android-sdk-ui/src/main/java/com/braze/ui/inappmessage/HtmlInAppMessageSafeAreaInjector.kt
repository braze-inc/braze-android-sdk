package com.braze.ui.inappmessage

import android.webkit.WebView
import androidx.annotation.VisibleForTesting
import androidx.core.view.WindowInsetsCompat
import com.braze.ui.support.getMaxSafeBottomInset
import com.braze.ui.support.getMaxSafeLeftInset
import com.braze.ui.support.getMaxSafeRightInset
import com.braze.ui.support.getMaxSafeTopInset
import kotlin.math.roundToInt

/**
 * Injects Android window safe-area insets into HTML in-app message WebViews as CSS custom properties.
 *
 * [WindowInsetsCompat] reports physical pixels. CSS `px` in a WebView is a density-independent
 * pixel, so each inset is divided by the WebView display density before injection. The resulting
 * values match `env(safe-area-inset-*)`.
 */
object HtmlInAppMessageSafeAreaInjector {
    const val CSS_PROPERTY_TOP = "--braze-safe-area-inset-top"
    const val CSS_PROPERTY_RIGHT = "--braze-safe-area-inset-right"
    const val CSS_PROPERTY_BOTTOM = "--braze-safe-area-inset-bottom"
    const val CSS_PROPERTY_LEFT = "--braze-safe-area-inset-left"
    const val SAFE_AREA_INSETS_CHANGED_EVENT = "brazeSafeAreaInsetsChanged"

    fun inject(
        webView: WebView,
        insets: WindowInsetsCompat,
    ) {
        val density = webView.resources.displayMetrics.density
        val javascript =
            buildInjectionJavascript(
                topPx = toCssPixels(getMaxSafeTopInset(insets), density),
                rightPx = toCssPixels(getMaxSafeRightInset(insets), density),
                bottomPx = toCssPixels(getMaxSafeBottomInset(insets), density),
                leftPx = toCssPixels(getMaxSafeLeftInset(insets), density),
            )
        webView.evaluateJavascript(javascript, null)
    }

    /**
     * Converts a physical-pixel inset to the nearest CSS pixel.
     * A non-positive density is treated as mdpi (`1`) so injection does not divide by zero.
     */
    private fun toCssPixels(
        insetPx: Int,
        density: Float,
    ): Int {
        val scale = if (density > 0f) density else 1f
        return (insetPx / scale).roundToInt()
    }

    @VisibleForTesting
    internal fun buildInjectionJavascript(
        topPx: Int,
        rightPx: Int,
        bottomPx: Int,
        leftPx: Int,
    ): String =
        """
        (function() {
          var root = document.documentElement;
          root.style.setProperty('$CSS_PROPERTY_TOP', '${topPx}px');
          root.style.setProperty('$CSS_PROPERTY_RIGHT', '${rightPx}px');
          root.style.setProperty('$CSS_PROPERTY_BOTTOM', '${bottomPx}px');
          root.style.setProperty('$CSS_PROPERTY_LEFT', '${leftPx}px');
          root.dispatchEvent(new CustomEvent('$SAFE_AREA_INSETS_CHANGED_EVENT', {
            detail: { top: $topPx, right: $rightPx, bottom: $bottomPx, left: $leftPx }
          }));
        })();
        """.trimIndent()
}
