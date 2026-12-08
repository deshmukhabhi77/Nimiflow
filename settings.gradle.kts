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
            } else if (requested.id.id == "com.codingfeline.buildkonfig") {
                // Resolve the pinned implementation directly; skip the redundant marker request.
                val buildKonfigVersion = requireNotNull(requested.version)
                useModule("com.codingfeline.buildkonfig:buildkonfig-gradle-plugin:$buildKonfigVersion")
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
