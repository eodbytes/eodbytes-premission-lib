package com.eodbytes.lib.permission


import kotlinx.coroutines.suspendCancellableCoroutine
import platform.AVFoundation.*
import platform.CoreLocation.CLLocationManager
import platform.CoreLocation.CLLocationManagerDelegateProtocol
import platform.CoreLocation.kCLAuthorizationStatusAuthorizedAlways
import platform.CoreLocation.kCLAuthorizationStatusAuthorizedWhenInUse
import platform.CoreLocation.kCLAuthorizationStatusDenied
import platform.CoreLocation.kCLAuthorizationStatusNotDetermined
import platform.CoreLocation.kCLAuthorizationStatusRestricted
import platform.Foundation.NSURL
import platform.Photos.PHAuthorizationStatus
import platform.Photos.PHAuthorizationStatusAuthorized
import platform.Photos.PHAuthorizationStatusDenied
import platform.Photos.PHAuthorizationStatusNotDetermined
import platform.Photos.PHAuthorizationStatusRestricted
import platform.Photos.PHPhotoLibrary
import platform.UIKit.UIApplication
import platform.UIKit.UIApplicationOpenSettingsURLString
import platform.UserNotifications.*
import platform.darwin.NSObject
import kotlin.coroutines.Continuation
import kotlin.coroutines.resume
import platform.darwin.dispatch_async
import platform.darwin.dispatch_get_main_queue

class IosPermissionController : PermissionController {

    // Keep strong references to location components so they aren't garbage collected
    private val locationManager = CLLocationManager()
    private val locationDelegate = LocationPermissionDelegate()
    private val preferences = IosPermissionPreferences()

    init {
        // Attach the delegate immediately so we are ready to listen
        locationManager.delegate = locationDelegate
    }

    override suspend fun providePermission(permission: PermissionType): PermissionStatus {
        // Check if permission was previously denied always
        if (preferences.isDeniedAlways(permission)) {
            return PermissionStatus.DENIED_ALWAYS
        }

        val status = when (permission) {
            PermissionType.CAMERA -> askCameraPermission(AVMediaTypeVideo)
            PermissionType.MICROPHONE -> askCameraPermission(AVMediaTypeAudio)
            PermissionType.GALLERY -> askGalleryPermission()
            PermissionType.LOCATION -> askLocationPermission()
            PermissionType.NOTIFICATIONS -> askNotificationPermission()
            else -> PermissionStatus.NOT_DETERMINED
        }

        // Save denied always status
        if (status == PermissionStatus.DENIED_ALWAYS) {
            preferences.setDeniedAlways(permission, true)
        }

        return status
    }

    override fun isPermissionGranted(permission: PermissionType): Boolean {
        return when (permission) {
            PermissionType.CAMERA -> checkCameraStatus(AVMediaTypeVideo) == PermissionStatus.GRANTED
            PermissionType.MICROPHONE -> checkCameraStatus(AVMediaTypeAudio) == PermissionStatus.GRANTED
            PermissionType.GALLERY -> checkGalleryStatus() == PermissionStatus.GRANTED
            PermissionType.LOCATION -> checkLocationStatus() == PermissionStatus.GRANTED
            PermissionType.NOTIFICATIONS -> checkNotificationStatusSync()
            else -> false
        }
    }

    override fun openAppSettings() {
        val settingsUrl = NSURL.URLWithString(UIApplicationOpenSettingsURLString) ?: return

        dispatch_async(dispatch_get_main_queue()) {
            if (UIApplication.sharedApplication.canOpenURL(settingsUrl)) {
                // 1. Define options explicitly as Map<Any?, *> to match the signature
                val options: Map<Any?, *> = emptyMap<Any?, Any>()

                // 2. Call the 3-argument version (Function name is still 'openURL' in Kotlin)
                UIApplication.sharedApplication.openURL(
                    settingsUrl,
                    options
                ) { success ->
                    // 3. This completion handler confirms we are using the NEW API
                    if (success) {
                        println("Settings opened successfully")
                    } else {
                        println("Failed to open settings")
                    }
                }
            }
        }
    }

    // =========================================================================
    // CAMERA & MICROPHONE LOGIC
    // =========================================================================

    private suspend fun askCameraPermission(type: AVMediaType): PermissionStatus {
        val currentStatus = checkCameraStatus(type)
        if (currentStatus != PermissionStatus.NOT_DETERMINED) return currentStatus

        return suspendCancellableCoroutine { continuation ->
            AVCaptureDevice.requestAccessForMediaType(type) { isGranted ->
                val status = if (isGranted) PermissionStatus.GRANTED else PermissionStatus.DENIED
                continuation.resume(status)
            }
        }
    }

    private fun checkCameraStatus(type: AVMediaType): PermissionStatus {
        return when (AVCaptureDevice.authorizationStatusForMediaType(type)) {
            AVAuthorizationStatusAuthorized -> PermissionStatus.GRANTED
            AVAuthorizationStatusDenied -> PermissionStatus.DENIED_ALWAYS
            AVAuthorizationStatusRestricted -> PermissionStatus.DENIED
            AVAuthorizationStatusNotDetermined -> PermissionStatus.NOT_DETERMINED
            else -> PermissionStatus.DENIED
        }
    }

    // =========================================================================
    // GALLERY LOGIC
    // =========================================================================

