// https://developer.android.com/build#settings-file
pluginManagement {
    repositories {
        google()
        // Use Google's documented Maven Central mirror only for the pinned BuildKonfig
        // group. Other dependencies keep their original repository configuration.
        // This is optional for local builds; the release CI preflight selects the endpoint.
        if (System.getenv("NIMIFLOW_BUILDKONFIG_MIRROR") == "google") {
            maven("https://maven-central.storage-download.googleapis.com/maven2/") {
                name = "GoogleCentralBuildKonfig"
                content { includeGroup("com.codingfeline.buildkonfig") }
            }
        } else if (System.getenv("NIMIFLOW_BUILDKONFIG_MIRROR") == "repo1") {
            maven("https://repo1.maven.org/maven2/") {
                name = "CanonicalCentralBuildKonfig"
                content { includeGroup("com.codingfeline.buildkonfig") }
            }
        }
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
        // Use Google's documented Maven Central mirror only for the pinned BuildKonfig
        // group. Other dependencies keep their original repository configuration.
        // This is optional for local builds; the release CI preflight selects the endpoint.
        if (System.getenv("NIMIFLOW_BUILDKONFIG_MIRROR") == "google") {
            maven("https://maven-central.storage-download.googleapis.com/maven2/") {
                name = "GoogleCentralBuildKonfig"
                content { includeGroup("com.codingfeline.buildkonfig") }
            }
        } else if (System.getenv("NIMIFLOW_BUILDKONFIG_MIRROR") == "repo1") {
            maven("https://repo1.maven.org/maven2/") {
                name = "CanonicalCentralBuildKonfig"
                content { includeGroup("com.codingfeline.buildkonfig") }
            }
        }
        mavenCentral()
        mavenLocal()
        maven("https://jitpack.io")
    }
}

rootProject.name = "CloudStream"
include(":app", ":shared", ":library", ":docs", ":desktopApp")
