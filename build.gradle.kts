import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    id("java-library")
    id("idea")
    id("org.jetbrains.kotlin.jvm")
    id("org.jetbrains.intellij.platform")
}

group = "ca.bulltech.example"
version = "1.0-SNAPSHOT"

//repositories {
//    mavenCentral()
//
//    intellijPlatform {
//        defaultRepositories()
//    }
//}

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(21)
    }
}

kotlin {
    jvmToolchain(21)
}

// Configure Gradle IntelliJ Plugin
// Read more: https://plugins.jetbrains.com/docs/intellij/tools-gradle-intellij-plugin.html

intellijPlatform {
    instrumentCode = true
    pluginConfiguration {
        id = "example.multimodule"
        name = "Multi Module Example"
    }
}

dependencies {
    intellijPlatform {
        pluginModule(implementation(project(":module1")))
    }
}

tasks {
    // Set the JVM compatibility versions


//    patchPluginXml {
//        sinceBuild.set("252")
//        untilBuild.set("252.*")
//    }

//    signPlugin {
//        certificateChain.set(System.getenv("CERTIFICATE_CHAIN"))
//        privateKey.set(System.getenv("PRIVATE_KEY"))
//        password.set(System.getenv("PRIVATE_KEY_PASSWORD"))
//    }
//
//    publishPlugin {
//        token.set(System.getenv("PUBLISH_TOKEN"))
//    }

    named<Wrapper>("wrapper") {
        distributionType = Wrapper.DistributionType.ALL
        version = providers.gradleProperty("gradleVersion")
    }
}

