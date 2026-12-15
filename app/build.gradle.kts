plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

val phantomVersionName = providers.gradleProperty("appVersionName").orElse("0.1.0").get()
val phantomVersionCode = providers.gradleProperty("appVersionCode").orElse("1").get().toInt()

android {
    namespace = "com.phantom.app"
    compileSdk = 35
    defaultConfig {
        applicationId = "com.phantom.app"
        minSdk = 26
        targetSdk = 35
        versionCode = phantomVersionCode
        versionName = phantomVersionName
    }
    buildTypes {
        debug { }
        release {
            // Temporary test signing. Replace with a private release keystore before public distribution.
            signingConfig = signingConfigs.getByName("debug")
            isMinifyEnabled = false
        }
    }
    buildFeatures { buildConfig = true }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions { jvmTarget = "17" }
}
