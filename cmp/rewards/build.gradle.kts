import org.jetbrains.kotlin.gradle.plugin.mpp.apple.XCFramework

plugins {
    alias(libs.plugins.kotlin.multiplatform)
    alias(libs.plugins.android.kmp.library)
    alias(libs.plugins.compose.multiplatform)
    alias(libs.plugins.kotlin.compose)
    `maven-publish`
}

group = "com.khangtm.pokepoke"
version = "0.1.0"

kotlin {
    android {
        namespace = "com.khangtm.pokepoke.rewards"
        compileSdk {
            version = release(libs.versions.compileSdk.get().toInt()) {
                minorApiLevel = libs.versions.compileSdkMinor.get().toInt()
            }
        }
        minSdk = libs.versions.minSdk.get().toInt()
        withHostTest {}
    }

    val xcframework = XCFramework("PokePokeRewards")
    iosSimulatorArm64 {
        binaries.framework {
            baseName = "PokePokeRewards"
            isStatic = false
            binaryOption("bundleId", "com.khangtm.pokepoke.rewards")
            xcframework.add(this)
        }
    }

    sourceSets {
        commonMain.dependencies {
            implementation(libs.compose.runtime)
            implementation(libs.compose.foundation)
            implementation(libs.compose.ui)
            implementation(libs.compose.material3)
            implementation(libs.coil.compose)
            implementation(libs.coroutines.core)
        }
        commonTest.dependencies {
            implementation(libs.kotlin.test)
            implementation(libs.coroutines.test)
        }
        androidMain.dependencies {
            implementation(libs.coil.network.okhttp)
        }
        iosMain.dependencies {
            implementation(libs.coil.network.ktor3)
            implementation(libs.ktor.client.darwin)
        }
    }
}

publishing {
    repositories {
        maven {
            name = "dir"
            url = uri(rootProject.layout.buildDirectory.dir("maven"))
        }
    }
}
