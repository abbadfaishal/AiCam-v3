plugins {
    id("com.android.application")
}

android {
    namespace = "id.aicamera.android"
    compileSdk = 35

    defaultConfig {
        applicationId = "id.aicamera.android"
        minSdk = 23
        targetSdk = 35
        versionCode = 1
        versionName = "1.0"
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

dependencies {
    implementation("androidx.webkit:webkit:1.12.1")
}
