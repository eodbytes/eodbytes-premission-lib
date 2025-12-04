# Permission Library - Kotlin Multiplatform

> **⚠️ Note:** Web platform (JS) is not fully supported yet. The library compiles for JS targets but permission APIs are stubbed and will return `NOT_DETERMINED` status.

A Kotlin Multiplatform library for handling runtime permissions across Android and iOS platforms. This library provides a unified API to request and check permissions for Camera, Microphone, Gallery, Storage, Location, and Notifications.

## Supported Platforms

- ✅ **Android** (API 21+) - Full support with Android 13+ granular storage permissions
- ✅ **iOS** (iOS 13+) - Full support with NSUserDefaults persistence
- ⚠️ **Web (JS)** - Limited support (stub implementation)

## Features

- 🎯 Unified API for Android and iOS
- 📸 Camera permission
- 🎤 Microphone permission
- 🖼️ Gallery/Photos permission
- 💾 Storage permission (Android 13+ granular media permissions)
- 📍 Location permission
- 🔔 Notification permission
- 💡 Persistent "Denied Always" state using DataStore (Android) and NSUserDefaults (iOS)
- 🔄 Direct app settings navigation

## Supported Permissions

| Permission Type | Android | iOS |
|----------------|---------|-----|
| Camera | ✅ | ✅ |
| Microphone | ✅ | ✅ |
| Gallery | ✅ | ✅ |
| Storage | ✅ (READ_MEDIA_*) | ✅ |
| Location | ✅ | ✅ |
| Notifications | ✅ | ✅ |

## Installation

### 1. Publish to Maven Local

From the project root:

```bash
./gradlew :library:publishToMavenLocal
```

### 2. Add Dependency

Add `mavenLocal()` to your repositories in `settings.gradle.kts`:

```kotlin
dependencyResolutionManagement {
    repositories {
        mavenLocal()
        google()
        mavenCentral()
    }
}
```

Add the dependency to your common source set in `build.gradle.kts`:

```kotlin
kotlin {
    sourceSets {
        commonMain.dependencies {
            implementation("com.eodbytes.lib:permission:1.0.0")
        }
    }
}
```

## Usage

### Android

#### 1. Initialize Permission Controller

```kotlin
import com.eodbytes.lib.permission.PermissionControllerFactory
import com.eodbytes.lib.permission.PermissionType
import com.eodbytes.lib.permission.PermissionStatus

class MainActivity : ComponentActivity() {
    private val permissionController = PermissionControllerFactory.createPermissionController()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        setContent {
            PermissionScreen()
        }
    }
}
```

#### 2. Request Permission

```kotlin
@Composable
fun PermissionScreen() {
    val permissionController = remember { PermissionControllerFactory.createPermissionController() }
    val coroutineScope = rememberCoroutineScope()
    var permissionStatus by remember { mutableStateOf<PermissionStatus?>(null) }
    
    Column(modifier = Modifier.padding(16.dp)) {
        Button(onClick = {
            coroutineScope.launch {
                permissionStatus = permissionController.providePermission(PermissionType.CAMERA)
            }
        }) {
            Text("Request Camera Permission")
        }
        
        Text("Status: ${permissionStatus?.name ?: "Not requested"}")
    }
}
```

#### 3. Check Permission Status

```kotlin
val isGranted = permissionController.isPermissionGranted(PermissionType.CAMERA)
if (isGranted) {
    // Use camera
} else {
    // Show rationale or request permission
}
```

#### 4. Handle Denied Always State

```kotlin
coroutineScope.launch {
    val status = permissionController.providePermission(PermissionType.CAMERA)
    when (status) {
        PermissionStatus.GRANTED -> {
            // Permission granted, proceed
        }
        PermissionStatus.DENIED_ALWAYS -> {
            // User selected "Don't ask again"
            // Show dialog to open settings
            permissionController.openAppSettings()
        }
        PermissionStatus.DENIED -> {
            // Permission denied but can ask again
        }
        PermissionStatus.NOT_DETERMINED -> {
            // Permission not yet requested
        }
    }
}
```

#### 5. Android 13+ Storage Permissions

On Android 13+, storage permissions are granular:

```kotlin
// Request specific media type
val status = permissionController.providePermission(PermissionType.STORAGE)

// The library handles:
// - READ_MEDIA_IMAGES
// - READ_MEDIA_VIDEO
// - READ_MEDIA_AUDIO
// Automatically based on Android version
```

### iOS

#### 1. Update Info.plist

Add permission usage descriptions to your `Info.plist`:

