package com.eodbytes.lib.permission

import platform.Foundation.NSUserDefaults

/**
 * iOS preferences manager using NSUserDefaults
 */
internal class IosPermissionPreferences {
    
    private val userDefaults = NSUserDefaults.standardUserDefaults
    
    private fun key(type: PermissionType) = "permission_denied_${type.name}"
    
    fun setDeniedAlways(type: PermissionType, denied: Boolean) {
        userDefaults.setBool(denied, forKey = key(type))
        userDefaults.synchronize()
    }
    
    fun isDeniedAlways(type: PermissionType): Boolean {
        return userDefaults.boolForKey(key(type))
    }
    
    fun clear(type: PermissionType) {
        userDefaults.removeObjectForKey(key(type))
        userDefaults.synchronize()
    }
}
