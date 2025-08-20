plugins {
    kotlin("jvm")
    id("org.jetbrains.intellij.platform.module")
}

group = "com.example.multimodule"
version = "1.0-SNAPSHOT"

dependencies {
    testImplementation(kotlin("test"))
}

tasks.test {
    useJUnitPlatform()
}

kotlin {
    jvmToolchain(21)
}

listOf("composedJar",
    "instrumentedJar",
    "jar"
).forEach {
    tasks.named<org.gradle.jvm.tasks.Jar>(it) {
        archiveVersion = ""
    }
}