# Screenshot Detector Android Library

A lightweight Android library that detects when users take screenshots on their device and provides a callback with the screenshot URI.

## ⚠️ Important Requirements

**Your project MUST use `targetSdk 33` and above** to use this library. This is required for proper permission handling and MediaStore access.

## Features

- 🔍 **Automatic Screenshot Detection**: Monitors MediaStore for new screenshots
- 🔐 **Permission Handling**: Automatically requests required permissions
- 🎯 **Lifecycle Aware**: Properly manages resources based on Activity/Fragment lifecycle
- 🚀 **Easy Integration**: Simple API with minimal setup required
- 📱 **Android 7+ Support**: Works on Android API 24+ (Android 7.0)

## Installation

### Add JitPack repository

Add JitPack to your project's `build.gradle.kts` (project level):

```kotlin
allprojects {
    repositories {
        google()
        mavenCentral()
        maven { url = uri("https://jitpack.io") }
    }
}
```

Or if you're using the new `settings.gradle.kts` approach:

```kotlin
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
        maven { url = uri("https://jitpack.io") }
    }
}
```

### Add to your project

Add the library to your app's `build.gradle.kts`:

```kotlin
dependencies {
    implementation("com.github.AnasEsh:android_screenshot_detector:1.0.0")
}
```

### Required Configuration

**Important**: Your app must target Android API 33 or higher:

```kotlin
android {
    compileSdk = 34
    
    defaultConfig {
        targetSdk = 33  // Required!
        // ... other config
    }
}
```

## Usage

### 1. Implement ScreenshotsListener

Create a class that implements the `ScreenshotsListener` interface:

```kotlin
class MyActivity : ComponentActivity(), ScreenshotsListener {
    
    override fun onScreenshotAdded(uri: Uri) {
        // Handle screenshot detection
        Log.d("Screenshot", "Screenshot detected: $uri")
        
        // Example: Open the screenshot
        val intent = Intent(ACTION_VIEW, uri)
        startActivity(intent)
    }
}
```

### 2. Create and Configure ScreenshotsObserver

```kotlin
class MyActivity : ComponentActivity(), ScreenshotsListener {
    
    private val screenshotsObserver by lazy {
        ScreenshotsObserver(
            context = this,
            lifecycleOwner = this,
            screenshotsListener = this
        )
    }
    
    override fun onStart() {
        super.onStart()
        // Start observing with automatic permission handling
        screenshotsObserver.start(this)
    }
    
    override fun onStop() {
        super.onStop()
        // Important: Always stop the observer to prevent memory leaks
        screenshotsObserver.stop()
    }
}
```

### 3. Alternative: Manual Permission Handling

If you prefer to handle permissions manually:

```kotlin
class MyActivity : ComponentActivity(), ScreenshotsListener {
    
    private val screenshotsObserver by lazy {
        ScreenshotsObserver(
            context = this,
            lifecycleOwner = this,
            screenshotsListener = this
        )
    }
    
    override fun onStart() {
        super.onStart()
        // Check if permission is already granted
        if (hasRequiredPermission()) {
            screenshotsObserver.start()
        } else {
            // Request permission manually
            requestPermission()
        }
    }
    
    private fun hasRequiredPermission(): Boolean {
        return ContextCompat.checkSelfPermission(
            this,
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                Manifest.permission.READ_MEDIA_IMAGES
            } else {
                Manifest.permission.READ_EXTERNAL_STORAGE
            }
        ) == PackageManager.PERMISSION_GRANTED
    }
}
```

## API Reference

### ScreenshotsObserver

#### Constructor
```kotlin
ScreenshotsObserver(
    context: Context,
    lifecycleOwner: LifecycleOwner,
    screenshotsListener: ScreenshotsListener
)
```

#### Methods

##### `start()`
Starts observing for screenshots. Requires manual permission handling.

```kotlin
fun start()
```

##### `start(permissionCaller: ActivityResultCaller)`
Starts observing with automatic permission handling.

```kotlin
fun start(permissionCaller: ActivityResultCaller)
```

##### `stop()`
Stops observing for screenshots. **Must be called** to prevent memory leaks.

```kotlin
fun stop()
```

### ScreenshotsListener

#### `onScreenshotAdded(uri: Uri)`
Called when a new screenshot is detected.

```kotlin
fun onScreenshotAdded(uri: Uri)
```

## Permissions

The library automatically handles the required permissions:

- **Android 13+ (API 33+)**: `READ_MEDIA_IMAGES`
- **Android 12 and below**: `READ_EXTERNAL_STORAGE`

## How It Works

1. **MediaStore Monitoring**: The library registers a `ContentObserver` to monitor changes in the MediaStore
2. **Screenshot Detection**: When changes are detected, it queries for images in the Screenshots folder
3. **Permission Handling**: Automatically requests the appropriate permission based on Android version
4. **Lifecycle Management**: Properly starts/stops monitoring based on Activity/Fragment lifecycle
5. **Debounced Notifications**: Uses a 450ms delay to avoid duplicate notifications

## Best Practices

### 1. Always Stop the Observer
```kotlin
override fun onStop() {
    super.onStop()
    screenshotsObserver.stop() // Prevent memory leaks
}
```

### 2. Handle Permissions Gracefully
```kotlin
override fun onScreenshotAdded(uri: Uri) {
    if (hasRequiredPermission()) {
        // Process screenshot
    } else {
        // Handle case where permission was revoked
    }
}
```

### 3. Use Lifecycle-Aware Components
The observer is designed to work with `LifecycleOwner` (Activity/Fragment) for automatic lifecycle management.

## Troubleshooting

### Permission Denied
- Ensure your app targets API 33+
- Check that the required permission is declared in AndroidManifest.xml
- Verify permission is granted before calling `start()`

### No Screenshot Detection
- Make sure `start()` is called in `onStart()` or after permission is granted
- Verify the observer is not stopped prematurely
- Check that screenshots are being saved to the default Screenshots folder

### Memory Leaks
- Always call `stop()` in `onStop()` or when the component is destroyed
- Don't hold references to the observer longer than necessary

## Sample Project

Check the `app/` module for a complete working example that demonstrates:
- Basic screenshot detection
- Permission handling
- Opening detected screenshots

## License

This library is available under the MIT License.

## Contributing

Contributions are welcome! Please feel free to submit a Pull Request.

---

**Note**: This library only detects screenshots taken using the device's built-in screenshot functionality. It cannot detect screenshots taken by third-party apps or screen recording.