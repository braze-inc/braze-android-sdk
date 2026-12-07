package com.braze.unity.utils

import android.os.Bundle
import com.braze.events.BrazePushEvent
import com.braze.events.BrazeSdkAuthenticationErrorEvent
import com.braze.events.ContentCardsUpdatedEvent
import com.braze.events.FeatureFlagsUpdatedEvent
import com.braze.models.inappmessage.IInAppMessage
import com.braze.support.BrazeLogger.Priority.V
import com.braze.support.BrazeLogger.brazelog
import com.braze.support.constructJsonArray
import com.braze.support.logging.LogCategory
import com.unity3d.player.UnityPlayer
import org.json.JSONObject

/**
 * Sends Braze SDK event payloads to Unity via [UnityPlayer.UnitySendMessage].
 * Each method serializes the event data to JSON and dispatches it to the
 * configured Unity GameObject and callback method.
 */
object MessagingUtils {
    private const val BRAZE_INTERNAL_GAME_OBJECT = "BrazeInternalCallback"

    /** C# method names on the internal Braze Unity component that receive in-app message lifecycle events. */
    enum class BrazeInternalComponentMethod(
        val methodName: String,
    ) {
        BEFORE_IAM_DISPLAYED("beforeInAppMessageDisplayed"),
        ON_IAM_DISMISSED("onInAppMessageDismissed"),
        ON_IAM_CLICKED("onInAppMessageClicked"),
        ON_IAM_BUTTON_CLICKED("onInAppMessageButtonClicked"),
        ON_IAM_HTML_CLICKED("onInAppMessageHTMLClicked"),
    }

    /**
     * Sends an in-app message payload to the specified Unity GameObject.
     *
     * @param unityGameObjectName Target Unity GameObject name, or null to skip.
     * @param unityCallbackFunctionName Callback method name on the GameObject, or null to skip.
     * @param inAppMessage The in-app message to serialize and send.
     * @return True if the message was sent, false if either parameter was blank.
     */
    fun sendInAppMessageReceivedMessage(
        unityGameObjectName: String?,
        unityCallbackFunctionName: String?,
        inAppMessage: IInAppMessage,
    ): Boolean {
        if (unityGameObjectName.isNullOrBlank()) {
            brazelog(LogCategory.BRAZE_UNITY) {
                "There is no Unity GameObject configured to receive" +
                    " in app messages. Not sending the message to Unity."
            }
            return false
        }
        if (unityCallbackFunctionName.isNullOrBlank()) {
            brazelog(LogCategory.BRAZE_UNITY) {
                "There is no Unity callback method name registered to receive in app messages in " +
                    "the braze.xml configuration file. Not sending the message to Unity."
            }
            return false
        }
        brazelog(LogCategory.BRAZE_UNITY) { "Sending a message to $unityGameObjectName:$unityCallbackFunctionName." }
        UnityPlayer.UnitySendMessage(unityGameObjectName, unityCallbackFunctionName, inAppMessage.forJsonPut().toString())
        return true
    }

    /**
     * Sends a push notification event payload to the specified Unity GameObject.
     *
     * @param unityGameObjectName Target Unity GameObject name, or null to skip.
     * @param unityCallbackFunctionName Callback method name on the GameObject, or null to skip.
     * @param event The push event to serialize and send.
     * @return True if the message was sent, false if either parameter was blank.
     */
    fun sendPushEventToUnity(
        unityGameObjectName: String?,
        unityCallbackFunctionName: String?,
        event: BrazePushEvent,
    ): Boolean {
        if (unityGameObjectName.isNullOrBlank()) {
            brazelog(LogCategory.BRAZE_UNITY) {
                "No Unity game object configured to " +
                    "receive ${event.eventType} messages. Not sending the message to Unity."
            }
            return false
        }
        if (unityCallbackFunctionName.isNullOrBlank()) {
            brazelog(LogCategory.BRAZE_UNITY) {
                "There is no Unity callback method name registered to receive ${event.eventType} messages " +
                    "in the braze.xml configuration file. Not sending the message to Unity."
            }
            return false
        }
        brazelog(LogCategory.BRAZE_UNITY) {
            "Sending a ${event.eventType} message to $unityGameObjectName:$unityCallbackFunctionName."
        }
        UnityPlayer.UnitySendMessage(
            unityGameObjectName,
            unityCallbackFunctionName,
            getPushBundleExtras(event.notificationPayload.notificationExtras).toString(),
        )
        return true
    }

    /**
     * Sends a Content Cards updated event payload to the specified Unity GameObject.
     *
     * @param unityGameObjectName Target Unity GameObject name, or null to skip.
     * @param unityCallbackFunctionName Callback method name on the GameObject, or null to skip.
     * @param contentCardsUpdatedEvent The Content Cards updated event to serialize and send.
     * @return True if the message was sent, false if either parameter was blank.
     */
    fun sendContentCardsUpdatedEventToUnity(
        unityGameObjectName: String?,
        unityCallbackFunctionName: String?,
        contentCardsUpdatedEvent: ContentCardsUpdatedEvent,
    ): Boolean {
        if (unityGameObjectName.isNullOrBlank()) {
            brazelog(LogCategory.BRAZE_UNITY) {
                "There is no Unity GameObject configured " +
                    "to receive Content Cards updated event messages. Not sending the message to Unity."
            }
            return false
        }
        if (unityCallbackFunctionName.isNullOrBlank()) {
            brazelog(LogCategory.BRAZE_UNITY) {
                "There is no Unity callback method name registered to receive Content " +
                    "Cards updated event messages in the braze.xml configuration file. Not sending the message to Unity."
            }
            return false
        }
        val json =
            JSONObject()
                .put("mContentCards", contentCardsUpdatedEvent.allCards.constructJsonArray())
                .put("mFromOfflineStorage", contentCardsUpdatedEvent.isFromOfflineStorage)
        brazelog(LogCategory.BRAZE_UNITY) {
            "Sending a Content Cards update message to $unityGameObjectName:$unityCallbackFunctionName."
        }
        UnityPlayer.UnitySendMessage(unityGameObjectName, unityCallbackFunctionName, json.toString())
        return true
    }

