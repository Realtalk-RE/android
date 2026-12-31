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

val coetSharedMapLibrarySource = file("../../../../Libraries/COETMap/android/coetmap")
include(":coetmap")
project(":coetmap").projectDir = coetSharedMapLibrarySource
