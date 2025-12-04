package com.eodbytes.lib.permission

interface PermissionController {
    /**
     * Suspends the coroutine until the user makes a choice.
     * Returns the final status (Granted/Denied).
     */
    suspend fun providePermission(permission: PermissionType): PermissionStatus

    /**
     * Synchronous check. Does not suspend.
     * Returns true if permission is already granted.
     */
    fun isPermissionGranted(permission: PermissionType): Boolean

    /**
     * Opens the specific App Settings screen for the device.
     * Useful when status is DENIED_ALWAYS.
     */
    fun openAppSettings()
}