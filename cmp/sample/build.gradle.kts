plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
}

android {
    namespace = "com.khangtm.pokepoke.rewards.sample"
    compileSdk {
        version = release(libs.versions.compileSdk.get().toInt()) {
            minorApiLevel = libs.versions.compileSdkMinor.get().toInt()
        }
    }
    defaultConfig {
        applicationId = "com.khangtm.pokepoke.rewards.sample"
        minSdk = libs.versions.minSdk.get().toInt()
        targetSdk = libs.versions.targetSdk.get().toInt()
        versionCode = 1
        versionName = "1.0"
    }
}

dependencies {
    if (providers.gradleProperty("fromRepo").isPresent) {
        implementation("com.khangtm.pokepoke:rewards:0.1.0")
    } else {
        implementation(project(":rewards"))
    }
    implementation(libs.androidx.activity.compose)
    implementation(libs.compose.material3)
    implementation(libs.coroutines.core)
}
