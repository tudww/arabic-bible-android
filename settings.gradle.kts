// الكتاب المقدس بالعربي — Arabic Bible (Van Dyke 1865)
// Open-source Android app — Kotlin + Jetpack Compose, offline-first.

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
rootProject.name = "ArabicBible"
include(":app")
