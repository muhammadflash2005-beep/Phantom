plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

val phantomVersionName = providers.gradleProperty("appVersionName").orElse("0.1.0").get()
val phantomVersionCode = providers.gradleProperty("appVersionCode").orElse("1").get().toInt()
val releaseStoreFile = System.getenv("PHANTOM_KEYSTORE_FILE")
val releaseStorePassword = System.getenv("PHANTOM_KEYSTORE_PASSWORD")
val releaseKeyAlias = System.getenv("PHANTOM_KEY_ALIAS")
val releaseKeyPassword = System.getenv("PHANTOM_KEY_PASSWORD")
val hasReleaseSigning = listOf(
    releaseStoreFile, releaseStorePassword, releaseKeyAlias, releaseKeyPassword
).all { !it.isNullOrBlank() }

android {
    namespace = "com.phantom.app"
    compileSdk = 35
    defaultConfig {
        applicationId = "com.phantom.app"
        minSdk = 29
        targetSdk = 35
        versionCode = phantomVersionCode
        versionName = phantomVersionName
    }
    signingConfigs {
        if (hasReleaseSigning) {
            create("phantomRelease") {
                storeFile = file(releaseStoreFile!!)
                storePassword = releaseStorePassword
                keyAlias = releaseKeyAlias
                keyPassword = releaseKeyPassword
            }
        }
    }
    buildTypes {
        debug { }
        release {
            // CI enforces permanent signing for tagged releases. Debug signing is for test builds only.
            signingConfig = signingConfigs.findByName("phantomRelease")
                ?: signingConfigs.getByName("debug")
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
