plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
    id("com.google.devtools.ksp")
}

android {
    namespace = "com.sih26231.narcverify"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.sih26231.narcverify"
        minSdk = 26
        targetSdk = 35
        versionCode = 1
        versionName = "1.0.0-sih"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"

        // Room schema export for migration verification
        ksp {
            arg("room.schemaLocation", "$projectDir/schemas")
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
        debug {
            isMinifyEnabled = false
            applicationIdSuffix = ".debug"
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_21
        targetCompatibility = JavaVersion.VERSION_21
    }

    kotlinOptions {
        jvmTarget = "21"
    }

    buildFeatures {
        compose = true
        buildConfig = true
    }
}

dependencies {
    // ──────────────────────────────────────────────
    // Jetpack Compose (BOM-managed versions)
    // ──────────────────────────────────────────────
    val composeBom = platform("androidx.compose:compose-bom:2024.06.00")
    implementation(composeBom)
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-graphics")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.compose.foundation:foundation")
    implementation("androidx.compose.material:material-icons-extended")
    implementation("androidx.activity:activity-compose:1.9.1")
    debugImplementation("androidx.compose.ui:ui-tooling")
    debugImplementation("androidx.compose.ui:ui-test-manifest")

    // ──────────────────────────────────────────────
    // Navigation Compose
    // ──────────────────────────────────────────────
    implementation("androidx.navigation:navigation-compose:2.7.7")

    // ──────────────────────────────────────────────
    // Lifecycle & ViewModel
    // ──────────────────────────────────────────────
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.8.4")
    implementation("androidx.lifecycle:lifecycle-runtime-compose:2.8.4")
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.8.4")

    // ──────────────────────────────────────────────
    // CameraX 1.4+ (Camera2 interop, lifecycle-aware)
    // ──────────────────────────────────────────────
    val cameraVersion = "1.4.0"
    implementation("androidx.camera:camera-core:$cameraVersion")
    implementation("androidx.camera:camera-camera2:$cameraVersion")
    implementation("androidx.camera:camera-lifecycle:$cameraVersion")
    implementation("androidx.camera:camera-view:$cameraVersion")

    // ──────────────────────────────────────────────
    // Room (SQLCipher-backed encrypted local DB)
    // ──────────────────────────────────────────────
    val roomVersion = "2.6.1"
    implementation("androidx.room:room-runtime:$roomVersion")
    implementation("androidx.room:room-ktx:$roomVersion")
    ksp("androidx.room:room-compiler:$roomVersion")

    // SQLCipher AES-256 encryption for Room
    implementation("net.zetetic:android-database-sqlcipher:4.5.4")
    implementation("androidx.sqlite:sqlite-ktx:2.4.0")

    // ──────────────────────────────────────────────
    // OpenCV Android SDK 4.10.0
    // Import as a module: File -> New -> Import Module -> select OpenCV 'sdk' dir
    // Then uncomment the line below:
    // ──────────────────────────────────────────────
    // implementation(project(":opencv"))

    // ──────────────────────────────────────────────
    // Security & Biometric
    // ──────────────────────────────────────────────
    implementation("androidx.security:security-crypto:1.1.0-alpha06")
    implementation("androidx.biometric:biometric:1.2.0-alpha05")

    // ──────────────────────────────────────────────
    // QR Code Generation (ZXing core - no UI dependency)
    // ──────────────────────────────────────────────
    implementation("com.google.zxing:core:3.5.3")

    // ──────────────────────────────────────────────
    // Core & Coroutines
    // ──────────────────────────────────────────────
    implementation("androidx.core:core-ktx:1.13.1")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.8.1")

    // ──────────────────────────────────────────────
    // Location Services (GPS coordinates for seizure records)
    // ──────────────────────────────────────────────
    implementation("com.google.android.gms:play-services-location:21.3.0")
}
