package com.eodbytes.lib.permission

enum class PermissionType {
    CAMERA,
    GALLERY, // Read External Storage / Read Media Images
    STORAGE, // Write External Storage (Android specific mostly)
    LOCATION, // Fine/Coarse Location
    MICROPHONE,
    NOTIFICATIONS
}
