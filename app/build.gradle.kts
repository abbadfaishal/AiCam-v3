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
        versionCode = 6
        versionName = "4.3"
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

dependencies {
    implementation("androidx.webkit:webkit:1.12.1")
}
