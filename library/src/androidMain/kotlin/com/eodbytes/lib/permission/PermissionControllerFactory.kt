package com.eodbytes.lib.permission

import android.content.Context

actual class PermissionControllerFactory(
    private val context: Context
) {
    actual fun createPermissionController(): PermissionController {
        // Use applicationContext to prevent memory leaks if an Activity is passed
        return AndroidPermissionController(context.applicationContext)
    }
}