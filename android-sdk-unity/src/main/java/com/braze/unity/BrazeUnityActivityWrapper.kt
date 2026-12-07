package com.braze.unity

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.os.Bundle
import com.braze.Braze
import com.braze.models.inappmessage.IInAppMessage
import com.braze.models.inappmessage.MessageButton
import com.braze.support.BrazeLogger.Priority.I
import com.braze.support.BrazeLogger.Priority.V
import com.braze.support.BrazeLogger.brazelog
import com.braze.support.logging.LogCategory
import com.braze.ui.activities.ContentCardsActivity
import com.braze.ui.inappmessage.BrazeInAppMessageManager
import com.braze.ui.inappmessage.InAppMessageOperation
import com.braze.ui.inappmessage.listeners.DefaultHtmlInAppMessageActionListener
import com.braze.ui.inappmessage.listeners.DefaultInAppMessageManagerListener
import com.braze.unity.configuration.UnityConfigurationProvider
import com.braze.unity.enums.UnityInAppMessageManagerAction
import com.braze.unity.utils.MessagingUtils
import com.braze.unity.utils.MessagingUtils.BrazeInternalComponentMethod
import org.json.JSONArray

/**
 * This class allows UnityPlayerNativeActivity and UnityPlayerActivity instances to
 * integrate Braze by calling appropriate methods during each phase of the Android [Activity] lifecycle.
 */
class BrazeUnityActivityWrapper {
    private lateinit var unityConfigurationProvider: UnityConfigurationProvider
    private var nextInAppMessageDisplayOperation = InAppMessageOperation.DISPLAY_NOW
    private var wasInAppMessageDisplayRequested = false

    /**
     * Call from [Activity.onCreate].
     */
    fun onCreateCalled(activity: Activity) {
        val applicationContext = activity.applicationContext
        val braze = Braze.getInstance(applicationContext)
        val config = getUnityConfigurationProvider(applicationContext)
        braze.subscribeToNewInAppMessages(
            EventSubscriberFactory.createInAppMessageEventSubscriber(
                config,
            ),
        )
        @Suppress("DEPRECATION")
        braze.subscribeToContentCardsUpdates(
            EventSubscriberFactory.createContentCardsEventSubscriber(
                config,
            ),
        )
        @Suppress("DEPRECATION")
        braze.subscribeToFeatureFlagsUpdates(
            EventSubscriberFactory.createFeatureFlagsEventSubscriber(
                config,
            ),
        )
        braze.subscribeToPushNotificationEvents(
            EventSubscriberFactory.createPushEventSubscriber(
                config,
            ),
        )
        braze.subscribeToSdkAuthenticationFailures(
            EventSubscriberFactory.createSdkAuthenticationFailureSubscriber(config),
        )
        if (config.autoSetInAppMessageManagerListener) {
            brazelog(LogCategory.BRAZE_UNITY, I) {
                "Automatically setting In App Message Manager listener in BrazeUnityActivityWrapper."
            }
            setInAppMessageListener()
        }
        nextInAppMessageDisplayOperation = config.initialInAppMessageDisplayOperation
        brazelog(LogCategory.BRAZE_UNITY, I) { "Finished onCreateCalled setup" }
    }

    /**
     * Call from [Activity.onStart].
     */
    fun onStartCalled(activity: Activity?) {
        if (activity != null) {
            Braze.getInstance(activity).openSession(activity)
        }
    }

    /**
     * Call from [Activity.onResume].
     */
    fun onResumeCalled(activity: Activity) {
        if (getUnityConfigurationProvider(activity).showInAppMessagesAutomaticallyKey) {
            BrazeInAppMessageManager.getInstance().registerInAppMessageManager(activity)
        }
    }

    /**
     * Call from [Activity.onPause].
     */
    fun onPauseCalled(activity: Activity) {
        if (getUnityConfigurationProvider(activity).showInAppMessagesAutomaticallyKey) {
            BrazeInAppMessageManager.getInstance().unregisterInAppMessageManager(activity)
        }
    }

    /**
     * Call from [Activity.onStop].
     */
    fun onStopCalled(activity: Activity?) {
        if (activity != null) {
            Braze.getInstance(activity).closeSession(activity)
        }
    }

    /**
     * Call from [Activity.onNewIntent].
     */
    fun onNewIntentCalled(
        intent: Intent?,
        activity: Activity,
    ) {
        // If the Activity is already open and we receive an intent to open the Activity again, we set
        // the new intent as the current one (which has the new intent extras).
        activity.intent = intent
    }

    /**
     * Updates the next in-app message display operation based on the
     * [UnityInAppMessageManagerAction] integer value received from Unity.
     *
     * @param actionEnumValue Integer value corresponding to a [UnityInAppMessageManagerAction].
     */
    fun onNewUnityInAppMessageManagerAction(actionEnumValue: Int) {
        when (val action = UnityInAppMessageManagerAction.getTypeFromValue(actionEnumValue)) {
            UnityInAppMessageManagerAction.IAM_DISPLAY_NOW,
            UnityInAppMessageManagerAction.IAM_DISPLAY_LATER,
            UnityInAppMessageManagerAction.IAM_DISCARD,
            UnityInAppMessageManagerAction.IAM_REENQUEUE,
            ->
                action.inAppMessageOperation?.let { nextInAppMessageDisplayOperation = it }
            else -> {
                brazelog(LogCategory.BRAZE_UNITY, V) { "Failed to map unity IAM manager action value: $action" }
                // Do nothing
            }
        }
    }

