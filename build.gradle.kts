
import org.jetbrains.compose.desktop.application.dsl.AotMode
import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import org.jetbrains.kotlin.gradle.tasks.KotlinCompile
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale

plugins {
    kotlin("jvm") version libraries.versions.kotlin
    id("org.jetbrains.compose") version libraries.versions.compose
    id("org.jetbrains.kotlin.plugin.compose") version libraries.versions.kotlin
    id("org.jetbrains.kotlin.plugin.serialization") version libraries.versions.kotlin
    // Apply the application plugin to add support for building a CLI application in Java.
    id("com.google.devtools.ksp") version libraries.versions.ksp
    id("org.jetbrains.kotlinx.kover") version libraries.versions.kover
}

group = "jp.toastkid.yobidashi4"
version = "1.0.0"

repositories {
    google()
    mavenCentral()
}

dependencies {
    implementation(project(path = ":domain"))
    implementation(project(path = ":presentation"))
    implementation(project(path = ":infrastructure"))

    implementation("org.jetbrains.compose.runtime:runtime:${libraries.versions.compose.get()}")
    implementation(libraries.kotlinSerialization)
    implementation(libraries.coroutines)

    implementation(libraries.slf4j)
    implementation(libraries.reload4j)

    implementation(libraries.koin)

    // Kover
    kover(project(path = ":domain"))
    kover(project(path = ":presentation"))
    kover(project(path = ":infrastructure"))
}

val junitVersion = testLibraries.versions.junit.get()

allprojects {
    repositories {
        google()
        mavenCentral()
    }

    apply(plugin = "kotlin")

    dependencies {
        testImplementation("org.junit.jupiter:junit-jupiter-api:$junitVersion")
        testImplementation("org.junit.jupiter:junit-jupiter-params:$junitVersion")
        testRuntimeOnly("org.junit.jupiter:junit-jupiter-engine:$junitVersion")
        testRuntimeOnly("org.junit.platform:junit-platform-launcher")
        testImplementation("io.mockk:mockk:1.14.13")
        testRuntimeOnly("net.bytebuddy:byte-buddy:1.15.7")
    }

    java {
        toolchain {
            languageVersion.set(JavaLanguageVersion.of(25))
        }
    }

    tasks.withType<JavaCompile>().configureEach {
        options.compilerArgs.addAll(arrayOf(
            "--add-exports", "jdk.compiler/com.sun.tools.javac.jvm=ALL-UNNAMED",
            "--add-exports", "jdk.compiler/com.sun.tools.javac.api=ALL-UNNAMED"))
    }

    tasks.withType<KotlinCompile> {

        kotlin {
            compilerOptions.jvmTarget.set(JvmTarget.JVM_25)
            compilerOptions.freeCompilerArgs = listOf(
                "-Xjvm-default=all",
                "-opt-in=kotlin.RequiresOptIn",
                "-Xadd-modules=jdk.incubator.vector"
            )
        }
    }

    val generateBuildInfo = tasks.register("generateBuildInfo") {
        val dir = layout.buildDirectory.dir("generated/resources")
        outputs.dir(dir)
        outputs.upToDateWhen { false }

        doLast {
            val time = LocalDateTime.now()
                .format(DateTimeFormatter.ofPattern("yyyy-MM-dd(E) HH:mm:ss").withLocale(Locale.ENGLISH))
            dir.get().file("build-info.properties").asFile.apply {
                parentFile.mkdirs()
                writeText("build.timestamp=$time")
            }
        }
    }

    sourceSets.main {
        resources.srcDir(generateBuildInfo)
    }

    tasks.test {
        maxParallelForks = Runtime.getRuntime().availableProcessors()
        maxHeapSize = "8G"
        minHeapSize = "2G"
        useJUnitPlatform()
        jvmArgs(
            "--add-opens", "java.base/java.nio.file=ALL-UNNAMED",
            "--add-opens", "java.base/java.net=ALL-UNNAMED",
            "--add-opens", "java.base/java.time=ALL-UNNAMED",
            "--add-opens", "java.base/java.time.chrono=ALL-UNNAMED",
            "--add-opens", "java.base/java.lang.reflect=ALL-UNNAMED",
            "--add-opens", "java.desktop/java.awt=ALL-UNNAMED",
            "--add-opens", "java.desktop/java.awt.dnd=ALL-UNNAMED"
        )
    }
}

