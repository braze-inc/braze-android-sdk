package com.braze.location

import android.annotation.SuppressLint
import android.app.PendingIntent
import android.content.Context
import android.provider.Settings
import androidx.annotation.VisibleForTesting
import com.braze.enums.DataStoreKey
import com.braze.managers.IBrazeGeofenceLocationUpdateListener
import com.braze.models.BrazeGeofence
import com.braze.models.outgoing.BrazeLocation
import com.braze.storage.GeofenceDataStoreProvider
import com.braze.support.BrazeLogger.Priority.D
import com.braze.support.BrazeLogger.Priority.E
import com.braze.support.BrazeLogger.Priority.I
import com.braze.support.BrazeLogger.Priority.V
import com.braze.support.BrazeLogger.Priority.W
import com.braze.support.BrazeLogger.brazelog
import com.braze.support.logging.LogCategory
import com.google.android.gms.common.api.ApiException
import com.google.android.gms.location.Geofence
import com.google.android.gms.location.GeofenceStatusCodes
import com.google.android.gms.location.GeofencingRequest
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority

/**
 * Utility methods for interacting with Google Play Location Services to manage
 * geofence registration, location requests, and geofence data store persistence.
 */
@SuppressLint("MissingPermission")
object GooglePlayLocationUtils {
    /**
     * Requests to register the given list of geofences with Google Play Location Services.
     *
     * If a given geofence is already registered with Google Play Location Services, it will not be
     * needlessly re-registered. Geofences that are registered with Google Play Location Services but
     * not included in [desiredGeofencesToRegister] will be un-registered.
     *
     * If [desiredGeofencesToRegister] is empty, all geofences will be un-registered and deleted from local
     * storage.
     * @param context context
     * @param desiredGeofencesToRegister list of [BrazeGeofence] objects to register if new or updated. Otherwise ignored.
     * @param geofenceRequestIntent pending intent to fire when geofences transition events occur.
     * @param removalFunction function to remove geofences from Google Play Location Services.
     * @param registerFunction function to register geofences with Google Play Location Services.
     */
    @Suppress("LongParameterList")
    @JvmStatic
    fun registerGeofencesWithGooglePlayIfNecessary(
        context: Context,
        desiredGeofencesToRegister: List<BrazeGeofence>,
        geofenceRequestIntent: PendingIntent,
        dataStoreProvider: GeofenceDataStoreProvider,
        removalFunction: (List<String>) -> Unit = {
            removeGeofencesRegisteredWithGeofencingClient(context, it, dataStoreProvider)
        },
        registerFunction: (List<BrazeGeofence>) -> Unit = {
            registerGeofencesWithGeofencingClient(context, it, geofenceRequestIntent, dataStoreProvider)
        },
    ) {
        brazelog(LogCategory.LOCATION, V) {
            "registerGeofencesWithGooglePlayIfNecessary called with $desiredGeofencesToRegister"
        }
        try {
            val registeredGeofences = retrieveRegisteredGeofencesFromLocalStorage(dataStoreProvider)
            val registeredGeofencesById = registeredGeofences.associateBy { it.id }

            // Given the input [desiredGeofencesToRegister] and the [registeredGeofences], we need to determine
            // which geofences are to be registered, which are obsolete, and which will be no-ops.
            // We can do this by comparing the geofence data against the registered geofences.
            // We only want to register geofences that are not already registered.
            // An obsolete Geofence is one that is registered with Google Play Services but is not in the desired list.

            // If any previously registered Geofence is missing from the desired list, it is obsolete.
            val obsoleteGeofenceIds =
                registeredGeofences
                    .filter { registeredGeofence ->
                        desiredGeofencesToRegister.none { desiredGeofence ->
                            desiredGeofence.id == registeredGeofence.id
                        }
                    }.map { it.id }

            // If any desired Geofence is not already registered, it is new and needs to be registered.
            // Additionally, any previously registered geofence that has received updates should be re-registered.
            val newGeofencesToRegister = mutableListOf<BrazeGeofence>()
            for (desiredGeofence in desiredGeofencesToRegister) {
                val registeredGeofenceWithSameId = registeredGeofencesById[desiredGeofence.id]
                if (registeredGeofenceWithSameId == null || !desiredGeofence.equivalentServerData(registeredGeofenceWithSameId)) {
                    brazelog(LogCategory.LOCATION) { "Geofence with id: ${desiredGeofence.id} is new or has been updated." }
                    newGeofencesToRegister.add(desiredGeofence)
                }
            }

            if (obsoleteGeofenceIds.isNotEmpty()) {
                brazelog(LogCategory.LOCATION) { "Un-registering $obsoleteGeofenceIds obsolete geofences from Google Play Services." }
                removalFunction(obsoleteGeofenceIds)
            } else {
                brazelog(LogCategory.LOCATION) { "No obsolete geofences need to be unregistered from Google Play Services." }
            }
            if (newGeofencesToRegister.isNotEmpty()) {
                brazelog(LogCategory.LOCATION) { "Registering $newGeofencesToRegister new geofences with Google Play Services." }
                registerFunction(newGeofencesToRegister)
            } else {
                brazelog(LogCategory.LOCATION) { "No new geofences need to be registered with Google Play Services." }
            }
        } catch (e: Exception) {
            brazelog(LogCategory.LOCATION, E, e) { "Exception while adding geofences." }
        }
    }

