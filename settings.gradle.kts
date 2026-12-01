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
        google()
        mavenCentral()
    }
}

rootProject.name = "realtalk-android"
include(":app")
include(":design")

// COET's shared map library (~/COET/Libraries/COETMap), built from source with the app.
include(":coetmap")
project(":coetmap").projectDir = file("../../../../Libraries/COETMap/android/coetmap")
