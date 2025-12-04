package com.eodbytes.lib.permission

actual class PermissionControllerFactory {
    actual fun createPermissionController(): PermissionController {
        return WebPermissionController()
    }
}