    internal fun retrieveRegisteredGeofencesFromLocalStorage(dataStoreProvider: GeofenceDataStoreProvider): List<BrazeGeofence> {
        val storedGeofences =
            dataStoreProvider.readList<BrazeGeofence>(
                DataStoreKey.REGISTERED_GEOFENCES,
            )
        if (storedGeofences.isEmpty()) {
            brazelog(LogCategory.LOCATION, D) { "Did not find stored geofences." }
            return storedGeofences
        }
        return registeredGeofencesForCurrentBoot(dataStoreProvider, storedGeofences)
    }

    /**
     * Google Play services drops geofence registrations on reboot, but the local cache does not.
     * A cache written on another boot must not suppress registration.
     *
     * When the device boot count cannot be read, the cache is reused. That preserves same-boot
     * behavior on devices that do not expose [Settings.Global.BOOT_COUNT].
     */
    private fun registeredGeofencesForCurrentBoot(
        dataStoreProvider: GeofenceDataStoreProvider,
        storedGeofences: List<BrazeGeofence>,
    ): List<BrazeGeofence> {
        val currentBootCount = currentDeviceBootCount(dataStoreProvider.context) ?: return storedGeofences
        val storedBootCount = dataStoreProvider.readInt(DataStoreKey.REGISTERED_GEOFENCES_BOOT_COUNT, null)
        if (storedBootCount == currentBootCount) {
            return storedGeofences
        }
        val reason = if (storedBootCount == null) "missing_boot_count" else "previous_boot"
        brazelog(LogCategory.LOCATION, I) {
            "Registered geofence cache ignored  reason=$reason stored_boot=$storedBootCount " +
                "current_boot=$currentBootCount count=${storedGeofences.size}"
        }
        return emptyList()
    }

    // Per-boot identity is Settings.Global.BOOT_COUNT, which Android only provides on API 24+.
    // This SDK's minSdk is 21, so on older devices the setting is absent, getInt throws
    // SettingNotFoundException, and the caller reuses the registered-geofence cache.
    // InlinedApi is suppressed because the compiler inlines the constant's value, "boot_count".
    @SuppressLint("InlinedApi")
    private fun currentDeviceBootCount(context: Context): Int? =
        try {
            Settings.Global.getInt(context.contentResolver, Settings.Global.BOOT_COUNT)
        } catch (e: Settings.SettingNotFoundException) {
            brazelog(LogCategory.LOCATION, D) {
                "Device boot count unavailable. Registered geofence cache will be reused. " +
                    "error=${e.javaClass.simpleName}"
            }
            null
        } catch (e: Exception) {
            brazelog(LogCategory.LOCATION, W, e) {
                "Device boot count unavailable. Registered geofence cache will be reused."
            }
            null
        }