kover {
    reports {
        total {
            // common filters for all reports of all variants
            filters {
                // exclusions for reports
                excludes {
                    // excludes class by fully-qualified JVM class name, wildcards '*' and '?' are available
                    classes("jp.toastkid.yobidashi4.infrastructure.di.*")
                    classes("*ComposableSingletons*")
                    classes(
                        "*\$inject\$*",
                        "*\$inlined\$*",
                        "*\$invoke\$*"
                    )
                    packages("org.koin.ksp.generated")
                    packages("jp.toastkid.yobidashi4.library.resources")
                    annotatedBy("jp.toastkid.yobidashi4.presentation.lib.annotation.ExcludeCoverageCalculation")
                }
            }
        }
    }
}

val libraryPath = "jcef-bundle/"

compose.desktop {
    //"-Djava.library.path=$libraryPath"
    application {
        mainClass = "jp.toastkid.yobidashi4.main.MainKt"

        nativeDistributions {
            packageVersion = rootProject.version.toString()
            description = "Yobidashi 4 is a Toast kid's super tool aop."
            copyright = "(c) 2026 toastkidjp. All rights reserved."
            vendor = "Toast kid"
            //licenseFile.set(project.file("LICENSE.txt"))
            includeAllModules = true // Temporary
            modules("java.instrument", "java.management", "java.sql", "java.naming", "java.net.http", "java.scripting", "java.sql", "jdk.incubator.vector", "jdk.unsupported")

            outputBaseDir.set(project.rootDir.resolve("."))
            targetFormats(
                org.jetbrains.compose.desktop.application.dsl.TargetFormat.Exe,
                org.jetbrains.compose.desktop.application.dsl.TargetFormat.Dmg
            )
            windows {
                iconFile.set(project.file("presentation/src/main/composeResources/drawable/icon.ico"))
            }
            macOS {
                iconFile.set(project.file("presentation/src/main/composeResources/drawable/icon_macos.icns"))
            }
        }

        buildTypes.release {
            proguard {
                version.set("7.9.1")
                configurationFiles.from(project.file("compose-desktop.pro"))
                //obfuscate.set(true)
                //joinOutputJars.set(true)
                isEnabled = false
            }
            aot {
                logging = true

                mode = AotMode.AotPrebuild
            }
        }
    }
}

/*TODO
tasks.withType<KotlinCompile>().configureEach {
    kotlinOptions.freeCompilerArgs += "-Xopt-in=kotlin.RequiresOptIn"
}*/

fun readCoverages(): MutableMap<String, String> {
    val keys = arrayOf("Class", "Method", "Branch", "Line", "Instruction")
    val map = mutableMapOf<String, String>()

    val file = File("${System.getProperty("user.dir")}/build/reports/kover/html/index.html")
    if (!file.exists()) {
        println("File not exists.")
        return map
    }

    val html = file.readText()

    // "all classes" ÇÃÇ†ÇÈ <tr> ... </tr> Çíäèo
    val rowRegex = Regex("""<td class="name">all classes</td>(.*?)</tr>""", RegexOption.DOT_MATCHES_ALL)
    val rowMatch = rowRegex.find(html) ?: return map

    // ÇªÇÃçsì‡ÇÃ <td class="coverageStat"> ... </td> ÇÇ∑Ç◊Çƒíäèo
    val cellRegex = Regex("""<td class="coverageStat">(.*?)</td>""", RegexOption.DOT_MATCHES_ALL)
    val cells = cellRegex.findAll(rowMatch.groupValues[1]).map { it.groupValues[1] }.toList()

    val percentRegex = Regex("""<span class="percent">\s*(.*?)\s*</span>""")
    val absValueRegex = Regex("""<span class="absValue">\s*(.*?)\s*</span>""")

    for (i in cells.indices) {
        if (i >= keys.size) break
        val cell = cells[i]
        val percent = percentRegex.find(cell)?.groupValues?.get(1) ?: ""
        val absValue = absValueRegex.find(cell)?.groupValues?.get(1) ?: ""
        if (percent.isNotEmpty() && absValue.isNotEmpty()) {
            map[keys[i]] = "$percent $absValue"
        }
    }
    return map
}

tasks.register("printCoverageSummary") {
    val map = readCoverages()

    doLast {
        println("| Category | Coverage(%)\n|:---|:---")
        map.map { "| ${it.key} | ${it.value}" }.forEach(::println)
    }
}
