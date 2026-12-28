import org.jetbrains.kotlin.gradle.plugin.mpp.apple.XCFramework

plugins {
    alias(libs.plugins.kotlin.multiplatform)
    alias(libs.plugins.android.kmp.library)
    alias(libs.plugins.compose.multiplatform)
    alias(libs.plugins.kotlin.compose)
    `maven-publish`
}

group = "com.khangtm.pokepoke"
version = "0.5.0"

// Nhãn trên trang ghi đúng version đang build: sinh hằng số từ [version].
val versionSource = tasks.register("generateVersionSource") {
    val libraryVersion = version.toString()
    val output = layout.buildDirectory.dir("generated/version/kotlin")
    inputs.property("version", libraryVersion)
    outputs.dir(output)
    doLast {
        val file = output.get().file("com/khangtm/pokepoke/rewards/LibraryVersion.kt").asFile
        file.parentFile.mkdirs()
        file.writeText(
            "package com.khangtm.pokepoke.rewards\n\ninternal const val LIBRARY_VERSION = \"$libraryVersion\"\n",
        )
    }
}

kotlin {
    android {
        namespace = "com.khangtm.pokepoke.rewards"
        compileSdk {
            version = release(libs.versions.compileSdk.get().toInt()) {
                minorApiLevel = libs.versions.compileSdkMinor.get().toInt()
            }
        }
        minSdk = libs.versions.minSdk.get().toInt()
        // Compose runtime ghi log qua android.util.Log; test trên máy thì bỏ qua.
        withHostTest { isReturnDefaultValues = true }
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
        commonMain {
            kotlin.srcDir(versionSource)
        }
        commonMain.dependencies {
            implementation(libs.compose.runtime)
            implementation(libs.compose.foundation)
            implementation(libs.compose.ui)
            implementation(libs.compose.material3)
            implementation(libs.coil.compose)
            implementation(libs.coroutines.core)
            implementation(libs.compose.runtime.retain)
            implementation(libs.lifecycle.runtime.compose)
            implementation(libs.serialization.json)
        }
        commonTest.dependencies {
            implementation(libs.kotlin.test)
            implementation(libs.coroutines.test)
        }
        androidMain.dependencies {
            implementation(libs.coil.network.okhttp)
            implementation(libs.androidx.activity.compose)
        }
        // Test giao diện chạy trên simulator; test trên máy thì không vẽ được.
        iosTest.dependencies {
            implementation(libs.compose.ui.test)
        }
        iosMain.dependencies {
            implementation(libs.coil.network.ktor3)
            implementation(libs.ktor.client.darwin)
        }
    }
}

// Chọn simulator cho test iOS (vd. -PiosTestDevice="iPhone 17") khi không muốn dùng máy mặc định.
providers.gradleProperty("iosTestDevice").orNull?.let { name ->
    tasks.withType<org.jetbrains.kotlin.gradle.targets.native.tasks.KotlinNativeSimulatorTest>().configureEach {
        device.set(name)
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
