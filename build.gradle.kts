import kotlinx.kover.gradle.plugin.dsl.CoverageUnit
import org.jetbrains.intellij.platform.gradle.IntelliJPlatformType
import org.jetbrains.intellij.platform.gradle.TestFrameworkType
import org.jetbrains.intellij.platform.gradle.tasks.PublishPluginTask
import org.jetbrains.kotlin.gradle.dsl.JvmDefaultMode

plugins {
    id("org.jetbrains.kotlin.jvm")
    id("org.jetbrains.changelog")
    id("org.jetbrains.intellij.platform")
    id("org.jlleitschuh.gradle.ktlint")
    id("org.jetbrains.kotlinx.kover")
}

// The plugin version is needed by the diagnostic report. Reading it through
// PluginManager is flagged as internal API in newer IDEs, so generate a small
// constant from the Gradle version instead.
val generatePluginVersion by tasks.registering {
    val pluginVersion = project.version.toString()
    val outputDir = layout.buildDirectory.dir("generated/indentscope/kotlin")
    inputs.property("pluginVersion", pluginVersion)
    outputs.dir(outputDir)
    doLast {
        val sourceFile = outputDir.get().file("com/access/IndentScopeVersion.kt").asFile
        sourceFile.parentFile.mkdirs()
        sourceFile.writeText(
            """
            package com.access

            internal const val INDENTSCOPE_VERSION = "$pluginVersion"
            """.trimIndent() + "\n",
        )
    }
}

kotlin {
    // Declare the toolchain explicitly so local builds and CI use the same JDK
    // even when the Gradle daemon runs on a newer one.
    jvmToolchain(21)

    sourceSets.main {
        kotlin.srcDir(generatePluginVersion)
    }

    compilerOptions {
        // IntelliJ Platform interfaces expose JVM default methods. Compiling with
        // the same mode prevents Kotlin from adding compatibility bridges for
        // inherited default methods such as StatusBarWidget.getPresentation(PlatformType),
        // which the plugin verifier reports as deprecated API usage.
        jvmDefault.set(JvmDefaultMode.NO_COMPATIBILITY)
    }
}

intellijPlatform {
    // The plugin has no GUI forms or Java sources that need JetBrains nullability
    // instrumentation. Disabling it also avoids the Ant failure "Packages does not exist"
    // that the Microsoft build of OpenJDK 21 triggers inside instrumentCode.
    instrumentCode = false

    pluginConfiguration {
        ideaVersion {
            // 252 = IntelliJ Platform 2025.2. The plugin is compiled and tested
            // against 2025.2.6.3 so it stays compatible with 2025.2 and newer.
            sinceBuild = "252"
        }
    }

    pluginVerification {
        ides {
            // The verification DSL does not provide the intellijIdea* shortcuts, so
            // the platform type and version are passed explicitly.
            create(IntelliJPlatformType.IntellijIdeaCommunity, "2025.2.6.3")
            // 2025.3+ is published as the unified `idea` artifact.
            create(IntelliJPlatformType.IntellijIdea, "2025.3.6.1")
            create(IntelliJPlatformType.IntellijIdea, "2026.1.5")
            // IU is still published for 2026.2 and reuses the cached artifact.
            create(IntelliJPlatformType.IntellijIdeaUltimate, "2026.2.3")
            // Android Studio downloads a ~1.5 GB installer, so it is opt-in for
            // local runs and enabled by CI's scheduled verification job.
            if (providers.gradleProperty("verifyAndroidStudio").isPresent) {
                create(IntelliJPlatformType.AndroidStudio, "2026.2.1.8")
            }
        }
    }
}

// The release workflow runs these tasks in one Gradle invocation. Verify the
// signature before uploading, and keep signPlugin in the same build so
// publishPlugin selects the signed archive instead of the unsigned one.
tasks.named("verifyPluginSignature") {
    mustRunAfter("signPlugin")
}
// The changelog is maintained by hand and rendered by patchPluginXml. Keep
// publishPlugin from rewriting the version headers in CHANGELOG.md.
tasks.named("patchChangelog") {
    enabled = false
}
tasks.named<PublishPluginTask>("publishPlugin") {
    mustRunAfter("verifyPluginSignature")
    // Publish the signed archive explicitly. The plugin's default selection
    // depends on signPlugin.didWork, which is false when the task is up-to-date.
    archiveFiles.setFrom(
        layout.buildDirectory.file("distributions/${project.name}-${project.version}-signed.zip"),
    )
}

ktlint {
    // Keep ktlint aligned with IntelliJ IDEA's formatting instead of forcing the
    // stricter official style on the existing code base.
    filter {
        exclude { it.file.path.contains("/generated/") }
    }
}

kover {
    reports {
        verify {
            // Current line coverage is around 88%, so 80% leaves room for small
            // refactors while still failing on meaningful regressions.
            rule("Minimum line coverage") {
                minBound(80)
            }
            // Branch coverage is tracked separately so a small refactor that adds
            // conditions cannot silently pass on line coverage alone.
            rule("Minimum branch coverage") {
                minBound(50, CoverageUnit.BRANCH)
            }
        }
    }
}

// Large-file benchmarks live in their own source set so `./gradlew test` stays fast
// and deterministic. Run them explicitly with `./gradlew performanceTest`.
val performanceTestSourceSet = sourceSets.create("performanceTest") {
    compileClasspath += sourceSets.main.get().output
    runtimeClasspath += sourceSets.main.get().output
}

configurations["performanceTestImplementation"]
    .extendsFrom(configurations.implementation.get())
configurations["performanceTestRuntimeOnly"]
    .extendsFrom(configurations.runtimeOnly.get())

kotlin.target.compilations.getByName("performanceTest")
    .associateWith(kotlin.target.compilations.getByName("main"))

val performanceTest = tasks.register<Test>("performanceTest") {
    description = "Runs the large-file detector benchmarks."
    group = "verification"
    testClassesDirs = performanceTestSourceSet.output.classesDirs
    classpath = performanceTestSourceSet.runtimeClasspath
    shouldRunAfter(tasks.test)
}

// Read more: https://plugins.jetbrains.com/docs/intellij/tools-intellij-platform-gradle-plugin.html
dependencies {
    testImplementation(libs.junit)
    "performanceTestImplementation"(kotlin("stdlib"))
    "performanceTestImplementation"(libs.junit)

    // IntelliJ Platform Gradle Plugin Dependencies Extension - read more: https://plugins.jetbrains.com/docs/intellij/tools-intellij-platform-gradle-plugin-dependencies-extension.html
    intellijPlatform {
        // 2025.3+ uses the unified artifact, but 2025.2 is only published as IC/IU.
        // Compile against the oldest supported platform to avoid using newer APIs.
        intellijIdeaCommunity("2025.2.6.3")
        testFramework(TestFrameworkType.Platform)
        // Java PSI is optional at runtime: it is only loaded when the Java
        // plugin is present. The platform remains the only hard dependency.
        bundledPlugin("com.intellij.java")
        // Kotlin PSI is used only by the runtime spike test, not by the main plugin.
        bundledPlugin("org.jetbrains.kotlin")
        // Marketplace ZIP Signer used by signPlugin and verifyPluginSignature.
        zipSigner()

        // Add plugin dependencies for compilation here, for example:
        // bundledPlugin("com.intellij.java")
    }
}