    private suspend fun askGalleryPermission(): PermissionStatus {
        val currentStatus = checkGalleryStatus()
        if (currentStatus != PermissionStatus.NOT_DETERMINED) return currentStatus

        return suspendCancellableCoroutine { continuation ->
            PHPhotoLibrary.requestAuthorization { status ->
                continuation.resume(mapGalleryStatus(status))
            }
        }
    }

    private fun checkGalleryStatus(): PermissionStatus {
        return mapGalleryStatus(PHPhotoLibrary.authorizationStatus())
    }

    private fun mapGalleryStatus(status: PHAuthorizationStatus): PermissionStatus {
        return when (status) {
            PHAuthorizationStatusAuthorized -> PermissionStatus.GRANTED
            PHAuthorizationStatusDenied -> PermissionStatus.DENIED_ALWAYS
            PHAuthorizationStatusRestricted -> PermissionStatus.DENIED
            PHAuthorizationStatusNotDetermined -> PermissionStatus.NOT_DETERMINED
            else -> PermissionStatus.DENIED
        }
    }

    // =========================================================================
    // LOCATION LOGIC
    // =========================================================================

    private suspend fun askLocationPermission(): PermissionStatus {
        val currentStatus = checkLocationStatus()
        if (currentStatus != PermissionStatus.NOT_DETERMINED) return currentStatus

        return suspendCancellableCoroutine { continuation ->
            // Pass the continuation to the delegate so it can resume when OS calls back
            locationDelegate.setContinuation(continuation)

            // Trigger the OS popup
            locationManager.requestWhenInUseAuthorization()
        }
    }

    private fun checkLocationStatus(): PermissionStatus {
        val status = locationManager.authorizationStatus
        return when (status) {
            kCLAuthorizationStatusAuthorizedAlways,
            kCLAuthorizationStatusAuthorizedWhenInUse -> PermissionStatus.GRANTED
            kCLAuthorizationStatusDenied -> PermissionStatus.DENIED_ALWAYS
            kCLAuthorizationStatusRestricted -> PermissionStatus.DENIED
            kCLAuthorizationStatusNotDetermined -> PermissionStatus.NOT_DETERMINED
            else -> PermissionStatus.DENIED
        }
    }

    // =========================================================================
    // NOTIFICATION LOGIC
    // =========================================================================

    private suspend fun askNotificationPermission(): PermissionStatus {
        return suspendCancellableCoroutine { continuation ->
            val center = UNUserNotificationCenter.currentNotificationCenter()
            
            // First check current settings
            center.getNotificationSettingsWithCompletionHandler { settings ->
                val currentStatus = when (settings?.authorizationStatus) {
                    UNAuthorizationStatusAuthorized,
                    UNAuthorizationStatusProvisional -> PermissionStatus.GRANTED
                    UNAuthorizationStatusDenied -> PermissionStatus.DENIED_ALWAYS
                    UNAuthorizationStatusNotDetermined -> null // Need to request
                    else -> PermissionStatus.DENIED
                }
                
                // If already determined, mark as checked and return
                if (currentStatus != null) {
                    // Mark as checked with the current status
                    if (currentStatus == PermissionStatus.DENIED_ALWAYS) {
                        preferences.setDeniedAlways(PermissionType.NOTIFICATIONS, true)
                    } else {
                        // Mark as checked but not denied (granted)
                        preferences.setDeniedAlways(PermissionType.NOTIFICATIONS, false)
                    }
                    continuation.resume(currentStatus)
                    return@getNotificationSettingsWithCompletionHandler
                }
                
                // Otherwise, request permission
                val options = UNAuthorizationOptionAlert or UNAuthorizationOptionSound or UNAuthorizationOptionBadge
                center.requestAuthorizationWithOptions(options) { granted, error ->
                    val status = if (granted) {
                        PermissionStatus.GRANTED
                    } else {
                        PermissionStatus.DENIED_ALWAYS
                    }
                    continuation.resume(status)
                }
            }
        }
    }

    private fun checkNotificationStatusSync(): Boolean {
       return false
    }
}

/**
 * Internal Delegate to handle CLLocationManager callbacks.
 * This class inherits from NSObject and implements the IOS Protocol.
 */
private class LocationPermissionDelegate : NSObject(), CLLocationManagerDelegateProtocol {

    private var continuation: Continuation<PermissionStatus>? = null

    fun setContinuation(continuation: Continuation<PermissionStatus>) {
        this.continuation = continuation
    }

    override fun locationManagerDidChangeAuthorization(manager: CLLocationManager) {
        val status = manager.authorizationStatus

        // If status is still NotDetermined, the user hasn't clicked "Allow/Deny" yet.
        if (status == kCLAuthorizationStatusNotDetermined) return

        val permissionStatus = when (status) {
            kCLAuthorizationStatusAuthorizedAlways,
            kCLAuthorizationStatusAuthorizedWhenInUse -> PermissionStatus.GRANTED
            kCLAuthorizationStatusDenied -> PermissionStatus.DENIED_ALWAYS
            kCLAuthorizationStatusRestricted -> PermissionStatus.DENIED
            else -> PermissionStatus.DENIED
        }

        // Resume the coroutine
        continuation?.resume(permissionStatus)
        continuation = null
    }
}