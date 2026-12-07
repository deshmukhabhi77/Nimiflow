// https://developer.android.com/build#settings-file
pluginManagement {
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
    // Resolve Android Gradle plugins from their implementation module in Google Maven,
    // without relying on availability of individual plugin marker artifacts.
    resolutionStrategy {
        eachPlugin {
            if (requested.id.id in setOf(
                    "com.android.application",
                    "com.android.lint",
                    "com.android.kotlin.multiplatform.library"
                )) {
                val agpVersion = requireNotNull(requested.version)
                useModule("com.android.tools.build:gradle:$agpVersion")
            }
        }
    }
}

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
        mavenLocal()
        maven("https://jitpack.io")
    }
}

rootProject.name = "CloudStream"
include(":app", ":shared", ":library", ":docs", ":desktopApp")
