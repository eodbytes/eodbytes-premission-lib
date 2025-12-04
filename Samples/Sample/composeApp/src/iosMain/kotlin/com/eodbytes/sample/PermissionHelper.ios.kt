package com.eodbytes.sample

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import com.eodbytes.lib.permission.PermissionController
import com.eodbytes.lib.permission.PermissionControllerFactory

@Composable
actual fun createPermissionController(): PermissionController {
    return remember {
        val factory = PermissionControllerFactory()
        factory.createPermissionController()
    }
}
