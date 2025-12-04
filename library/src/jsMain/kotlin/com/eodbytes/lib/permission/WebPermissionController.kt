package com.eodbytes.lib.permission

/**
 * Web platform permission controller.
 * Note: Web platform is not fully supported yet.
 * Most permissions will return NOT_DETERMINED status.
 */
class WebPermissionController : PermissionController {

    override suspend fun providePermission(permission: PermissionType): PermissionStatus {
        // Web platform is not supported yet
        return PermissionStatus.NOT_DETERMINED
    }

    override fun isPermissionGranted(permission: PermissionType): Boolean {
        // Web platform is not supported yet
        return false
    }

    override fun openAppSettings() {
        // Web platform does not support opening app settings
        println("Web platform: Opening app settings is not supported")
    }
}
