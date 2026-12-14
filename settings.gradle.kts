rootProject.name = "swift-java-app-shapes"

pluginManagement {
    repositories {
        gradlePluginPortal()
        google()
        mavenCentral()
    }
}

dependencyResolutionManagement {
    repositories {
        google()
        mavenCentral()
        // swiftkit-core, the Java runtime of jextract's bindings: swift-java's main branch publishes
        // snapshots here; no release is on Maven Central yet.
        maven("https://central.sonatype.com/repository/maven-snapshots/") {
            mavenContent { snapshotsOnly() }
        }
    }
}

// The Kotlin tests, run on the JVM against a host build of the Swift package.
include("jvm")

// The same tests, run on an Android device or emulator against the package cross-compiled for Android.
include("android")
