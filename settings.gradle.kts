import org.gradle.plugins.ide.idea.model.IdeaLanguageLevel
import org.gradle.plugins.ide.idea.model.IdeaModel
import org.jetbrains.intellij.platform.gradle.extensions.IntelliJPlatformExtension
import org.jetbrains.kotlin.gradle.dsl.KotlinJvmProjectExtension
import org.jetbrains.changelog.markdownToHTML
import org.jetbrains.intellij.platform.gradle.TestFrameworkType
import org.jetbrains.intellij.platform.gradle.extensions.IntelliJPlatformDependenciesExtension
import org.jetbrains.intellij.platform.gradle.extensions.intellijPlatform
import org.jetbrains.intellij.platform.gradle.plugins.project.IntelliJPlatformBasePlugin

pluginManagement {
    repositories {
        mavenCentral()
        gradlePluginPortal()
        maven {
            url = uri("https://www.jetbrains.com/intellij-repository/releases")
        }
    }
}

plugins {
    id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"

    id("org.jetbrains.intellij.platform.settings") version "2.7.2"
    id("org.jetbrains.kotlin.jvm") version "2.2.0" apply(false)
    id("org.jetbrains.changelog") version "2.4.0" apply(false)
}

dependencyResolutionManagement {
    repositoriesMode = RepositoriesMode.FAIL_ON_PROJECT_REPOS

    repositories {
        mavenLocal()
        mavenCentral()
        maven {
            url = uri("https://www.jetbrains.com/intellij-repository/releases")
        }

        intellijPlatform {
            defaultRepositories()
        }
    }
}

//fun <T> gprop(name: String, mapper: (provider: String) -> T) = providers.gradleProperty(name).map(mapper)
fun gprop(name: String) = providers.gradleProperty(name).get()
fun gbool(name: String, defValue: Boolean = false) = providers.gradleProperty(name).map { it.toBoolean() }.getOrElse(defValue)


gradle.allprojects {

    val p = this
    val javaVersion by extra { gprop("javaVersion") }
    val javaVendor by extra { gprop("javaVendor") }
    val projectGroup by extra { gprop("projectGroup") }
    val projectVersion by extra { gprop("projectVersion") }
    val projectName by extra { gprop("projectName") }
    val ideaPlatformType by extra { gprop("ideaPlatformType") }
    val ideaPlatformVersion by extra { gprop("ideaPlatformVersion") }

    p.apply<IdeaPlugin>()

    p.afterEvaluate {
        extensions.apply {
            findByType<JavaPluginExtension>()?.apply {
                group = projectGroup
                version = projectVersion

                toolchain {
                    languageVersion = JavaLanguageVersion.of(javaVersion)
                    vendor = JvmVendorSpec.matching(javaVendor)
                }

                p.tasks.withType<JavaCompile>().configureEach {
                    sourceCompatibility = javaVersion
                    targetCompatibility = javaVersion
                }
            }

            findByType<KotlinJvmProjectExtension>()?.apply {
                jvmToolchain(javaVersion.toInt())
            }

//        p.configure<IdeaModel> {
//            project {
//                languageLevel = IdeaLanguageLevel(javaVersion)
//                jdkName = gprop("jdkName")
//            }
//        }
            findByType<IdeaModel>()?.apply {
                if (p == rootProject) {
                    project {
                        languageLevel = IdeaLanguageLevel(javaVersion)
                        jdkName = gprop("jdkName")
                    }
                }

                module {
                    languageLevel = IdeaLanguageLevel(javaVersion)
                    jdkName = gprop("jdkName")
                }
            }

            configure<IntelliJPlatformExtension> {
                instrumentCode = gbool("instrumentCode")
                pluginConfiguration {
                    name = projectName
                    version = projectVersion
                    if (p == rootProject)
                        description =
                            markdownToHTML(providers.fileContents(layout.projectDirectory.file("PluginDescription.md")).asText.get())
                    ideaVersion {
                        sinceBuild = gprop("ideaSinceBuild")
                    }

                    vendor {
                        name = gprop("projectVendor")
                        email = gprop("projectEmail")
                        url = gprop("projectUrl")
                    }

                }

                pluginVerification {
                    ides {
                        // restricting to a single version to keep verification time short for this example project
                        create(ideaPlatformType, ideaPlatformVersion)
                    }
                }
            }
            findByType<IntelliJPlatformExtension>()?.apply {
//            instrumentCode = gbool("instrumentCode")
//            pluginConfiguration {
//                name = projectName
//                version = projectVersion
//                description = markdownToHTML(providers.fileContents(layout.projectDirectory.file("PluginDescription.md")).asText.get())
//                ideaVersion {
//                    sinceBuild = ideaPlatformVersion
//                }
//
//            }
//
//            pluginVerification {
//                ides {
//                    // restricting to a single version to keep verification time short for this example project
//                    create(ideaPlatformType, ideaPlatformVersion)
//                }
//            }
            }


        }

        p.dependencies.apply {
            extensions.findByType<IntelliJPlatformDependenciesExtension>()?.apply {
                create(ideaPlatformType, ideaPlatformVersion)
                testFramework(TestFrameworkType.Platform)
            }
        }
    }
//    p.dependencies {
//        extensions.apply {
//            findByType<IntelliJPlatformDependenciesExtension>()?.apply {
//                create(ideaPlatformType, ideaPlatformVersion)
//                testFramework(TestFrameworkType.Platform)
//            }
//        }
//    }

}

rootProject.name = "multi-module"

include(":module1")
project(":module1").projectDir = file("module1")