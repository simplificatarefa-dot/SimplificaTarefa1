plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

android {
    namespace = "br.com.simplificatarefa"
    compileSdk = 35

    defaultConfig {
        applicationId = "br.com.simplificatarefa"
        minSdk = 23
        targetSdk = 35
        versionCode = 1
        versionName = "1.0"
    }
}