    /**
     * Sends a Feature Flags updated event payload to the specified Unity GameObject.
     *
     * @param unityGameObjectName Target Unity GameObject name, or null to skip.
     * @param unityCallbackFunctionName Callback method name on the GameObject, or null to skip.
     * @param featureFlagsUpdatedEvent The Feature Flags updated event to serialize and send.
     * @return True if the message was sent, false if either parameter was blank.
     */
    fun sendFeatureFlagsUpdatedEventToUnity(
        unityGameObjectName: String?,
        unityCallbackFunctionName: String?,
        featureFlagsUpdatedEvent: FeatureFlagsUpdatedEvent,
    ): Boolean {
        if (unityGameObjectName.isNullOrBlank()) {
            brazelog(LogCategory.BRAZE_UNITY) {
                "There is no Unity GameObject configured " +
                    "to receive Feature Flags updated event messages. Not sending the message to Unity."
            }
            return false
        }
        if (unityCallbackFunctionName.isNullOrBlank()) {
            brazelog(LogCategory.BRAZE_UNITY) {
                "There is no Unity callback method name registered to receive Feature " +
                    "Flags updated event messages in the braze.xml configuration file. Not sending the message to Unity."
            }
            return false
        }
        val json =
            JSONObject()
                .put("featureFlags", featureFlagsUpdatedEvent.featureFlags.constructJsonArray())
        brazelog(LogCategory.BRAZE_UNITY) {
            "Sending Feature Flags update message to $unityGameObjectName:$unityCallbackFunctionName."
        }
        UnityPlayer.UnitySendMessage(unityGameObjectName, unityCallbackFunctionName, json.toString())
        return true
    }

    /**
     * Sends an SDK authentication failure event payload to the specified Unity GameObject.
     *
     * @param unityGameObjectName Target Unity GameObject name, or null to skip.
     * @param unityCallbackFunctionName Callback method name on the GameObject, or null to skip.
     * @param sdkAuthError The SDK authentication error event to serialize and send.
     * @return True if the message was sent, false if either parameter was blank.
     */
    fun sendSdkAuthErrorEventToUnity(
        unityGameObjectName: String?,
        unityCallbackFunctionName: String?,
        sdkAuthError: BrazeSdkAuthenticationErrorEvent,
    ): Boolean {
        if (unityGameObjectName.isNullOrBlank()) {
            brazelog(LogCategory.BRAZE_UNITY) {
                "There is no Unity GameObject configured " +
                    "to receive SDK Authentication Failure event messages. Not sending the message to Unity."
            }
            return false
        }
        if (unityCallbackFunctionName.isNullOrBlank()) {
            brazelog(LogCategory.BRAZE_UNITY) {
                "There is no Unity callback method name registered to receive " +
                    "SDK Authentication Failure event messages in the braze.xml configuration file. Not sending the message to Unity."
            }
            return false
        }
        val json =
            JSONObject()
                .put("code", sdkAuthError.errorCode)
                .put("reason", sdkAuthError.errorReason)
                .put("userId", sdkAuthError.userId)
                .put("signature", sdkAuthError.signature)

        brazelog(LogCategory.BRAZE_UNITY) {
            "Sending an SDK Authentication Failure message to $unityGameObjectName:$unityCallbackFunctionName."
        }
        UnityPlayer.UnitySendMessage(unityGameObjectName, unityCallbackFunctionName, json.toString())
        return true
    }

    /**
     * Sends some structured data to the BrazeInternalComponent in C# in the Unity binding.
     */
    fun sendToBrazeInternalComponent(
        method: BrazeInternalComponentMethod,
        json: String,
    ) {
        brazelog(LogCategory.BRAZE_UNITY, V) {
            "Sending a Braze Internal Component message to $BRAZE_INTERNAL_GAME_OBJECT:${method.methodName} with json: $json"
        }
        UnityPlayer.UnitySendMessage(BRAZE_INTERNAL_GAME_OBJECT, method.methodName, json)
    }

    /**
     * De-serializes a bundle into a key value pair that can be represented as a [JSONObject].
     * Nested bundles are also converted recursively to have a single hierarchical structure.
     *
     * @param pushExtras The bundle received whenever a push notification is received, opened or deleted.
     * @return A [JSONObject] that represents this bundle in string format.
     */
    internal fun getPushBundleExtras(pushExtras: Bundle?): JSONObject {
        val json = JSONObject()
        if (pushExtras == null) {
            return json
        }
        for (key in pushExtras.keySet()) {
            @Suppress("DEPRECATION")
            pushExtras[key]?.let {
                if (it is Bundle) {
                    json.put(key, getPushBundleExtras(it).toString())
                } else {
                    json.put(key, it.toString())
                }
            }
        }
        return json
    }
}
