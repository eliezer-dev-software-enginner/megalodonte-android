plugins {
    id("com.android.library")
    id("maven-publish")
}

val jitpackBuild = System.getenv("JITPACK") == "true"
group = if (jitpackBuild) "${System.getenv("GROUP")}.${System.getenv("ARTIFACT")}" else "megalodonte"
version = if (jitpackBuild) System.getenv("VERSION") else "1.0.0-beta"
android {
    namespace = "megalodonte.android.bridge"
    compileSdk = 35
    defaultConfig { minSdk = 25 }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    publishing { singleVariant("release") { withSourcesJar() } }
}
dependencies {
    api(project(":megalodonte-base-android"))
    implementation("com.google.android.material:material:1.14.0")
    implementation("androidx.swiperefreshlayout:swiperefreshlayout:1.1.0")
}

afterEvaluate {
    publishing {
        publications {
            create<MavenPublication>("release") {
                from(components["release"])
                artifactId = "megalodonte-bridge-android"
            }
        }
    }
}
