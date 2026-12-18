plugins {
    id("com.android.application")
}

android {
    namespace = "de.dshtablet"
    compileSdk = 35

    defaultConfig {
        applicationId = "de.dshtablet"
        minSdk = 26
        targetSdk = 35
        versionCode = 1
        versionName = "1.0"
    }
    buildTypes {
        release {
            isMinifyEnabled = false
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

dependencies {
    // Bewusst keine weiteren Abhängigkeiten: reine Android-API, keine AppCompat nötig.
}
