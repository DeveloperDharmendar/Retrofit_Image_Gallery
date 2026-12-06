# Retrofit Image Gallery

A modern Android application built with **Jetpack Compose**, **Retrofit**, **Kotlin Coroutines / StateFlow**, and **Coil**. It demonstrates fetching remote image data from the [Lorem Picsum API](https://picsum.photos/) and rendering an image gallery with loading, success, and error states.

This project also serves as a comprehensive reference comparing the **traditional/legacy Retrofit JSON converter (Gson)** with the **modern Kotlinx Serialization converter (`kotlinx.serialization`)**, detailing setup, code differences, performance characteristics, and migration steps.

---

## Table of Contents

- [Screenshots](#screenshots)
- [Features](#features)
- [Architecture & Tech Stack](#architecture--tech-stack)
- [JSON Converters: Legacy Gson vs Modern Kotlinx Serialization](#json-converters-legacy-gson-vs-modern-kotlinx-serialization)
  - [1. Legacy Approach: Retrofit with Gson Converter](#1-legacy-approach-retrofit-with-gson-converter)
  - [2. Modern Approach: Retrofit with Kotlinx Serialization](#2-modern-approach-retrofit-with-kotlinx-serialization)
  - [Side-by-Side Comparison](#side-by-side-comparison)
  - [Why Migrate to Kotlinx Serialization?](#why-migrate-to-kotlinx-serialization)
  - [Migration Guide (Step-by-Step)](#migration-guide-step-by-step)
- [Project Structure](#project-structure)
- [API Reference](#api-reference)
- [Prerequisites & Getting Started](#prerequisites--getting-started)

---

## Screenshots

<p align="center">
  <img src="screenshots/Queue.png" alt="Retrofit Image Gallery Screenshot" width="320" />
</p>

---

## Features

- **Modern Declarative UI**: Crafted entirely with **Jetpack Compose** and **Material 3**.
- **State-Driven UI**: Unidirectional data flow using `UiState` (`Idle`, `Loading`, `Success`, `Error`) with `StateFlow`.
- **Asynchronous Image Loading**: Powered by **Coil Compose** with crossfade effects and placeholder/error fallbacks.
- **Robust Error Handling**: Friendly error display with a retry/refresh mechanism.
- **RESTful API Integration**: Network calls handled via **Retrofit 2/3** and Kotlin Coroutines.

---

## Architecture & Tech Stack

The application follows the recommended Android **MVVM (Model-View-ViewModel)** architectural pattern:

- **UI Layer**: Jetpack Compose (`ImageListScreen`, `MainActivity`)
- **Presentation Layer**: `ImageViewModel` exposing `StateFlow<UiState>`
- **Data Layer**:
  - `ImageRepository`: Abstraction over the network data source
  - `RetrofitInstance`: Singleton Retrofit client configuration
  - `ApiService`: Retrofit interface defining API endpoints
  - `ImageModel`: Data model representing image items

---

## JSON Converters: Legacy Gson vs Modern Kotlinx Serialization

In Android development with Kotlin, JSON parsing has transitioned from Java-centric reflection libraries to Kotlin-first, compile-time serialization.

### 1. Legacy Approach: Retrofit with Gson Converter

[Google Gson](https://github.com/google/gson) has long been the default JSON parsing library for Java and early Android development.

#### A. Gradle Configuration (`app/build.gradle.kts`)
```kotlin
dependencies {
    // Core Retrofit
    implementation("com.squareup.retrofit2:retrofit:3.0.0")

    // Legacy Gson Converter
    implementation("com.squareup.retrofit2:converter-gson:3.0.0")
    // (Optional direct Gson dependency if needed)
    // implementation("com.google.code.gson:gson:2.11.0")
}
```

#### B. Data Model (`ImageModel.kt`)
Uses `@SerializedName` from `com.google.code.gson.annotations`:
```kotlin
package com.dharmendar.retrofitimagegallery

import com.google.gson.annotations.SerializedName

data class ImageModel(
    val id: String,
    val author: String,
    val width: Int,
    val height: Int,
    val url: String,
    @SerializedName("download_url") 
    val downloadUrl: String
)
```

#### C. Retrofit Instance Setup (`RetrofitInstance.kt`)
```kotlin
package com.dharmendar.retrofitimagegallery

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object RetrofitInstance {
    private const val BASE_URL = "https://picsum.photos/"

    val api: ApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ApiService::class.java)
    }
}
```

#### Downsides of Gson in Kotlin:
- **Null-Safety Violation**: Gson uses Java reflection (`UnsafeAllocator`) to instantiate classes without invoking Kotlin constructors. If a non-nullable field (e.g. `val author: String`) is missing or `null` in JSON, Gson silently sets it to `null`, causing unexpected `NullPointerException` crashes later at runtime.
- **Default Parameter Ignored**: Default parameter values defined in Kotlin data classes (e.g., `val isFavorite: Boolean = false`) are ignored during deserialization if the key is missing from JSON.
- **Reflection Overhead**: Heavy runtime reflection impacts performance and requires ProGuard/R8 keep rules to avoid obfuscation issues.

---

### 2. Modern Approach: Retrofit with Kotlinx Serialization

[Kotlinx Serialization](https://github.com/Kotlin/kotlinx.serialization) is JetBrains' official, compiler-driven serialization framework designed specifically for Kotlin and Kotlin Multiplatform.

#### A. Gradle Configuration (`app/build.gradle.kts`)
Enable the compiler plugin and add the converter dependencies:
```kotlin
plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)

    // Kotlinx Serialization Gradle Plugin
    kotlin("plugin.serialization") version "2.4.21"
}

dependencies {
    // Core Retrofit
    implementation("com.squareup.retrofit2:retrofit:3.0.0")

    // Official Kotlinx Serialization Retrofit Converter
    implementation("com.squareup.retrofit2:converter-kotlinx-serialization:3.0.0")
    implementation("org.jetbrains.kotlinx:kotlinx-serialization-json:1.13.0")
}
```

#### B. Data Model (`ImageModel.kt`)
Annotate class with `@Serializable` and fields with `@SerialName`:
```kotlin
package com.dharmendar.retrofitimagegallery

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class ImageModel(
    val id: String,
    val author: String,
    val width: Int,
    val height: Int,
    val url: String,
    @SerialName("download_url") 
    val downloadUrl: String
)
```

#### C. Retrofit Instance Setup (`RetrofitInstance.kt`)
```kotlin
package com.dharmendar.retrofitimagegallery

import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory

object RetrofitInstance {
    private const val BASE_URL = "https://picsum.photos/"

    // Configure JSON parser behavior
    private val json = Json {
        ignoreUnknownKeys = true  // Prevents crash if API returns extra fields
    }

    val api: ApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
            .build()
            .create(ApiService::class.java)
    }
}
```

---

### Side-by-Side Comparison

| Feature / Aspect | Gson Converter (`converter-gson`) | Kotlinx Serialization (`converter-kotlinx-serialization`) |
| :--- | :--- | :--- |
| **Mechanism** | Runtime Java Reflection (`Unsafe`) | Compile-time bytecode generation (Plugin) |
| **Kotlin Null Safety** | ❌ Can inject `null` into non-null types | ✅ Strictly enforces non-null types at parse time |
| **Default Parameter Values** | ❌ Ignored if key is missing in JSON | ✅ Fully respected and preserved |
| **Class Annotation** | None required (optional `@SerializedName`) | Required `@Serializable` |
| **Field Mapping Annotation** | `@SerializedName("key")` | `@SerialName("key")` |
| **Retrofit Factory** | `GsonConverterFactory.create()` | `json.asConverterFactory(mediaType)` |
| **Performance** | Slower (reflection overhead) | Fast & lightweight (direct method calls) |
| **R8 / ProGuard** | Needs keep rules for reflected model classes | Minimal rules (classes generated at compile time) |
| **Kotlin Multiplatform (KMP)** | ❌ JVM / Android only | ✅ Supported across Android, iOS, Desktop, Web |
| **Unknown Keys Handling** | Ignored by default | Configurable (`ignoreUnknownKeys = true`) |

---

### Why Migrate to Kotlinx Serialization?

1. **Safety First**: Guarantees that Kotlin's type system is not violated. No hidden `null` references sneaking into your app.
2. **Speed & Efficiency**: No reflective inspection of fields at runtime; parsers are generated during compilation.
3. **Future-Proof**: First-class citizen in the Kotlin ecosystem with cross-platform support (KMP).
4. **Official Retrofit Support**: Starting in Retrofit `2.10.0+` (and `3.0.0+`), Square provides first-party `converter-kotlinx-serialization`.

---

### Migration Guide (Step-by-Step)

#### Prerequisites & Compatibility Checks
Before beginning the migration, ensure your build configuration meets these prerequisites:

- **Kotlin Version**: Minimum **Kotlin 2.3.5+** (tested up to **Kotlin 2.4.21**).
  - The Kotlin Serialization compiler plugin (`kotlin("plugin.serialization")`) **must match** your project's Kotlin compiler version. Mismatched versions will produce `Incompatible Kotlin compiler plugin` or `Plugin not found` build errors.
- **Compile SDK (Minor API Level 37.2)**:
  - If your project or dependencies target **Android 17 Minor API Level 2 (API 37.2)**, AGP 9.x+ requires using the expanded `compileSdk` release syntax with `minorApiLevel`:
    ```kotlin
    android {
        compileSdk {
            version = release(37) {
                minorApiLevel = 2 // Targets Android API 37.2
            }
        }

        defaultConfig {
            minSdk = 24
            targetSdk = 37 // Remains the major API integer
        }
    }
    ```
  - *Note*: Ensure the corresponding **Android SDK Platform 37.2** package is installed in your Android Studio SDK Manager.

---

#### Step-by-Step Migration

To switch an existing project from Gson to Kotlinx Serialization:

1. **Add the Serialization Plugin**:
   In `app/build.gradle.kts`:
   ```kotlin
   plugins {
       kotlin("plugin.serialization") version "<kotlin-version>"
   }
   ```
2. **Update Dependencies**:
   Remove or comment out:
   ```kotlin
   // implementation("com.squareup.retrofit2:converter-gson:3.0.0")
   ```
   Add:
   ```kotlin
   implementation("com.squareup.retrofit2:converter-kotlinx-serialization:3.0.0")
   implementation("org.jetbrains.kotlinx:kotlinx-serialization-json:1.13.0")
   ```
3. **Update Model Annotations**:
   - Replace `@SerializedName("key")` with `@SerialName("key")`.
   - Add `@Serializable` to each data model class.
4. **Update Retrofit Builder**:
   - Replace `GsonConverterFactory.create()` with:
     ```kotlin
     val json = Json { ignoreUnknownKeys = true }
     addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
     ```

---

## Project Structure

```
RetrofitImageGallery/
├── app/
│   ├── src/
│   │   └── main/
│   │       ├── java/com/dharmendar/retrofitimagegallery/
│   │       │   ├── ApiService.kt            # Retrofit API definitions
│   │       │   ├── ImageListScreen.kt       # Jetpack Compose UI with Loading/Error/Success states
│   │       │   ├── ImageModelItem.kt        # Data model with @Serializable & @SerialName
│   │       │   ├── ImageRepository.kt       # Data repository querying ApiService
│   │       │   ├── ImageViewModel.kt        # ViewModel managing UiState and coroutine execution
│   │       │   ├── MainActivity.kt          # Host Activity with Edge-to-Edge and Compose theme
│   │       │   ├── RetrofitInstance.kt      # Retrofit singleton with Kotlinx Serialization
│   │       │   ├── UiState.kt               # Sealed interface representing UI screen states
│   │       │   └── ui/theme/                # Material 3 colors, typography, and theme definitions
│   │       ├── AndroidManifest.xml          # Internet permission & Application manifest
│   │       └── res/                         # App icons, strings, colors, and XML assets
│   └── build.gradle.kts                     # App module build script (plugins & dependencies)
├── screenshots/
│   └── Queue.png                            # App UI screenshot
├── gradle/
│   └── libs.versions.toml                   # Version catalog
├── README.md                                # Project documentation
└── settings.gradle.kts                      # Gradle settings & repositories
```

---

## API Reference

This app consumes the [Lorem Picsum](https://picsum.photos/) free REST API:

- **Endpoint**: `GET https://picsum.photos/v2/list`
- **Sample Response**:
  ```json
  [
    {
      "id": "0",
      "author": "Alejandro Escamilla",
      "width": 5000,
      "height": 3333,
      "url": "https://unsplash.com/photos/yC-YdelHvfQ",
      "download_url": "https://picsum.photos/id/0/5000/3333"
    }
  ]
  ```

---

## Prerequisites & Getting Started

1. **Android Studio**: Android Studio Ladybug | 2024.2.1 or newer (compatible with AGP 9.x and Android minor API levels).
2. **JDK**: Java 11 or higher.
3. **Kotlin**: Minimum **Kotlin 2.3.5+** (project configured with Kotlin `2.4.21` and matching `plugin.serialization`).
4. **Android SDK & API Levels**:
   - `compileSdk`: **37.2** (`release(37) { minorApiLevel = 2 }`)
   - `targetSdk`: **37**
   - `minSdk`: **24**
   - *Ensure Android SDK Platform 37 with Minor API Level 2 is installed via SDK Manager (`Tools > SDK Manager`).*

### Build and Run

1. Clone or open the project directory in Android Studio.
2. Ensure you have an active Internet connection (required for Gradle sync and fetching images from Lorem Picsum).
3. Sync Gradle projects (`File` -> `Sync Project with Gradle Files`).
4. Select a connected physical device or emulator running Android 7.0 (API 24) or higher.
5. Click **Run** (`Shift + F10`).
