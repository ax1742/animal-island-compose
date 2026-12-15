plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.android.library) apply false
    alias(libs.plugins.kotlin.android) apply false
    alias(libs.plugins.kotlin.compose) apply false
}

allprojects {
    group = providers.gradleProperty("islandGroup").get()
    version = providers.gradleProperty("islandVersion").get()
}

subprojects {
    plugins.withId("maven-publish") {
        extensions.configure<PublishingExtension> {
            repositories {
                maven {
                    name = "island"
                    url = rootProject.layout.buildDirectory.dir("island-maven").get().asFile.toURI()
                }
            }
            publications {
                register<MavenPublication>("release") {
                    artifactId = project.name
                    pom {
                        name.set("Animal Island Compose – ${project.name}")
                        description.set("Android Jetpack Compose port of Animal Island UI. Test channel.")
                        licenses {
                            license {
                                name.set("MIT License")
                                url.set("https://opensource.org/license/mit/")
                                distribution.set("repo")
                            }
                        }
                    }
                }
            }
        }
        afterEvaluate {
            extensions.getByType<PublishingExtension>().publications.named<MavenPublication>("release") {
                from(components["release"])
            }
        }
        tasks.withType<Jar>().configureEach {
            if (name == "sourceReleaseJar") {
                from(rootProject.file("LICENSE")) { into("META-INF") }
                from("src/main/assets/licenses") { into("META-INF/licenses") }
            }
        }
    }
}
