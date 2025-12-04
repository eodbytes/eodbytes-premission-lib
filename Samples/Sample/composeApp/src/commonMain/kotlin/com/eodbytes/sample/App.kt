package com.eodbytes.sample

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import org.jetbrains.compose.ui.tooling.preview.Preview
import com.eodbytes.lib.permission.*
import kotlinx.coroutines.launch

@Composable
@Preview
fun App() {
    MaterialTheme {
        Column(
            modifier = Modifier
                .background(MaterialTheme.colorScheme.background)
                .fillMaxSize()
                .safeContentPadding()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = "Permission Library Test",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onBackground,
                fontWeight = FontWeight.Bold
            )
            
            AllPermissionTest()
            
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
fun AllPermissionTest() {
    val scope = rememberCoroutineScope()
    
    // Create permission controller using the factory
    val permissionController = createPermissionController()
    
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Camera Permission
        PermissionTestCard(
            permissionType = PermissionType.CAMERA,
            permissionName = "Camera",
            permissionController = permissionController,
            scope = scope
        )
        
        // Microphone Permission
        PermissionTestCard(
            permissionType = PermissionType.MICROPHONE,
            permissionName = "Microphone",
            permissionController = permissionController,
            scope = scope
        )
        
        // Gallery Permission
        PermissionTestCard(
            permissionType = PermissionType.GALLERY,
            permissionName = "Gallery (Read Media)",
            permissionController = permissionController,
            scope = scope
        )
        
        // Storage Permission
        PermissionTestCard(
            permissionType = PermissionType.STORAGE,
            permissionName = "Storage (All Media)",
            permissionController = permissionController,
            scope = scope
        )
        
        // Location Permission
        PermissionTestCard(
            permissionType = PermissionType.LOCATION,
            permissionName = "Location",
            permissionController = permissionController,
            scope = scope
        )
        
        // Notification Permission
        PermissionTestCard(
            permissionType = PermissionType.NOTIFICATIONS,
            permissionName = "Notifications",
            permissionController = permissionController,
            scope = scope
        )
        
        // Open Settings Button
        HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
        
        Button(
            onClick = {
                permissionController.openAppSettings()
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Open App Settings")
        }
    }
}

@Composable
fun PermissionTestCard(
    permissionType: PermissionType,
    permissionName: String,
    permissionController: PermissionController,
    scope: kotlinx.coroutines.CoroutineScope
) {
    var permissionStatus by remember { mutableStateOf<PermissionStatus?>(null) }
    var isGranted by remember { mutableStateOf(false) }
    
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Permission Title
            Text(
                text = permissionName,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            
            // Buttons Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Check Button
                Button(
                    onClick = {
                        isGranted = permissionController.isPermissionGranted(permissionType)
                    },
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Check")
                }
                
                // Request Button
                Button(
                    onClick = {
                        scope.launch {
                            try {
                                permissionStatus = permissionController.providePermission(permissionType)
                                isGranted = permissionController.isPermissionGranted(permissionType)
                            } finally {
                            }
                        }
                    },

                    modifier = Modifier.weight(1f)
                ) {
                    Text( "Request")
                }
            }
            
            // Status Text
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Status:",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                
                Text(
                    text = permissionStatus?.name ?: "Not checked",
                    style = MaterialTheme.typography.bodyMedium,
                    color = when (permissionStatus) {
                        PermissionStatus.GRANTED -> MaterialTheme.colorScheme.primary
                        PermissionStatus.DENIED, PermissionStatus.DENIED_ALWAYS -> MaterialTheme.colorScheme.error
                        else -> MaterialTheme.colorScheme.onSurfaceVariant
                    }
                )
            }
            
            // Granted Status
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Granted:",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                
                Text(
                    text = if (isGranted) "YES" else "NO",
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Bold,
                    color = if (isGranted) MaterialTheme.colorScheme.primary 
                           else MaterialTheme.colorScheme.error
                )
            }
        }
    }
}