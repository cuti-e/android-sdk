# CutiE Android SDK

In-app feedback for Android apps. Jetpack Compose UI with conversation inbox, feedback forms, and real-time messaging.

## Installation

Add JitPack repository to your `settings.gradle.kts`:

```kotlin
dependencyResolutionManagement {
    repositories {
        google()
        mavenCentral()
        maven { url = uri("https://jitpack.io") }
    }
}
```

Add the dependency to your app's `build.gradle.kts`:

```kotlin
dependencies {
    implementation("com.github.cuti-e:android-sdk:1.0.0")
}
```

## Quick Start

### 1. Initialize the SDK

In your `Application` class:

```kotlin
class MyApp : Application() {
    override fun onCreate() {
        super.onCreate()
        CutiE.getInstance(this).configure(appId = "your_app_id")
    }
}
```

### 2. Show the Feedback Inbox

```kotlin
import com.cutie.sdk.views.CutiEInboxView

@Composable
fun SettingsScreen() {
    var showInbox by remember { mutableStateOf(false) }

    Button(onClick = { showInbox = true }) {
        Text("Give Feedback")
    }

    if (showInbox) {
        CutiEInboxView(
            onDismiss = { showInbox = false },
            onConversationSelected = { conversation ->
                // Navigate to conversation detail
            }
        )
    }
}
```

### 3. Available Views

| View | Description |
|------|-------------|
| `CutiEInboxView` | Conversation list with status badges |
| `CutiEFeedbackView` | New feedback submission form |
| `CutiEConversationView` | Conversation detail with messaging |

## Requirements

- Android API 24+ (Android 7.0)
- Jetpack Compose
- Kotlin 1.9+

## License

Copyright 2025 Invotek AS. All rights reserved.
