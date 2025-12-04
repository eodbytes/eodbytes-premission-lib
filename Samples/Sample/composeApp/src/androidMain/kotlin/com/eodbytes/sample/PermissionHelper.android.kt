package com.eodbytes.sample

import android.app.Activity
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import com.eodbytes.lib.permission.PermissionController
import com.eodbytes.lib.permission.PermissionControllerFactory

private lateinit var controller: PermissionController

@Composable
actual fun createPermissionController(): PermissionController {
    val context = LocalContext.current
    val activity = context as? Activity 
        ?: throw IllegalStateException("Context must be an Activity")
    
    if (!::controller.isInitialized) {
        val factory = PermissionControllerFactory(activity)
        controller = factory.createPermissionController()
    }
    
    return controller
}
