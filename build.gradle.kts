plugins {
    alias(libs.plugins.android.library) apply false
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.kotlin.compose) apply false
    alias(libs.plugins.google.services) apply false
}

extra["compileSdkVersion"] = 37
extra["minSdkVersion"] = 21
extra["targetSdkVersion"] = 37
extra["appVersionName"] = "45.1.0"

subprojects {
    repositories {
        mavenLocal()
        google()
        mavenCentral()
    }

    group = "com.braze"
    version = "45.1.0"
}
