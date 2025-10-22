plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose") version "2.0.0" // ✅ Add this line
}


android {
    namespace = "com.example.moodmusicapp"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.example.moodmusicapp"
        minSdk = 26
        targetSdk = 35
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildFeatures {
        compose = true
    }

    composeOptions {
        kotlinCompilerExtensionVersion = "2.0.0"
    }


    kotlinOptions {
        jvmTarget = "1.8"
    }
}

dependencies {
    // Core + Compose
    implementation("androidx.core:core-ktx:1.16.0")
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.9.1")
    implementation("androidx.activity:activity-compose:1.10.1")

    // Compose UI & Material 3 (latest stable)
    implementation("androidx.compose.ui:ui:1.6.3")
    implementation("androidx.compose.material3:material3:1.2.1") // ✅ Keep just this
    implementation("androidx.compose.ui:ui-tooling-preview:1.6.3")

    // Material Icons from Material 2 (compatible with Material 3)
    implementation("androidx.compose.material:material-icons-extended:1.6.0") // ✅ Correct icon package

    // Navigation, Coroutines, Images
    implementation("androidx.navigation:navigation-compose:2.7.7")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.7.3")
    implementation("io.coil-kt:coil-compose:2.5.0")

    // Debug
    debugImplementation("androidx.compose.ui:ui-tooling:1.6.3")
    debugImplementation("androidx.compose.ui:ui-test-manifest:1.6.3")
}

