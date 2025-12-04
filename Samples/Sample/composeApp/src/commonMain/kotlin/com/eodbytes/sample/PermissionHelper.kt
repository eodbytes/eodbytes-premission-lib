package com.eodbytes.sample

import androidx.compose.runtime.Composable
import com.eodbytes.lib.permission.PermissionController

@Composable
expect fun createPermissionController(): PermissionController
