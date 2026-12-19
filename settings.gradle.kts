// https://developer.android.com/build#settings-file
pluginManagement {
    repositories {
        google()
        // Select one trusted Maven Central endpoint per attempt, including plugin markers
        // and transitive Central dependencies. An HTTP 429 can abort Gradle before a later
        // repository is tried, so the CI wrapper rotates endpoints between bounded retries.
        // Local builds retain conventional Maven Central unless explicitly configured.
        when (System.getenv("NIMIFLOW_CENTRAL_MIRROR")) {
            "google" -> maven("https://maven-central.storage-download.googleapis.com/maven2/") {
                name = "GoogleMavenCentralMirror"
            }
            "repo1" -> maven("https://repo1.maven.org/maven2/") {
                name = "SonatypeMavenCentralRepo1"
            }
            else -> mavenCentral()
        }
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
        // Select one trusted Maven Central endpoint per attempt, including plugin markers
        // and transitive Central dependencies. An HTTP 429 can abort Gradle before a later
        // repository is tried, so the CI wrapper rotates endpoints between bounded retries.
        // Local builds retain conventional Maven Central unless explicitly configured.
        when (System.getenv("NIMIFLOW_CENTRAL_MIRROR")) {
            "google" -> maven("https://maven-central.storage-download.googleapis.com/maven2/") {
                name = "GoogleMavenCentralMirror"
            }
            "repo1" -> maven("https://repo1.maven.org/maven2/") {
                name = "SonatypeMavenCentralRepo1"
            }
            else -> mavenCentral()
        }
        mavenLocal()
        maven("https://jitpack.io")
    }
}

rootProject.name = "CloudStream"
include(":app", ":shared", ":library", ":docs", ":desktopApp")
