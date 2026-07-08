plugins {
    id("com.android.application")
}

android {
    namespace = "org.fieldcompass.app"
    compileSdk = 35
    buildToolsVersion = "35.0.0"

    defaultConfig {
        applicationId = "org.fieldcompass.app"
        minSdk = 26
        targetSdk = 35
        versionCode = 508
        versionName = "0.5-alpha.8-dev"
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}