```xml
<key>NSCameraUsageDescription</key>
<string>We need camera access to take photos</string>

<key>NSMicrophoneUsageDescription</key>
<string>We need microphone access to record audio</string>

<key>NSPhotoLibraryUsageDescription</key>
<string>We need photo library access to select images</string>

<key>NSLocationWhenInUseUsageDescription</key>
<string>We need location access to show nearby places</string>

<key>NSUserNotificationsUsageDescription</key>
<string>We need notification access to send you updates</string>
```

#### 2. Initialize in SwiftUI

```swift
import SwiftUI
import ComposeApp

@main
struct iOSApp: App {
    var body: some Scene {
        WindowGroup {
            ContentView()
        }
    }
}

struct ContentView: View {
    var body: some View {
        ComposeView()
    }
}

struct ComposeView: UIViewControllerRepresentable {
    func makeUIViewController(context: Context) -> UIViewController {
        MainViewControllerKt.MainViewController()
    }
    
    func updateUIViewController(_ uiViewController: UIViewController, context: Context) {}
}
```

#### 3. Request Permission in Kotlin

```kotlin
// In your shared Kotlin code
import com.eodbytes.lib.permission.PermissionControllerFactory
import com.eodbytes.lib.permission.PermissionType

@Composable
fun PermissionScreen() {
    val permissionController = remember { PermissionControllerFactory.createPermissionController() }
    val coroutineScope = rememberCoroutineScope()
    var status by remember { mutableStateOf<PermissionStatus?>(null) }
    
    Column(modifier = Modifier.padding(16.dp)) {
        Button(onClick = {
            coroutineScope.launch {
                status = permissionController.providePermission(PermissionType.NOTIFICATIONS)
            }
        }) {
            Text("Request Notification Permission")
        }
        
        if (status == PermissionStatus.DENIED_ALWAYS) {
            Button(onClick = {
                permissionController.openAppSettings()
            }) {
                Text("Open Settings")
            }
        }
    }
}
```

#### 4. iOS-Specific Behavior

- **Notifications**: Uses `UNUserNotificationCenter` for permission requests
- **Persistence**: Uses `NSUserDefaults` to store "Denied Always" state
- **Location**: Uses `CLLocationManager` for when-in-use authorization
- **Photos**: Uses `PHPhotoLibrary` for photo library access

## API Reference

### PermissionController

```kotlin
interface PermissionController {
    suspend fun providePermission(permission: PermissionType): PermissionStatus
    fun isPermissionGranted(permission: PermissionType): Boolean
    fun openAppSettings()
}
```

### PermissionType

```kotlin
enum class PermissionType {
    CAMERA,
    MICROPHONE,
    GALLERY,
    STORAGE,
    LOCATION,
    NOTIFICATIONS
}
```

### PermissionStatus

```kotlin
enum class PermissionStatus {
    GRANTED,           // Permission is granted
    DENIED,            // Permission denied, can ask again
    DENIED_ALWAYS,     // Permission denied permanently
    NOT_DETERMINED     // Permission not yet requested
}
```

## Sample App

The `Samples/Sample` directory contains a complete sample application demonstrating all permission types with a test UI.

### Running the Sample

#### Android
```bash
cd Samples/Sample
./gradlew :composeApp:installDebug
```

#### iOS
1. Open `Samples/Sample/iosApp/iosApp.xcodeproj` in Xcode
2. Select a simulator or device
3. Run (Cmd + R)

## Platform-Specific Notes

### Android
- **Minimum SDK**: API 21 (Android 5.0)
- **Target SDK**: API 35
- **Android 13+**: Automatically uses granular media permissions (READ_MEDIA_IMAGES, READ_MEDIA_VIDEO, READ_MEDIA_AUDIO)
- **Persistence**: Uses DataStore Preferences to store "Denied Always" state
- **Activity**: Uses `PermissionProxyActivity` to handle permission requests

### iOS
- **Minimum iOS**: 13.0
- **Frameworks**: AVFoundation, Photos, CoreLocation, UserNotifications
- **Persistence**: Uses NSUserDefaults to store "Denied Always" state
- **Async Checks**: Notification permission requires async check due to iOS limitations

### Web (JS)
- ⚠️ **Limited Support**: Currently provides stub implementations
- All permissions return `NOT_DETERMINED` status
- `isPermissionGranted()` returns `false`
- `openAppSettings()` logs a message to console

## License

This library is provided as-is for demonstration purposes.

## Contributing

Contributions are welcome! Please feel free to submit issues or pull requests.
