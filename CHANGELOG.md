## 45.1.2

[Release Date](https://github.com/braze-inc/braze-android-sdk/releases/tag/v45.1.2)

##### Fixed
- Fixed an issue introduced in 40.1.1 where a session never ended when `Braze.openSession()` was called more than once for the same Activity without a matching `Braze.closeSession()`, such as when a wrapper replays `onActivityStarted`. The open session carried over across app launches, so new sessions, session end events, and In-App Messages triggered by session start were not logged.
- Fixed an issue where a push open that starts a session could be sent in a different request than the session start, causing both a Direct Open and an Influenced Open to be recorded for the same push.
  - After you upgrade, you may see Influenced Open numbers for Android push drop by about 3% to 9%. Direct Opens are not affected.
  - You don't need to change anything in your campaigns. The number of interactions from your users has not changed, only the reporting has.
- Fixed an issue where events logged with `Braze.logEcommerceEvent()` did not trigger In-App Messages, such as those triggered by Place Order or Update Cart.
  - `Braze.logEcommerceEvent()` now also drops events whose name is on the event blocklist, matching `Braze.logCustomEvent()`.

## 45.1.1

[Release Date](https://github.com/braze-inc/braze-android-sdk/releases/tag/v45.1.1)

##### Fixed
- Fixed an issue where push registration was missed, and later sends were recorded as uninstalls, when an app's own `FirebaseMessagingService` did not forward the Firebase Installation ID from `onRegistered`.

## 45.1.0

[Release Date](https://github.com/braze-inc/braze-android-sdk/releases/tag/v45.1.0)

##### Fixed
- Fixed an issue where a failed push image download delayed the notification. The notification is now posted after one attempt, without the image when that attempt fails.
- Fixed an issue where a Full in-app message with text and an image could show no image, with the text at the top of the screen, after the app resumes from the background.
- Fixed an issue where geofences were not re-registered after some device reboots, so geofence-triggered campaigns did not fire until the next cold start. See [#120](https://github.com/braze-inc/braze-android-sdk/issues/120).
- Fixed an issue where a templated In-App Message aborted with Liquid `abort_message` could delay or prevent the fallback In-App Message from displaying within its trigger window.
- Fixed an issue where the SDK could still send a templated In-App Message request after the message's display window had ended.
- Fixed HTML In-App Message safe-area values (`--braze-safe-area-inset-*` and `brazeSafeAreaInsetsChanged`) reporting physical pixels on screens denser than mdpi. Values are now CSS pixels, so a 48dp navigation bar is `48px`. See [#121](https://github.com/braze-inc/braze-android-sdk/issues/121).
- Fixed an issue where backgrounding the app could log a connection error at ERROR. When the SDK closes a connection that is still being set up, it now logs a cancellation at DEBUG. See [#122](https://github.com/braze-inc/braze-android-sdk/issues/122).

##### Changed
- `changeUser()` now rejects user IDs longer than 987 bytes, down from 997 bytes.
  - `Constants.USER_ID_MAX_LENGTH_BYTES` is now 987.
  - User IDs already stored on the device that are longer than 987 bytes are truncated to 987 bytes on the next app launch.
- HTTP request and response logs now print one summary line each at DEBUG. Headers and JSON bodies are added at VERBOSE, replacing the `Making request with id =>` and `Made request with id =>` logs.

## 45.0.1

[Release Date](https://github.com/braze-inc/braze-android-sdk/releases/tag/v45.0.1)

#### Breaking
- Updated Kotlin from 2.2.20 to 2.4.21.

##### Fixed
- Fixed a freeze when the SDK blocked the shared IO thread pool. Content Card `logImpression()` and `logClick()`, banner impression logging, banner loading, and SDK network requests that wait on storage now use their own threads, so a burst of that work cannot stall the app's other background work.
- Fixed an issue where a slideup in-app message could stay on screen if it was dismissed without animation while its closing animation was running. See [#118](https://github.com/braze-inc/braze-android-sdk/issues/118).
- Fixed an issue where automatic Firebase Cloud Messaging registration was skipped when Google Play services were installed but `com.google.android.gsf` was not, including fresh GrapheneOS installs on Android 15 and later. See [#119](https://github.com/braze-inc/braze-android-sdk/issues/119).

##### Added
- Added `BrazeLogger.redactSecrets`. When set to `true`, SDK logs redact the API key, SDK Authentication signatures, JWTs, cookies, push tokens, and exception messages.
  - Defaults to `false`.
##### Changed
- `BrazeLogger.onLoggedCallback` now only receives logs at or above `BrazeLogger.logLevel`. Previously, some SDK logs below the log level, such as DEBUG and VERBOSE logs, were also delivered to the callback. To receive them, set `BrazeLogger.logLevel` to the level you need, for example `BrazeLogger.enableVerboseLogging()`.
- Logs now use stable feature log tags (`User`, `Session`, `Events`, `Network (API)`, `Network (Realtime)`, `InAppMessages`, `ContentCards`, `Banners`, `FeatureFlags`, `Push`, `Location`, `Storage`, `EventBus`) instead of `Braze v<version> .<class>`. Logs that belong to no feature use the `Braze` tag. If you filter SDK logs by tag, update your filters.

## 45.0.0

[Release Date](https://github.com/braze-inc/braze-android-sdk/releases/tag/v45.0.0)

#### Breaking
- `BannerView` is no longer a `WebView`. It hosts one. `WebView` methods called on `BannerView` no longer compile. `placementId`, `heightCallback`, `onDismissCallback`, and `destroy()` are unchanged.
- Jetpack Compose `ContentCardsList` behavior changed when `cards` isn't provided:
  - `cardUpdateHandler` is now also called when the list resumes, when cached cards load at session start, and after a card is dismissed. Make sure your handler is safe to call repeatedly with the same cards.
  - Cards are shown once the host lifecycle reaches `RESUMED`, instead of on first composition.
- `com.braze:android-sdk-jetpack-compose` no longer depends on `androidx.compose.material:material` (Material 2) and now depends on `androidx.compose.material3:material3`. If your app imports `androidx.compose.material` and relied on the SDK to provide it, add `androidx.compose.material:material` to your own dependencies.

##### Fixed
- Fixed an issue where `BrazeWebViewActivity` showed a blank screen while web content loaded. An indeterminate spinner is now shown until the page finishes loading or the main frame fails. Host apps that override the `com_braze_webview_activity` layout should include a `ProgressBar` with id `com_braze_webview_activity_progress_bar` to keep the spinner. Subclasses can show and hide that spinner with `onMainFrameLoadStarted`, `onMainFrameLoadEnded`, and `hideWebViewLoadingIndicator`. See [#117](https://github.com/braze-inc/braze-android-sdk/issues/117).
- Fixed `BrazeLogger.e()` so it is written at Android log priority ERROR instead of DEBUG, and error logs with no exception so they are written at ERROR instead of WARN.
- Fixed a host-app crash on Android 16 when creating `BannerView`, including inside a Jetpack Compose `AndroidView`. System WebView provider setup can throw `AndroidRuntimeException` (`Resources$NotFoundException: failed to redirect ResourcesImpl`). `BannerView` now catches that failure, logs it, and shows nothing.
- Fixed an issue where a large backlog of custom events could exhaust memory. Events queued by earlier SDK versions are kept on upgrade and are sent.
- Fixed an issue where custom events logged in quick succession could be dropped before being saved to disk, causing them to never be sent.
- Fixed `getDeviceIdAsync()` never invoking its callback when SDK startup blocked the serial work queue, including background cold starts. The device ID is read off that queue, and either `onSuccess` or `onError` is invoked. See [#115](https://github.com/braze-inc/braze-android-sdk/issues/115).
- Fixed an issue where a banner the user dismissed could reappear when a banner refresh finished at the same time.
- Fixed `DisplayNextInAppMessage()` not working for Unity integrations that use the Prime31-compatible `BrazeUnityPlayerActivity`.
- Fixed a crash in `BrazeInAppMessageManager` on devices that don't provide the `android.R.integer.config_shortAnimTime` system resource, seen on some Honor devices. `DefaultInAppMessageAnimationFactory` now falls back to a 200ms animation duration.
- Fixed Jetpack Compose `ContentCardsList` logging a leading control card's impression on every card update. It's now logged once per list, so reported control impressions may decrease.

##### Added
- Added an optional `catalogName` parameter to `ProductViewedEvent`. It is sent as the top-level `catalog_name` property on `ecommerce.product_viewed` and tells Braze which catalog a back-in-stock or price-drop subscription belongs to. When omitted, Braze uses the workspace's fallback catalog.
- Added Kotlin `Flow` versions of the event subscriptions: `IBraze.contentCardsEventsFlow()`, `IBraze.featureFlagsEventsFlow()`, `IBraze.bannersEventsFlow()`, and `IBraze.changeUserEventsFlow()`. Each Flow subscribes when collection starts, unsubscribes when collection is cancelled, and buffers events so none are dropped. Each Flow emits the same events, in the same order, as the matching `subscribeTo*Events` method.
  - To migrate from the deprecated `subscribeToContentCardsUpdates`, `subscribeToFeatureFlagsUpdates`, `subscribeToBannersUpdates`, and `subscribeToBannersErrors`, collect the matching Flow. Each Flow emits `ContentCardsEvent`, `FeatureFlagsEvent`, or `BannersEvent` instead of the old `*UpdatedEvent`. Data events carry a `cacheSnapshot`, and `BannersEvent.ErrorEvent` replaces `subscribeToBannersErrors`.

##### Changed
- Jetpack Compose `ContentCardsList` now hides the pull-to-refresh indicator as soon as a sync fails, instead of after a 5-second timeout.
- Migrated Jetpack Compose `ContentCardsList` from Material 2 (`androidx.compose.material`) to Material 3 (`androidx.compose.material3`). The pull-to-refresh indicator, swipe-to-dismiss, divider, and text now use Material 3.
  - The pull-to-refresh indicator now follows your Material 3 `MaterialTheme`. Apps with only a Material 2 theme, or no theme, get the Material 3 default light colors.
  - Text whose `TextStyle` has no color now takes its color from the Material 3 content color instead of the Material 2 one.
  - Swipe-to-dismiss still dismisses at 50% of the card width. Material 3 can also dismiss a card on a fast fling that stops before that point.

## 44.0.0

[Release Date](https://github.com/braze-inc/braze-android-sdk/releases/tag/v44.0.0)

#### Breaking
- `requestBannersRefresh` now merges into the existing banner cache instead of replacing it entirely. Only the requested placement IDs are affected; other cached banners are untouched, and a requested placement with no banner in the response is removed from the cache.
- After a banners refresh, `BannerView`s re-init only for placements whose cached content changed. Unchanged displayed banners are left as-is.
- `subscribeToBannersEvents` `DataUpdated` snapshots now follow banner cache merge: placements that were not requested remain, and a requested placement with no banner in the response is absent. A completed refresh still emits `DataUpdated` when the payload is identical to the current cache.
- Banner storage supports a server-configurable content cache limit (default 50 MB). When enabled, over-cap refreshes evict the largest existing banners first and log an internal error event with banner id and placement id. Config changes apply on the next refresh or cache load.

##### Fixed
- Fixed a crash involving the Firebase Performance Monitoring Gradle plugin on Android 11 (API 30) and higher where manual connection disconnects could cause a host app crash. The SDK now handles such failures when it closes the connection and when it processes network connectivity callbacks.
- Fixed an issue where refreshing banners while a test send was displayed could evict unrelated cached banners.

##### Added
- Added support for the `immediate` trigger condition type. Triggered actions with that condition are performed as soon as the SDK registers them, without waiting for another trigger event. Eligibility rules, including the minimum time interval between triggered actions, still apply.
- Added `IBraze.subscribeToContentCardsEvents`, `IBraze.subscribeToBannersEvents`, and `IBraze.subscribeToFeatureFlagsEvents`. Streams deliver `CacheReplay` (this-subscriber handshake), `CacheLoad` (fan-out disk snapshot at session start and cache-only loads), `DataUpdated` (fan-out cache mutations), `ErrorEvent`, and analytics `ImpressionEvent` / `ClickEvent` / `DismissEvent`. Feature Flags emits impression analytics only. Disabled channels handshake with `ErrorEvent` FeatureDisabled instead of `CacheReplay`.

##### Changed
- `subscribeToContentCardsEvents`, `subscribeToBannersEvents`, and `subscribeToFeatureFlagsEvents` now emit analytics `FLUSHED` after a successful data-sync of the matching impression, click, or dismiss, matching iOS. Failed enqueue and failed data-sync do not emit `FLUSHED`.
- Deprecated `subscribeToContentCardsUpdates`, `subscribeToFeatureFlagsUpdates`, `subscribeToBannersUpdates`, and `subscribeToBannersErrors` in favor of `subscribeTo*Events`. Unsubscribe still uses the legacy event class. Removal targeted for 46.0.0.

## 43.2.0

[Release Date](https://github.com/braze-inc/braze-android-sdk/releases/tag/v43.2.0)

##### Fixed
- Fixed an issue where calling `wipeData()`, `disableSdk()`, or `logout()` while the SDK was still initializing could crash the host app with an uncaught `CancellationException`.
- Fixed an issue where the Content Cards feed rendered underneath the status bar and navigation bar on apps targeting API 35 and higher, where the system enforces edge-to-edge display. `ContentCardsFragment` now applies the system bar and display cutout insets as padding on its `RecyclerView` and offsets the pull-to-refresh indicator by the same top inset.
  - Cards are clipped at the padding edge by default. To let cards scroll behind the system bars instead, override `Braze.ContentCardsDisplay.Recycler` in your xml and set `<item name="android:clipToPadding">false</item>`.
  - Hosts whose view hierarchy consumes the insets before the feed, such as an ancestor with `android:fitsSystemWindows="true"`, are unaffected, because the feed then receives zero insets.
  - Hosts that inset the feed themselves without consuming the insets would otherwise get a double safe-area gap. Those hosts should set `ContentCardsFragment.isWindowInsetsHandlingEnabled` to false. Setting it after the Fragment view exists applies or removes the safe area immediately. Defaults to true.

##### Changed
- `Braze.unregisterPush` now completes successfully when this SDK instance holds no locally cached push token, instead of throwing. No `push/unregister` request is sent in that case.
- `Braze.refreshFeatureFlags()` no longer applies a client-side Feature Flag refresh cooldown. Refresh volume is governed by global and per-endpoint rate limits.

## 43.1.1

[Release Date](https://github.com/braze-inc/braze-android-sdk/releases/tag/v43.1.1)

##### Fixed
- Fixed published AAR metadata requiring consuming apps to compile against API 37. Consuming projects may use compileSdk 21 or later.

## 43.1.0

[Release Date](https://github.com/braze-inc/braze-android-sdk/releases/tag/v43.1.0)

##### Fixed
- Fixed an issue where `BannerView` could call `WebView` APIs after `destroy()` when async banner HTML loading ran after an embedder tore down the view (e.g. Flutter or React Native platform views).
- Fixed a potential ANR when setting `BannerView.placementId` (including during Compose `AndroidView` composition). Banner resolution via `Braze.getBanner` now runs off the main thread; WebView updates still apply on the main thread.
- Fixed `Braze.unregisterPush` hanging when local SDK request rate limiting denied a send. Local rate-limit denial rejects enqueue (retriable failure, no HTTP status) instead of waiting for a token.
- Fixed an issue where Back callbacks from an In-App Message could remain registered after transitioning through a blocklisted Activity, causing Back navigation to be intercepted after the message was no longer visible.
- Fixed an issue where Banner test sends from the dashboard were not included in `BannersUpdatedEvent` published to `Braze.subscribeToBannersUpdates()` subscribers.
- Fixed an issue where sse connections wouldn't check for expired auth tokens and could reconnect with a cached token that had already expired.
- Fixed an issue in the sse stream reader where a closed socket could cause heavy CPU usage until the stream timeout fired.
- Fixed an issue where a Content Cards full sync with only malformed cards could clear the local card cache. Cached cards are now preserved when a full sync contains no processable cards.
- Fixed Push Story left/right navigation failing when Push Max attached a push dedupe id (`br_p_id`).

##### Changed
- Updated the Android Gradle Plugin from 8.12.3 to 9.2.1.
- Migrated to AGP 9 built-in Kotlin and removed the separate `kotlin-android` / `org.jetbrains.kotlin.android` plugin.

## 43.0.0

[Release Date](https://github.com/braze-inc/braze-android-sdk/releases/tag/v43.0.0)

#### Breaking
- Renames `ProductViewedEvent.typeIdentifiers` to `type`.
- Added support for registering for Firebase Cloud Messaging using the Firebase Installation ID in version `25.1.0` and higher of the `firebase-messaging` library.
  - To disable this feature, set `com_appboy_firebase_cloud_messaging_registration_enabled` to `false` in your `appboy.xml` file.
  - The Braze SDK will automatically enable Firebase Cloud Messaging auto-initialization via the Firebase Installation ID. To disable this set `<meta-data android:name="firebase_messaging_installation_id_enabled" android:value="false" tools:replace="android:value" />` in your `AndroidManifest.xml` file.
  - If you are using a custom `FirebaseMessagingService` implementation, you will need to override the `onRegistered` method to handle the Firebase Installation ID and then call `Braze.getInstance(context).registeredPushToken = installationId` to register it with the Braze SDK.

##### Fixed
- Fixed an issue where setting a custom attribute with an array of JSON objects via the HTML In-App Message or Banner JS bridge would incorrectly store the elements as strings instead of structured objects. Arrays of objects passed to `brazeBridge.getUser().setCustomUserAttribute()` are now routed to the native `setCustomUserAttribute(key, JSONArray)` API, matching the behavior of the iOS SDK.
- Fixed a potential ANR in `Card.logImpression()` and `Card.logClick()` where synchronous disk I/O on the calling thread could block the main thread. Both operations are now dispatched asynchronously via `BrazeCoroutineScope`.
- Fixed an issue where HTML In-App Messages did not render correctly in edge-to-edge host activities when `BrazeConfig.setIsHtmlInAppMessageApplyWindowInsetsEnabled()` was enabled, leaving visible gaps around the WebView. When this setting is disabled, the SDK now injects system safe-area insets into the WebView as CSS custom properties (`--braze-safe-area-inset-*`) so HTML content can respect status bar, navigation bar, and display cutout areas. See [#90](https://github.com/braze-inc/braze-android-sdk/issues/90) for details.
- Fixed an issue where HTML Full In-App Messages used `WRAP_CONTENT` height when added to the host view, preventing them from filling the screen.
- Fixed an issue where `IInAppMessageManagerListener.beforeInAppMessageViewOpened()` was not called after `beforeInAppMessageDisplayed()` when `Braze.changeUser()` and in-app message display overlapped.

##### Added
- Added `Braze.unregisterPush` / `IBraze.unregisterPush` to unregister this device's push token with Braze.
  - The API sends a single request to the `push/unregister` endpoint with no retry logic, adhering to global and per-endpoint rate limits.
  - On success, the push token is cleared both locally and on the server.
  - On failure, a `BrazePushUnregistrationException` is surfaced carrying an error message and an `isRetriable` flag so integrators can implement their own retry behavior.
  - Both a suspending variant (`suspend fun unregisterPush()`, which throws `BrazePushUnregistrationException` on failure) and a callback variant (`unregisterPush { result: Result<Unit> -> }`) are available.
- Added `Braze.logout` / `IBraze.logout` to perform a full device logout.
  - Flushes pending requests, unregisters push, then calls `Braze.wipeData()` and `Braze.disableSdk()` on success.
  - On failure, a `BrazePushUnregistrationException` is surfaced and local data is not wiped nor the SDK disabled, so integrators can implement their own retry behavior.
  - Both suspending and callback variants are available.
- Added optional `subtotalValue`, `tax`, and `shipping` fields to `CartUpdatedEvent`, `CheckoutStartedEvent`, and `OrderPlacedEvent`.

##### Changed
- Upgraded a broad set of third-party and AndroidX dependencies to their latest `minSdkVersion 21`-compatible releases, including Google Play Services, AndroidX (Core, Annotation, WebKit, Activity, DataStore, Navigation, Lifecycle), Jetpack Compose (BOM and runtime), Kotlin Coroutines, Robolectric, Mockito, and various utility libraries. These are maintenance updates that do not change the public API or the minimum supported SDK.
- Push notification image downloads now retry with exponential backoff (up to 3 attempts) using the SDK request-backoff settings when available. In-app message, Content Card, and other non-push image loads remain single-attempt. Failed push large-icon URL downloads now fall back to the configured drawable resource instead of setting a null bitmap.

## 42.3.1

[Release Date](https://github.com/braze-inc/braze-android-sdk/releases/tag/v42.3.1)

##### Fixed
- Fixed an issue where HTML In-App Messages displayed during an Activity transition could remain visible but not dismissable after carryover.

## 42.3.0

[Release Date](https://github.com/braze-inc/braze-android-sdk/releases/tag/v42.3.0)

#### Breaking
- **BannerView**: `BannerDismissSnapshot` fields passed to `onDismissCallback` are now non-null. If the SDK cannot resolve `placementId`, `stableKey`, or `trackingId`, the callback is skipped and a warning is logged.

##### Fixed
- Fixed the `android-sdk-jetpack-compose` Maven metadata to publish BOM-managed Compose dependencies, including `androidx.compose.material:material`, so `ContentCardsList` can resolve Material pull refresh classes without requiring apps to add Material 2 manually.
- Fixed a potential ANR when backgrounding the app while a default HTML In-App Message WebView is visible (for example when using `BrazeActivityLifecycleCallbackListener` with the default persist-WebView-on-background behavior). `WebView.onPause()` is now deferred until after `onActivityPaused` returns.

##### Added
- **Banners**: Added `Braze.dismissBanner(placementId)` / `IBraze.dismissBanner` to dismiss a Banner by placement ID programmatically.
- Added structured eCommerce event logging via `IBraze.logEcommerceEvent` / `Braze.logEcommerceEvent` with `eCommerceEvent: EcommerceEvent`. Includes `EcommerceEvent`, `EcommerceProduct`, and concrete events `CheckoutStartedEvent`, `CartUpdatedEvent`, `OrderPlacedEvent`, and `ProductViewedEvent`, with built-in field validation, ISO 4217 currency enforcement, and automatic serialization.

## 42.2.0

[Release Date](https://github.com/braze-inc/braze-android-sdk/releases/tag/v42.2.0)

##### Changed
- **BannerView**: `onDismissCallback` is now invoked with a single `BannerDismissSnapshot` argument (`placementId`, `stableKey`, and `trackingId`, each nullable when unknown) instead of a no-argument callback. Integrators must update assignments to use the new signature.
- Removed the hardcoded `Toast` shown by `ContentCardsFragment` when the network is unavailable, aligning with `ContentCardsList` (Jetpack Compose) which only logs. The empty-state view is still displayed. Integrators that want to surface a custom network-error UI should handle it at the app layer using their own connectivity signals.

## 42.1.0

[Release Date](https://github.com/braze-inc/braze-android-sdk/releases/tag/v42.1.0)

##### Added
- Added support for Android 17 (API 37).
- Added support for Banner Dismissal events.
- Added `BannerView.onDismissCallback` for integrators to run custom logic when a Banner is dismissed.

## 42.0.0

[Release Date](https://github.com/braze-inc/braze-android-sdk/releases/tag/v42.0.0)

#### Breaking
- Updated Kotlin from 2.0.20 to 2.2.20.
  - Updated Kotlin Coroutines from 1.8.1 to 1.10.2.
  - Updated Kotlin Serialization from 1.8.0 to 1.9.0.

##### Fixed
- Fixed an issue where non-HTML In-App Message view creation was dispatched to a background thread, causing an `IllegalArgumentException` when image loaders like Glide require the main thread. See [#102](https://github.com/braze-inc/braze-android-sdk/issues/102) for details.
- Fixed an issue where in-app messages from a previous user session could be presented after `changeUser()` is called. On user change, the in-app message stack, event map, and any carryover or unregistered messages are now unconditionally cleared.
- Fixed an issue on API 36+ where pressing the Back button to dismiss an in-app message could also close the app or navigate back.
- Fixed an issue where expired Banners would be returned in `Braze.subscribeToBannersUpdates()`.
- Fixed R8 optimized resource shrinking stripping custom `res/values` that Braze requires to operate when `android.r8.optimizedResourceShrinking` is enabled (Gradle 9.x). See [#84](https://github.com/braze-inc/braze-android-sdk/issues/84) for details.
- Fixed an issue where `setDateOfBirth` accepted out-of-range or negative date values instead of rejecting them.
- Fixed a potential ANR when registering for Braze updates during `Activity` lifecycle (for example when using `BrazeActivityLifecycleCallbackListener`). That registration no longer blocks the UI thread.

##### Added
- Added a config field `BrazeConfig.setIsHtmlInAppMessageApplyWindowInsetsEnabled()` to configure the SDK to automatically apply window insets to HTML In-App messages.
  - By default, this value is true.
- Added support for dismissing slideup in-app messages by vertical swipes. Slideups from the bottom can be dismissed by swiping down and slideups from the top can be dismissed by swiping up.

## 41.1.1

[Release Date](https://github.com/braze-inc/braze-android-sdk/releases/tag/v41.1.1)

##### Fixed
- Fixed an issue where calling `wipeData()` could result in SDK read/writes not working until the app was restarted.
  - All data would still be properly wiped from storage after calls to `wipeData()`.
  - This issue would manifest as `CancellationException` or `StorageException` in logs and would not result in an app crash.

## 41.1.0

[Release Date](https://github.com/braze-inc/braze-android-sdk/releases/tag/v41.1.0)

##### Changed
- Updated the Coil library from 3.1.0 to 3.2.0.

## 41.0.0

[Release Date](https://github.com/braze-inc/braze-android-sdk/releases/tag/v41.0.0)

#### Breaking
- Renamed `BrazeConfig.Builder.setIsLocationCollectionEnabled()` to `setIsAutomaticLocationCollectionEnabled()`.
- Renamed `BrazeConfig.isLocationCollectionEnabled` to `isAutomaticLocationCollectionEnabled`.
- Renamed `BrazeConfigurationProvider.isLocationCollectionEnabled` to `isAutomaticLocationCollectionEnabled`.

##### Fixed
- Fixed an issue where manual location tracking was being blocked by automatic location tracking.
  - `BrazeUser.setLastKnownLocation()` now works independently of the automatic location collection setting. Customers can use automatic collection, manual tracking, both, or neither.
- Fixed a memory leak in the data persistence layer.

##### Changed
- Updated Coil library to Coil3.

## 40.2.0

[Release Date](https://github.com/braze-inc/braze-android-sdk/releases/tag/v40.2.0)

##### Fixed
- Fixed a potential memory leak in the activity lifecycle. See [#86](https://github.com/braze-inc/braze-android-sdk/issues/86) for details.
- Fixed an issue when pressing the Back button from the Accessibility menu to dismiss an in-app message, occurring on Samsung devices running on Android 16 or higher.

## 40.1.1

[Release Date](https://github.com/braze-inc/braze-android-sdk/releases/tag/v40.1.1)

##### Fixed
- Fixed a potential memory leak in session management. See [#86](https://github.com/braze-inc/braze-android-sdk/issues/86) for details.
- Fixed an issue with multiple sessions being opened when transparent activities are present.

## 40.1.0

[Release Date](https://github.com/braze-inc/braze-android-sdk/releases/tag/v40.1.0)

##### Fixed
- Fixed an error that could occur when a WebView failed to render correctly.
- Fixed an issue with location collection on pre-Android 11 devices.
- Fixed an issue that could cause an IAM with a deeplink click action to become unresponsive after being clicked.

##### Added
- Added the ability to call `setGoogleAdvertisingId` with `null` or a blank string in order to completely opt out users from ad tracking.

## 40.0.2

[Release Date](https://github.com/braze-inc/braze-android-sdk/releases/tag/v40.0.2)

##### Fixed
- Fixed an issue with `com.braze.Braze.Companion#disableDelayedInitialization` on low end devices.

## 40.0.1

[Release Date](https://github.com/braze-inc/braze-android-sdk/releases/tag/v40.0.1)

##### Changed
- Improved state management of the networking stack to be more efficient with requests after the app is resumed.

## 40.0.0

[Release Date](https://github.com/braze-inc/braze-android-sdk/releases/tag/v40.0.0)

#### Breaking
- Removed `InAppMessageCloser`.
  - Use `BrazeInAppMessageManager.hideCurrentlyDisplayingInAppMessage()` to hide in-app messages and `IInAppMessage#setAnimateOut()` for controlling exit animations.

##### Fixed
- Fixed an issue where calls to `wipeData()` followed by `enableSdk()` could result in certain SDK data being unusable until the app was restarted.
    - All data would still be properly wiped from storage after calls to `wipeData()`.
    - This issue would manifest as `IllegalStateException: There are multiple DataStores active for the same file` in logcat and would not result in an app crash.
    - This issue does not result in any data loss.
- Fixed an issue where anonymous user transitions to identified users could cause SDK Auth errors when push token data was present.
- Fixed an issue where `BrazeInAppMessageManager` could misreport incoming in-app messages as not belonging to the current user after disabling and re-enabling the SDK.

##### Added
- Added `IBraze.subscribeToChangeUserEvents()`.

##### Changed
- Removes `DeviceKey.RESOLUTION`.

## 39.0.0

[Release Date](https://github.com/braze-inc/braze-android-sdk/releases/tag/v39.0.0)

#### Breaking
- Changed the behavior of `Braze.subscribeToContentCardsUpdates()` to immediately return cached Content Cards after registering the subscriber.

##### Fixed
- Fixed a race condition in `BrazeBootReceiver` which could cause a crash upon SDK initialization.

##### Changed
- Increased the socket read timeout for all network requests to 25 seconds.

## 38.0.0

[Release Date](https://github.com/braze-inc/braze-android-sdk/releases/tag/v38.0.0)

#### Breaking
- Removed News Feed.
  - Removed `BrazeImageSwitcher`, `CardKey.Provider`, and `CardCategory`.
  - `Card` objects now only represent Content Cards.
  - Removed `Card.updated`.
  - Removed `IBraze.logFeedDisplayed()`, `IBraze.requestFeedRefreshFromCache()`, `IBraze.requestFeedRefresh()`, `IBraze.subscribeToFeedUpdates(subscriber)`, `IBraze.logFeedCardImpression(cardId)`, and `IBraze.logFeedCardClick(cardId)`.
  - Removed `BrazeConfig.isNewsFeedVisualIndicatorOn`.

##### Added
- Added support for delayed SDK initialization.
  - To enable delayed initialization, call `Braze.enableDelayedInitialization(context, analyticsBehavior)`.
  - To disable delayed initialization, call `Braze.disableDelayedInitialization(context)`.
- Added predictive back animations to full view in-app messages on gesture navigation modes on API 34+, and 3-button navigation modes on API 36+. See the [Android 16 Documentation](https://developer.android.com/about/versions/16/behavior-changes-all) for more details.
- Moved the method internals of `BrazeFirebaseMessagingService.onNewToken()` to the companion object for easier behavior overriding.
- Added support for new `Banner` properties by adding the following methods:
  - `banner.getStringProperty(key)` for accessing `String` properties.
  - `banner.getNumberProperty(key)` for accessing `Number` properties.
  - `banner.getBooleanProperty(key)` for accessing `Boolean` properties.
  - `banner.getJSONProperty(key)` for accessing `JSONObject` properties.
  - `banner.getImageProperty(key)` for accessing image URL properties as `String`s.
  - `banner.getTimestampProperty(key)` for accessing Unix UTC millisecond timestamp properties as `Long`s.

##### Changed
- Changed the behavior of templated In-App Messages to not automatically retry on endpoint errors to match the behavior of the iOS and Web SDKs.
- The default client-side rate limiting values for Banners refresh has been increased. For more information on SDK rate limiting, please refer to the [Braze Developer Guide](https://www.braze.com/docs/developer_guide/sdk_integration/rate_limits#braze-sdk-rate-limits).

## 37.0.0

[Release Date](https://github.com/braze-inc/braze-android-sdk/releases/tag/v37.0.0)

#### Breaking
- Removed the config field `BrazeConfig.setIsHtmlInAppMessageApplyWindowInsetsEnabled()` and defaulted its behavior to true. The SDK will now unconditionally apply window insets to all HTML In-App Messages.
- Removed `IBraze.requestContentCardsRefresh(boolean)`. Please instead use `IBraze.requestContentCardsRefresh()` and `IBraze.requestContentCardsRefreshFromCache()`.
- Removed `BrazeConfig.Builder.setDeviceObjectWhitelist()`. Please use `BrazeConfig.Builder.setDeviceObjectAllowlist()` instead.
- Removed `BrazeConfig.Builder.setDeviceObjectWhitelistEnabled()`. Please use `BrazeConfig.Builder.setDeviceObjectAllowlistEnabled()` instead.
- Removed `ContentCardsUpdatedEvent.getLastUpdatedInSecondsFromEpoch`. Please instead use `getTimestampSeconds()`(Java) or `timestampSeconds`(Kotlin).
- Removed `FeatureFlag.getTimestamp(key)`. Please use `FeatureFlag.getTimestampProperty(key)` instead.
- Removed `BrazeWebViewClient.shouldInterceptRequest(view, url)`. Please use `BrazeWebViewClient.shouldInterceptRequest(view, request)` instead.
- Removed `IBraze.getInstallTrackingId()`. Please use `IBraze.deviceId` instead.

##### Fixed
- Fixed an issue where a `LeakedClosableViolation` would occur when disabling and re-enabling the SDK.
- Fixed an issue with Android TalkBack announcing "double tap to activate" on header and body text in In-App Messages.

##### Added
- Added support for Android 16 (API 36).
  - Note that apps targeting API 36 should update to this SDK version.
- Added `shutdown()` to `IBrazeImageLoader` to allow for cleanup of resources.
- Improved accessibility support across In-App Messages and Content Cards by introducing alt text for images (by setting their content description).
- Added the ability to pass `null` to `BrazeUser.setGender(gender)` in order to unset the gender value.

##### Changed
- `UriAction.openUriWithActionViewFromPush`, `UriAction.openUriWithWebViewActivity`, and `UriAction.openUriWithWebViewActivityFromPush` are marked as `open` and can now be overridden.

## 36.0.0

[Release Date](https://github.com/braze-inc/braze-android-sdk/releases/tag/v36.0.0)

> [!IMPORTANT]
> This release reverts the increase to the minimum Android SDK version of the Braze Android SDK from API 21 to API 25 introduced in 34.0.0. This allows the SDK to once again be compiled into apps supporting as early as API 21. Note that while we are re-introducing the ability to compile, we are not reintroducing formal support for <API 25, and cannot guarantee that the SDK will work as intended on devices running those versions.
>
> If your app supports those versions, you should:
> - Validate your integration of the SDK works as intended on physical devices (not just emulators) for those API versions.
> - If you cannot validate expected behavior, you must either call [disableSDK](https://braze-inc.github.io/braze-android-sdk/kdoc/braze-android-sdk/com.braze/-braze/-companion/disable-sdk.html), or not initialize the SDK on those versions. Otherwise, you may cause unintended side effects or degraded performance on your end users’ devices.

#### Breaking
- Fixed an issue where In-App Messages would cause a read on the main thread.
  - `BrazeInAppMessageManager.displayInAppMessage` is now a Kotlin suspend function.
  - If you do not call this function directly, you do not need to make any changes.
- AndroidX Compose BOM updated to 2025.04.01 to handle updates in the Jetpack Compose APIs.
  
##### Fixed
- Fixed a potential issue where the SDK could incorrectly calculate in-flight In-App Message requests and prevent new In-App Messages from being triggered.
- Ensured that Content Cards, In-App Messages, Feature Flags, and Banners are cleared when calling `Braze.wipeData()`.
- Set default background of `BannerView` to transparent.
- Fixed an issue where `BrazeInAppMessageManager.activity` would point to the previous activity when an Activity on the blocklist was active.
- Fixed an issue where In-App Messages would continue consuming predictive back callbacks after the message was dismissed/closed.
  - For more detail: The predictive back callback not removed when the In-App Message was closed via the close button (or any other non-back dismissal method). This caused two back button invocations to be needed to trigger the host Activity/Fragment's predictive back callback.

##### Added
- Added a parameter `enablePullToRefresh` to `ContentCardsList` in Jetpack Compose to allow for disabling pull-to-refresh behavior.

##### Changed
- Removed the deprecated `announceForAccessibility` in favor of `accessibilityLiveRegion` and `contentDescription` for accessibility TalkBack.
- Removed any displayed In-App Messages when calling `Braze.changeUser()`.
- Modified `BrazeActivityLifecycleCallbackListener` to keep track of the latest activity in use.
  - This is used to handle push permission prompts for various channels (ie. In-App Messages, Banners, etc).
  - If you plan on using push permission prompts from a channel other than In-App Messages, you should make sure you're registering `BrazeActivityLifecycleCallbackListener` in your Application class.
- Set `allowFileAccess` to `false` in `BannerView`.

## 35.0.0

[Release Date](https://github.com/braze-inc/braze-android-sdk/releases/tag/v35.0.0)

#### Breaking
- HTML In-App Messages will now persist the WebView when the app is put in the background.
  - To disable this feature, use `<bool name="com_braze_persist_webview_when_backgrounding_app">false</bool>` in your `braze.xml` file.
- Removes the ability to control whether the SDK prevents showing In-App Messages to different users in certain edge cases.
  - Removes the option to configure via `braze.xml` through `<bool name="com_braze_prevent_in_app_message_display_for_different_user">true</bool>`.
  - Removes the option to configure via runtime configuration through `BrazeConfig.setShouldPreventInAppMessageDisplayForDifferentUsers()`.
  - The SDK will now always behave as if this configuration option were set to true.

##### Fixed
- Control banners will invoke `bannerView.heightCallback` with a value of 0.0. Previously it was not being called for control banners.
- Fixed an issue where sending a test banner from the dashboard would not update immediately.

##### Added
- Added the ability to get success and failure callbacks for `BrazeUser.requestBannersRefresh()`.
- Allows user to subscribe to Banner update errors with `Braze.subscribeToBannersErrors()`.

## 34.0.0

[Release Date](https://github.com/braze-inc/braze-android-sdk/releases/tag/v34.0.0)

#### Breaking
- Updated the minimum SDK version from 21 (Lollipop) to 25 (Nougat).

##### Added
- Adds `BrazeNotificationPayload.isSilentPush` to check if a notification payload is a silent push.
- Adds `BrazeUser.setLineId(String)` to set the [LINE](https://www.braze.com/docs/user_guide/message_building_by_channel/line) ID of a user.
  - Adds `brazeBridge.getUser().setLineId(String)` to the javascript interface for HTML In-App Messages and Banners.
- Added the ability to forcibly pad In-App Messages with the height of the status bar.
    - Configured via `braze.xml` through `<bool name="com_braze_in_app_message_add_status_bar_padding">true</bool>`.
    - Can also be configured via runtime configuration through `BrazeConfig.setShouldAddStatusBarPaddingToInAppMessages()`.
    - Defaults to false. You should not change this value unless you're seeing issues with In-App Messages close button being obscured by the status bar when using a cross-platform framework like React Native or Flutter.
- Added a callback in `BannerJavascriptInterface` for dynamically setting the height of a Banner.

#### Fixed
- Fixed an issue where automatic location collection being disabled would also disable Geofences.

## 33.1.0

[Release Date](https://github.com/braze-inc/braze-android-sdk/releases/tag/v33.1.0)

##### Fixed
- Fixed an issue where `ContentCardsFragment` would not show the empty state if the user had only control cards.

##### Added
- Adds support for the Braze Banner Cards product.
- Added `BrazeWebViewClient` to facilitate the creation of `WebViewClient`s in Banners and In-App Messages.
  - Added `BannerWebViewClient`, which extends `BrazeWebViewClient`.
  - `InAppMessageWebViewClient` now extends `BrazeWebViewClient`.
- Added `JavascriptInterfaceBase` to simplify the creation of JavaScript interfaces for Banners and In-App Messages.
  - Added `BannerJavascriptInterface`, which extends `JavascriptInterfaceBase`.
  - `InAppMessageJavascriptInterface` now extends `JavascriptInterfaceBase`.
- Added `IBannerWebViewClientListener` interface for Banner WebViewClient listeners.
- Added an optional button id parameter to `IInAppMessage.logClick`.

##### Changed
- Changed the location of `brazeBridge` to be located in file `braze-html-bridge.js`. `brazeBridge` is now accessible in both Banners and In-App Messages.
  - `braze-html-in-app-message-bridge.js` is now deprecated and will be removed in a future version of the SDK, in favor of `braze-html-bridge.js`.
- Changed properties in `AttributionData` from non-nullable to nullable to allow for optional values.

## 33.0.0

[Release Date](https://github.com/braze-inc/braze-android-sdk/releases/tag/v33.0.0)

##### Breaking
- Updated Kotlin from 1.8 to Kotlin 2.0.

##### Fixed
- Braze HTML In-App Message bridge method `incrementCustomUserAttribute()` will use the provided value as the increment amount instead of always incrementing by 1.
- Fixed an issue where In-App Message text alignments would not match what was set in the dashboard in some cases.
    - Removed `android:supportsRtl="true"` from android-sdk-ui `AndroidManifest.xml`. You should have this in your application `AndroidManifest.xml`.
    - Removed `android:textAlignment="viewStart"` from the In-App Message layouts, since this is sent by the server.
- Fixed an issue where Content Cards and Feature Flags were not refreshing after a session started due to a session timeout.
- Fixed an issue with SDK Authentication where tokens that expired and refreshed mid session would be treated as failed.

##### Changed
- Braze HTML In-App Message bridge method will now also accept strings for `incrementCustomUserAttribute()`, `setDateOfBirth()`, `setCustomLocationAttribute()`, and `logPurchase()`.

## 32.1.0

[Release Date](https://github.com/braze-inc/braze-android-sdk/releases/tag/v32.1.0)

##### Fixed
- Fixed an issue where geofence events could not be sent when the app is in the background.
- Fixed an issue where In-App Messages would fail to be dismissed when the host app is using the predictive back gesture.

##### Added
- Added support for an upcoming Braze SDK Debugging tool.
- Added the ability to prevent certain edge cases where the SDK could show In-App Messages to different users than the one that triggered the In-App Message.
    - Configured via `braze.xml` through `<bool name="com_braze_prevent_in_app_message_display_for_different_user">true</bool>`.
    - Can also be configured via runtime configuration through `BrazeConfig.setShouldPreventInAppMessageDisplayForDifferentUsers()`.
    - Defaults to false. Note that even when false, the SDK will still prevent most cases of showing In-App Messages to different users. This configuration option is designed to prevent edge cases such as when the user changes while on a `BrazeActivityLifecycleCallbackListener` blocked Activity or when a mismatched message is still in the stack.

##### Changed
- Changed the behavior of the `Braze.getDeviceId()` method to return a different device ID based on the API key used to initialize the SDK.

## 32.0.0

[Release Date](https://github.com/braze-inc/braze-android-sdk/releases/tag/v32.0.0)

##### Breaking
- Fixed issue where cards with duplicate IDs would cause a crash in Jetpack Compose Content Cards.
  - If you manually add cards, please ensure that they have unique IDs.

##### Fixed
- Fixed an issue where closing an In-App Message could throw an error if the previously focused `View` was removed.
- Fixed an issue where some In-App Messages could display after their expiration time.
- Fixed an issue with In-App Message and Content Cards not displaying RTL language properly.
- Fixed an issue where logging In-App Message impression or clicks could result in blocking the main thread.

##### Added
- Added support for Android 15 (API 35).
  - Note that apps targeting API 35 should update to this SDK version.

##### Changed
- Changed the behavior of `Braze.wipeData()` to retain external subscriptions (like `Braze.subscribeToContentCardsUpdates()`) after being called.

## 31.1.0

[Release Date](https://github.com/braze-inc/braze-android-sdk/releases/tag/v31.1.0)

##### Fixed
- Added `getTimestampProperty(key)` to `FeatureFlag` and deprecated `getTimestamp(key)` for consistency.

##### Added
- Added Azerbaijani language translations for Braze UI elements.

## 31.0.0

[Release Date](https://github.com/braze-inc/braze-android-sdk/releases/tag/v31.0.0)

#### Breaking
- `BrazeImageUtils::getBitmap` now returns a `BitmapAndHeaders` object instead of just a `Bitmap`. This object contains the `Bitmap` and headers from the image download network request.
  - Custom Image Loaders that have used code from `DefaultBrazeImageLoader` may need to update their code to handle the new return type.

##### Fixed
- Fixed the potential for `ViewUtils.removeViewFromParent` to cause a crash.
- Fixed an issue where an HTML In-App Message could crash if a bad external link had a query parameter of `target="_blank"`. Thanks to `@chenxiangcxc` for finding the issue.
- Fixed an issue where images would be cached when the HTTP headers indicated they shouldn't be cached.
- Fixed an issue where some liquid templated images would not have the proper aspect ratio.

##### Added
- Added support for new Feature Flag property types by adding `getJsonProperty(key)`, `getImageProperty(key)`, and `getTimestampProperty(key)` to `FeatureFlag`.

##### Changed
- Removed `@Synchronized` from Brazelogger in order to eliminate noisy thread deadlock logs.

## 30.4.0

[Release Date](https://github.com/braze-inc/braze-android-sdk/releases/tag/v30.4.0)

##### Fixed
- Fixed an issue with `com.braze.support.DateTimeUtils.nowInMilliseconds()` where, in the event of the device network time clock not being available, the SDK would continually log about the error.

##### Added
- Adds support for the `message_extras` Liquid tag for in-app messages.

## 30.3.0

[Release Date](https://github.com/braze-inc/braze-android-sdk/releases/tag/v30.3.0)

##### Added
- Added the fields `responseCode, responseHeaders, requestUrl` to `BrazeNetworkFailureEvent`.

## 30.2.0

[Release Date](https://github.com/braze-inc/braze-android-sdk/releases/tag/v30.2.0)

##### Added
- Introduces out-of-the-box [Jetpack Compose support](https://www.braze.com/docs/developer_guide/platform_integration_guides/android/content_cards/jetpackcompose/) for Content Cards. Add the `com.braze:android-sdk-jetpack-compose` module to your `build.gradle` if you would like to use this feature.

## 30.1.1

[Release Date](https://github.com/braze-inc/braze-android-sdk/releases/tag/v30.1.1)

##### Fixed
- Fixed an issue where the SDK would fail to unregister session seal broadcast receivers.
  - The intent action is suffixed with `.intent.BRAZE_SESSION_SHOULD_SEAL`.

## 30.1.0

[Release Date](https://github.com/braze-inc/braze-android-sdk/releases/tag/v30.1.0)

##### Added
- Added the ability to configure whether SDK created Activities (such as `ContentCardsActivity`, `BrazeWebViewActivity`, etc.) use the `WindowManager.LayoutParams.FLAG_SECURE` to prevent screen capturing.
    - Configured via `braze.xml` through `<bool name="com_braze_use_activity_window_flag_secure">true</bool>`.
    - Can also be configured via runtime configuration through `BrazeConfig.setShouldUseWindowFlagSecureInActivities()`.
    - Defaults to false.

## 30.0.0

[Release Date](https://github.com/braze-inc/braze-android-sdk/releases/tag/v30.0.0)

#### Breaking
- WebViews used for In-App Messages have been updated to use `WebViewAssetLoader`.
  - `WebSettings.allowFileAccess` is now set to `false` in `InAppMessageHtmlBaseView` and `BrazeWebViewActivity`.
  - If you are overriding `InAppMessageWebViewClient` and/or `InAppMessageHtmlBaseView`, please compare against the original classes to make sure your implementation is correctly loading the assets.
  - If you are not overriding `InAppMessageWebViewClient` or `InAppMessageHtmlBaseView`, everything will work as before.
  - If you are not using custom classes, everything will work as before.

##### Fixed
- Fixed an issue where `ImageView.setBitmap` was being called on a non-UI thread, causing `CalledFromWrongThreadException`.
- Fixed an issue where a StrictMode `DiskReadViolation` would occur when displaying an In-app Message. Thanks to @auxDK for finding the issue.

##### Added
- Added `BrazeNotificationUtils.routeUserWithNotificationOpenedIntent(Context, BrazePushEvent)` to process events when using `Braze.subscribeToPushNotificationEvents`.
  - See `/samples/firebase-push`.
- Added the ability to configure whether a user's notification subscription state should automatically be set to `OPTED_IN` when push permissions are granted.
    - Configured via `braze.xml` through `<bool name="com_braze_optin_when_push_authorized">true</bool>`.
    - Can also be configured via runtime configuration through `BrazeConfig.setOptInWhenPushAuthorized()`.
    - Defaults to true. This was the previous behavior.

## 29.0.1

[Release Date](https://github.com/braze-inc/braze-android-sdk/releases/tag/v29.0.1)

##### Fixed
- Fixed an issue where Content Cards saved directly to storage via API triggered campaigns could be purged after syncs.
- Fixed an issue with the default Content Card feed where images provided without default aspect ratios would display with the wrong dynamic aspect ratio.

## 29.0.0

[Release Date](https://github.com/braze-inc/braze-android-sdk/releases/tag/v29.0.0)

##### Breaking
- Renamed `BannerImageCard`, `BannerImageCardView`, and `BannerImageContentCardView` to `ImageOnlyCard`, `ImageOnlyCardView`, and `ImageOnlyContentCardView`.
- All styles used for Banner Cards have been updated to Image Only Cards. All keys with the word `banner` should be replaced with `image_only`.
- Device brand information is now sent. If you want to block this, see [Blocking data collection](https://www.braze.com/docs/developer_guide/platform_integration_guides/sdk_primer#blocking-data-collection).

##### Fixed
- Fixed an issue where `NotificationTrampolineActivity` would sometimes appear in the list of recent tasks.

##### Added
- Braze HTML In-App Message bridge method `setCustomUserAttribute()` will now accept a JSON Object as the value.
  - When passing a JSON Object, you can pass a third parameter of 'true' that will merge the JSON Object with the existing value.
- Adds a new option `REENQUEUE` to enum `InAppMessageOperation`.
  - Return this option in `IInAppMessageManagerListener.beforeInAppMessageDisplayed` to ensure that an in-app message is not displayed and is simply re-enqueued.
  - This option will reset any trigger times and re-eligibility rules as if it was never triggered. It will not add the message to the In-App Message stack.

## 28.0.0

[Release Date](https://github.com/braze-inc/braze-android-sdk/releases/tag/v28.0.0)

#### Breaking
- Updated minimum SDK version to 21 (Lollipop).
- Feature Flags functions have been modified.
  - `Braze.getFeatureFlag(id)` will now return null if the feature flag doesn't exist.
  - `Braze.subscribeToFeatureFlagsUpdates()` will only callback when a refresh request completes, and initially if previously cached data exists. It will also be called with cached feature flags for any refresh failures.
    - If you want the cached value immediately at app startup, use `Braze.getFeatureFlag(id)`.
- Refactored `DefaultInAppMessageViewWrapper.createButtonClickListener()` into `DefaultInAppMessageViewWrapper.createButtonClickListeners()`.

##### Fixed
- Fixed an issue where Firebase fallback service had a null `Context`. 
- Fixed an issue where calling `requestPushPermission()` before `closeMessage()` in the HTML bridge could result in the HTML IAM remaining in the view hierarchy.
- Fixed an issue where `Braze.removeSingleSubscription()` wouldn't remove synchronous subscriptions, resulting in memory leaks with `ContentCardsFragment`.

##### Changed
- `DefaultContentCardHandler` will sort by `Card.id` if both `Card.isPinned` and `Card.created` are equal.

## 27.0.1

##### Fixed
- Fixed a bug introduced in version 26.1.0 where additional empty network requests were sent on `openSession` calls. Customers on v27.0.0 are strongly encouraged to upgrade.

## 27.0.0

[Release Date](https://github.com/braze-inc/braze-android-sdk/releases/tag/v27.0.0)

⚠️ This version has a known issue. Please upgrade to v33.0.0.

#### Breaking
- Removed `IInAppMessage.logDisplayFailure()`.

##### Fixed
- Fixed the behavior of HTML In-App messages to restrict remote navigation inputs to their display WebView during message display on non touch-mode devices.

## 26.3.2

##### Fixed
- Fixed a bug introduced in version 26.1.0 where additional empty network requests were sent on `openSession` calls. Customers on v26.3.0 and v26.3.1 are strongly encouraged to upgrade.

## 26.3.1

[Release Date](https://github.com/braze-inc/braze-android-sdk/releases/tag/v26.3.1)

⚠️ This version has a known issue. Please upgrade to v33.0.0.

##### Fixed
- Internal bug fixes for an upcoming Braze push feature.

## 26.3.0

[Release Date](https://github.com/braze-inc/braze-android-sdk/releases/tag/v26.3.0)

⚠️ This version has a known issue. Please upgrade to v33.0.0.

##### Added
- Added the ability to forward Firebase push notifications to `FirebaseMessagingService` implementations if that push notification is not a Braze notification.
  - Configured via runtime configuration through `BrazeConfig.setFallbackFirebaseMessagingServiceEnabled()` and `BrazeConfig.setFallbackFirebaseMessagingServiceClasspath()`
  - Can also be configured via `braze.xml` through `<bool name="com_braze_fallback_firebase_cloud_messaging_service_enabled">true</bool>` and `<string name="com_braze_fallback_firebase_cloud_messaging_service_classpath">com.company.OurFirebaseMessagingService</string>`.
  - Defaults to false.

## 26.2.1

⚠️ This version has a known issue. Please upgrade to v33.0.0.

##### Fixed
- Fixed a bug introduced in version 26.1.0 where additional empty network requests were sent on `openSession` calls. Customers on v26.2.0 are strongly encouraged to upgrade.

## 26.2.0

[Release Date](https://github.com/braze-inc/braze-android-sdk/releases/tag/v26.2.0)

⚠️ This version has a known issue. Please upgrade to v33.0.0.

##### Fixed
- Fixed an issue with Unity not properly forwarding messages to the Braze Unity internal layer for In-App Message events.
- Fixed an issue on Android 13+ devices where push subscriptions would be set to `OPTED_IN` on every session after the user granted push permissions. Now, the SDK sets the user to `OPTED_IN` only once immediately after the user grants push permissions.

##### Changed
- Deprecated `IBraze.requestContentCardsRefresh(boolean)` in favor of `IBraze.requestContentCardsRefresh()` and `IBraze.requestContentCardsRefreshFromCache()`.

## 26.1.1

⚠️ This version has a known issue. Please upgrade to v33.0.0.

##### Fixed
- Fixed a bug introduced in version 26.1.0 where additional empty network requests were sent on `openSession` calls. Customers on v26.1.0 are strongly encouraged to upgrade.

## 26.1.0

[Release Date](https://github.com/braze-inc/braze-android-sdk/releases/tag/v26.1.0)

⚠️ This version has a known issue. Please upgrade to v33.0.0.

##### Important
- This release includes support for Android 14 (Upside Down Cake / API 34).

##### Added
- Added `verticalAccuracy` to location information.
  - `BrazeUser.setLastKnownLocation` now accepts verticalAccuracy.
  - Updates through Braze location APIs will automatically include verticalAccuracy if the device supports it.

##### Changed
- Changed target API for the SDK to 34.

## 26.0.0

[Release Date](https://github.com/braze-inc/braze-android-sdk/releases/tag/v26.0.0)

#### Breaking
- Added the ability to configure link target behavior for HTML In-App Messages through `BrazeConfig.setIsHtmlInAppMessageHtmlLinkTargetEnabled()` or via adding `<bool name="com_braze_html_in_app_message_enable_html_link_target">true</bool>` to your `braze.xml`. Defaults to enabled.
  - When enabled, a link in an In-App Message that has the link target set (e.g. `<a HREF="https://www.braze.com" target="_blank">Please Read</a>`) will open the link in a browser, but will not close the In-App Message.

##### Fixed
- Fixed an issue where a slideup In-App Message would not be auto-dismissed if the user interacted with it.
- Fixed an issue where a user's push subscription state changed to "subscribed" instead of "opted in" upon accepting the Android 13+ push prompt.

## 25.0.0

[Release Date](https://github.com/braze-inc/braze-android-sdk/releases/tag/v25.0.0)

### Important

Our SDK is now hosted in Maven Central. You can remove `https://braze-inc.github.io/braze-android-sdk/sdk` from your build.gradle and make sure you have `mavenCentral()` as a repository.

##### Added
- Added `BrazeLogger.enableVerboseLogging()` to more easily enable verbose logs.
- Added `Braze.getDeviceIdAsync()` which allows for asynchronously retrieving the Braze device identifier.
- Added `com.braze.events.IFireOnceEventSubscriber` to provide the ability to listen to Braze updates with a fire-only-once guarantee.
  ```kotlin
  Braze.getInstance(context).subscribeToContentCardsUpdates(IFireOnceEventSubscriber {
      // Only fires once
  })
  ```
- Updated `BrazeUser.setCustomUserAttribute()` to now accept nested custom attributes and arrays of objects. Please see our [public docs](https://www.braze.com/docs/user_guide/data_and_analytics/custom_data/custom_attributes/array_of_objects/#usage-examples) for more information.

## 24.3.0

[Release Date](https://github.com/braze-inc/braze-android-sdk/releases/tag/v24.3.0)

##### Fixed
- Fixed an issue where the SDK would attempt to to access the visual service WindowManager from non-visual contexts, resulting in benign StrictMode errors.
- Added `@JvmStatic` to `com.braze.push.BrazeHuaweiPushHandler.handleHmsRemoteMessageData()`.
- Fixed an issue where notification extra data was not being passed along in Push Story main image clicks.
- Fixed an issue where ContentCardAdapter was not properly handling bad indexes being passed in.
- Fixed an issue where a user's push subscription state would not change to "opted in" upon accepting the Android 13+ push prompt.

##### Added
- Added the ability to configure dismissal of Push Stories on click by adding `BrazeConfig.setDoesPushStoryDismissOnClick()` or `<bool name="com_braze_does_push_story_dismiss_on_click">true</bool>` to your `braze.xml`. Defaults to true.

## 24.2.0

[Release Date](https://github.com/braze-inc/braze-android-sdk/releases/tag/v24.2.0)

##### Added
- Added support for the upcoming Braze Feature Flags product.

##### Changed
- Changed the default behavior for images to more aggressively sample large images.
  - Images will be sampled until their effective bitmap size (i.e. W x H x 4 bytes) is below 16 MB.
  - Images will be sampled until both (and not either) the half-width and half-height of the image is less than or equal to the image destination dimensions.
- Changed the behavior of failed Content Card requests to automatically retry on server 500 errors and SDK Authentication errors.

## 24.1.0

[Release Date](https://github.com/braze-inc/braze-android-sdk/releases/tag/v24.1.0)

##### Added
- Added `BrazeActivityLifecycleCallbackListener.registerOnApplication()` which allows for registering the lifecycle callback listener from any `Context`.

## 24.0.0

[Release Date](https://github.com/braze-inc/braze-android-sdk/releases/tag/v24.0.0)

#### Breaking
- Location and geofence functionality has moved to a new module called `com.braze:android-sdk-location`. Add this module to your `build.gradle` if you are using Braze location functionality.
- Deprecated classes starting with `Appboy` have now been removed.
- Moved `com.appboy` packages to `com.braze`.
- All xml classes and values in them have been changed from `appboy` to `braze`. All custom code should be updated accordingly.
- `BrazeNotificationUtils.isAppboyPushMessage()` removed. Please use instead:
  - Java: `BrazeNotificationUtils.isBrazePushMessage(Intent)`
  - Kotlin: `Intent.isBrazePushMessage()`
- `APPBOY_NOTIFICATION_OPENED_SUFFIX`, `APPBOY_NOTIFICATION_RECEIVED_SUFFIX`, and `APPBOY_NOTIFICATION_DELETED_SUFFIX` are removed.
  - Instead, please use `Braze.getInstance(context).subscribeToPushNotificationEvents()`
- Updated the minimum version of `com.google.android.gms:play-services-location` required for Braze Geofences to `20.0.0`.

##### Added
- Added the ability to optionally pipe Braze logcat from `BrazeLogger` to a custom callback via `BrazeLogger.onLoggedCallback`.
  ```kotlin
    BrazeLogger.onLoggedCallback = fun(priority: BrazeLogger.Priority, message: String, throwable: Throwable?) {
      // Custom callback logic here
    }
  ```
  ```java
    BrazeLogger.setOnLoggedCallback((priority, s, throwable) -> {
      // Custom logic here
      return null;
    });
  ```

##### Changed
- Removed `BrazeUser.setFacebookData()` and `BrazeUser.setTwitterData()`.
- Changed the default behavior of `DefaultContentCardsUpdateHandler` to use the creation time vs last update time when sorting Content Cards.

## 23.3.0

[Release Date](https://github.com/braze-inc/braze-android-sdk/releases/tag/v23.3.0)

##### Fixed
- Fixed the behavior of the Braze HTML In-App Message bridge method `requestPushPermission()` to not cause the in-app message to reload.
- Fixed `com.braze.ui.inappmessage.views.InAppMessageImageView` to guard against null values of `InAppMessageImageView.inAppRadii`.

##### Changed
- Removed `com.appboy.ui.inappmessage.IInAppMessageViewWrapperFactory`. Please use `com.braze.ui.inappmessage.IInAppMessageViewWrapperFactory`.
- Changed `com.braze.ui.inappmessage.views.InAppMessageFullView.getMessageClickableView` to be nullable.

## 23.2.1

[Release Date](https://github.com/braze-inc/braze-android-sdk/releases/tag/v23.2.1)

##### Fixed
- Fixed the fields of `DefaultInAppMessageViewWrapper` to be `open`, allowing them to be subclassed in Kotlin properly.

## 23.2.0

[Release Date](https://github.com/braze-inc/braze-android-sdk/releases/tag/v23.2.0)

##### Fixed
- Fixed the fields of `DefaultInAppMessageViewWrapper` to be `protected`, allowing them to be subclassed.
- Fixed `BrazeNotificationPayload` and `BrazePushReceiver` to not hold onto an Activity context for longer than needed.

##### Added
- Added a config field `BrazeConfig.setIsHtmlInAppMessageApplyWindowInsetsEnabled()` to configure the SDK to automatically apply window insets to HTML In-App messages.
  - By default, this value is false.
- Added [`subscribeToNoMatchingTriggerForEvent`](https://braze-inc.github.io/braze-android-sdk/kdoc/braze-android-sdk/com.braze/-braze/subscribe-to-no-matching-trigger-for-event.html) which is called if no Braze in-app message was triggered for a given event.

##### Changed
- Removed `com.appboy.ui.inappmessage.listeners.IInAppMessageWebViewClientListener`. Please use `com.braze.ui.inappmessage.listeners.IInAppMessageWebViewClientListener`.
- Removed `AppboyInAppMessageHtmlBaseView.APPBOY_BRIDGE_PREFIX`. Please use `InAppMessageHtmlBaseView.BRAZE_BRIDGE_PREFIX`.

## 23.1.2

[Release Date](https://github.com/braze-inc/braze-android-sdk/releases/tag/v23.1.2)

##### Changed
- Removed the use of the Kotlin Coroutines method `limitedParallelism()`.

## 23.1.1

[Release Date](https://github.com/braze-inc/braze-android-sdk/releases/tag/v23.1.1)

##### Fixed
- Fixed the `DefaultInAppMessageViewWrapper` to be Kotlin open, allowing it to be subclassed.

## 23.1.0

[Release Date](https://github.com/braze-inc/braze-android-sdk/releases/tag/v23.1.0)

##### Added
- Added more reliable HTML In-App Message focusing specifically for TV environments. To use this behavior please set `com.braze.configuration.BrazeConfig.Builder.setIsTouchModeRequiredForHtmlInAppMessages` to `false`.
- Added `BrazeNotificationPayload.extras` as a `Map<String, String>` to easily retrieve dashboard provided KVPs for push notification data.
- Added support for Content Cards to evaluate Retry-After headers.

## 23.0.1

[Release Date](https://github.com/braze-inc/braze-android-sdk/releases/tag/v23.0.1)

##### Fixed
- Fixed an issue where `BaseCardView` would sometimes have the wrong size for a given image.

##### Changed
- Added proguard rules to keep `enum.values()` and `enum.valueOf(String)` for users who don't use the default Android proguard rules.

## 23.0.0

[Release Date](https://github.com/braze-inc/braze-android-sdk/releases/tag/v23.0.0)

#### Breaking
- `BaseContentCardView.bindViewHolder()` now takes `Card` instead of generic type.

##### Fixed
- Fixed an issue where apps with a target of Android 12 running on Android 13 devices would not automatically create a default notification channel upon a push notification being received.

##### Added
- Added ability to retrieve deeplinks from `BrazeNotificationPayload` objects via `BrazeNotificationPayload().deeplink`.

## 22.0.0

[Release Date](https://github.com/braze-inc/braze-android-sdk/releases/tag/v22.0.0)

#### Breaking
- `Appboy.java` is now `Braze.kt`. Kotlin clients will need to update their code to support the use of Kotlin properties on the Braze singleton where needed.
  - `Braze.registerPushToken()`/`Braze.getRegisteredPushToken()` is now `Braze.setRegisteredPushToken()`/`Braze.getRegisteredPushToken()`. If using Kotlin, use the property `Braze.registeredPushToken`.
  - `Braze.getDeviceId` is now just `Braze.deviceId` for Kotlin.
  - `Braze.enableMockNetworkAppboyRequestsAndDropEventsMode` is now `Braze.enableMockNetworkRequestsAndDropEventsMode()`.
  - `Appboy.java` has been removed. For example, calls like `Appboy.getInstance()` will need to be `Braze.getInstance()` moving forward.
  - Replaced `setCustomAppboyNotificationFactory()` with `setCustomBrazeNotificationFactory() / customBrazeNotificationFactory`.
  - Renamed `enableMockAppboyNetworkRequestsAndDropEventsMode` to `enableMockNetworkRequestsAndDropEventsMode`.
- Moved `com.appboy.IBrazeEndpointProvider` to `com.braze.IBrazeEndpointProvider`.
- Renamed `com.appboy.events.IEventSubscriber` to `com.braze.events.IEventSubscriber`.
- Removed `Appboy.registerAppboyPushMessages() / Appboy.getAppboyPushMessageRegistrationId()`. Replaced with `getRegisteredPushToken() / setRegisteredPushToken()`.
- Replaced `IAppboyNotificationFactory` with `IBrazeNotificationFactory`.

##### Fixed
- Fixed an issue in `BrazePushReceiver` where eager In-App Message test displays and Content Card serializations from push notifications wouldn't work unless notifications were enabled on the device.
- Fixed an issue where devices between the API 19 up to API 29 would not perform automatic data syncs in some cases.
- Fixed an issue where carryover in-app messages wouldn't display on subsequent Views on new Activities.
- Fixed an issue where some long running In-App Message HTML WebViews would call View methods on non UI threads.

##### Added
- Added `IBraze.subscribeToPushNotificationEvents()` to allow for subscriptions to push notification events without the use of a `BroadcastReceiver`.
  - Recommended to be placed in your `Application.onCreate()`.

##### Changed
- Changed `com.braze.models.outgoing.BrazeProperties.clone()` to return `BrazeProperties?`.

## 21.0.0

[Release Date](https://github.com/braze-inc/braze-android-sdk/releases/tag/v21.0.0)

##### Important
- This release includes support for Android 13 (Tiramisu / API 33).

#### Breaking
- Removed `IAppboy.logContentCardsDisplayed`. This method was not part of the recommended Content Cards integration and can be safely removed.

##### Changed
- Changed target API for the SDK to 33.

## 20.0.0

[Release Date](https://github.com/braze-inc/braze-android-sdk/releases/tag/v20.0.0)

#### Breaking
- Changed `BrazeNotificationStyleFactory` to remove deprecated functions.
  - Removed `BrazeNotificationStyleFactory.getBigNotificationStyle(Context, Bundle, Bundle, NotificationCompat.Builder)`. Use `BrazeNotificationStyleFactory.getNotificationStyle(NotificationCompat.Builder, BrazeNotificationPayload)` instead.
  - Removed `BrazeNotificationStyleFactory.getBigTextNotificationStyle(BrazeConfigurationProvider, Bundle)`. Use `BrazeNotificationStyleFactory.getBigTextNotificationStyle(BrazeNotificationPayload)` instead.
  - Removed `BrazeNotificationStyleFactory.getStoryStyle(Context, Bundle, Bundle, NotificationCompat.Builder)`. Use `BrazeNotificationStyleFactory.getStoryStyle(NotificationCompat.Builder, BrazeNotificationPayload)` instead.
- Changed `BrazeNotificationActionUtils` to remove deprecated functions.
  - Removed `BrazeNotificationActionUtils.addNotificationActions(Context, NotificationCompat.Builder, Bundle)`. Use `BrazeNotificationActionUtils.addNotificationActions(NotificationCompat.Builder, BrazeNotificationPayload)` instead.
  - Removed `BrazeNotificationActionUtils.addNotificationAction(Context, NotificationCompat.Builder, Bundle, Int)`. Use `BrazeNotificationActionUtils.addNotificationAction(BrazeNotificationPayload.ActionButton)` instead.
  - Removed `AppboyNotificationActionUtils`. Use `BrazeNotificationActionUtils` instead.
- Removed `AppboyHuaweiPushHandler`. Use `BrazeHuaweiPushHandler` instead.
- Removed `AppboyFirebaseMessagingService`. Use `BrazeFirebaseMessagingService` instead.
- Removed `AppboyAdmReceiver`. Use `BrazeAmazonDeviceMessagingReceiver` instead.
- `BrazeFirebaseMessagingService.handleBrazeRemoteMessage()` and `BrazeFirebaseMessagingService.isBrazePushNotification()` now require non-null parameters.
- `UriAction.channel` is now `Channel.CONTENT_CARD` for actions that originate from a Content Card instead of `Channel.NEWS_FEED`.

##### Fixed
-  Fixed an issue that would prevent SDK Authentication errors from being retried.

##### Added
- Modified `BrazeProperties.addProperties()` to allow adding nested properties via `JSONObject` or `Map<String, *>`.
- Added support for Braze Action Deeplink Click Actions.

##### Changed
- Slideup messages now have a maximum width of 450dp. This can be adjusted by modifying `@dimen/com_braze_inappmessage_slideup_max_width`.
- Added `com.braze.Constants` with constants starting with "BRAZE_" that replace the corresponding "APPBOY_" constants in `com.appboy.Constants`. The "APPBOY_" constants are deprecated and will be removed in a future release.

## 19.0.0

##### Important
- It is highly recommended to include the compiler flag `-Xjvm-default=all` in your Gradle build options due to the new use of default arguments in the SDK. Without this flag, you may see a compiler warning about "Inheritance from an interface with '@JvmDefault' members". An example is included below:

```groovy
  android {
    kotlinOptions {
      freeCompilerArgs = ['-Xjvm-default=all']
      jvmTarget = "1.8"
    }
  }
```

[Release Date](https://github.com/braze-inc/braze-android-sdk/releases/tag/v19.0.0)

##### ⚠ Breaking
- Modified behavior of `BrazeProperties(JSONObject)` when `Date` is part of JSONObject.
  - Previously, Date objects in the JSONObject would be converted with the `Date.toString()` (e.g. "Thu Jan 01 03:15:33 CST 1970").
  - Date objects in the JSONObject are now converted to `BrazeDateFormat.LONG` (e.g. "1970-01-01 09:15:33"). This behavior is consistent with `BrazeProperties.addProperty(Date)`.
- Converted `IInAppMessage` to Kotlin and changed several methods to no longer allow for null inputs or return boolean statuses on field setters.
  - `IInAppMessage.setClickAction()` is renamed to `setClickBehavior()` and now returns void.
  - `MessageButton.setClickAction()` is renamed to `setClickBehavior()` and now returns void.
  - `InAppMessageImmersiveBase.setMessageButtons()` no longer accepts null. Pass in an empty list to clear.
- Converted `Card` to Kotlin, so JVM signatures may have changed.
  - Removed `Card.isEqualToCard()`. Please use `card.equals(otherCard)` instead.
  - Removed `Card.isRead()` and `Card.setIsRead()`. Please use `Card.isIndicatorHighlighted` (Kotlin) or `Card.isIndicatorHighlighted()` and `Card.setIndicatorHighlighted()` (Java).
- Removed `com.appboy.AnimationUtils`, `com.appboy.ViewUtils`, `com.appboy.UriUtils`, `com.appboy.IAction`, `com.appboy.NewsfeedAction` and `com.appboy.UriAction` classes. The Braze namespaced classes remain.
- `BrazeDeeplinkHandler.createUriActionFromUrlString()` and `BrazeDeeplinkHandler.createUriActionFromUri()` now require non-null values for uri/url and channel.
  - `AppboyNavigator` has been removed in favor of `BrazeDeeplinkHandler`.
- Removed `AppboyNotificationUtils` in favor of `BrazeNotificationUtils`.
- Removed `AppboyLifecycleCallbackListener`. Please use `BrazeActivityLifecycleCallbackListener`.
  - Removed `BrazeLifecycleCallbackListener.setInAppMessagingRegistrationBlacklist()` in favor of `BrazeLifecycleCallbackListener.setInAppMessagingRegistrationBlocklist()`. Removed `BrazeLifecycleCallbackListener.setSessionHandlingBlacklist()` in favor of `BrazeLifecycleCallbackListener.setSessionHandlingBlocklist()`.
- Removed `AppboyContentCardsManager`. Please use `BrazeContentCardsManager` instead.
- Removed `AppboyEmptyContentCardsAdapter`. Please use `EmptyContentCardsAdapter` instead.
- Removed `BrazeUser.setAvatarImageUrl(String)`.

##### Fixed
- Fixed the startup behavior of the SDK to not perform caller thread blocking operations when setting up SharedPreferences and other disk reading I/O.
- Fixed a potential issue where the default implementation of `Webview.onRenderProcessGone()` could lead to app crashes. Thanks to @ankitsingh08 for finding the issue.

##### Changed
- Added `BrazeProperties(Map<String, *>)` constructor.
- Changed `Appboy.getConfiguredApiKey()` to accept a `BrazeConfigurationProvider` instead of a `Context` object.
- Deprecated `AppboyBootReceiver`. Please use `BrazeBootReceiver` instead.
- Deprecated `APPBOY_WEBVIEW_URL_EXTRA`. Please use `BRAZE_WEBVIEW_URL_EXTRA` instead.
- Changed the SDK to not wake the screens of `Configuration.UI_MODE_TYPE_TELEVISION` devices when receiving push notifications.
  - These screen types will not be awoken even if `isPushWakeScreenForNotificationEnabled()` is true and the permission `Manifest.permission.WAKE_LOCK` is granted.
  - Special thanks to @IanGClifton for https://github.com/braze-inc/braze-android-sdk/pull/213.

## 18.0.1

[Release Date](https://github.com/braze-inc/braze-android-sdk/releases/tag/v18.0.1)

##### Fixed
- Fixed an issue introduced in 17.0.0 where some HTML In-App Message zip asset files containing hidden `__MACOSX` folders without a corresponding entry for that folder would cause the in-app message to fail to display.

## 18.0.0

##### Important
- It is highly recommended to include the compiler flag `-Xjvm-default=all` in your Gradle build options due to the new use of default arguments in the SDK. Without this flag, you may see a compiler warning about "Inheritance from an interface with '@JvmDefault' members". An example is included below:

```groovy
  android {
    kotlinOptions {
      freeCompilerArgs = ['-Xjvm-default=all']
      jvmTarget = "1.8"
    }
  }
```

[Release Date](https://github.com/braze-inc/braze-android-sdk/releases/tag/v18.0.0)

> This version has a known issue with HTML In-App Message which was fixed in v18.0.1
 
##### ⚠ Breaking
- Removed `AppboyLruImageLoader` in favor of `DefaultBrazeImageLoader`.
  - `com.appboy.lrucache.AppboyLruImageLoader` -> `com.braze.images.DefaultBrazeImageLoader`.
  - `com.appboy.Appboy.getAppboyImageLoader` -> `com.appboy.Appboy.getImageLoader`.
  - `com.appboy.Appboy.setAppboyImageLoader` -> `com.appboy.Appboy.setImageLoader`.
- Removed `IAppboyEndpointProvider` in favor of `IBrazeEndpointProvider`.
    - If using `Braze.setAppboyEndpointProvider()` please use `Braze.setEndpointProvider()`.
   
##### Fixed
- Fixed an issue introduced in 15.0.0 where Full in-app messages on tablets may have had an incorrect background color.

##### Added
- Added the ability to change SDK authentication signature with `Braze.changeUser()` when the current user id and a new signature is passed in.
    - Previously, `Braze.changeUser()` would not change the SDK authentication signature if the current user id was used.

##### Changed
- `InAppMessageCloser` is deprecated.
  - Use `BrazeInAppMessageManager.hideCurrentlyDisplayingInAppMessage()` to hide currently displayed in-app messages.
  - Use `IInAppMessage.setAnimateOut()` to set whether your in-app message should animate on close.
  - New version of `IInAppMessageManagerListener.onInAppMessageClicked()` and `IInAppMessageManagerListener.onInAppMessageButtonClicked()` that don't use `InAppMessageCloser` have been added.
    - If you override the deprecated functions that use `InAppMessageCloser`, those will be called.
    - If you override the new functions and don't override the deprecated functions, the new functions will be called.
- Deprecated `ContentCardsUpdatedEvent.getLastUpdatedInSecondsFromEpoch`.
    - Use `getTimestampSeconds()` (Java) or `timestampSeconds` (Kotlin).

## 17.0.0

[Release Date](https://github.com/braze-inc/braze-android-sdk/releases/tag/v17.0.0)

:warning: This version has a known issue with HTML In-App Message which was fixed in v18.0.1

##### ⚠ Breaking
- `BrazeLogger.setLogLevel()` replaced with direct property setter `BrazeLogger.logLevel` for Kotlin.
- Removed `AppboyLogger, com.appboy.IntentUtils, com.appboy.StringUtils` class. The Braze namespaced classes remain.
- Removed `com_braze_locale_api_key_map` as a configuration option and `BrazeConfig.setLocaleToApiMapping()`. If you need to change your API key based on locale, please use `BrazeConfig` at runtime instead.

##### Added
- Added `Braze.isDisabled()` to determine whether the SDK is disabled.
- Added `Braze.addSdkMetadata()` to allow self reporting of SDK Metadata fields via the `BrazeSdkMetadata` enum.
  - Fields may also be added via a `string-array` to your `braze.xml` with the key `com_braze_sdk_metadata`. The allowed items are the same as the keys found in the `BrazeSdkMetadata` enum. For example when using Branch:
  ```xml
    <string-array name="com_braze_sdk_metadata">
     <item>BRANCH</item>
    </string-array>
  ```
  - Fields are additive across all reporting methods.

## 16.0.0

[Release Date](https://github.com/braze-inc/braze-android-sdk/releases/tag/v16.0.0)

##### ⚠ Breaking
- Removed `AppboyConfigurationProvider` in favor of `BrazeConfigurationProvider`.
  - Any deprecated usages, such as in the `IBrazeNotificationFactory` have also been removed.

##### Fixed
- Fixed an issue introduced in 13.1.0 where session start location updates would fail to update on pre API 30 devices.
- Fixed an issue introduced in 13.1.0 where geofence update events would fail to update properly.

##### Added
- Added the ability to namespace all `braze.xml` configurations to be able to use `braze` in place of `appboy`. The Braze namespaced configuration keys will take precedence over the `appboy` keys.
  - For example, `com_appboy_api_key` can be replaced with `com_braze_api_key`.
  - Be sure to look for and update any API keys in your build variants as the `com_braze_api_key` from your default variant might take precedence unexpectedly.
  - All `com_appboy_*` configuration keys in XML will be removed in a future release so it is advised to migrate these configuration keys to their `com_braze_*` counterparts.

##### Changed
- Changed target API for the SDK to 31.

## 15.0.0

[Release Date](https://github.com/braze-inc/braze-android-sdk/releases/tag/v15.0.0)

##### Important
- It is highly recommended to do extensive QA after updating to this release, especially for clients doing any amount of Content Card or In-App Message customizations.

##### ⚠ Breaking
- All Content Cards layout/drawables/colors/dimens identifiers containing `com_appboy_content_cards`/`com_appboy_content_card` were replaced with `com_braze_content_cards`/`com_braze_content_card` respectively.
  - Content Card drawables `icon_pinned, icon_read, icon_unread` are now `com_braze_content_card_icon_pinned, com_braze_content_card_icon_read, com_braze_content_card_icon_unread`.
- All In-App Message layout/drawables/colors/dimens identifiers containing `com_appboy_inappmessage`/`com_appboy_in_app_message` replaced with `com_braze_inappmessage`.
- All styles under namespace `Appboy.*` moved to `Braze.*`.
  - Any `Appboy.*` style overrides must be migrated to `Braze.*` as there is no backwards compatibility.
  - For example, a style override for `Appboy.Cards.ImageSwitcher` must be renamed to `Braze.Cards.ImageSwitcher`.
- Several classes/interfaces have been moved to a Braze namespace/package.
  - In-App Messages
    - In-App Message classes under `com.appboy.models.*` moved to `com.braze.models.inappmessage`
    - Class `com.appboy.ui.inappmessage.InAppMessageCloser` -> `com.braze.ui.inappmessage.InAppMessageCloser`
    - Enum `com.appboy.ui.inappmessage.InAppMessageOperation` -> `com.braze.ui.inappmessage.InAppMessageOperation`
    - Enums in package `com.appboy.enums.inappmessage.*` moved to `com.braze.enums.inappmessage`
  - Content Cards
    - Interface `IContentCardsUpdateHandler` moved to `com.braze.ui.contentcards.handlers.IContentCardsUpdateHandler`
    - Interface `IContentCardsViewBindingHandler` moved to `com.braze.ui.contentcards.handlers.IContentCardsViewBindingHandler`
    - Interface `AppboyContentCardsActionListener` moved to `com.braze.ui.contentcards.listeners.DefaultContentCardsActionListener`
    - Classes in package `com.appboy.ui.contentcards.view.*` moved to `com.braze.ui.contentcards.view.*`
      - This is the package containing all Content Card default views.
    - Class `com.appboy.events.ContentCardsUpdatedEvent` -> `com.braze.events.ContentCardsUpdatedEvent`
  - Miscellaneous
    - Class `AppboyBaseFragmentActivity` moved to `com.braze.ui.activities.BrazeBaseFragmentActivity`
- Removed deprecated `IInAppMessageManagerListener#onInAppMessageReceived` from `IInAppMessageManagerListener`.
- Removed `AppboyUser` in favor of `BrazeUser`.
  - Note that for Kotlin consumers, `Appboy.currentUser?` and `Braze.currentUser?` are valid due to the removal of generics on the `Braze.getCurrentUser()` method.

##### Added
- Added support for Conversational Push.
- Added the ability for custom broadcast receivers to not require the host package name as a prefix when declaring intent filters in your app manifest.
  - `<action android:name="${applicationId}.intent.APPBOY_PUSH_RECEIVED" />` should be replaced with `<action android:name="com.braze.push.intent.NOTIFICATION_RECEIVED" />`
  - `<action android:name="${applicationId}.intent.APPBOY_NOTIFICATION_OPENED" />` should be replaced with `<action android:name="com.braze.push.intent.NOTIFICATION_OPENED" />`
  - `<action android:name="${applicationId}.intent.APPBOY_PUSH_DELETED" />` should be replaced with `<action android:name="com.braze.push.intent.NOTIFICATION_DELETED" />`
  - The `appboy` intents have been deprecated but are still available. They will be removed in a future release so migrating early is highly recommended.
  - Both the `appboy` and `braze` intents are sent for backwards compatibility so only one set should be registered at a time.
- Added `BrazeUser.addToSubscriptionGroup()` and `BrazeUser.removeFromSubscriptionGroup()` to add or remove a user from an email or SMS subscription group.
  - Added `brazeBridge.getUser().addToSubscriptionGroup()` and `brazeBridge.getUser().removeFromSubscriptionGroup()` to the javascript interface for HTML In-App Messages.

##### Changed
- Several classes in the android-sdk-ui artifact have been renamed to the Braze namespace/package. Whenever possible, the original classes are still available. However, they will be removed in a future release so migrating early is highly recommended.
  - Classes in package `com.appboy.push.*` moved to `com.braze.push.*`
  - Classes in package `com.appboy.ui.inappmessage.views` moved to `com.braze.ui.inappmessage.views`
  - Classes in package `com.appboy.ui.inappmessage.listeners` moved to `com.braze.ui.inappmessage.listeners`
  - Interfaces in `com.appboy.ui.inappmessage.*` moved to `com.braze.ui.inappmessage.*`
  - Class `com.appboy.AppboyFirebaseMessagingService` -> `com.braze.push.BrazeFirebaseMessagingService`
  - Class `com.appboy.AppboyAdmReceiver` -> `com.braze.push.BrazeAmazonDeviceMessagingReceiver`
  - Class `com.appboy.ui.AppboyContentCardsFragment` -> `com.braze.ui.contentcards.ContentCardsFragment`
  - Class `com.appboy.ui.activities.AppboyContentCardsActivity` -> `com.braze.ui.activities.ContentCardsActivity`
  - Class `com.appboy.ui.AppboyWebViewActivity` -> `com.braze.ui.BrazeWebViewActivity`
  - Class `com.appboy.ui.inappmessage.AppboyInAppMessageManager` -> `com.braze.ui.inappmessage.BrazeInAppMessageManager`
  - Class `com.appboy.ui.inappmessage.DefaultInAppMessageViewWrapper` -> `com.braze.ui.inappmessage.DefaultInAppMessageViewWrapper`
  - Class `com.appboy.AppboyLifecycleCallbackListener` -> `com.braze.BrazeActivityLifecycleCallbackListener`
- Changed the `ContentCardsFragment` and `BrazeInAppMessageManager` to clear their respective caches of messages after `wipeData()` is called.

## 14.0.1

[Release Date](https://github.com/braze-inc/braze-android-sdk/releases/tag/v14.0.1)

##### Fixed
- Fixed an issue with `BrazeProperties` not being kept via proguard rules.
- Fixed an issue on TV integrations where in app messages wouldn't properly be given focus when visible.

##### Added
- Added close icon highlighting for TV integrations when selecting the close button in In App Messages.

## 14.0.0

[Release Date](https://github.com/braze-inc/braze-android-sdk/releases/tag/v14.0.0)

##### ⚠ Breaking
- Interface `IInAppMessageViewWrapperFactory` changed to use `BrazeConfigurationProvider`.
- Interface `IAppboyImageLoader/IBrazeImageLoader` changed to use `com.braze.enums.BrazeViewBounds`.
- Class `com.appboy.configuration.AppboyConfig` is now `com.braze.configuration.BrazeConfig`. The original class has been removed and old usages should be updated.
- Class `com.appboy.enums.AppboyViewBounds` is now `com.braze.enums.BrazeViewBounds`. The original class has been removed and old usages should be updated.
- Removed `com.appboy.push.AppboyNotificationUtils#bundleOptString`.
- `Braze.logPurchase()` and `Braze.logEvent()` now impose a 50KB limit on event properties. If the supplied properties are too large, the event is not logged.
  - See `BrazeProperties.isInvalid()`.
- HTML In-App Messages rendered via the default `AppboyHtmlViewFactory` now require the device to be in touch mode to display.
  - See `getIsTouchModeRequiredForHtmlInAppMessages()` in the #added section for configuration on disabling this behavior.
- For Kotlin consumers, `Appboy.currentUser?` calls must be migrated to `Braze.getCurrentUser<BrazeUser>()` due to updated generics resolution.

##### Changed
- Several classes in the base artifact have been renamed to the Braze namespace/packages. Whenever possible, the original classes are still available. However, they will be removed in a future release so migrating early is highly recommended.
  - `com.appboy.Appboy` -> `com.braze.Braze`
  - `com.appboy.configuration.AppboyConfig` -> `com.braze.configuration.BrazeConfig`
  - `com.braze.AppboyUser` -> `com.braze.BrazeUser`
  - `com.appboy.lrucache.AppboyLruImageLoader` -> `com.braze.images.DefaultBrazeImageLoader`
  - `com.appboy.configuration.AppboyConfigurationProvider` -> `com.braze.configuration.BrazeConfigurationProvider`
  - `com.appboy.models.outgoing.AppboyProperties` -> `com.braze.models.outgoing.BrazeProperties`
  - `com.appboy.support.AppboyImageUtils` -> `com.braze.support.BrazeImageUtils`
  - `com.appboy.support.AppboyFileUtils` -> `com.braze.support.BrazeFileUtils`
- Changed the behavior of In-App Message Accessibility Exclusive mode to save and reset the accessibility flags of views after display.
- Changed the `AppboyInAppMessageWebViewClientListener` to use an Activity context when following a deeplink in `IInAppMessageWebViewClientListener.onOtherUrlAction`.
- Deprecated `AppboyInAppMessageHtmlBaseView.APPBOY_BRIDGE_PREFIX`.

##### Added
- Added `Braze.registerPushToken()` and `Braze.getRegisteredPushToken()`.
  - Note that these methods are the functional equivalents of `Appboy.registerAppboyPushMessages()` and `Appboy.getAppboyPushMessageRegistrationId()`.
- Exposed `brazeBridge` which replaces `appboyBridge` to be used as the javascript interface for HTML In-App Messages. `appboyBridge` is deprecated and will be removed in a future version of the SDK.
- Added `AppboyInAppMessageHtmlBaseView.BRAZE_BRIDGE_PREFIX`.
- Added the ability to configure whether `View#isInTouchMode()` is required to show HTML In-App Messages via `BrazeConfig.setIsTouchModeRequiredForHtmlInAppMessages()`.
  - Can also be configured via boolean `com_braze_require_touch_mode_for_html_in_app_messages` in your `braze.xml`.
  - Defaults to true.
- Added support for new SDK Authentication feature.

##### Fixed
- Fixed an issue with `setIsInAppMessageAccessibilityExclusiveModeEnabled()` not being respected if set via runtime configuration. Setting this value via XML was unaffected.
- Fixed an issue with the SDK repeatedly failing to initialize when not properly setting a Braze API key.

## 13.1.2

[Release Date](https://github.com/braze-inc/braze-android-sdk/releases/tag/v13.1.2)

##### Changed
- Changed the `NotificationTrampolineActivity` to always call `finish()` regardless of any eventual deeplink handling by the host app or SDK.

## 13.1.1

[Release Date](https://github.com/braze-inc/braze-android-sdk/releases/tag/v13.1.1)

##### Fixed
- Fixed an issue with the `NotificationTrampolineActivity` being opened on notification delete intents.

## 13.1.0

[Release Date](https://github.com/braze-inc/braze-android-sdk/releases/tag/v13.1.0)

##### Changed
- All notifications now route through `NotificationTrampolineActivity` to comply with Android 12 notification trampoline restrictions.
- Inline Image push is now compatible with the Android 12 notification area changes.
- Automatic Firebase Messaging registration will now use `FirebaseMessaging.getInstance().getToken()` directly if available.
- Removed usage of `Intent.ACTION_CLOSE_SYSTEM_DIALOGS` with push notifications.

##### Added
- Added `getInAppMessageStack()`, `getCarryoverInAppMessage()`, and `getUnregisteredInAppMessage()` to `AppboyInAppMessageManager`.

## 13.0.0

[Release Date](https://github.com/braze-inc/braze-android-sdk/releases/tag/v13.0.0)

##### ⚠ Breaking
- Moved all In-App Message buttons from `Button` to `com.appboy.ui.inappmessage.views.InAppMessageButton`.
  - This ensures that the `MaterialComponentsViewInflater` does not interfere with standard In-App Message display when using a `MaterialComponents` theme.
  - Apps extending a `Material` theme should test to ensure their In-App Messages appear as expected.
- Moved `com.appboy.ui.inappmessage.AppboyInAppMessageImageView` to `com.appboy.ui.inappmessage.views.InAppMessageImageView`.
- Removed all getter methods from `AppboyConfig`. Access to the underlying data is now directly possible via the variables of the object, e.g. `appboyConfig.getApiKey()` is now `appboyConfig.mApiKey`.

##### Added
- Added `getEmptyCardsAdapter(), getContentCardUpdateRunnable(), getNetworkUnavailableRunnable()` to protected methods in `AppboyContentCardsFragment` for easier customizability.
- Changed the max content line length to 2 lines for Inline Image Push.
  - This style can be found via `"Appboy.Push.InlineImage.TextArea.TitleContent.ContentText"`

##### Fixed
- Changed the `AppboyContentCardsFragment.ContentCardsUpdateRunnable` to determine network unavailability and feed emptiness based on the filtered list of cards and not the original input list of cards.
- Fixed an issue with IAM display where a deleted local image would result in a failed image display.

## 12.0.0

[Release Date](https://github.com/braze-inc/braze-android-sdk/releases/tag/v12.0.0)

##### ⚠ Breaking
- Added `getIntentFlags` to the `IAppboyNavigator` interface to more easily allow for customizing Activity launch behavior.
  - A default implementation is available below:
  ```
    @Override
    public int getIntentFlags(IntentFlagPurpose intentFlagPurpose) {
      return new AppboyNavigator().getIntentFlags(intentFlagPurpose);
    }
  ```
- Renamed `firebase_messaging_service_automatically_register_on_new_token` to `com_appboy_firebase_messaging_service_automatically_register_on_new_token` in `appboy.xml` configuration.

##### Fixed
- Fixed an issue with the default image loader not properly setting image bitmaps on API 23 and below devices.
- Fixed an issue where the `AppboyInAppMessageManager.ensureSubscribedToInAppMessageEvents()` method wouldn't properly resubscribe after disabling and re-enabling the SDK.

##### Changed
- Changed Push Stories in `AppboyNotificationStyleFactory` to use `BrazeNotificationPayload`.

## 11.0.0

[Release Date](https://github.com/braze-inc/braze-android-sdk/releases/tag/v11.0.0)

##### ⚠ Breaking
- Changed the behavior of new beta HTML In-App Messages with dashboard preview support (i.e. those with `MessageType.HTML` and not `MessageType.HTML_FULL`) to not automatically log analytics clicks on url follows in `IInAppMessageWebViewClientListener`.
  - Body click analytics will no longer automatically be collected. To continue to receive body click analytics, you must log body clicks explicitly from your message via Javascript using `appboyBridge.logClick()`.
- `IContentCardsUpdateHandler` and `IContentCardsViewBindingHandler` interfaces now extend `android.os.Parcelable`.
  - This ensures that these handlers properly transition across instance state saves and reads.
  - Examples on how to extend `Parcelable` can be found in `DefaultContentCardsUpdateHandler` and `DefaultContentCardsViewBindingHandler`.
- Renamed `AppboyFcmReceiver` to `BrazePushReceiver`.

##### Added
- Added `AppboyInAppMessageManager.getIsCurrentlyDisplayingInAppMessage()`.
- Added ability to configure whether the `AppboyFirebaseMessagingService` will automatically register tokens in its `onNewToken` method.
  - Defaults to whether FCM automatic registration is enabled. Note that FCM automatic registration is a separate configuration option and is not enabled by default.
  - Configured by changing the boolean value for `firebase_messaging_service_automatically_register_on_new_token` in your `appboy.xml`, or at runtime by setting `AppboyConfig.setIsFirebaseMessagingServiceOnNewTokenRegistrationEnabled()`.
  - Note that the Sender ID used to configure tokens received in `onNewToken()` is based on the app's default Firebase Project rather than the explicitly configured Sender ID on the Braze SDK. These should generally be the same value.

##### Changed
- Deprecated `AppboyLifecycleCallbackListener.setInAppMessagingRegistrationBlacklist()` in favor of `AppboyLifecycleCallbackListener.setInAppMessagingRegistrationBlocklist()`.
- Deprecated `AppboyConfig.Builder.setDeviceObjectWhitelist()` in favor of `AppboyConfig.Builder.setDeviceObjectAllowlist()`.
- Deprecated `AppboyConfig.Builder.setDeviceObjectWhitelistEnabled()` in favor of `AppboyConfig.Builder.setDeviceObjectAllowlistEnabled()`.

##### Fixed
- Fixed an issue where the `AppboyContentCardsFragment` would not transition a custom `IContentCardsUpdateHandler` or `IContentCardsViewBindingHandler` implementation in `onSaveInstanceState()`, which caused the defaults for both to be used instead.
- Fixed an issue with deeplink handling where push action button deeplinks would only work once throughout the lifetime of the application.

## 10.1.0

[Release Date](https://github.com/braze-inc/braze-android-sdk/releases/tag/v10.1.0)

##### Changed
- Changed `AppboyWebViewActivity` to extend `FragmentActivity` for better fragment management.
  - Note that `AppboyWebViewActivity` now no longer performs session and in-app message registration on its own.
  - Clients using `AppboyLifecycleCallbackListener` will see no effect.
  - Clients performing manual session integration should override `AppboyWebViewActivity` to add back this registration and set the new Activity via `AppboyConfig.Builder#setCustomWebViewActivityClass()` or `com_appboy_custom_html_webview_activity_class_name` in the `appboy.xml` file.

##### Added
- Added support for receiving messages via the Huawei Messaging Service.

##### Fixed
- Fixed minor display issues with Inline Image Push.

## 10.0.0

[Release Date](https://github.com/braze-inc/braze-android-sdk/releases/tag/v10.0.0)

##### ⚠ Breaking
- The Android SDK has now fully migrated to AndroidX dependencies. No backwards compatibility is possible with the no longer maintained Android Support Library.
  - See https://developer.android.com/jetpack/androidx for more information on AndroidX, including migration steps.
  - Braze Android 9.0.0 is the last SDK version compatible with the Android Support Library.
- Added a new interface method, `IAppboyNotificationFactory.createNotification(BrazeNotificationPayload)`.
  - The `BrazeNotificationPayload` is a data object that performs the task of extracting and surfacing values from the Braze push payload in a far more convenient way.
  - Integrations without a custom `IAppboyNotificationFactory` will have no breaking changes.
  - Integrations with a custom `IAppboyNotificationFactory` are recommended to switchover to their non-deprecated counterparts in `AppboyNotificationUtils.java`.

##### Added
- Added support for `com_appboy_inapp_show_inapp_messages_automatically` boolean configuration for Unity.

##### Fixed
- Fixed support for dark mode in HTML in-app messages and remote urls opened in `AppboyWebViewActivity` for deeplinks via the `prefers-color-scheme: dark` css style.
  - The decision to display content in dark mode will still be determined at display time based on the device's state.
- Fixed an issue where the card parameter in `com.appboy.IAppboyImageLoader.renderUrlIntoCardView()` was null for Content Cards.

##### Removed
- Removed `com.appboy.push.AppboyNotificationUtils.handleContentCardsSerializedCardIfPresent()`.

## 9.0.0

[Release Date](https://github.com/braze-inc/braze-android-sdk/releases/tag/v9.0.0)

##### ⚠ Breaking
- The Android SDK now has a source and target build compatibility set to Java 8.

##### Changed
- Simplified the email regex used in the SDK to centralize most validation on the server.
  - The original email validation used is reproduced below:
  ```
  (?:[a-z0-9!#$%&'*+/=?^_`{|}~-]+(?:\\.[a-z0-9!#$%&'*+/=?^_`{|}~-]+)*|\"(?:[\\x01-\\x08\\x0b\\x0c\\x0e-\\x1f\\x21\\x23-\\x5b\\x5d-\\x7f]|\\\\[\\x01-\\x09\\x0b\\x0c\\x0e-\\x7f])*\")@(?:(?:[a-z0-9](?:[a-z0-9-]*[a-z0-9])?\\.)+[a-z0-9](?:[a-z0-9-]*[a-z0-9])?|\\[(?:(?:25[0-5]|2[0-4][0-9]|[01]?[0-9][0-9]?)\\.){3}(?:25[0-5]|2[0-4][0-9]|[01]?[0-9][0-9]?|[a-z0-9-]*[a-z0-9]:(?:[\\x01-\\x08\\x0b\\x0c\\x0e-\\x1f\\x21-\\x5a\\x53-\\x7f]|\\\\[\\x01-\\x09\\x0b\\x0c\\x0e-\\x7f])+)\\])
  ```

##### Fixed
- Fixed an issue where in-app message icon TextViews could throw a `ClassCastException` on certain devices and prevent display.

##### Removed
- Removed `com.appboy.support.AppboyImageUtils.getBitmap(android.net.Uri)` in favor of `com.appboy.support.AppboyImageUtils.getBitmap(android.content.Context, android.net.Uri, com.appboy.enums.AppboyViewBounds)`.
- Removed `com.appboy.AppboyAdmReceiver.CAMPAIGN_ID_KEY`.
  - Use `Constants.APPBOY_PUSH_CAMPAIGN_ID_KEY` instead.
- Removed `com.appboy.push.AppboyNotificationUtils.isValidNotificationPriority()`.

## 8.1.0

[Release Date](https://github.com/braze-inc/braze-android-sdk/releases/tag/v8.1.0)

##### Added support for Android 11 R (API 30).
- Note that apps targeting API 30 should update to this SDK version.

##### Changed
- Changed Content Card subscriptions to automatically re-fire when silent push syncs or test send cards are received via push.
- Improved several accessibility features of In-App Messages and Content Cards as per [Principles for improving app accessibility](https://developer.android.com/guide/topics/ui/accessibility/principles).
  - Changed non-informative accessibility content descriptions for in-app message and Content Card images to `@null`.
  - Content Cards now have content descriptions on their views that incorporate the title and description.
- Changed the `AppboyFirebaseMessagingService` to override the `onNewToken()` method to register a Firebase push token when automatic Firebase registration enabled.

##### Added
- Added `appboyBridge.getUser().addAlias()` to the javascript interface for HTML In-App Messages.
- Added `Appboy.getConfiguredApiKey()` to aid in determining if the SDK has an API key properly configured.
- Added an overload for `IAppboy.getCurrentUser()` that adds an asynchronous callback for when the current user is available instead of blocking on the caller thread.
  - The following is an example of the full interface:
  - ```java
    Appboy.getInstance(mContext).getCurrentUser(new IValueCallback<AppboyUser>() {
      @Override
      public void onSuccess(@NonNull AppboyUser currentUser) {
        currentUser.setFirstName("Jared");
      }

      @Override
      public void onError() {}
    });
  ```
  - A convenience class is also provided with `SimpleValueCallback`:
  - ```java
    Appboy.getInstance(mContext).getCurrentUser(new SimpleValueCallback<AppboyUser>() {
      @Override
      public void onSuccess(@NonNull AppboyUser currentUser) {
        currentUser.setFirstName("Julian");
      }
    });
  ```
- Added `AppboyInAppMessageManager.setClickOutsideModalViewDismissInAppMessageView()` allow for the dismissal of a Modal In-App Message when tapping on the frame behind the message itself.
  - The default (and historical) value is false, meaning that clicks outside the modal do not close the modal.
  - To toggle the feature on, call: `AppboyInAppMessageManager.getInstance().setClickOutsideModalViewDismissInAppMessageView(true)`

##### Fixed
- Fixed behavior of the `com.appboy.ui.AppboyContentCardsFragment` to not assign margin of the first card in the feed from the top of the feed.
- Fixed an issue with Content Card test sends where the test send wouldn't be visible in some conditions.
- Fixed an issue with regex based event property triggers not working as expected. Previously they had to match the entire string, now they will search for matches as expected. The regex is now also case-insensitive.
- Fixed an issue with `resolveActivity()` in the default `UriAction` logic not returning a valid `Activity` to handle external deeplinks on Android 11 devices without the `QUERY_ALL_PACKAGES` permission.
- Fixed an issue introduced in 4.0.1 where upgrading the SDK could result in server configuration values getting removed until the next session start.

##### Removed
- Removed `AppboyConfig.Builder.setNotificationsEnabledTrackingOn()`.
- Removed `AppboyImageUtils.getPixelsFromDp()`.
- Removed `ViewUtils.getDisplayHeight()`.

## 8.0.1

[Release Date](https://github.com/braze-inc/braze-android-sdk/releases/tag/v8.0.1)

##### Fixed
- Fixed an Activity resolution issue in `com.appboy.ui.AppboyWebViewActivity` by removing a call to `setDownloadListener()`.
- Fixed an implementation issue in 8.0.0 related to setting runtime configuration after stopping the SDK.

## 8.0.0

[Release Date](https://github.com/braze-inc/braze-android-sdk/releases/tag/v8.0.0)

##### ⚠ Breaking
* Integrators note: most of the changes listed below are on lightly used interfaces that do no affect most clients.
- Moved `InAppMessageHtmlBase.getAssetsZipRemoteUrl(), InAppMessageHtmlBase.setAssetsZipRemoteUrl()` to `InAppMessageZippedAssetHtmlBase.java`.
- Moved `AppboyInAppMessageHtmlFullView.APPBOY_BRIDGE_PREFIX` to `AppboyInAppMessageHtmlBaseView.APPBOY_BRIDGE_PREFIX`
- Renamed `IInAppMessage.getRemoteAssetPathForPrefetch` to `IInAppMessage.getRemoteAssetPathsForPrefetch` and changed signature to List<String>.
- Renamed `IInAppMessage.setLocalAssetPathForPrefetch` to `IInAppMessage.setLocalAssetPathsForPrefetch` and changed signature to Map<String, String>.
- Created In-App Message interface `IInAppMessageWithImage` for slideup, modal, and fulls to hold image based methods. These methods have been refactored out of the `IInAppMessage` interface.
  - These methods are `getImageUrl(), getRemoteImageUrl(), getLocalImageUrl(), getBitmap(), getImageDownloadSuccessful(), setImageUrl(), setLocalImageUrl(), setImageDownloadSuccessful(), setRemoteImageUrl()`, and `setBitmap()`.
- Content Card backgrounds (in the default UI), now have their colors set via `/android-sdk-ui/src/main/res/drawable-nodpi/com_appboy_content_card_background.xml`.
- Several Content Cards related style values are now fully decoupled from News Feed values and are enumerated below.
 - The color `@color/com_appboy_card_background_border` is now `@color/com_appboy_content_card_background_border` for Content Cards.
 - The color `@color/com_appboy_card_background_shadow` is now `@color/com_appboy_content_card_background_shadow` for Content Cards.
 - The color `@color/com_appboy_card_background` is now `@color/com_appboy_content_card_background` for Content Cards.
 - The color used for the text in the empty `AppboyContentCardsFragment`, `@color/com_appboy_title` is now `@color/com_appboy_content_card_empty_text_color`.
- Several News Feed dimensions values also used in Content Card styles now have Content Card specific values, enumerated below. Note that if these values were overridden in your styles for use in Content Cards, they will have to be updated to the new keys.
 - The dimension `@dimen/com_appboy_card_background_border_left` is now `@dimen/com_appboy_content_card_background_border_left`.
 - The dimension `@dimen/com_appboy_card_background_border_right` is now `@dimen/com_appboy_content_card_background_border_right`.
 - The dimension `@dimen/com_appboy_card_background_border_top` is now `@dimen/com_appboy_content_card_background_border_top`.
 - The dimension `@dimen/com_appboy_card_background_border_bottom` is now `@dimen/com_appboy_content_card_background_border_bottom`.
 - The dimension `@dimen/com_appboy_card_background_shadow_bottom` is now `@dimen/com_appboy_content_card_background_shadow_bottom`.
 - The dimension `@dimen/com_appboy_card_background_corner_radius` is now `@dimen/com_appboy_content_card_background_corner_radius`.
 - The dimension `@dimen/com_appboy_card_background_shadow_radius` is now `@dimen/com_appboy_content_card_background_shadow_radius`.
- Removed `AppboyInAppMessageHtmlJavascriptInterface(Context)` in favor of `AppboyInAppMessageHtmlJavascriptInterface(Context, IInAppMessageHtml)`.
- Removed `IAppboy.logPushDeliveryEvent()` and `AppboyNotificationUtils.logPushDeliveryEvent()`.

##### Added
- Added support for upcoming HTML In-App Message templates.
- Added `appboyBridge.logClick(String), appboyBridge.logClick()` and `appboyBridge.getUser().setLanguage()` to the javascript interface for HTML In-App Messages.
- Added support for dark mode in HTML in-app messages and remote urls opened in `AppboyWebViewActivity` for deeplinks via the `prefers-color-scheme: dark` css style.
  - The decision to display content in dark mode will be determined at display time based on the device's state.
- Added support for dark mode in the default Content Cards UI.
  - This feature is enabled by default. To disable or change, override the values present in `android-sdk-ui/src/main/res/values-night/colors.xml` and `android-sdk-ui/src/main/res/values-night/dimens.xml`.
- Added `IAppboy.subscribeToSessionUpdates()` which allows for the host app to be notified when a session is started or ended.
- Added the ability to optionally set a custom list of location providers when obtaining a single location, such as on session start. See `AppboyConfig.Builder.setCustomLocationProviderNames()` for more information.
  - The following example showcases instructing the SDK to use `LocationManager.GPS_PROVIDER` and `LocationManager.NETWORK_PROVIDER`.
    ```
      new AppboyConfig.Builder()
          .setCustomLocationProviderNames(EnumSet.of(LocationProviderName.GPS, LocationProviderName.NETWORK));
    ```
  - In xml:
    ```
      <string-array translatable="false" name="com_appboy_custom_location_providers_list">
        <item>GPS</item>
        <item>NETWORK</item>
      </string-array>
    ```
  - By default, only the passive and network providers are used when obtaining a single location from the system.
  - This change does not affect Braze Geofences.

##### Fixed
- Fixed an issue where the pending intent flags on a push story only allowed for the main deeplink to be fired once.
- Fixed behavior of the `com.appboy.ui.AppboyContentCardsFragment` to not double the margin of the first card in the feed from the top of the feed.
- Fixed an issue where calling `wipeData()` or `disableSdk()` could result in not being able to set runtime configuration afterwards.

##### Changed
- Deprecated `com.appboy.models.IInAppMessageWithImage#setImageUrl()` in favor of `com.appboy.models.IInAppMessageWithImage#setRemoteImageUrl(String)`.

## 7.0.0

[Release Date](https://github.com/braze-inc/braze-android-sdk/releases/tag/v7.0.0)

##### ⚠ Breaking
- Made several changes to the default Content Card views to more easily customize and apply ImageView styling.
  - Changed `Appboy.ContentCards.BannerImage.ImageContainer.Image` to `Appboy.ContentCards.BannerImage.Image`.
- Removed `com.appboy.ui.contentcards.view.ContentCardViewHolder.createCardImageWithStyle()`.

##### Added
- Added Czech and Ukrainian language translations for Braze UI elements.
- Added `android-sdk-base-jetified` and `android-sdk-ui-jetified` to reference jetified SDK AAR artifacts from the artifact repository.
  - This is a direct replacement for `android-sdk-ui-x` and is a more complete integration path for using the Braze SDK with AndroidX.
  - Usage as follows:
  ```
  dependencies {
    implementation "com.appboy:android-sdk-ui-jetified:${BRAZE_SDK_VERSION}"
  }
  ```
  - If previously using the `android-sdk-ui-x` module, you must replace any imports under the `com.appboy.uix.push` package to be under `com.appboy.ui.push`.
  - The gradle properties `android.enableJetifier=true` and `android.useAndroidX=true` are no longer required when using androidX libraries with the Braze SDK.
- Added Material Design Button class names to exported consumer proguard rules.
  ```
  -keepnames class android.support.design.button.MaterialButton
  -keepnames class com.google.android.material.button.MaterialButton
  ```

##### Fixed
- Fixed issue in `AppboyCardAdapter` where a card index could be out of bounds when marking a card as seen.

##### Changed
- In-App Message "test sends" from the dashboard now display automatically if your app is in the foreground.
  - Backgrounded apps will continue to receive a push notification to display the message.
  - You can disable this feature by changing the boolean value for `com_appboy_in_app_message_push_test_eager_display_enabled` in your `appboy.xml`, or at runtime by setting `AppboyConfig.setInAppMessageTestPushEagerDisplayEnabled()` to false.
- Changed `UriAction` to be more easily customizable.

##### Removed
- Removed the `android-sdk-ui-x` module. See the `Added` section for more information.
- Removed the China Push Sample app.

## 6.0.0

[Release Date](https://github.com/braze-inc/braze-android-sdk/releases/tag/v6.0.0)

##### ⚠ Breaking
- Slideup and HTML Full In-App Messages now require the device to be in touch mode at the time of display. This is enforced in their respective `IInAppMessageViewFactory` default implementations.
  - See https://developer.android.com/reference/android/view/View.html#isInTouchMode().
- Removed `ViewUtils.setFocusableInTouchModeAndRequestFocus()`.
- `AppboyUnityPlayerNativeActivity`, `AppboyOverlayActivity`, `AppboyUnityNativeInAppMessageManagerListener`, `AppboyUnityPlayerNativeActivity`, `AppboyUnityPlayerNativeActivity`, and `IAppboyUnityInAppMessageListener` have been removed from the `android-sdk-unity` project.
  - `UnityPlayerNativeActivity` was deprecated in 2015. See https://unity3d.com/unity/beta/unity5.4.0b1.

##### Added
- Added proper support for navigating and closing Braze In-App Messages with directional-pads/TV remote input devices.
- Added the ability to customize the in-app message button border radius via `@dimen/com_appboy_in_app_message_button_corner_radius`.
- Added the ability to customize the in-app message button border color stroke width via `@dimen/com_appboy_in_app_message_button_border_stroke`.
  - The stroke width used when an in-app message button border is focused is set via `@dimen/com_appboy_in_app_message_button_border_stroke_focused`.

##### Fixed
- Fixed an issue where Content Cards syncs were suppressed too often.
- Fixed an issue where in-app messages could not be closed on TVs or other devices without touch interactions.

##### Changed
- Changed in-app messages to return focus back to the view that previously held focus before a message is displayed as given via `Activity#getCurrentFocus()`.

## 5.0.0

[Release Date](https://github.com/braze-inc/braze-android-sdk/releases/tag/v5.0.0)

##### ⚠ Breaking
- Added `IInAppMessageView.hasAppliedWindowInsets()`.

##### Added
- Added `appboyBridge.logClick()` and `appboyBridge.getUser().setLanguage()` to the javascript interface for HTML In-App Messages.
- Added `Appboy.requestGeofences()` to request a Braze Geofences update for a manually provided GPS coordinate. Automatic Braze Geofence requests must be disabled to properly use this method.
  - Braze Geofences can only be requested once per session, either automatically by the SDK or manually with the above method.
- Added the ability to disable Braze Geofences from being requested automatically at session start.
  - You can do this by configuring the boolean value for `com_appboy_automatic_geofence_requests_enabled` in your `appboy.xml`.
  - You can also configure this at runtime by setting `AppboyConfig.setAutomaticGeofenceRequestEnabled()`.

##### Fixed
- Fixed an issue where multiple calls to `ViewCompat.setOnApplyWindowInsetsListener()` could result in in-app messages margins getting applied multiple times instead of exactly once.
- Fixed an issue where pure white `#ffffffff` in a dark theme in-app message would not be used when the device was in dark mode.
  - In this case, the original non-dark theme color would be used by the in-app message instead.

## 4.0.2

[Release Date](https://github.com/braze-inc/braze-android-sdk/releases/tag/v4.0.2)

##### Fixed
- Fixed an issue introduced in 4.0.0 where Content Card clicks wouldn't get forwarded to the parent RecyclerView based on its View's `clickable` status.
  - This would result in clicks not being handled or logged for Content Cards.

## 4.0.1

[Release Date](https://github.com/braze-inc/braze-android-sdk/releases/tag/v4.0.1)

##### Fixed
- Fixed an issue where in-app messages could display behind translucent status and navigation bars.

## 4.0.0

[Release Date](https://github.com/braze-inc/braze-android-sdk/releases/tag/v4.0.0)

##### Known Issues with version 4.0.0
- Content Card clicks are not handled or logged for Content Cards due to the `"Appboy.ContentCards"` style containing the `"clickable=true"` style. This is fixed in SDK version 4.0.2.

##### ⚠ Breaking
- Added `beforeInAppMessageViewOpened(), afterInAppMessageViewOpened(), beforeInAppMessageViewClosed(), afterInAppMessageViewClosed()` to the `IInAppMessageManagerListener` interface.
  - These methods are intended to help instrument each stage of the In-App Message View gaining and losing visibility status.
- Renamed `Card.getIsDismissible()` to `Card.getIsDismissibleByUser()`.

##### Added
- Added the ability to more easily test In-App Messages from the dashboard when sending a test push by bypassing the need to click the test push notification and instead directly display the test In-App Message when the app is in the foreground.
  - A push notification will still display if a test In-App Message push is received and the app is in the background.
  - You can enable this feature by configuring the boolean value for `com_appboy_in_app_message_push_test_eager_display_enabled` in your `appboy.xml`. The default value is false.
  - You can also enable this feature at runtime by setting `AppboyConfig.setInAppMessageTestPushEagerDisplayEnabled()` to true. The default value is false.
- Added the ability to customize how In-App Messages views are added to the view hierarchy with a custom `IInAppMessageViewWrapperFactory`.
  - See `AppboyInAppMessageManager.setCustomInAppMessageViewWrapperFactory()`.
  - For lightweight customizations, consider extending `DefaultInAppMessageViewWrapper` and overriding `getParentViewGroup()`, `getLayoutParams()`, and `addInAppMessageViewToViewGroup()`.
  - Addresses https://github.com/braze-inc/braze-android-sdk/issues/138.
- Added `Card.setIsDismissibleByUser()` to allow for integrators to disable the default swipe-to-dismiss behavior on a per-card basis.
- Added the ability to set the initial `AppboyLogger` log level via `appboy.xml`.
  - In your `appboy.xml`, set an integer value for `com_appboy_logger_initial_log_level`. The integer should correspond to a constant in `Log`, such as `Log.VERBOSE` which is 2.
  - Values set via `AppboyLogger.setLogLevel()` take precedence over values set in `appboy.xml`.
- Added the ability to use a custom Activity when opening deeplinks inside the app via a WebView. This Activity will be used in place of the default `AppboyWebViewActivity`.
  - You can do this by configuring the string value for `com_appboy_custom_html_webview_activity_class_name` in your `appboy.xml`. Note that the class name used `appboy.xml` must be the exact class name string as returned from `YourClass.class.getName()`.
  - You can also configure this at runtime by setting `AppboyConfig.setCustomWebViewActivityClass()`.
  - To retrieve the url in your custom WebView:
  ```
  final Bundle extras = getIntent().getExtras();
  if (extras.containsKey(Constants.APPBOY_WEBVIEW_URL_EXTRA)) {
    String url = extras.getString(Constants.APPBOY_WEBVIEW_URL_EXTRA);
  }
  ```

##### Fixed
- Fixed the inability to scroll through Content Cards when not using standard input mechanisms, aiding accessibility.
  - All Content Card views now have `selectable` and `focusable` attributes set to true.
  - Amazon Fire TV integrators should update to this version.
- Changed `AppboyInAppMessageHtmlUserJavascriptInterface.setCustomAttribute()` in the HTML javascript bridge to not coerce `Double` into `Float`.
- Fixed default Content Card rendering on low screen density devices. Previously, Content Cards could render without a margin and overflow off screen.
  - `@dimens/com_appboy_content_cards_max_width` now accurately sets the maximum possible width of a Content Card.
  - `@dimens/com_appboy_content_cards_divider_left_margin` and `@dimens/com_appboy_content_cards_divider_right_margin` are now used to provide a margin for Content Cards when the width of the Content Card does not exceed the max width of `@dimens/com_appboy_content_cards_max_width`.
- Fixed an issue where images in Content Cards could be resized before they had finished a layout, resulting in an 0 width/height ImageView.

##### Changed
- `InAppMessageImmersiveBase.getMessageButtons()` is now guaranteed to be non-null. When buttons are not set on the message, this list will be non-null and empty.
  - Calling `InAppMessageImmersiveBase.setMessageButtons()` with null will instead clear the `MessageButton` list
- Changed the SDK to compile against the 18.0.0 version of the Firebase Cloud Messaging dependency.
- Updated the exported `android-sdk-ui` consumer proguard rules to keep javascript interface methods.
- Changed the WebView used in HTML In-App Messages to have DOM storage enabled via `setDomStorageEnabled(true)`.
- Changed Content Cards to allow for blank or empty values for the title or description. In these situations, the `TextView`'s visibility is changed to `GONE` in the view hierarchy.

##### Removed
- Removed `Constants.APPBOY_WEBVIEW_URL_KEY`.

## 3.8.0

[Release Date](https://github.com/braze-inc/braze-android-sdk/releases/tag/v3.8.0)

##### ⚠ Breaking
- Added `renderUrlIntoInAppMessageView()`, `renderUrlIntoCardView()`, `getPushBitmapFromUrl()`, and `getInAppMessageBitmapFromUrl()` to the `IAppboyImageLoader` interface. These methods provide more information about the rendered object. For example, `renderUrlIntoCardView()` provides the `Card` object being rendered in the feed.
  - `IAppboyImageLoader.renderUrlIntoView()` and `IAppboyImageLoader.getBitmapFromUrl()` have been removed.
  - For maintaining behavioral parity, `renderUrlIntoInAppMessageView()` and `renderUrlIntoCardView()` can reuse your previous `IAppboyImageLoader.renderUrlIntoView()` implementation while `getPushBitmapFromUrl()` and `getInAppMessageBitmapFromUrl()` can reuse your previous `IAppboyImageLoader.getBitmapFromUrl()` implementation.
  - The Glide `IAppboyImageLoader` implementation has been updated and can be found [here](https://github.com/braze-inc/braze-android-sdk/blob/master/samples/glide-image-integration/src/main/java/com/appboy/glideimageintegration/GlideAppboyImageLoader.java).
- Removed `MessageButton#getIsSecondaryButton()` and `MessageButton#setIsSecondaryButton()`.

##### Added
- Added support for the upcoming feature, In-App Messages in Dark Mode.
  - Dark Mode enabled messages must be created from the dashboard. Braze does not dynamically theme In-App Messages for Dark Mode.
  - Added `IInAppMessageThemeable` interface to In-App Messages, which adds `enableDarkTheme()` to In-App Messages.
  - To configure/disable Braze from automatically applying a Dark Theme (when available from Braze's servers), use a custom `IInAppMessageManagerListener`.
    - ```
        if (inAppMessage instanceof IInAppMessageThemeable && ViewUtils.isDeviceInNightMode(AppboyInAppMessageManager.getInstance().getApplicationContext())) {
          ((IInAppMessageThemeable) inAppMessage).enableDarkTheme();
        }
      ```
- Added `Card.isContentCard()`.
- Added the ability to use an existing color resource for `com_appboy_default_notification_accent_color` in your `appboy.xml`.
  - For example: `<color name="com_appboy_default_notification_accent_color">@color/my_color_here</color>`.

##### Fixed
- Fixed an edge case where the `AppboyInAppMessageManager` could throw an `NullPointerException` if an in-app message was in the process of animating out while `AppboyInAppMessageManager.unregisterInAppMessageManager()` was called.
- Fixed an issue where multiple subscribers to Content Cards updates could cause a `ConcurrentModificationException` if they simultaneously attempted to mutate the list returned in `ContentCardsUpdatedEvent.getAllCards()`.
  - `ContentCardsUpdatedEvent.getAllCards()` now returns a shallow copy of the list of Content Cards model objects.
- Fixed an issue (introduced in 3.7.0) where the background color for fullscreen in-app messages was not set.
- Fixed an issue (introduced in 3.7.0) were images for fullscreen in-app messages would not appear on API 21 and below devices.

## 3.7.1

[Release Date](https://github.com/braze-inc/braze-android-sdk/releases/tag/v3.7.1)

##### Added
- Added `IInAppMessage.setExtras()` to set extras on In-App Messages.

##### Fixed
- Fixed an issue where a slow loading HTML In-App Message could throw an exception if the Activity changed before `onPageFinished()` was called.
- Removed `FEATURE_INDETERMINATE_PROGRESS` and `FEATURE_PROGRESS` from `AppboyWebViewActivity`.

## 3.7.0

[Release Date](https://github.com/braze-inc/braze-android-sdk/releases/tag/v3.7.0)

##### Known Issues
- This release introduced issues with in-app message unregistration (`AppboyInAppMessageManager.unregisterInAppMessageManager()`) and fullscreen in-app messages. These issues have been fixed in version 3.8.0 of the SDK.

##### Breaking
- Added the `applyWindowInsets()` method to `IInAppMessageView` interface. This allows for granular customization at the in-app message view level with respect to device notches.
- The old configuration key used in `appboy.xml` for disabling location collection `com_appboy_disable_location_collection` is now deleted. This key is replaced by `com_appboy_enable_location_collection`. The default value of `com_appboy_disable_location_collection` is false. Braze location collection is disabled by default starting with Braze SDK version 3.6.0.
- Removes the Feedback feature from the SDK. All Feedback methods on the SDK, including `Appboy.submitFeedback()` and `Appboy.logFeedbackDisplayed()`, are removed.

##### Fixed
- Changed the behavior of In-App Messages to allow analytics to be logged again when the same In-App Message is displaying a new time.

##### Changed
- Improves support for in-app messages on “notched” devices (for example, iPhone X, Pixel 3XL). Full-screen messages now expand to fill the entire screen of any phone, while covering the status bar.
- Changed the behavior of HTML In-App Messages to not display until the content has finished loading as determined via `WebViewClient#onPageFinished()` on the in-app message's `WebView`.

## 3.6.0

[Release Date](https://github.com/braze-inc/braze-android-sdk/releases/tag/v3.6.0)

##### Breaking
- External user ids (provided via `Appboy.changeUser()`), are now limited to 997 bytes in UTF-8 encoding.
  - Existing user IDs will be truncated to 997 bytes in UTF-8 encoding.
  - New user IDs (via `Appboy.changeUser()`) will be rejected if too long.
  - This byte limit can be read in code via `Constants#USER_ID_MAX_LENGTH_BYTES`.
- Added `IInAppMessage.getMessageType()` to return the `MessageType` enum for easier in-app message type checking.
- Braze location collection is disabled by default. If you choose to use our location services, you must explicitly enable location services.
  - You can do this by configuring the boolean value for `com_appboy_enable_location_collection` in your `appboy.xml`. The default value is false.
  - You can also enable location collection at runtime by setting `AppboyConfig.setIsLocationCollectionEnabled()` to true.
  - The old configuration value `com_appboy_disable_location_collection` in appboy.xml is deprecated. It should be replaced with new configuration value of `com_appboy_enable_location_collection`.

##### Added
- Added `AppboyContentCardsFragment.getContentCardsRecyclerView()` to obtain the RecyclerView associated with the Content Cards fragment.
- Added `AppboyInAppMessageManager.getDefaultInAppMessageViewFactory()` to simplify most custom implementations of `IInAppMessageViewFactory`.

##### Changed
- Changed the click target area of in-app message close buttons to 48dp. The close button drawable was increased to `20dp` from `14dp`.
  - The width/height in dp of this click target can be configured with a `dimens` override for `com_appboy_in_app_message_close_button_click_area_width` and `com_appboy_in_app_message_close_button_click_area_height` respectively.
- Changed `UriUtils.getQueryParameters()` to handle the parsing of an opaque/non-hierarchical Uri such as `mailto:` or `tel:`.

## 3.5.0

##### Breaking
- Removed `IAppboyUnitySupport` interface from Appboy singleton object. Its methods have been added to the `IAppboy` interface.
- The `IAction` in `IContentCardsActionListener.onContentCardClicked()` is now annotated as `@Nullable`. Previously, this field was always non-null.
- Fixed an issue where `FLAG_ACTIVITY_NEW_TASK` was not added to configured back stack Activities when opening push. This resulted in push notifications failing to open deep links in that situation.
  - Custom push back stack Activities are set via `AppboyConfig.setPushDeepLinkBackStackActivityClass()`.

##### Added
- Added `Appboy.getCachedContentCards()` to provide an easier way to obtain the cached/offline list of Content Cards on the device.
- Added `Appboy.deserializeContentCard()` to allow for the deserialization of a Content Card. Useful for custom integrations that store the Content Cards data models in their own storage and recreate the Content Card afterwards.

##### Changed
- Deprecated `Card.isEqualTo()` in favor of using `Card.equals()`.

##### Fixed
- Fixed behavior in Content Cards and News Feed where cards without a click action wouldn't have their client click listeners called.

## 3.4.0

##### Added
- Added support for Android 10 Q (API 29).
  - With the addition of the `android.permission.ACCESS_BACKGROUND_LOCATION` permission in Android Q, this permission is now required for Braze Geofences to work on Android Q+ devices. Please see the documentation for more information.
  - The `AppboyNotificationRoutingActivity` class is now sent with the `Intent.FLAG_ACTIVITY_NO_HISTORY` Intent flag. This is not expected to be a user visible change nor will require any integration changes.
- Added the ability to enable Braze Geofences without enabling Braze location collection. Set `AppboyConfig.setGeofencesEnabled()` or `com_appboy_geofences_enabled` in your `appboy.xml` to enable Braze Geofences.
  - Note that Braze Geofences will continue to work on existing integrations if location collection is enabled and this new configuration is not present. This new configuration is intended for integrations that want Braze Geofences, but not location collection enabled as well.
- Added `Appboy.setGoogleAdvertisingId()` to pass a Google Advertising ID and Ad Tracking Limiting enabled flag back to Braze. Note that the SDK will not automatically collect either field.

##### Fixed
- Fixed in-app message buttons not properly respecting colors when using a Material Design style theme.

##### Breaking
- Geofences on Android Q+ devices will not work without the `android.permission.ACCESS_BACKGROUND_LOCATION` permission.
- Changed the signature of `IInAppMessageManagerListener.onInAppMessageButtonClicked()` to include the in-app message of the clicked button.
- Removed the deprecated `AppboyWebViewActivity.URL_EXTRA`. Please use `Constants.APPBOY_WEBVIEW_URL_EXTRA` instead.

## 3.3.0

##### Known Issues
- If using a defined back stack Activity (set via `AppboyConfig.setPushDeepLinkBackStackActivityClass()`), then push notifications containing deep links won't be opened. This behavior is fixed in 3.4.1.

##### Changed
- Changed the behavior of push deep links to not restart the launcher activity of the app when clicked.
- Changed the broadcast receiver responsible for sealing sessions after the session timeout to use `goAsync` to lower the occurrence of ANRs on certain devices.
  - This ANR would contain the constant `APPBOY_SESSION_SHOULD_SEAL` in the Google Play Console.
- Changed the default video poster (the large black & white play icon) used by default in HTML in-app messages to be transparent.

##### Added
- Added support for `long` type event properties.

##### Fixed
- Fixed fullscreen in-app messages on notched devices rendering with a gap at the top of the in-app message.
- Fixed behavior of in-app messages where modal display would take up the entire screen after successive rotations on older devices.

## 3.2.2

##### Changed
- Improved the reliability of the session start location logic when location collection is enabled.
- Changed the in-app message trigger behavior to not perform custom event triggering until any pending server trigger requests have finished.

##### Fixed
- Fixed a bug in `AppboyInAppMessageImageView` that made images loaded with Glide appear blurry or not appear when setting an aspect ratio.

## 3.2.1

##### Added
- Added `AppboyFirebaseMessagingService.handleBrazeRemoteMessage()` to facilitate forwarding a Firebase `RemoteMessage` from your `FirebaseMessagingService` to the `AppboyFirebaseMessagingService`.
  - `AppboyFirebaseMessagingService.handleBrazeRemoteMessage()` will return false if the argument `RemoteMessage` did not originate from Braze. In that case, the `AppboyFirebaseMessagingService` will do nothing.
  - A helper method `AppboyFirebaseMessagingService.isBrazePushNotification()` will also return true if the `RemoteMessage` originated from Braze.

#### Fixed
- Fixed an issue with `AppboyInAppMessageBoundedLayout` having a custom styleable attribute that collided with a preset Android attribute.

## 3.2.0

##### Important
- Please note the breaking push changes in release 3.1.1 regarding the `AppboyFirebaseMessagingService` before upgrading to this version.

##### Fixed
- Fixed an issue where a filename's canonical path was not validated during zip file extraction.
- Fixed an issue where the SDK setup verification would erroneously always log a warning that the `AppboyFcmReceiver` was registered using the old `com.google.android.c2dm.intent.RECEIVE` intent-filter.

##### Changed
- Improved the look and feel of in-app messages to adhere to the latest UX and UI best practices. Changes affect font sizes, padding, and responsiveness across all message types. Now supports button border styling.

##### Added
- Added collection of `ActivityManager.isBackgroundRestricted()` to device collection information.

## 3.1.1

##### Breaking
- Added `AppboyFirebaseMessagingService` to directly use the Firebase messaging event `com.google.firebase.MESSAGING_EVENT`. This is now the required way to integrate Firebase push with Braze. The `AppboyFcmReceiver` should be removed from your `AndroidManifest` and replaced with the following:
  - ```
    <service android:name="com.appboy.AppboyFirebaseMessagingService">
      <intent-filter>
        <action android:name="com.google.firebase.MESSAGING_EVENT" />
      </intent-filter>
    </service>
    ```
  - Also note that any `c2dm` related permissions should be removed from your manifest as Braze does not require any extra permissions for `AppboyFirebaseMessagingService` to work correctly.
- Changed signature of `Appboy.logPushNotificationActionClicked()`.

##### Added
- Added ability to render HTML elements in push notifications via `AppboyConfig.setPushHtmlRenderingEnabled()` and also `com_appboy_push_notification_html_rendering_enabled` in your `appboy.xml`.
  - This allows the ability to use "multicolor" text in your push notifications.
  - Note that html rendering be used on all push notification text fields when this feature is enabled.

##### Fixed
- Fixed behavior where the app would be reopened after clicking notification action buttons with a "close" button.
- Fixed behavior where in-app messages would not apply proper margins on devices with notched displays and would appear obscured by the notch.
- Fixed an issue that caused the enum `DeviceKey` to be unavailable in our public API.
- Fixed an issue in the `AppboyFcmReceiver` where the "is uninstall tracking push" method was looking for the extras bundle before its preprocessing into a bundle. This would result in uninstall tracking push being forwarded to your broadcast receiver as a silent push when it should not.
- Fixed an issue in the `AppboyLruImageLoader` where very large bitmaps stored in the cache could throw `OutOfMemoryError` when retrieving them from the cache.

##### Changed
- Changed behavior of the Feed and Content Cards image loader to always resize images to their true source aspect ratio after download.

## 3.1.0

##### Breaking
- Renamed `AppboyNotificationUtils.wakeScreenIfHasPermission()` to `AppboyNotificationUtils.wakeScreenIfAppropriate()`. Wakelocks can now be configured to not wake the device screen for push notifications.
  - This can be set via `AppboyConfig.setIsPushWakeScreenForNotificationEnabled()` and also `com_appboy_push_wake_screen_for_notification_enabled` in your `appboy.xml`.

##### Added
- A drop-in `AppboyContentCardsActivity` class has been added which can be used to display Braze Content Cards.
- Added an appboyBridge ready event to know precisely when the appboyBridge has finished loading in the context of an HTML in-app message.
  - Example below:
    ```javascript
     <script type="text/javascript">
       function logMyCustomEvent() {
         appboyBridge.logCustomEvent('My Custom Event');
       }
       window.addEventListener('ab.BridgeReady', logMyCustomEvent, false);
     </script>
    ```
- Added `Constants.TRAFFIC_STATS_THREAD_TAG` to identify the Braze network traffic with the `TrafficStats` API.
- Added the ability to configure a blacklist of Activity classes to disable automatic session handling and in-app message registration in the AppboyLifecycleCallbackListener. See `AppboyLifecycleCallbackListener.setActivityClassInAppMessagingRegistrationBlacklist()`, `AppboyLifecycleCallbackListener.setActivityClassSessionHandlingBlacklist()`, and constructor `AppboyLifecycleCallbackListener(boolean, boolean, Set<Class>, Set<Class>)`.

##### Changed
- Deprecated the Feedback feature. This feature is disabled for new accounts, and will be removed in a future SDK release.
- Changed the deprecated status of the `AppboyNotificationUtils.isUninstallTrackingPush()` method. Note that uninstall tracking notifications will not be forwarded to registered receivers.
- Improved in-app message triggering logic to fall back to lower priority messages when the Braze server aborts templating (e.g. from a Connected Content abort in the message body, or because the user is no longer in the correct segment for the message)

## 3.0.1

##### Changed
- Deprecated `Card.isRead()` and `Card.setIsRead()`. Please use `Card.isIndicatorHighlighted()` and `Card.setIndicatorHighlighted()` instead.

##### Added
- Added `Card.isClicked()`. Clicks made through `Card.logClick()` are now saved locally on the device for Content Cards.
- Added `AppboyConfig.setIsInAppMessageAccessibilityExclusiveModeEnabled()` which forces accessibility readers to only be able to read currently displaying in-app messages and no other screen contents.
  - This can also be set via `com_appboy_device_in_app_message_accessibility_exclusive_mode_enabled` in your `appboy.xml`.

## 3.0.0

##### Breaking
- From `AppboyConfig`, removed `getEnableBackgroundLocationCollection()`, `getLocationUpdateTimeIntervalSeconds()`, and `getLocationUpdateDistance()` and their respective setters in `AppboyConfig.Builder`.
- Removed `AppboyInAppMessageImmersiveBaseView.getMessageButtonsView()`.
- Removed the Fresco image library from the SDK. To displaying GIFs, you must use a custom image library. Please see `IAppboy#setAppboyImageLoader(IAppboyImageLoader)`.
  - We recommend the [Glide Image Library](https://bumptech.github.io/glide/) as a Fresco replacement.
  - `AppboyConfig.Builder.setFrescoLibraryEnabled()` has been removed.
  - `AppboyConfigurationProvider.getIsFrescoLibraryUseEnabled()` has been removed.

##### Fixed
- Fixed a NPE issue with the RecyclerView while saving the instance state in the `AppboyContentCardsFragment`.

##### Added
- Added the ability to set location custom attributes on the html in-app message javascript interface.
- Added compatibility with androidX dependencies.
    - This initial release adds direct compatibility for classes found under the `com.appboy.push` package. These classes are commonly used in conjunction with an `IAppboyNotificationFactory`. To use these compatible classes, add the following gradle import: `implementation 'com.appboy:android-sdk-ui-x:VERSION'` and replace your imports to fall under the `com.appboy.uix.push` package.
    - The gradle properties `android.enableJetifier=true` and `android.useAndroidX=true` are required when using androidX libraries with the Braze SDK.
- Added nullability annotation to `Appboy` and `AppboyUser` for better Kotlin interoperability.
- Added the ability to optionally whitelist keys in the device object. See `AppboyConfig.Builder.setDeviceObjectWhitelistEnabled()` and `AppboyConfig.Builder.setDeviceObjectWhitelist()` for more information.
  - The following example showcases whitelisting the device object to only include the Android OS version and device locale in the device object.
    ```
      new AppboyConfig.Builder()
          .setDeviceObjectWhitelistEnabled(true)
          .setDeviceObjectWhitelist(EnumSet.of(DeviceKey.ANDROID_VERSION, DeviceKey.LOCALE));
    ```

##### Removed
- Removed the ability to optionally track locations in the background.
- Removed Cross Promotion cards from the News Feed.
  - Cross Promotion cards have also been removed as a card model and will thus no longer be returned.

##### Changed
- Updated the Baidu China Push sample to use the version 2.9 Baidu JNI libraries and version 6.1.1.21 of the Baidu jar.

## 2.7.0

##### Breaking
- Renamed `AppboyGcmReceiver` to `AppboyFcmReceiver`. This receiver is intended to be used for Firebase integrations and thus the `com.google.android.c2dm.intent.REGISTRATION` intent-filter action in your `AndroidManifest` should be removed.
- Removed `AppboyConfigurationProvider.isGcmMessagingRegistrationEnabled()`, `AppboyConfigurationProvider.getGcmSenderId()`, `AppboyConfig.Builder.setGcmSenderId()`, and `AppboyConfig.Builder.setGcmMessagingRegistrationEnabled()`.

##### Changed
- Changed custom event property values validation to allow for empty strings.

## 2.6.0

##### Added
- Introduced support for the Content Cards feature, which will eventually replace the existing News Feed feature and adds significant capability.

##### Breaking
- Updated the minimum SDK version from 14 (Ice Cream Sandwich) to 16 (Jelly Bean).

##### Added
- Added `AppboyUser.setLocationCustomAttribute()` and `AppboyUser.unsetLocationCustomAttribute()`.

## 2.5.1

##### Changed
- Changed the behavior of push stories to ensure that after the story initially appears in the notification tray, subsequent page traversal clicks don't alert the user again.

##### Added
- The Braze SDK now automatically records when the user has disabled notifications at the app level.
  - The `appboy.xml` `com_appboy_notifications_enabled_tracking_on` boolean attribute and `AppboyConfig.Builder.setNotificationsEnabledTrackingOn()` have been deprecated and are no longer used.
  - This allows users to more effectively opt-out of push and leads to a more accurate push notification reachable audience.

##### Fixed
- Fixed an issue where, when the lock screen was present, notification action button and push story body clicks would not open the application immediately. Added `AppboyNotificationRoutingActivity` for handling notification action button and push story body clicks. 
- Fixed an issue where, for non fullscreen activities targeting API 27, requesting an orientation on activities would throw an exception.

## 2.5.0

##### Breaking
- Added `isControl()` to the `IInAppMessage` interface.
- Added `logDisplayFailure()` to the `IInAppMessage` interface. In-app message display failures may affect campaign statistics so care should be taken when logging display failures.
- Added the `InAppMessageControl` class to represent control in-app messages. Control in-app messages should not be displayed to users and should only call `logImpression()` at render time.
  - Requesting in-app message display, even if the stack is non-empty, may potentially lead to no in-app message displaying if the in-app message is a control in-app message.
- Added `AppboyInAppMessageManager.setCustomControlInAppMessageManagerListener()` to modify the lifecycle behavior for control in-app messages.
- Removed `logInAppMessageClick`, `logInAppMessageButtonClick`, and `logInAppMessageImpression` from Appboy Unity player subclasses and `AppboyUnityActivityWrapper`.
- Removed `AppboyConfigurationProvider.getIsUilImageCacheDisabled()` and `AppboyConfig.Builder.setDisableUilImageCache()`.

##### Fixed
- Fixed the issue where in-app messages triggered on session start could potentially be templated with the old user's attributes.
- Fixed a bug where calling `Appboy.wipeData()` or `Appboy.disableSdk()` could potentially lead to null instances being returned from `Appboy.getInstance()`.
- Fixed the issue where push deep links did not respect the back stack behavior when instructed to open inside the app's WebView.
- Fixed a bug where the push received broadcast action contained the host package name twice.

## 2.4.0

##### Fixed
- Fixed a bug where calling `Appboy.wipeData()` would throw an uncaught exception when the Google Play location services library was not present.

##### Added
- Added the ability to listen for notification deleted intents from the `AppboyGcmReceiver` via the action suffix `AppboyNotificationUtils.APPBOY_NOTIFICATION_DELETED_SUFFIX`.
- Added a notification creation timestamp to notifications built from the `AppboyGcmReceiver`. This allows for calculating the duration of a notification. Intents will contain `Constants.APPBOY_PUSH_RECEIVED_TIMESTAMP_MILLIS` in the intent extras bundle.

##### Changed
- Deprecated `AppboyNotificationUtils.isUninstallTrackingPush()` to always return false. Uninstall tracking no longer requires sending a silent push notification to devices.

## 2.3.0

##### Known Issues with version 2.3.0
- If the Google Play location services library is not present, calls to `Appboy.wipeData()` will throw an uncaught exception.

##### Breaking
- Removed the `appboyInAppMessageCustomFontFile` custom xml attribute. Custom font typefaces must now be located in the `res/font` directory.
  - To override a Braze style, both `android:fontFamily` and `fontFamily` style attributes must be set to maintain compatibility across all SDK versions. Example below:
  ```
  <item name="android:fontFamily">@font/YOUR_CUSTOM_FONT_FAMILY</item>
  <item name="fontFamily">@font/YOUR_CUSTOM_FONT_FAMILY</item>
  ```
  - See https://developer.android.com/guide/topics/ui/look-and-feel/fonts-in-xml.html for more information.
- Removed `AppboyInAppMessageButtonView.java` and `AppboyInAppMessageTextView.java`.
- Removed the `AppboyGeofenceService`. Geofence integration no longer requires a manifest registration. Any reference to `AppboyGeofenceService` can safely be removed from your manifest.
- Renamed `AppboyUnityPlayerNativeActivityWrapper` to `AppboyUnityActivityWrapper`.

##### Fixed
- Fixed a bug where sessions could be opened and closed with a null activity.

##### Added
- Added the ability to have the Braze SDK automatically register for Firebase Cloud Messaging.
  - Enabled via `com_appboy_firebase_cloud_messaging_registration_enabled` boolean attribute in XML or via `AppboyConfig.Builder.setIsFirebaseCloudMessagingRegistrationEnabled()`.
  - The Firebase Cloud Messaging Sender ID is set via `com_appboy_firebase_cloud_messaging_sender_id` string attribute in XML or via `AppboyConfig.Builder.setFirebaseCloudMessagingSenderIdKey()`.
  - The Firebase Cloud Messaging dependencies must still be compiled into your project. The Braze SDK does not compile any Firebase Cloud Messaging dependencies as part of this release.
- Added UnityPlayerActivity support to AppboyUnityActivityWrapper. Previously only UnityPlayerNativeActivity was supported.
- Added a AppboyUnityPlayerActivity class for the UnityPlayerActivity for both prime31 and non-prime31 integrations.

## 2.2.5

##### Added
- Added support for wiping all customer data created by the Braze SDK via `Appboy.wipeData()`.
- Added `Appboy.disableSdk()` to disable the Braze SDK. 
- Added `Appboy.enableSdk()` to re-enable the SDK after a call to `Appboy.disableSdk()`.

##### Changed
- Changed `AppboyInAppMessageWebViewClientListener` to call `onDismissed()` when `onCloseAction()` gets called for HTML in-app messages.

##### Fixed
- Fixed an issue where internal thread pool executors could get blocked on a long running task and throw `RejectedExecutionException`.

## 2.2.4

##### Added
- Added `AppboyConfig.Builder.setIsSessionStartBasedTimeoutEnabled()` which optionally sets the session timeout behavior to be either session-start or session-end based. The default behavior is to be session-end based.
  - The use of this flag is recommended for long (30 minutes or longer) session timeout values.
  - This value can also be configured via `appboy.xml` with the boolean `com_appboy_session_start_based_timeout_enabled` set to true.

## 2.2.3

##### Added
- Added support for any custom image library to work with in-app messages and the news feed, including the [Glide Image Library](https://bumptech.github.io/glide/). 
  - Please see `IAppboy#setAppboyImageLoader(IAppboyImageLoader)` for how to set a custom image library.
- Added the `Glide Image Integration` sample app, showcasing how to use the Glide Library.

#### Changed
- Updated the proguard rules for Fresco and Notification Enabled Tracking.

## 2.2.2

##### Added
- The Braze SDK may now optionally record when the user has disabled notifications at the app level.
  - Enabled via `appboy.xml` using the `com_appboy_notifications_enabled_tracking_on` boolean attribute or via `AppboyConfig.Builder.setNotificationsEnabledTrackingOn()`.
  - If using proguard in your app and Braze SDK v2.2.2 or below, please add `-keep class android.support.v4.app.NotificationManagerCompat { *; }` to your proguard rules.
  - (Update) Note that starting with Braze Android SDK Version [`2.5.1`](https://github.com/braze-inc/braze-android-sdk/blob/master/CHANGELOG.md#251), this feature is now automatically enabled.

## 2.2.1

##### Added
- Added `Other`, `Unknown`, `Not Applicable`, and `Prefer not to Say` options for user gender.

## 2.2.0

##### Breaking
- Removed `Appboy.requestInAppMessageRefresh()` and removed support for Original in-app messages. Note that all customers on version 2.2.0 and newer should use triggered in-app messages.
- Changed the signature of most methods on the `IAppboy` interface. Methods that logged values now return void instead of boolean. 
  - `IAppboy.openSession()` now returns void.   
  - `IAppboy.closeSession` now returns void.
  - `IAppboy.changeUser()` now returns void. To get the current user, please call `IAppboy.getCurrentUser()`.
  - `IAppboy.logCustomEvent()` and all method overloads now return void.
  - `IAppboy.logPurchase()` and all method overloads now return void.
  - `IAppboy.submitFeedback()` now returns void.
  - `IAppboy.logPushNotificationOpened()` now returns void.
  - `IAppboy.logPushNotificationActionClicked()` now returns void.
  - `IAppboy.logFeedDisplayed()` now returns void.
  - `IAppboy.logFeedbackDisplayed()` now returns void.
- Removed `AppboyFeedbackFragment.FeedbackResult.ERROR`.
- Changed `AppboyFeedbackFragment.FeedbackFinishedListener` to `AppboyFeedbackFragment.IFeedbackFinishedListener`.
- Changed `AppboyFeedbackFragment.FeedbackResult.SENT` to `AppboyFeedbackFragment.FeedbackResult.SUBMITTED`. 
- Removed `Appboy.fetchAndRenderImage()`. Please use `getAppboyImageLoader().renderUrlIntoView()` instead.
- Removed `AppboyFileUtils.getExternalStorage()`.

##### Added
- Added Push Stories, a new push type that uses `DecoratedCustomViewStyle` to display multiple images in a single notification. We recommend posting push stories to a notification channel with vibration disabled to avoid repeated vibrations as the user navigates through the story.

##### Changed
- The Braze singleton now internally performs most actions on a background thread, giving a very substantial performance boost to all actions on the `Appboy` singleton.

#### Fixed
- Reduced the number of connections made when the Braze SDK downloads files and images. Note that the amount of data downloaded has not changed.

## 2.1.4

##### Added
- Added a check on Braze initialization for the "Calypso AppCrawler" indexing bot that disables all Braze network requests when found. This prevents erroneous Braze data from being sent for Firebase app indexing crawlers.
- Added the ability to disable adding an activity to the back stack when automatically following push deep links. Previously, the app's main activity would automatically be added to the back stack.
  - Enabled via `appboy.xml` using the `com_appboy_push_deep_link_back_stack_activity_enabled` boolean attribute or via `AppboyConfig.Builder.setPushDeepLinkBackStackActivityEnabled()`.
- Added the ability to specify a custom activity to open on the back stack when automatically following push deep links. Previously, only the app's main activity could be used.
  - The custom activity is set via `appboy.xml` using the `com_appboy_push_deep_link_back_stack_activity_class_name` string attribute or via `AppboyConfig.Builder.setPushDeepLinkBackStackActivityClass()`. Note that the class name used in the `appboy.xml` must be the exact class name string as returned from `YourClass.class.getName()`.
- Added the `setLanguage()` method to `AppboyUser` to allow explicit control over the language you use in the Braze dashboard to localize your messaging content.

##### Changed
- Added support for acquiring wake locks on Android O using the notification channel importance instead of the individual notification's priority.

## 2.1.3

##### Fixed
- Fixed a bug where implicit intents for custom push broadcast receivers would be suppressed in devices running Android O.
- Updated the Braze ProGuard configuration to ensure Google Play Services classes required by Geofencing aren't renamed.

## 2.1.2

##### Fixed
- Fixed a bug where sealed session flushes would not be sent on apps with long session timeouts due to Android O background service limitations.

## 2.1.1

##### Added
- Added the ability to set a custom API endpoint via `appboy.xml` using the `com_appboy_custom_endpoint` string attribute or via `AppboyConfig.Builder.setCustomEndpoint()`.

##### Fixed
- Fixed a bug where date custom attributes were formatted in the device's locale, which could result in incorrectly formatted dates. Date custom attributes are now always formatted in `Locale.US`.

## 2.1.0

##### Breaking
- Updated the minimum SDK version from 9 (Gingerbread) to 14 (Ice Cream Sandwich). 
  - We recommend that session tracking and in-app messages registration be done via an `AppboyLifecycleCallbackListener` instance using [`Application.registerActivityLifecycleCallbacks()`](https://developer.android.com/reference/android/app/Application.html#registerActivityLifecycleCallbacks(android.app.Application.ActivityLifecycleCallbacks)).
- Removed the deprecated field: `AppboyLogger.LogLevel`. Please use `AppboyLogger.setLogLevel()` and `AppboyLogger.getLogLevel()` instead.
- Updated the v4 support library dependency to version 26.0.0. To download Android Support Libraries versions 26.0.0 and above, you must add the following line to your top-level `build.gradle` repositories block:
  ```
  maven {
    url "https://maven.google.com"
  }
  ```

##### Added
- Added support for Android O notification channels. In the case that a Braze notification does not contain the id for a notification channel, Braze will fallback to a default notification channel. Other than the default notification channel, Braze will not create any channels. All other channels must be programatically defined by the host app.
  - Note that default notification channel creation will occur even if your app does not target Android O. If you would like to avoid default channel creation until your app targets Android O, do not upgrade to this version.
  - To set the user facing name of the default Braze notification channel, please use `AppboyConfig.setDefaultNotificationChannelName()`.
  - To set the user facing description of the default Braze notification channel, please use `AppboyConfig.setDefaultNotificationChannelDescription()`.

##### Changed
- Updated the target SDK version to 26.

## 2.0.5

##### Fixed
- Fixed a bug where relative links in `href` tags in HTML in-app messages would get passed as file Uris to the `AppboyNavigator`.

##### Added
- Added `Double` as a valid value type on `AppboyUser.setCustomUserAttribute()`.
- Added user aliasing capability. Aliases can be used in the API and dashboard to identify users in addition to their ID.  See the `addAlias` method on [`AppboyUser`](https://braze-inc.github.io/braze-android-sdk/javadocs/com/appboy/AppboyUser.html) for more information.

## 2.0.4

##### Changed
- Made further improvements to Braze singleton initialization performance.

## 2.0.3

##### Changed
- Enabled TLS 1.2 for Braze HTTPS connections running on API 16+ devices. Previously, for devices running on API 16-20, only TLS 1.0 was enabled by default.
- Improved Braze singleton initialization performance.

## 2.0.2

##### Fixed
- Fixed a bug where identifying a user while a request was in flight could cause newly written attributes on the old user to be orphaned in local storage.

## 2.0.1

##### Added
- Added support for displaying Youtube videos inside of HTML in-app messages and the Braze Webview. For HTML in-app messages, this requires hardware acceleration to be enabled in the Activity where the in-app message is being displayed, please see https://developer.android.com/guide/topics/graphics/hardware-accel.html#controlling. Please note that hardware acceleration is only available on API versions 11 and above.
- Added the ability to access Braze's default notification builder instance from custom `IAppboyNotificationFactory` instances. This simplifies making small changes to Appboy's default notification handling.
- Improved `AppboyImageUtils.getBitmap()` by adding the ability to sample images using preset view bounds.

## 2.0.0

##### Breaking
- Removed the following deprecated methods and fields:
  - Removed the unsupported method `Appboy.logShare()`.
  - Removed `Appboy.logPurchase(String, int)`.
  - Removed `Appboy.logFeedCardImpression()` and `Appboy.logFeedCardClick()`. Please use `Card.logClick()` and `Card.logImpression()` instead.
  - Removed the unsupported method `Appboy.getAppboyResourceEndpoint()`.
  - Removed `IAppboyEndpointProvider.getResourceEndpoint()`. Please update your interface implementation if applicable.
  - Removed `Appboy.registerAppboyGcmMessages()`. Please use `Appboy.registerAppboyPushMessages()` instead.
  - Removed `AppboyInAppMessageBaseView.resetMessageMargins()`. Please use `AppboyInAppMessageBaseView.resetMessageMargins(boolean)` instead.
  - Removed `com.appboy.unity.AppboyUnityGcmReceiver`. To open Braze push deep links automatically in Unity, set the boolean configuration parameter `com_appboy_inapp_show_inapp_messages_automatically` to true in your `appboy.xml`.
  - Removed the unsupported method `AppboyUser.setBio()`.
  - Removed `AppboyUser.setIsSubscribedToEmails()`. Please use `AppboyUser.setEmailNotificationSubscriptionType()` instead.
  - Removed `Constants.APPBOY_PUSH_CUSTOM_URI_KEY`. Please use `Constants.APPBOY_PUSH_DEEP_LINK_KEY` instead.
  - Removed `Constants.APPBOY_CANCEL_NOTIFICATION_TAG`.
  - Removed `com.appboy.ui.actions.ViewAction` and `com.appboy.ui.actions.WebAction`.
  - Removed `CardCategory.ALL_CATEGORIES`. Please use `CardCategory.getAllCategories()` instead.
  - Removed `AppboyImageUtils.storePushBitmapInExternalStorage()`.
  - Removed `AppboyFileUtils.canStoreAssetsLocally()` and `AppboyFileUtils.getApplicationCacheDir()`.
  - Removed `InAppMessageModal.getModalFrameColor()` and `InAppMessageModal.setModalFrameColor()`. Please use `InAppMessageModal.getFrameColor()` and `InAppMessageModal.setFrameColor()` instead.
  - Removed `com.appboy.enums.SocialNetwork`.
  - Removed `AppboyNotificationUtils.getAppboyExtras()`. Please use `AppboyNotificationUtils.getAppboyExtrasWithoutPreprocessing()` instead.
  - Removed `AppboyNotificationUtils.setLargeIconIfPresentAndSupported(Context, AppboyConfigurationProvider, NotificationCompat.Builder)`. Please use `AppboyNotificationUtils.setLargeIconIfPresentAndSupported(Context, AppboyConfigurationProvider, NotificationCompat.Builder, Bundle)` instead.
  - Removed `AppboyInAppMessageManager.hideCurrentInAppMessage()`. Please use `AppboyInAppMessageManager.hideCurrentlyDisplayingInAppMessage()` instead.
- Changed method signatures for `gotoNewsFeed()` and `gotoURI()` in `IAppboyNavigator`. Please update your interface implementation if applicable.
- Removed `Appboy.unregisterAppboyPushMessages()`. Please use `AppboyUser.setPushNotificationSubscriptionType()` instead.
- Moved `getAppboyNavigator()` and `setAppboyNavigator()` from `Appboy.java` to `AppboyNavigator.java`.
- The Braze Baidu China Push integration now uses the Baidu `channelId` as the push token. Please update your push token registration code to pass `channelId` instead of `userId` into `Appboy.registerAppboyPushMessages()`. The China Push sample has been updated.
- Removed the `wearboy` and `wear-library` modules. Android Wear 1.0 is no longer supported. Please remove `AppboyWearableListenerService` from your `AndroidManifest.xml` if applicable.

##### Added
- Added a javascript interface to HTML in-app messages	with ability to	log custom events, purchases, user attributes, navigate users, and close the messaage.
- Added the ability to set a single delegate object to custom handle all Uris opened by Braze across in-app messages, push, and the news feed. Your delegate object should implement the `IAppboyNavigator` interface and be set using `AppboyNavigator.setAppboyNavigator()`.
  - See https://github.com/braze-inc/braze-android-sdk/blob/master/droidboy/src/main/java/com/appboy/sample/CustomAppboyNavigator.java for an example implementation.
  - You must also provide instructions for Braze to navigate to your app's (optional) news feed implementation. To use Braze's default handling, call `AppboyNavigator.executeNewsFeedAction(context, uriAction);`.
  - Note: Previously, `AppboyNavigator` was only used when opening in-app messages.

##### Changed
- Removed the need to manually add declarations for Braze's news feed and in-app message activities (`AppboyFeedActivity` and `AppboyWebViewActivity`) to the app `AndroidManifest.xml`. If you have these declarations in your manifest, they can be safely removed.
- Push notifications with web url click actions now open in an in-app webview instead of the external mobile web browser when clicked.

## 1.19.0

##### Added
- Added support for registering geofences with Google Play Services and messaging on geofence events. Please reach out to success@braze.com for more information about this feature.

##### Removed
- Support for share type notification action buttons and custom notification action buttons was removed.

##### Changed
- Push deep links that can be handled by the current app are automatically opened using the current app. Previously, if another app could handle the deep link as well, a chooser dialog would open.
  - Thanks to [catacom](https://github.com/catacom)
  - See https://github.com/braze-inc/braze-android-sdk/pull/71
- `AppboyImageUtils.storePushBitmapInExternalStorage()` has been deprecated.

## 1.18.0

##### Breaking
- Renamed the `android-sdk-jar` artifact in the `gh-pages` branch to `android-sdk-base` and changed its format from `jar` to `aar`. Most integrations depend on `android-sdk-ui` and won't need to take any action.
  - Note: If you were compiling `android-sdk-jar` in your `build.gradle`, you must now compile `android-sdk-base`.

##### Added
- Added the ability to set custom read and unread icons for News Feed cards. To do so, override the `Appboy.Cards.ImageSwitcher` style in your `styles.xml` and add `appboyFeedCustomReadIcon` and `appboyFeedCustomUnReadIcon` drawable attributes.
- Added a sample app showcasing the FCM + Braze push integration. See `/samples/firebase-push`.
- Added a sample app for manual session integration. See `/samples/manual-session-integration`.

##### Removed
- Removed the `-dontoptimize` flag from Braze's UI consumer proguard rules. See https://github.com/braze-inc/braze-android-sdk/blob/master/android-sdk-ui/appboy-proguard-rules.pro for the latest Proguard config.
  - Thanks to [mnonnenmacher](https://github.com/mnonnenmacher)
  - See https://github.com/braze-inc/braze-android-sdk/pull/69

##### Changed
- Updated the Droidboy project to use the conventional Android Build System folder structure.

## 1.17.0

##### Breaking
- Added the ability to configure Braze completely at runtime using `Appboy.configure()`. Values set at runtime take precedence over their counterparts in `appboy.xml`. A complete example of Braze runtime configuration is available in our Hello Appboy sample app's [application class](https://github.com/braze-inc/braze-android-sdk/blob/master/hello-appboy/src/main/java/com/appboy/helloworld/HelloAppboyApplication.java).
  - Renamed `com.appboy.configuration.XmlAppConfigurationProvider` to `com.appboy.configuration.AppboyConfigurationProvider`.
  - `Appboy.configure(String)` changed to `Appboy.configure(Context, AppboyConfig)`.  To maintain parity, replace your current usage with the following equivalent snippit:
  ```
  AppboyConfig appboyConfig = new AppboyConfig.Builder()
          .setApiKey("your-api-key")
          .build();
  Appboy.configure(this, appboyConfig);
  ```

##### Fixed
- Fixed an issue where in-app messages triggered off of push clicks wouldn't fire because the push click happened before the in-app message configuration was synced to the device.

##### Changed
- Updated `Appboy.registerAppboyPushMessages()` to flush the subscription to the server immediately.
- Improved the accessibility-mode behavior of in-app messages.

## 1.16.0

##### Added
- Added the ability to toggle outbound network requests from the Braze SDK online/offline. See `Appboy.setOutboundNetworkRequestsOffline()` for more details.

##### Fixed
- Fixed a bug that caused session sealed automatic data flushes to not occur.

##### Removed
- Removed Braze notification action button icons and icon constants.

## 1.15.3

##### Fixed
- Fixed a bug where in-app messages triggered while no activity was registered with `AppboyInAppMessageManager` would be dropped.

## 1.15.2

##### Fixed
- Fixed a bug where in-app messages triggered while no activity was registered with `AppboyInAppMessageManager` would be displayed without assets.

## 1.15.1

##### Added
- Added Hebrew localization strings.

##### Changed
- Improved the initialization time of the Braze SDK.

##### Removed
- Removed fetching of the device hardware serial number as part of device metadata collection.

## 1.15.0

##### Breaking
- Deprecated `AppboyInAppMessageManager.hideCurrentInAppMessage()`. Please use `AppboyInAppMessageManager.hideCurrentlyDisplayingInAppMessage()` instead.

##### Added
- Added the option to handle session tracking and `InAppMessageManager` registration automatically on apps with a minimum supported SDK of API level 14 or above. This is done by registering an `AppboyLifecycleCallbackListener` instance using [`Application.registerActivityLifecycleCallbacks()`](https://developer.android.com/reference/android/app/Application.html#registerActivityLifecycleCallbacks(android.app.Application.ActivityLifecycleCallbacks)). See the Hello Appboy sample app's [application class](https://github.com/braze-inc/braze-android-sdk/blob/master/hello-appboy/src/main/java/com/appboy/helloworld/HelloAppboyApplication.java) for an example.
- Added support for upgraded in-app messages including image-only messages, improved image sizing/cropping, text scrolling, text alignment, configurable orientation, and configurable frame color.
- Added support for in-app messages triggered on custom event properties, purchase properties, and in-app message clicks.
- Added support for templating event properties within in-app messages.
- Added the ability to optionally open deep links and the main activity of the app automatically when a user clicks a push notification, eliminating the need to write a custom `BroadcastReceiver` for Braze push. To activate, set the boolean property `com_appboy_handle_push_deep_links_automatically` to `true` in your `appboy.xml`. Note that even when automatic deep link opening is enabled, Braze push opened and received intents will still be sent. To avoid double opening, remove your custom `BroadcastReceiver` or modify it to not open deep links.

## 1.14.1

##### Fixed
- Fixed a bug where images in short news and cross promotion News Feed cards would appear too small on high resolution devices. This bug did not affect Fresco users.

##### Changed
- Updated Baidu push service jar from v4.6.2.38 to v5.1.0.48.

## 1.14.0

##### Breaking
- Renamed `disableAllAppboyNetworkRequests()` to `enableMockAppboyNetworkRequestsAndDropEventsMode()` and fixes a bug where calling `Appboy.changeUser()` would cause a network request even in disabled/mocked mode. Note that `enableMockAppboyNetworkRequestsAndDropEventsMode` should only be used in testing environments.

##### Added
- Added the ability to log negatively-priced purchases.
- Added the option to sort News Feed cards based on read/unread status.
- Added a custom News Feed click delegate. To handle News Feed clicks manually, implement `IFeedClickActionListener` and register an instance using `AppboyFeedManager.getInstance().setFeedCardClickActionListener()`.  This enables use-cases such as selectively using the native browser to open web links.

##### Changed
- Added the ability to include file separators in User Ids.
- Changes Braze's default Log Level from VERBOSE to INFO. Previously disabled debug log statements are enabled and available for debugging. To change Braze's Log Level, update the value of `AppboyLogger.LogLevel`, e.g. `AppboyLogger.LogLevel = Log.VERBOSE`.

##### Removed
- Removed `keep` rules from `consumerProguardFiles` automatic Proguard configuration for potentially improved optimization for client apps. Note that client apps that Proguard Braze code must now store release mapping files for Braze to interpret stack traces. If you would like to continue to `keep` all Braze code, add `-keep class bo.app.** { *; }` and `-keep class com.appboy.** { *; }` to your Proguard configuration.
  - See https://github.com/braze-inc/braze-android-sdk/issues/54
- Removed `onRetainInstance()` from the Braze News Feed fragment. As a result, the News Feed may be used in nested fragments.

## 1.13.5

##### Added
- Defined `com_appboy_card_background` to provide simpler control of news feed card background color.
- Added a convenience method to `Month` to allow direct instantiation from a month integer.

##### Fixed
- Fixed a database access race condition in changeUser code.
  - See https://github.com/braze-inc/braze-android-sdk/issues/52 and https://github.com/braze-inc/braze-android-sdk/issues/39

##### Removed
- Removed optimizations from the private library's Proguard configuration to allow dexing Braze with Jack and Android Gradle Plugin 2.2.0+.

## 1.13.4

##### Added
- Added ability to set push and email subscription state from Droidboy.

##### Changed
- Open sourced Braze's Unity plugin library code.

## 1.13.3

##### Added
- Added the ability to set the large notification icon from within the GCM payload.
- Added `consumerProguardFiles` automatic Proguard configuration.

##### Fixed
- Fixed a bug where triggered HTML in-app messages would not always send button analytics.

##### Changed
- Updated Baidu push service jar from v4.3.0.4 to v4.6.2.38.
- Updated to log analytics for in-app messages and in-app message buttons with 'NONE' click actions.
- Updated the Droidboy sample app to use material design.
- Updated the Hello Appboy sample app to use Proguard.

## 1.13.2

##### Fixed
- Fixed bug where passing a `JSONObject` with multiple invalid keys or values to the `AppboyProperties` constructor would cause a `ConcurrentModificationException`.

## 1.13.1

##### Fixed
- Added handling to a case where certain devices were returning null Resources for GCM BroadcastReceiver onReceive contexts.

## 1.13.0

##### Added
- Added support for action-based, locally triggered in-app messages. In-app messages are now sent to the device at session start with associated trigger events. The SDK will display in-app messages in near real-time when the trigger event associated with a message occurs. Trigger events can be app opens, push opens, purchases, and custom events.

##### Changed
- Deprecated the old system of requesting in-app message display, now collectively known as 'original' in-app messaging, where messages were limited to displaying at app start.

##### Removed
- Removed Iab billing example code from Droidboy.

## 1.12.0

##### Breaking
- Removed the deprecated method `Appboy.requestSlideupRefresh()`.  Please use `Appboy.requestInAppMessageRefresh()` instead.
- Removed the deprecated class AppboySlideupManager.  Please use AppboyInAppMessageManager instead.

##### Changed
- HTML in-app message WebViews now use wide viewport mode and load pages in overview mode.
- Moved `AppboyImageUtils` to the private library with an updated api.
- Moved `WebContentUtils` to the private library.
- Renamed `IInAppMessageHtmlBase` to `InAppMessageHtmlBase`.
- Method count of the private Braze library has decreased by over 600 since version 1.11.0.

##### Removed
- Removed the partial duplicate of the private library's StringUtils from the ui project.

## 1.11.2

##### Fixed
- Fixed bug where large and small icons both rendered at full size in notification remoteviews for Honeycomb/ICS.  Now, if a large icon is available, only the large icon is shown.  Otherwise, the small icon is used.
- Fixed bug where push open logs were under-reported under certain device conditions.

## 1.11.1
- Placeholder for Unity release.

## 1.11.0

##### Added
- Creates Activity based Unity in-app messages (fixing an issue where touches on in-app messages were hitting the game behind the in-app message) and removes redundant Unity permissions.
- Added a method for setting modal frame color on in-app messages, no longer displays in-app messages on asset download failure and adds robustness.
- Added deep link support to `AppboyUnityGcmReceiver`.

##### Changed
- Makes the WebView background for HTML in-app messages transparent.  Ensure your HTML in-app messages expect a transparent background.
- Updated Google Play Services from to 7.5.0 to 8.3.0 and Play Services Support from 1.2.0 to 1.3.0.
  - See https://github.com/braze-inc/braze-android-sdk/issues/45
- Updated Braze WebView to support redirects to deep links and enables DOM storage.

## 1.10.3

##### Added
- Added Android M Support.  Under the runtime permissions model introduced in Android M, location permission must be explicitly obtained from the end user by the integrating app.  Once location permission is granted, Braze will resume location data collection on the subsequent session.

## 1.10.2

##### Added
- Added the ability to log a custom event from an HTML in-app message. To log a custom event from an HTML in-app message, navigate a user to a url of the form `appboy://customEvent?name=customEventName&p1=v2`, where the `name` URL parameter is the name of the event, and the remaining parameters are logged as String properties on the event.

## 1.10.1

##### Changed
- Enabled javascript in HTML in-app messages.
- Deprecated `logShare()` and `setBio()` in the public interface as support in the Braze dashboard has been removed.

## 1.10.0

##### Fixed
- Fixed an issue where applications in extremely resource starved environments were seeing ANRs from the periodic dispatch `BroadcastReceiver`.  This was not a bug in the Braze code, but a symptom of a failing application.  This updates our periodic dispatch mechanism so it won't have this symptomatic behavior, which in some cases should help developers track down the source of the actual issue (depending on the bug).  Apps that only use the Braze jar file will now have to register `<service android:name="com.appboy.services.AppboyDataSyncService"/>` in their `AndroidManifest.xml` to enable Braze to periodically flush data.
- Fixed a very rare issue where calling `Context.checkCallingOrSelfPermission()` would cause an exception to be thrown on certain custom Android builds.

##### Changed
- Updated the News Feed to not show cards in the local cache that have expired.

## 1.9.2

##### Fixed
- Fixed bug triggered when `AppboyWearableListenerService` was not registered.

## 1.9.0

##### Breaking
- All users must add the line `-dontwarn com.google.android.gms.**` to their proguard config file if using proguard.
  - See https://github.com/braze-inc/braze-android-sdk/issues/43

##### Added
- Added support for analytics from Android Wear devices.
- Added support for displaying notification action buttons sent from the Braze dashboard.  To allow image sharing on social networks, add the `<uses-permission android:name="android.permission.WRITE_EXTERNAL_STORAGE" />` permission to your `AndroidManifest.xml`.
- Added delegate to `FeedbackFinishedListener` enabling modification of feedback messages before they are sent to Appboy.  Also adds a disposition parameter to `onFeedbackFinished()`.
- Added support for GIF images in the News Feed and in in-app messages via the Facebook Fresco image library (version 0.6.1) as a provided library. If found in the parent app (your app), images and GIFs will be loaded using views from the Fresco library. In order to display GIFs, Fresco must be added as a dependency in the parent app. If not found in the parent app, News Feed cards and in-app messages will not display GIFs. To disable use of the Fresco library in the UI project, set the value of `com_appboy_enable_fresco_library_use` to false (or omit it) in your `appboy.xml`; to enable Fresco use set `com_appboy_enable_fresco_library_use` to true in your `appboy.xml`. ImageView specific attributes for News Feed cards and in-app messages, such as `scaleType`, must now be applied programmatically instead of being applied from `styles.xml`. If using Fresco and proguarding your app, please include http://frescolib.org/docs/proguard.html with your proguard config. If you are not using Fresco, add the `dontwarn com.appboy.ui.**` directive. Note: to use Fresco with Braze it must be initialized when your application launches.
- Added explicit top and bottom padding values for in-app message buttons to improve button rendering on some phones.  See the `Appboy.InAppMessage.Button` style in `styles.xml`.
- Added HTML in-app message types. HTML in-app messages consist of html along with an included zipped assets file to locally reference images, css, etc. See `CustomHtmlInAppMessageActionListener` in our Droidboy sample app for an example listener for the callbacks on the actions inside the WebView hosting the HTML in-app message.
- Added a `setAttributionData()` method to AppboyUser that sets an AttributionData object for the user. Use this method with attribution provider SDKs when attribution events are fired.

##### Changed
- Removed the need for integrating client apps to log push notifications inside their activity code.  **Please remove all calls to `Appboy.logPushNotificationOpened()` from your app as they are now all handled automatically by Braze.  Otherwise, push opens will be incorrectly logged twice.**
- In-app message views are now found in the `com.appboy.ui.inappmessage.views` package and in-app message listeners are now found in the `com.appboy.ui.inappmessage.listeners` package.

## 1.8.2

##### Added
- Added the ability to specify custom fonts for in-app message ui elements via the `appboyInAppMessageCustomFontFile` custom xml attribute.
- Increases the number of supported currency codes from 22 to 171.  All common currency codes are now supported. The full list of supported codes is available at our <a href="https://braze-inc.github.io/braze-android-sdk/javadocs/com/appboy/IAppboy.html#logPurchase(java.lang.String,%20java.lang.String,%20java.math.BigDecimal,%20int,%20com.appboy.models.outgoing.AppboyProperties)">Javadoc</a>.
- Added the method `isUninstallTrackingPush()` to AppboyNotificationUtils to be able to detect background push sent for Braze uninstall tracking.

##### Changed
- Updated `BigPictureStyle` to show message in expanded view if summary is not present (after 1.7.0 a summary was required in expanded view to have text appear).

## 1.8.1
- Internal release for Xamarin, adds `AppboyXamarinFormsFeedFragment`.

## 1.8.0

##### Breaking
- Updated the minimum sdk version from 8 (froyo) to 9 (gingerbread).

##### Added
- Added an opt-in location service that logs background location events.

##### Fixed
- Fixed an in-app message lifecycle listener bug where certain lifecycle events could be fired twice.

## 1.7.3

##### Added
- Added Braze logging configurability by setting the AppboyLogger.LogLevel.  This is intended to be used in development environments and should not be set in a released application as logging statements are essential for debugging.
  - See https://github.com/braze-inc/braze-android-sdk/issues/38
- Added `getAppboyPushMessageRegistrationId()` to the Braze interface to enable retrieval of the GCM/ADM/Baidu registration ID Braze has set for the device.

##### Changed
- Updated our libraries to build against API level 22.
- Blacklisted custom attributes may no longer be incremented.

## 1.7.2

##### Added
- Introduced `AppboyNotificationUtils.getAppboyExtrasWithoutPreprocessing()` to parse Braze extras from GCM/ADM intent extras directly rather than requiring Braze extras to be parsed into a Bundle before being passed into `AppboyNotificationUtils.getAppboyExtras()`.
- Added the ability to send and retrieve extra key-value pairs via a News Feed card.
- Added the ability to define custom key-value properties on a custom event or purchase.  Property keys are strings and values may be strings, doubles, ints, booleans, or `java.util.Date` objects.

##### Removed
- Removed `DownloadUtils.java` from `com.appboy.ui.support`.  The `downloadImageBitmap()` function has been moved to `com.appboy.support.AppboyImageUtils`.

## 1.7.1

##### Added
- Upgrades Droidboy's custom user attributes and purchases capability and refactors the settings page.

##### Removed
- Removed requirement to manually integrate Font Awesome into the client app's /assets folder for in-app messages with icons.

## 1.7.0

##### Breaking
- Added summary subtext in `BigView` style notifications.  This is a breaking change in `BigView` style notification display.  Previously the summary text in `BigView` style notifications was set to the bundle/dashboard summary text if it was present, or the alert message otherwise.  Now the bundle/dashboard summary text is used to set the message subtext, which results in the bundle/dashboard summary text being shown in both the collapsed and expanded views.  See our updated push previews for a visualization of this change.

##### Added
- Added the ability to set a custom `IAppboyNotificationFactory` to customize push using `Appboy.setCustomAppboyNotificationFactory()`.
- Added the ability to override title and summary in `BigView` push notifications.
- Added the ability to set a default large icon for push messages by adding the `com_appboy_push_large_notification_icon` drawable resource to your `appboy.xml`.
- Added support for modal and full screen style in-app messages.  Also adds support for including fontawesome icons and images with in-app messages, changing colors on in-app message UI elements, expanded customization options, and message resizing for tablets.  Please visit our documentation for more information.
- Added a sample application (China Sample App) which integrates Baidu Cloud Push and Braze for sending push messages through Braze to devices without Google Services installed.
- Added `AppboyNotificationUtils.logBaiduNotificationClick()`, a utility method for logging push notification opens from push messages sent via Baidu Cloud Push by Braze.

##### Changed
- Refactors AppboyNotificationUtils into multiple classes in the com.appboy.push package and the AppboyImageUtils class in com.appboy.

## 1.6.2

##### Added
- Added a major performance upgrade that reduces CPU usage, memory footprint, and network traffic.
- Added 26 additional languages to localization support for Braze UI elements.
- Added local blocking for blacklisted custom attributes, events, and purchases.  However, blacklisted attributes may still be incremented (removed in release 1.7.3).
- Added the ability to set the accent color for notification in Android Lollipop and above.  This can be done by setting the `com_appboy_default_notification_accent_color` integer in your `appboy.xml`.
- Updated the News Feed to render wider on tablet screens.
- Added swipe handling for in-app messages on APIs <= 11.

##### Changed
- Updated our UI library to build against API level 21.

## 1.6.1

##### Fixed
- Fixed a timezone bug where short names were used for lookup, causing the default timezone (GMT) to be set in cases where the short name was not equal to the time zone Id.
- Fixed a bug where multiple pending push intents could override each other in the notification center.

## 1.6.0

##### Fixed
- Fixed News Feed swipe-refresh `CalledFromWrongThreadException`.

##### Changed
- Updated the android-L preview support from version 1.5.2 to support the public release of Android 5.0.  Updates the v4 support library dependency to version 21.0.0.
- `android.permission.GET_ACCOUNTS` is no longer required during initial GCM registration for devices running Jelly Bean and higher.  However, use of this permissions is recommended so that pre-Jelly Bean devices can register with GCM.
- `android.permission.WAKE_LOCK` is no longer required during initial GCM registration.  However, use of this permissions is recommended to allow notifications to wake the screen and engage users when the notification arrives.
- No longer overwrite messages in the notification center based on collapse key (GCM) or consolidation key (ADM).  Instead, overwrite based on message title and message alert, or, if specified, a custom notification id.
- Updated Droidboy to use the most recent Google IAB helper classes.

## 1.5.5

##### Added
- Added support for displaying Kindle notifications with images.

##### Changed
- Notifications with a minimum priority specified no longer trigger the device wakelock because Android does not display them in the status bar (they appear silently in the drawer).

##### Removed
- Removed styleable elements from the UI project. This should have no impact on consuming projects.

## 1.5.4

##### Added
- Incubates a feature to allow for runtime changes to be made to the API key. Please contact android@braze.com if you want to test this feature.
- Added support for Big View text summaries, allowing summary text to be displayed under the main text in a notification.
- Added support for custom URIs to open when a notification is clicked.
- Added support for notification duration control.  When specified, sets an alarm to remove a notification from the notification center after the specified duration.
- Added support for notification sounds.  Users can specify a notification sound URI to play with the notification.
- Added support for changing in-app message duration from the client app.  To do this, you can modify the slideup object passed to you in the `onReceive()` delegate using the new setter method `IInAppMessage.setDurationInMilliseconds()`.

##### Changed
- Updated `AppboyWebViewActivity` to always fill the parent view.  This forces some previously problematic websites to render at the correct size.

## 1.5.3

##### Added
- Added the ability to turn off Braze's automatic location collection using the `com_appboy_disable_location_collection` boolean in `appboy.xml`.
- Added the ability to send location tracking events to Braze manually using setLastKnownLocation on the AppboyUser.  This is intended to be used with `com_appboy_disable_location_collection` set to true so that locations are only being recorded from a single source.

## 1.5.2

##### Added
- Added support for GCM and ADM messages without collapse keys.
- Added support for GCM and ADM messages with notification priorities.
- Enabled setting a registration ID without a full push setup; `registerAppboyGcmMessages()` and `registerAppboyPushMessages()` no longer throw null pointer exceptions if Braze isn't correctly configured to display push messages.
- Enabled `AppboyWebViewActivity` to download items.
- Added support for apps built targeting android-L. Braze's process for registering push notifications had previously used an implicit service intent which caused a runtime error. Any apps built against android-L will need to upgrade to this version. However, apps with Braze that are/were built against any other versions of Android will run without issue on android-L. Thus, this is not an urgent upgrade unless you're working with android-L.

##### Removed
- Removed extraneous features from Droidboy so it's more easily digestible as a sample application.

## 1.5.1

##### Removed
- Removed obfuscation from parameter names on public models.

## 1.5.0

##### Added
- Added Kindle Fire support and ADM support.
- Added read/unread visual indicators to newsfeed cards. Use the configuration boolean com_appboy_newsfeed_unread_visual_indicator_on in appboy.xml to enabled the indicators.  Additionally, moved the `logFeedCardImpression()` and `logFeedCardClick()` methods to the card objects themselves.
- Added support to image loading in CaptionedImage and Banner cards for dynamic resizing after loading the image url; supports any aspect ratio.
- Added Hello Appboy sample project that shows a minimal use case of the Braze SDK.
- Added wake lock to `AppboyGcmReceiver` in the UI project. When the `WAKE_LOCK` permission is set, the screen will be turned on when a notification is received.

##### Changed
- Moved constants from `AppboyGcmReceiver` (ie: `APPBOY_GCM_NOTIFICATION_TITLE_ID`, etc.) into new `AppboyNotificationUtils` class.
- Restricted productId to 255 characters for `Appboy.logPurchase()`.

## 1.4.3

##### Removed
- Removed org.json classes from appboy.jar.

## 1.4.2

##### Added
- Added summary text for push image notifications.
- Added a new constant, `APPBOY_LOG_TAG_PREFIX`, for logging which includes the sdk version number.

## 1.4.1

##### Added
- Added automatic tests to verify that the sdk has integrated correctly.
- Added an optional quantity amount to in-app-purchases.

##### Changed
- Changed the device identifier from the device persistent `ANDROID_ID` to a non device persistent identifier for compliance with the new Google Play Terms of Service.

##### Removed
- Removed default max length and ellipsize properties in the `styles.xml`. The old defaults were set to 5 for maxLines for  newsfeed cards and ellipsize 'end'.

## 1.4.0

##### Added
- Added categories.
- Added swipe to refresh functionality to the newsfeed. The swipe to refresh colors are configurable in the colors xml file.
- Added configurable session timeout to the `appboy xml`.
- Added images to GCM push notifications.
- Added email and push notification subscription types for a user. Subscription types are explicitly opted in, subscribed, and unsubscribed. The old email boolean subscribe method has been deprecated.

##### Changed
- The feedback form now displays error popups to the user on invalid fields.

##### Removed
- Removed click logging on slideups when action is `None`.

## 1.3.4

##### Changed
- Minor changes to address some Lint issues in the UI project.
- Updated the open source AppboyGcmReceiver to use references to R.java for resource identifiers. This became possible when we moved AppboyGcmReceiver.java into the android-sdk-ui project (from the base library JAR).

## 1.3.3

##### Fixed
- Minor bug fix for a crash that occurred in certain conditions where the News Feed cards were replaced with a smaller set of cards.

## 1.3.2

##### Fixed
- Fixed a few minor style issues to be closer in line with Eclipse's preferences.
- Fixed a potential synchronization issue with the AppboyListAdapter.
- Added the ability to set the avatar image URL for your users.
- Fixed support for protocol URLs and adds an ActivityAction overload that streamlines the use of deep link and web link actions.

##### Changed
- Minor update to Chinese language translation.
- Moved com.appboy.AppboyGcmReceiver to the open source android-sdk-ui project. Also moves some of the constants previously available as AppboyGcmReceiver.* to com.appboy.constants.APPBOY_GCM_*. The CAMPAIGN_ID_KEY previously used in our sample app is still available in com.appboy.AppboyGcmReceiver, but if you were using other constants, you'll have to move the references.
- Removed input validation on custom attribute key names so that you can use foreign characters and spaces to your heart's desire. Just don't go over the max character limit.

## 1.3.1

##### Changed
- Updated to version 1.9.1 of Android-Universal-Image-Loader.
- Added Chinese language translations.
- Minor cleanup to imports.

## 1.3

Braze version 1.3 provides a substantial upgrade to the slideup code and reorganization for better flexibility moving forward, but at the expense of a number of breaking changes. We've detailed the changes in this changelog and hope that you'll love the added power, increased flexibility, and improved UI that the new Braze slideup provides. If you have any trouble with these changes, feel free to reach out to success@braze.com for help, but most migrations to the new code structure should be relatively painless.

##### Breaking
New AppboySlideupManager
- The AppboySlideupManager has moved to `com.appboy.ui.slideups.AppboySlideupManager.java`.
- An `ISlideupManagerListener` has been provided to allow the developer to control which slideups are displayed, when they are displayed, as well as what action(s) to perform when a slideup is clicked or dismissed.
  - The slideup `YOUR-APPLICATION-PACKAGE-NAME.intent.APPBOY_SLIDEUP_CLICKED` event has been replaced by the `ISlideupManagerListener.onSlideupClicked(Slideup slideup, SlideupCloser slideupCloser)` method.
- Added the ability to use a custom `android.view.View` class to display slideups by providing an `ISlideupViewFactory`.
- Default handling of actions assigned to the slideup from the Braze dashboard.
- Slideups can be dismissed by swiping away the view to either the left or the right. (Only on devices running Honeycomb Android 3.1 or higher).
  - Any slideups that are created to be dismissed by a swipe will automatically be converted to auto dismiss slideups on devices that are not running Android 3.1 or higher.

Slideup model
- A key value `extras` java.util.Map has been added to provide additional data to the slideup. `Extras` can be on defined on a per slideup basis via the dashboard.
- The `SlideFrom` field defines whether the slideup originates from the top or the bottom of the screen.
- The `DismissType` property controls whether the slideup will dismiss automatically after a period of time has lapsed, or if it will wait for interaction with the user before disappearing.
  - The slideup will be dismissed automatically after the number of milliseconds defined by the duration field have elapsed if the slideup's DismissType is set to AUTO_DISMISS.
- The ClickAction field defines the behavior after the slideup is clicked: display a news feed, redirect to a uri, or nothing but dismissing the slideup. This can be changed by calling any of the following methods: `setClickActionToNewsFeed()`, `setClickActionToUri(Uri uri)`, or `setClickActionToNone()`.
- The uri field defines the uri string that the slide up will open when the ClickAction is set to URI. To change this value, use the `setClickActionToUri(Uri uri)` method.
- Convenience methods to track slideup impression and click events have been added to the `com.appboy.models.Slideup` class.
  - Impression and click tracking methods have been removed from `IAppboy.java`.
- A static `createSlideup` method has been added to create custom slideups.

IAppboyNavigator
- A custom `IAppboyNavigator` can be set via `IAppboy.setAppboyNavigator(IAppboyNavigator appboyNavigator)` which can be used to direct your users to your integrated Braze news feed when certain slideups are clicked. This provides a more seamless experience for your users. Alternatively, you can choose not to provide an IAppboyNavigator, but instead register the new `AppboyFeedActivity` class in your `AndroidManifest.xml` which will open a new Braze news feed Activity when certain slideups are clicked.

Other
- A new base class, `AppboyBaseActivity`, has been added that extends `android.app.Activity` and integrates Braze session and slideup management.
- A drop-in `AppboyFeedActivity` class has been added which can be used to display the Braze News Feed.

## 1.2.1

##### Fixed
- Fixed a ProGuard issue.

## 1.2

##### Added
- Introduced two new card types (Banner card and Captioned Image card).
- Added support for sending down key/value pairs as part of a GCM message.

##### Fixed
- Minor bug fixes.

## 1.1

##### Added
- Added support for reporting purchases in multiple currencies.

##### Fixed
- Fixed a bug in caching custom events to a SQLite database.
- Fixed a validation bug when logging custom events.

##### Changed
- Deprecated `IAppboy.logPurchase(String, int)`.

## 1.0
- Initial release