    /** Requests that the next queued in-app message be displayed immediately. */
    fun requestInAppMessageDisplay() {
        wasInAppMessageDisplayRequested = true
        BrazeInAppMessageManager.getInstance().requestDisplayInAppMessage()
    }

    /**
     * Launches the [ContentCardsActivity] from the given [Activity].
     *
     * @param activity The hosting Activity used to start the Content Cards screen.
     */
    fun launchContentCardsActivity(activity: Activity) {
        activity.startActivity(Intent(activity, ContentCardsActivity::class.java))
    }

    /**
     * Registers custom [DefaultInAppMessageManagerListener] and
     * [DefaultHtmlInAppMessageActionListener] implementations that forward
     * in-app message lifecycle events to the Unity layer via [MessagingUtils].
     */
    fun setInAppMessageListener() {
        brazelog(LogCategory.BRAZE_UNITY, I) { "Setting in app message manager custom listener." }
        BrazeInAppMessageManager.getInstance().setCustomInAppMessageManagerListener(
            object : DefaultInAppMessageManagerListener() {
                override fun beforeInAppMessageDisplayed(inAppMessage: IInAppMessage): InAppMessageOperation {
                    super.beforeInAppMessageDisplayed(inAppMessage)
                    brazelog(LogCategory.BRAZE_UNITY, V) { "Unity custom IAM listener method beforeInAppMessageDisplayed called." }
                    MessagingUtils.sendToBrazeInternalComponent(
                        BrazeInternalComponentMethod.BEFORE_IAM_DISPLAYED,
                        inAppMessage.forJsonPut().toString(),
                    )
                    // If this was requested, override whatever was set previously
                    return if (wasInAppMessageDisplayRequested) {
                        brazelog(LogCategory.BRAZE_UNITY) {
                            "In App Message display requested, not using " +
                                "previously set value of $nextInAppMessageDisplayOperation"
                        }
                        wasInAppMessageDisplayRequested = false
                        InAppMessageOperation.DISPLAY_NOW
                    } else {
                        nextInAppMessageDisplayOperation
                    }
                }

                override fun onInAppMessageDismissed(inAppMessage: IInAppMessage) {
                    super.onInAppMessageDismissed(inAppMessage)
                    brazelog(LogCategory.BRAZE_UNITY, V) { "Unity custom IAM listener method onInAppMessageDismissed called." }
                    MessagingUtils.sendToBrazeInternalComponent(
                        BrazeInternalComponentMethod.ON_IAM_DISMISSED,
                        inAppMessage.forJsonPut().toString(),
                    )
                }

                override fun onInAppMessageClicked(inAppMessage: IInAppMessage): Boolean {
                    brazelog(LogCategory.BRAZE_UNITY, V) { "Unity custom IAM listener method onInAppMessageClicked called." }
                    MessagingUtils.sendToBrazeInternalComponent(
                        BrazeInternalComponentMethod.ON_IAM_CLICKED,
                        inAppMessage.forJsonPut().toString(),
                    )
                    return super.onInAppMessageClicked(inAppMessage)
                }

                override fun onInAppMessageButtonClicked(
                    inAppMessage: IInAppMessage,
                    button: MessageButton,
                ): Boolean {
                    brazelog(LogCategory.BRAZE_UNITY, V) { "Unity custom IAM listener method onInAppMessageButtonClicked called." }
                    val jsonArray =
                        JSONArray()
                            .put(inAppMessage.forJsonPut().toString())
                            .put(button.id)
                    MessagingUtils.sendToBrazeInternalComponent(
                        BrazeInternalComponentMethod.ON_IAM_BUTTON_CLICKED,
                        jsonArray.toString(),
                    )
                    return super.onInAppMessageButtonClicked(inAppMessage, button)
                }
            },
        )

        BrazeInAppMessageManager.getInstance().setCustomHtmlInAppMessageActionListener(
            object : DefaultHtmlInAppMessageActionListener() {
                override fun onOtherUrlAction(
                    inAppMessage: IInAppMessage,
                    url: String,
                    queryBundle: Bundle,
                ): Boolean {
                    val jsonArray =
                        JSONArray()
                            .put(inAppMessage.forJsonPut())
                            .put(url)
                    MessagingUtils.sendToBrazeInternalComponent(
                        BrazeInternalComponentMethod.ON_IAM_HTML_CLICKED,
                        jsonArray.toString(),
                    )
                    return super.onOtherUrlAction(inAppMessage, url, queryBundle)
                }
            },
        )
    }

    private fun getUnityConfigurationProvider(context: Context): UnityConfigurationProvider {
        if (!this::unityConfigurationProvider.isInitialized) {
            unityConfigurationProvider = UnityConfigurationProvider(context.applicationContext)
        }
        return unityConfigurationProvider
    }
}
