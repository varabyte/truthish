@file:OptIn(ExperimentalWasmDsl::class, ExperimentalKotlinGradlePluginApi::class)

import org.jetbrains.kotlin.gradle.ExperimentalKotlinGradlePluginApi
import org.jetbrains.kotlin.gradle.ExperimentalWasmDsl
import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import org.jetbrains.kotlin.gradle.dsl.ReturnValueCheckerMode
import org.jetbrains.kotlin.gradle.plugin.LanguageSettingsBuilder
import javax.xml.parsers.DocumentBuilderFactory

plugins {
    kotlin("multiplatform")
    id("org.jetbrains.dokka")
    id("org.jetbrains.kotlinx.kover")
    id("com.vanniktech.maven.publish")
}

repositories {
    mavenCentral()
    google()
}

group = "com.varabyte.truthish"
version = libs.versions.truthish.get()

/**
 * Extract the line coverage calculation from a generated Kover XML report.
 *
 * It is expected that someone will call the `koverReportXml` task and set its output into [koverReportFile].
 */
abstract class PrintLineCoverageFromKoverTask : DefaultTask() {

    @get:InputFile
    @get:PathSensitive(PathSensitivity.RELATIVE)
    abstract val koverReportFile: RegularFileProperty

    @TaskAction
    fun run() {
        val report = koverReportFile.get().asFile

        val doc = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(report)
        val rootNode = doc.firstChild
        var childNode = rootNode.firstChild

        var coveragePercent = 0.0

        while (childNode != null) {
            if (childNode.nodeName == "counter") {
                val typeAttr = childNode.attributes.getNamedItem("type")
                if (typeAttr.textContent == "LINE") {
                    val missedAttr = childNode.attributes.getNamedItem("missed")
                    val coveredAttr = childNode.attributes.getNamedItem("covered")

                    val missed = missedAttr.textContent.toLong()
                    val covered = coveredAttr.textContent.toLong()

                    coveragePercent = (covered * 100.0) / (missed + covered)

                    break
                }
            }
            childNode = childNode.nextSibling
        }

        println("%.1f".format(coveragePercent))
    }
}

// The integration tests exercise code paths that depend on which test framework is on the classpath
dependencies {
    kover(project(":integration-tests:jvm:junit4"))
    kover(project(":integration-tests:jvm:junit5"))
    kover(project(":integration-tests:jvm:testng"))
}

val koverXmlReportTask = tasks.named("koverXmlReport")
tasks.register<PrintLineCoverageFromKoverTask>("printLineCoverage") {
    group = "verification"
    dependsOn(koverXmlReportTask)
    koverReportFile.set(layout.buildDirectory.file("reports/kover/report.xml"))
}

fun LanguageSettingsBuilder.setToVersion(version: String) {
    check(version.count { it == '.' } == 2)
    val withoutPatch = version.substringBeforeLast('.')
    languageVersion = withoutPatch
    apiVersion = withoutPatch
}

kotlin {
    // Assertion results are meant to be chained, so ignoring one is usually a mistake; functions whose results are fine
    // to drop are marked with `@IgnorableReturnValue`.
    // See also: https://kotlinlang.org/docs/unused-return-value-checker.html
    returnValueCheckerMode = ReturnValueCheckerMode.Full

    jvm {
        compilerOptions {
            // We used to support JDK8 but support for it is getting dropped, e.g. on GitHub CIs, so moved to JDK11
            jvmTarget.set(JvmTarget.JVM_11)
            // `jvmTarget` only sets the bytecode version. This next line tells the Kotlin compiler to compile against
            // that JDK's API, so someone building with a newer JDK can't link in methods that users on the target JDK
            // don't have (e.g. Java 21's `List.removeFirst`).
            freeCompilerArgs.add(jvmTarget.map { "-Xjdk-release=${it.target}" })
        }
    }
    js {
        browser()
        nodejs()
    }
    wasmJs {
        browser()
        nodejs()
        d8()
    }

    linuxArm64()
    linuxX64()
    macosArm64() // Apple Silicon Macs
    mingwX64() // Windows
    iosArm64() // iOS devices
    iosX64() // iOS simulator on Intel Macs
    iosSimulatorArm64() // iOS simulator on Apple Silicon Macs

    applyDefaultHierarchyTemplate {
        common {
            group("nonJvm") {
                group("web") {
                    withJs()
                    withWasmJs()
                }
                withNative()
            }
        }
    }

    sourceSets {
        val targetKotlinVersion = libs.versions.kotlin.target.get()

        all {
            languageSettings {
                setToVersion(targetKotlinVersion)
            }
        }

        commonMain.dependencies {
            implementation(kotlin("stdlib", targetKotlinVersion))
        }

        webMain.dependencies {
            // JS and Wasm only accept a stdlib built with their compiler's own ABI version, so this can't be older
            implementation(kotlin("stdlib", libs.versions.kotlin.compiler.get()))
        }
        jvmMain.dependencies {
            // Test tools (IntelliJ, Gradle) offer a diff view for these exception types. We throw them when they're
            // available at runtime but don't force either dependency on users.
            compileOnly(libs.junit4)
            compileOnly(libs.opentest4j)
        }
        commonTest.dependencies {
            implementation(kotlin("test"))
        }
    }
}

val gcloudSecret: String? get() = (findProperty("gcloud.artifact.registry.secret") as? String)

mavenPublishing {
    publishToMavenCentral(automaticRelease = true)
    signAllPublications()

    pom {
        val githubPath = "https://github.com/varabyte/truthish"
        name.set("Truthish")
        description.set("A Google Truth inspired testing library written in Kotlin supporting multi-platform projects")
        url.set(githubPath)
        scm {
            url.set(githubPath)
            val connectionPath = "scm:git:${githubPath}.git"
            connection.set(connectionPath)
            developerConnection.set(connectionPath)
        }
        developers {
            developer {
                id.set("bitspittle")
                name.set("David Herman")
                email.set("bitspittle@gmail.com")
                url.set("https://github.com/bitspittle")
            }
        }
        licenses {
            license {
                name.set("Apache-2.0")
                url.set("http://www.apache.org/licenses/LICENSE-2.0.txt")
            }
        }
    }
}

repositories {
    mavenCentral()
}

publishing {
    publications {
        gcloudSecret?.let { gcloudSecret ->
            repositories {
                maven {
                    name = "GCloudMaven"
                    url = uri("https://us-central1-maven.pkg.dev/varabyte-repos/public")
                    credentials {
                        username = "_json_key_base64"
                        password = gcloudSecret
                    }
                    authentication {
                        create<BasicAuthentication>("basic")
                    }
                }
            }
        }
    }
}
