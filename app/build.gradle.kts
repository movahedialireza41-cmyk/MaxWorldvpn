plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
}

android {
    namespace = "com.maxworld.app"
    compileSdk = 34

    defaultConfig {
        applicationId = "com.maxworld.app"
        minSdk = 26
        targetSdk = 34
        versionCode = 18
        versionName = "1.5.0"

        // The Xray core and the tunnel library are built for these two ABIs only.
        ndk {
            abiFilters.addAll(listOf("arm64-v8a", "armeabi-v7a"))
        }
    }

    // The release key comes from environment variables; nothing secret lives in the repo.
    // Without them the build still works, signed with the standard debug key.
    val mwStore = System.getenv("MW_KEYSTORE_FILE")
    signingConfigs {
        if (!mwStore.isNullOrBlank() && file(mwStore).exists()) {
            create("mw") {
                storeFile = file(mwStore)
                storePassword = System.getenv("MW_STORE_PASSWORD")
                keyAlias = System.getenv("MW_KEY_ALIAS")
                keyPassword = System.getenv("MW_KEY_PASSWORD")
            }
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            signingConfig = signingConfigs.findByName("mw") ?: signingConfigs.getByName("debug")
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
    }

    lint {
        abortOnError = false
        checkReleaseBuilds = false
    }
}

dependencies {
    // Built from source by the GitHub workflow (see BUILD_WORKFLOW.yml) and copied here.
    implementation(files("libs/libv2ray.aar"))
    implementation("com.journeyapps:zxing-android-embedded:4.3.0")

    implementation(platform("androidx.compose:compose-bom:2024.09.03"))
    implementation("androidx.core:core-ktx:1.13.1")
    implementation("androidx.activity:activity-compose:1.9.2")
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-graphics")
    implementation("androidx.compose.foundation:foundation")
    implementation("androidx.compose.animation:animation")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.material:material-icons-core")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.8.1")
}
