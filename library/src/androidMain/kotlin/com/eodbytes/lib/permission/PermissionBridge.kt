package com.eodbytes.lib.permission

import kotlinx.coroutines.CancellableContinuation
import kotlin.coroutines.resume

internal object PermissionBridge {
    private var activeContinuation: CancellableContinuation<PermissionStatus>? = null

    fun register(continuation: CancellableContinuation<PermissionStatus>) {
        this.activeContinuation = continuation
    }

    fun onResult(status: PermissionStatus) {
        activeContinuation?.resume(status)
        activeContinuation = null
    }
}