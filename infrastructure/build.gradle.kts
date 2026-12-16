plugins {
    kotlin("jvm")
    id("org.jetbrains.compose")
    id("org.jetbrains.kotlin.plugin.compose")
    id("org.jetbrains.kotlin.plugin.serialization")
    id("com.google.devtools.ksp")
    id("org.jetbrains.kotlinx.kover")
}

group = "jp.toastkid.yobidashi4"
version = "1.0.0"

dependencies {
    implementation(project(path = ":domain"))
    implementation(project(path = ":presentation"))

    implementation(compose.desktop.currentOs)

    implementation(libraries.kotlinSerialization)

    implementation(libraries.jcef)

    implementation(libraries.koin)
    implementation(libraries.koinAnnotations)
    ksp(libraries.koinKspCompiler)

    implementation(libraries.okio)
    implementation(libraries.jsoup)
    implementation(libraries.slf4j)
    implementation(libraries.reload4j)

    implementation(libraries.zxing)

    implementation("org.apache.lucene:lucene-core:${libraries.versions.lucene.get()}")
    implementation("org.apache.lucene:lucene-queryparser:${libraries.versions.lucene.get()}") {
        exclude("org.apache.lucene", "lucene-sandbox")
    }

    implementation("org.tribuo:tribuo-clustering-kmeans:4.3.1")
    implementation("org.tribuo:tribuo-data:4.3.1")

    testImplementation("com.squareup.okio:okio-fakefilesystem:3.9.0")
}

ksp {
    arg("KOIN_DEFAULT_MODULE","false")
}

// KSP - To use generated sources
sourceSets.main {
    java.srcDirs("build/generated/ksp/main/kotlin")
}