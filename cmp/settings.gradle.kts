pluginManagement {
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        // -PfromRepo: app mẫu lấy thư viện từ repo file vừa publish, giống cách app chính dùng.
        if (providers.gradleProperty("fromRepo").isPresent) {
            maven {
                url = uri("build/maven")
                content { includeGroup("com.khangtm.pokepoke") }
            }
        }
        google()
        mavenCentral()
    }
}

rootProject.name = "pokepoke-cmp"
include(":rewards", ":sample")
