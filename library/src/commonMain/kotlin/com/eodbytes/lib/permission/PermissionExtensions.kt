package com.eodbytes.lib.permission


/**
 * A helper to simplify logic:
 * if (controller.request(CAMERA).isGranted()) { ... }
 */
fun PermissionStatus.isGranted(): Boolean {
    return this == PermissionStatus.GRANTED
}

fun PermissionStatus.isPermanentlyDenied(): Boolean {
    return this == PermissionStatus.DENIED_ALWAYS
}