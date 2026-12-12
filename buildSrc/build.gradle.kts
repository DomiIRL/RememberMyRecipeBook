plugins {
    `kotlin-dsl`
}

repositories {
    // Google's mirror of Maven Central, asked before Central: Central answers 429 to CI runners and Gradle then
    // fails instead of trying the next repository
    maven("https://maven-central.storage-download.googleapis.com/maven2/") { name = "MavenCentralMirror" }
    mavenCentral()
    gradlePluginPortal()
}

dependencies {
    implementation("me.modmuss50:mod-publish-plugin:2.2.1")
}
