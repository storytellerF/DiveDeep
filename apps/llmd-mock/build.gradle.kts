plugins {
    alias(libs.plugins.androidApplication)
}

android {
    namespace = "com.storytellerf.llmd"
    compileSdk {
        version = release(libs.versions.android.compileSdk.get().toInt()) {
            minorApiLevel = libs.versions.android.compileSdkMinor.get().toInt()
        }
    }

    defaultConfig {
        applicationId = "com.storytellerf.llmd"
        minSdk = libs.versions.android.minSdk.get().toInt()
        targetSdk = libs.versions.android.targetSdk.get().toInt()
        versionCode = 1
        versionName = "divedeep-mock"
    }

    buildFeatures { aidl = true }
    sourceSets["main"].aidl.directories.add("../../androidApp/src/main/aidl")
}

androidComponents {
    beforeVariants(selector().withBuildType("release")) { it.enable = false }
}

dependencies {
    implementation(libs.kotlinx.coroutinesAndroid)
}

// Aggregate Gradle tasks must never replace or remove the real provider.
tasks.configureEach {
    if (name.startsWith("install") || name.startsWith("uninstall")) enabled = false
}