    /**
     * Requests a single location update from Google Play Location Services for the given pending intent.
     *
     * @param context
     * @param resultListener A callback of type [IBrazeGeofenceLocationUpdateListener]
     * which will be informed of the result of location update.
     */
    @JvmStatic
    fun requestSingleLocationUpdateFromGooglePlay(
        context: Context,
        resultListener: IBrazeGeofenceLocationUpdateListener,
    ) {
        try {
            brazelog(LogCategory.LOCATION) { "Requesting single location update from Google Play Services." }
            LocationServices
                .getFusedLocationProviderClient(context)
                .getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY, null)
                .addOnSuccessListener {
                    brazelog(LogCategory.LOCATION, V) { "Single location request from Google Play services was successful." }
                    resultListener.onLocationRequestComplete(BrazeLocation(it))
                }.addOnFailureListener { error: Exception? ->
                    brazelog(LogCategory.LOCATION, E, error) { "Failed to get single location update from Google Play services." }
                    resultListener.onLocationRequestComplete(null)
                }
        } catch (e: Exception) {
            brazelog(LogCategory.LOCATION, W, e) { "Failed to request location update due to exception." }
        }
    }

    /**
     * Delete the cache of registered geofences. This will cause any geofences passed to
     * [.registerGeofencesWithGooglePlayIfNecessary]
     * on the next call to that method to be registered.
     */
    @JvmStatic
    fun deleteRegisteredGeofenceCache(dataStoreProvider: GeofenceDataStoreProvider) {
        brazelog(LogCategory.LOCATION, D) { "Deleting registered geofence cache." }
        dataStoreProvider.clearData(DataStoreKey.REGISTERED_GEOFENCES)
        dataStoreProvider.clearData(DataStoreKey.REGISTERED_GEOFENCES_BOOT_COUNT)
    }

    /**
     * Registers a list of [Geofence] with a [com.google.android.gms.location.GeofencingClient].
     *
     * @param context
     * @param newGeofencesToRegister List of [BrazeGeofence]s to register
     * @param geofenceRequestIntent A pending intent to fire on completion of adding the [Geofence]s with
     * the [com.google.android.gms.location.GeofencingClient].
     */
    private fun registerGeofencesWithGeofencingClient(
        context: Context,
        newGeofencesToRegister: List<BrazeGeofence>,
        geofenceRequestIntent: PendingIntent,
        dataStoreProvider: GeofenceDataStoreProvider,
    ) {
        val newGooglePlayGeofencesToRegister = newGeofencesToRegister.map { it.toGeofence() }
        val geofencingRequest =
            GeofencingRequest
                .Builder()
                .addGeofences(newGooglePlayGeofencesToRegister) // no initial trigger
                .setInitialTrigger(0)
                .build()
        LocationServices
            .getGeofencingClient(context)
            .addGeofences(geofencingRequest, geofenceRequestIntent)
            .addOnSuccessListener {
                brazelog(LogCategory.LOCATION) { "Geofences successfully registered with Google Play Services." }
                storeRegisteredGeofencesToLocalStorage(newGeofencesToRegister, dataStoreProvider)
            }.addOnFailureListener { geofenceError: Exception? ->
                if (geofenceError is ApiException) {
                    when (val statusCode = geofenceError.statusCode) {
                        GeofenceStatusCodes.GEOFENCE_TOO_MANY_GEOFENCES ->
                            brazelog(LogCategory.LOCATION, W) {
                                "Geofences not registered with Google Play Services due to GEOFENCE_TOO_MANY_GEOFENCES: $statusCode"
                            }
                        GeofenceStatusCodes.GEOFENCE_TOO_MANY_PENDING_INTENTS ->
                            brazelog(LogCategory.LOCATION, W) {
                                "Geofences not registered with Google Play Services due to GEOFENCE_TOO_MANY_PENDING_INTENTS: $statusCode"
                            }
                        GeofenceStatusCodes.GEOFENCE_NOT_AVAILABLE ->
                            brazelog(LogCategory.LOCATION, W) {
                                "Geofences not registered with Google Play Services due to GEOFENCE_NOT_AVAILABLE: $statusCode"
                            }
                        GeofenceStatusCodes.SUCCESS ->
                            // Since we're in the failure listener, we don't expect this status code to appear. Nonetheless, it would
                            // be good to not surface this status code as unknown
                            brazelog(LogCategory.LOCATION) {
                                "Received Geofence registration success code in failure block with Google Play Services."
                            }
                        else -> brazelog(LogCategory.LOCATION, W) { "Geofence pending result returned unknown status code: $statusCode" }
                    }
                } else {
                    brazelog(LogCategory.LOCATION, E, geofenceError) { "Geofence exception encountered while adding geofences." }
                }
            }
    }

    /**
     * Un-registers a list of [Geofence] with a [com.google.android.gms.location.GeofencingClient].
     *
     * @param context
     * @param obsoleteGeofenceIds List of [String]s containing Geofence IDs that needs to be un-registered
     */
    @VisibleForTesting
    internal fun removeGeofencesRegisteredWithGeofencingClient(
        context: Context,
        obsoleteGeofenceIds: List<String>,
        dataStoreProvider: GeofenceDataStoreProvider,
    ) {
        LocationServices
            .getGeofencingClient(context)
            .removeGeofences(obsoleteGeofenceIds)
            .addOnSuccessListener {
                brazelog(LogCategory.LOCATION) { "Geofences successfully un-registered with Google Play Services." }
                removeGeofencesFromLocalStorage(obsoleteGeofenceIds, dataStoreProvider)
            }.addOnFailureListener { geofenceError: Exception? ->
                if (geofenceError is ApiException) {
                    when (val statusCode = geofenceError.statusCode) {
                        GeofenceStatusCodes.GEOFENCE_TOO_MANY_GEOFENCES ->
                            brazelog(LogCategory.LOCATION, W) {
                                "Geofences cannot be un-registered with Google Play Services due to GEOFENCE_TOO_MANY_GEOFENCES: $statusCode"
                            }
                        GeofenceStatusCodes.GEOFENCE_TOO_MANY_PENDING_INTENTS ->
                            brazelog(LogCategory.LOCATION, W) {
                                "Geofences cannot be un-registered with Google Play Services due to GEOFENCE_TOO_MANY_PENDING_INTENTS: $statusCode"
                            }
                        GeofenceStatusCodes.GEOFENCE_NOT_AVAILABLE ->
                            brazelog(LogCategory.LOCATION, W) {
                                "Geofences cannot be un-registered with Google Play Services due to GEOFENCE_NOT_AVAILABLE: $statusCode"
                            }
                        GeofenceStatusCodes.SUCCESS ->
                            // Since we're in the failure listener, we don't expect this status code to appear. Nonetheless, it would
                            // be good to not surface this status code as unknown
                            brazelog(LogCategory.LOCATION) {
                                "Received Geofence un-registration success code in failure block with Google Play Services."
                            }
                        else -> brazelog(LogCategory.LOCATION, W) { "Geofence pending result returned unknown status code: $statusCode" }
                    }
                } else {
                    brazelog(LogCategory.LOCATION, E, geofenceError) { "Geofence exception encountered while removing geofences." }
                }
            }
    }

    /**
     * Stores the list of [BrazeGeofence] which are successfully registered.
     *
     * @param context
     * @param newGeofencesToRegister List of [BrazeGeofence]s to store in DataStore
     */
    @VisibleForTesting
    internal fun storeRegisteredGeofencesToLocalStorage(
        newGeofencesToRegister: List<BrazeGeofence>,
        dataStoreProvider: GeofenceDataStoreProvider,
    ) {
        brazelog(LogCategory.LOCATION, D) { "Writing registered geofences: $newGeofencesToRegister to local storage." }

        // Write the geofence list before the boot count. A crash between the two writes leaves
        // no boot count, so the next read treats the cache as stale and registers again.
        dataStoreProvider.writeList(
            DataStoreKey.REGISTERED_GEOFENCES,
            newGeofencesToRegister,
        )
        val bootCount = currentDeviceBootCount(dataStoreProvider.context) ?: return
        dataStoreProvider.writeData(DataStoreKey.REGISTERED_GEOFENCES_BOOT_COUNT, bootCount)
    }

    /**
     * Removes the list of [BrazeGeofence] which are now un-registered with Google Play Services.
     *
     * @param context
     * @param obsoleteGeofenceIds List of [String]s containing Geofence IDs that are un-registered
     */
    private fun removeGeofencesFromLocalStorage(
        obsoleteGeofenceIds: List<String>,
        dataStoreProvider: GeofenceDataStoreProvider,
    ) {
        val storedRegisteredGeofences: MutableList<BrazeGeofence> =
            retrieveRegisteredGeofencesFromLocalStorage(
                dataStoreProvider,
            ).toMutableList()
        val geofencesToStore: MutableList<BrazeGeofence> = mutableListOf()
        for (geofence in storedRegisteredGeofences) {
            if (!obsoleteGeofenceIds.contains(geofence.id)) {
                geofencesToStore.add(geofence)
            }
        }
        dataStoreProvider.writeList(
            DataStoreKey.REGISTERED_GEOFENCES,
            geofencesToStore,
        )
    }
}

/**
 * Creates a Google Play Location Services Geofence object from a BrazeGeofence.
 * @return A Geofence object.
 */
fun BrazeGeofence.toGeofence(): Geofence {
    val builder = Geofence.Builder()
    builder
        .setRequestId(id)
        .setCircularRegion(latitude, longitude, radiusMeter.toFloat())
        .setNotificationResponsiveness(notificationResponsivenessMs)
        .setExpirationDuration(Geofence.NEVER_EXPIRE)
    var transitionTypes = 0
    if (enterEvents) {
        transitionTypes = transitionTypes or Geofence.GEOFENCE_TRANSITION_ENTER
    }
    if (exitEvents) {
        transitionTypes = transitionTypes or Geofence.GEOFENCE_TRANSITION_EXIT
    }
    builder.setTransitionTypes(transitionTypes)
    return builder.build()
}
