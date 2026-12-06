val jitpackBuild = System.getenv("JITPACK") == "true"

pluginManagement { repositories { google(); mavenCentral(); gradlePluginPortal() } }
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
        if (jitpackBuild) maven { url = uri("https://jitpack.io") }
    }
}
rootProject.name = "megalodonte-android"
include(":megalodonte-base-android", ":megalodonte-bridge-android", ":app")
project(":megalodonte-base-android").projectDir = file("base-android")
project(":megalodonte-bridge-android").projectDir = file("android-bridge")

// Local development builds against the sibling library sources. JitPack
// consumes the published artifacts so the generated POM pins stable versions.
if (!jitpackBuild) {
    includeBuild("../libraries/megalodonte-core")
    includeBuild("../libraries/megalodonte-theme")
}
