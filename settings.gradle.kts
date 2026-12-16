
rootProject.name = "Yobidashi4"

pluginManagement {
    repositories {
        mavenCentral()
        gradlePluginPortal()
        maven("https://maven.pkg.jetbrains.space/public/p/compose/dev")
    }
}

dependencyResolutionManagement {
    versionCatalogs {
        create("libraries") {
            library("koin", "io.insert-koin", "koin-core").version("4.2.2")
            library("koinAnnotations", "io.insert-koin", "koin-annotations").version("2.3.1")
            library("koinCompose", "io.insert-koin", "koin-compose").version("4.2.2")
            library("koinKspCompiler", "io.insert-koin", "koin-ksp-compiler").version("2.3.1")
            library("kotlinSerialization", "org.jetbrains.kotlinx", "kotlinx-serialization-json").version("1.13.0")
            library("coroutines", "org.jetbrains.kotlinx", "kotlinx-coroutines-core-jvm").version("1.11.0")
            library("slf4j", "org.slf4j", "slf4j-api").version("2.0.20")
            library("reload4j", "org.slf4j", "slf4j-reload4j").version("2.0.20")
            library("zxing", "com.google.zxing", "core").version("3.5.4")
            library("jcef", "me.friwi", "jcefmaven").version("152.0.6")
            library("jsoup", "org.jsoup", "jsoup").version("1.24.1")
            library("okio", "com.squareup.okio", "okio").version("3.18.2")
            library("composeDesktop", "org.jetbrains.compose.desktop", "desktop").versionRef("compose")
            library("composeResources", "org.jetbrains.compose.components", "components-resources").versionRef("compose")
            version("compose", "1.13.0")
            version("kover", "0.9.11")
            version("kotlin", "2.5.0")
            version("ksp", "2.3.9")
            version("lucene", "10.6.1")
        }

        create("testLibraries") {
            version("junit", "5.14.3")
        }
    }
}

include(":domain")
include(":infrastructure")
include(":presentation")

