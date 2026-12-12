import java.io.File

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
}

android {
    namespace = "com.waveplay.music"
    compileSdk = 34

    defaultConfig {
        applicationId = "com.waveplay.music"
        minSdk = 26
        targetSdk = 34
        versionCode = 21
        versionName = "4.7.3"

        vectorDrawables {
            useSupportLibrary = true
        }
    }

    signingConfigs {
        create("moontune") {
            val ksPath = System.getenv("KEYSTORE_PATH")
            if (!ksPath.isNullOrBlank()) {
                val ksFile = File(ksPath)
                if (ksFile.exists()) {
                    storeFile = ksFile
                    storePassword = System.getenv("KEYSTORE_PASSWORD") ?: ""
                    keyAlias = System.getenv("KEY_ALIAS") ?: "moontune"
                    keyPassword = System.getenv("KEY_PASSWORD") ?: ""
                }
            }
        }
    }

    buildTypes {
        val ksPathEnv = System.getenv("KEYSTORE_PATH")
        val hasSecretKeystore = !ksPathEnv.isNullOrBlank() && File(ksPathEnv).exists()
        println(">>> MoonTune Signing: hasSecretKeystore=$hasSecretKeystore, path=$ksPathEnv")

        debug {
            if (hasSecretKeystore) {
                signingConfig = signingConfigs.getByName("moontune")
            }
        }
        release {
            isMinifyEnabled = false
            if (hasSecretKeystore) {
                signingConfig = signingConfigs.getByName("moontune")
            }
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlinOptions {
        jvmTarget = "17"
    }

    buildFeatures {
        compose = true
        buildConfig = true
    }

    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
    }
}

dependencies {
    implementation("androidx.core:core-ktx:1.13.1")
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.8.6")
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.8.6")
    implementation("androidx.activity:activity-compose:1.9.2")

    // Jetpack Compose
    implementation(platform("androidx.compose:compose-bom:2024.09.02"))
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-graphics")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.material:material-icons-extended")

    // Media3 (ExoPlayer + Background MediaSession + Lockscreen Controls)
    implementation("androidx.media3:media3-exoplayer:1.4.1")
    implementation("androidx.media3:media3-session:1.4.1")
    implementation("androidx.media3:media3-common:1.4.1")
    implementation("com.google.guava:guava:33.2.1-android")

    // Image loading for album art
    implementation("io.coil-kt:coil-compose:2.7.0")
}
