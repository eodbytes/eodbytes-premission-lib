package com.eodbytes.lib.permission

enum class PermissionStatus {
    /** Permission is granted and usable. */
    GRANTED,

    /**
     * Permission is denied.
     * On Android: The user clicked "Deny" (but not "Don't ask again").
     * On iOS: The user clicked "Don't Allow".
     */
    DENIED,

    /**
     * Permission is permanently denied.
     * On Android: User clicked "Don't ask again" or system policy.
     * On iOS: System settings prevent access.
     * Use this status to show a "Go to Settings" button in your UI.
     */
    DENIED_ALWAYS,

    /**
     * The state is unknown (rare, but good for initialization).
     */
    NOT_DETERMINED
}