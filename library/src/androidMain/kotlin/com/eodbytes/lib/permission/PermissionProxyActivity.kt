package com.eodbytes.lib.permission

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch

class PermissionProxyActivity : ComponentActivity() {
    private var permissionState: Boolean = false
    private lateinit var preferences: PermissionPreferences

    private val singlePermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        val permissionString = intent.getStringExtra(KEY_PERMISSION) ?: ""
        val permissionType = intent.getSerializableExtra(KEY_PERMISSION_TYPE) as? PermissionType

        val status = if (isGranted) {
            PermissionStatus.GRANTED
        } else {
            // Check if "Don't ask again" was checked
            if (permissionState && !ActivityCompat.shouldShowRequestPermissionRationale(this, permissionString)) {
                // Save DeniedAlways state to DataStore
                if (permissionType != null) {
                    lifecycleScope.launch {
                        preferences.setDeniedAlways(permissionType, true)
                    }
                }
                PermissionStatus.DENIED_ALWAYS
            }
            else {
                PermissionStatus.DENIED
            }
        }

        PermissionBridge.onResult(status)
        finish()
    }

    private val multiplePermissionsLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val permissionType = intent.getSerializableExtra(KEY_PERMISSION_TYPE) as? PermissionType
        
        // Check if any permission is granted
        val anyGranted = permissions.values.any { it }
        
        val status = if (anyGranted) {
            // If at least one permission is granted, consider it granted
            PermissionStatus.GRANTED
        } else {
            // Check if all permissions show rationale (user can be asked again)
            val allShowRationale = permissions.keys.all { permission ->
                ActivityCompat.shouldShowRequestPermissionRationale(this, permission)
            }
            
            if (allShowRationale) {
                PermissionStatus.DENIED
            } else {
                // Save DeniedAlways state to DataStore
                if (permissionType != null) {
                    lifecycleScope.launch {
                        preferences.setDeniedAlways(permissionType, true)
                    }
                }
                PermissionStatus.DENIED_ALWAYS
            }
        }

        PermissionBridge.onResult(status)
        finish()

    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        overridePendingTransition(0, 0)

        // Initialize preferences
        preferences = PermissionPreferences(applicationContext)

        // Check if we're requesting multiple permissions (Android 13+ storage)
        val permissionsArray = intent.getStringArrayExtra(KEY_PERMISSIONS_ARRAY)
        if (permissionsArray != null && permissionsArray.isNotEmpty()) {
            multiplePermissionsLauncher.launch(permissionsArray)
            return
        }

        // Single permission request
        val permission = intent.getStringExtra(KEY_PERMISSION)
        if (permission == null) {
            finish()
            return
        }
        permissionState = ActivityCompat.shouldShowRequestPermissionRationale(this, permission)
        singlePermissionLauncher.launch(permission)
    }

    companion object {
        const val KEY_PERMISSION = "KEY_PERMISSION"
        const val KEY_PERMISSION_TYPE = "KEY_PERMISSION_TYPE"
        const val KEY_PERMISSIONS_ARRAY = "KEY_PERMISSIONS_ARRAY"
    }

    override fun finish() {
        super.finish()
        overridePendingTransition(0, 0)
    }

    override fun onBackPressed() {
        super.onBackPressed()

    }
}