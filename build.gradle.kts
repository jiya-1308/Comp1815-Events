plugins {
    kotlin("jvm") version "1.9.24" apply false
    kotlin("plugin.serialization") version "1.9.24" apply false
    id("org.openjfx.javafxplugin") version "0.1.0" apply false
}

group = "com.uni.events"
version = "0.1.0"

subprojects {
    repositories { mavenCentral() }

    // Ensure Java toolchain = 17 for all modules
    apply(plugin = "java")
    configure<org.gradle.api.plugins.JavaPluginExtension> {
        toolchain {
            languageVersion.set(org.gradle.jvm.toolchain.JavaLanguageVersion.of(17))
        }
    }

    // All test tasks use JUnit Platform if tests exist
    tasks.withType<Test> {
        useJUnitPlatform()
    }
}
