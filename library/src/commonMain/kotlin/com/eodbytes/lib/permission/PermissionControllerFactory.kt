package com.eodbytes.lib.permission

expect class PermissionControllerFactory {
    // The specific constructors will be defined in 'actual' classes.
    // e.g. Android: constructor(context: Context)
    // e.g. iOS: constructor()

    /**
     * Creates and returns the controller implementation.
     */
    fun createPermissionController(): PermissionController
}