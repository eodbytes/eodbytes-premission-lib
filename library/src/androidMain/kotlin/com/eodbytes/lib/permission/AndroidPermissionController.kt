package com.eodbytes.lib.permission

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.core.content.ContextCompat
import kotlinx.coroutines.suspendCancellableCoroutine

internal class AndroidPermissionController(
    private val context: Context
) : PermissionController {

    private val preferences = PermissionPreferences(context)

    override suspend fun providePermission(permission: PermissionType): PermissionStatus {
        // Check if permission was previously denied always from DataStore
        if (preferences.isDeniedAlways(permission)) {
            return PermissionStatus.DENIED_ALWAYS
        }

        // For Android 13+ storage permissions, we need to handle multiple permissions
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && 
            (permission == PermissionType.GALLERY || permission == PermissionType.STORAGE)) {
            return handleAndroid13StoragePermission(permission)
        }

        val androidPermission = permission.toAndroidString()

        // 1. Check if already granted
        if (isPermissionGranted(permission)) {
            return PermissionStatus.GRANTED
        }

        // 2. Launch Proxy Activity
        return suspendCancellableCoroutine { continuation ->
            PermissionBridge.register(continuation)

            val intent = Intent(context, PermissionProxyActivity::class.java).apply {
                putExtra(PermissionProxyActivity.KEY_PERMISSION, androidPermission)
                putExtra(PermissionProxyActivity.KEY_PERMISSION_TYPE, permission)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        }
    }

    private suspend fun handleAndroid13StoragePermission(permission: PermissionType): PermissionStatus {
        // Check if permission was previously denied always from DataStore
        if (preferences.isDeniedAlways(permission)) {
            return PermissionStatus.DENIED_ALWAYS
        }

        // For Android 13+, we request all media permissions together
        val permissions = getAndroid13StoragePermissions(permission)
        
        // Check if all are already granted
        val allGranted = permissions.all { perm ->
            ContextCompat.checkSelfPermission(context, perm) == PackageManager.PERMISSION_GRANTED
        }
        
        if (allGranted) {
            return PermissionStatus.GRANTED
        }

        // Request all permissions
        return suspendCancellableCoroutine { continuation ->
            PermissionBridge.register(continuation)

            val intent = Intent(context, PermissionProxyActivity::class.java).apply {
                putExtra(PermissionProxyActivity.KEY_PERMISSIONS_ARRAY, permissions.toTypedArray())
                putExtra(PermissionProxyActivity.KEY_PERMISSION_TYPE, permission)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        }
    }

    override fun isPermissionGranted(permission: PermissionType): Boolean {
        // For Android 13+ storage permissions, check all media permissions
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && 
            (permission == PermissionType.GALLERY || permission == PermissionType.STORAGE)) {
            val permissions = getAndroid13StoragePermissions(permission)
            return permissions.any { perm ->
                ContextCompat.checkSelfPermission(context, perm) == PackageManager.PERMISSION_GRANTED
            }
        }

        return ContextCompat.checkSelfPermission(
            context,
            permission.toAndroidString()
        ) == PackageManager.PERMISSION_GRANTED
    }

    override fun openAppSettings() {
        val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
            data = Uri.fromParts("package", context.packageName, null)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
    }

    private fun getAndroid13StoragePermissions(permission: PermissionType): List<String> {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            when (permission) {
                PermissionType.GALLERY -> listOf(
                    android.Manifest.permission.READ_MEDIA_IMAGES,
                    android.Manifest.permission.READ_MEDIA_VIDEO
                )
                PermissionType.STORAGE -> listOf(
                    android.Manifest.permission.READ_MEDIA_IMAGES,
                    android.Manifest.permission.READ_MEDIA_VIDEO,
                    android.Manifest.permission.READ_MEDIA_AUDIO
                )
                else -> emptyList()
            }
        } else {
            emptyList()
        }
    }

    private fun PermissionType.toAndroidString(): String {
        return when (this) {
            PermissionType.CAMERA -> android.Manifest.permission.CAMERA
            PermissionType.GALLERY -> {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    // For Android 13+, this will be handled by getAndroid13StoragePermissions
                    android.Manifest.permission.READ_MEDIA_IMAGES
                } else {
                    android.Manifest.permission.READ_EXTERNAL_STORAGE
                }
            }
            PermissionType.STORAGE -> {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    // For Android 13+, this will be handled by getAndroid13StoragePermissions
                    android.Manifest.permission.READ_MEDIA_IMAGES
                } else {
                    android.Manifest.permission.WRITE_EXTERNAL_STORAGE
                }
            }
            PermissionType.LOCATION -> android.Manifest.permission.ACCESS_FINE_LOCATION
            PermissionType.MICROPHONE -> android.Manifest.permission.RECORD_AUDIO
            PermissionType.NOTIFICATIONS -> if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                android.Manifest.permission.POST_NOTIFICATIONS
            } else {
                TODO("VERSION.SDK_INT < TIRAMISU")
            }
        }
    }


}