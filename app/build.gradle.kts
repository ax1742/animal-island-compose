import groovy.json.JsonSlurper

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
}

val taskPlan = JsonSlurper().parseText(
    providers.fileContents(rootProject.layout.projectDirectory.file("contracts/component-tasks.json")).asText.get(),
) as Map<*, *>
val plannedDemos = (taskPlan["tasks"] as List<*>).associate { item ->
    val task = item as Map<*, *>
    val demo = task["demo"] as Map<*, *>
    (task["id"] as String) to (demo + ("publicEntry" to task["publicEntry"]))
}
val registrySource = layout.buildDirectory.dir("generated/galleryRegistry")
val generateGalleryRegistry = tasks.register("generateGalleryRegistry") {
    val contents = buildString {
        appendLine("package io.github.animalisland.compose.gallery")
        appendLine("internal val galleryDemos: List<GalleryDemo> = listOf(")
        for ((id, demo) in plannedDemos) {
            val filePath = demo["file"] as String
            check(rootProject.file(filePath).isFile) { "Missing gallery demo for '$id': $filePath" }
            val namespace = filePath.substringAfter("/kotlin/").substringBeforeLast('/').replace('/', '.')
            val screen = demo["screenSymbol"] as String
            val route = demo["route"] as String
            val title = demo["publicEntry"] as String
            appendLine("    GalleryDemo(\"$id\", \"$route\", \"$title\", { $namespace.$screen() }),")
        }
        appendLine(")")
    }
    inputs.property("registry", contents)
    outputs.dir(registrySource)
    doLast {
        registrySource.get().file("GalleryRegistry.kt").asFile.apply {
            parentFile.mkdirs()
            writeText(contents)
        }
    }
}
tasks.matching { it.name == "preBuild" }.configureEach { dependsOn(generateGalleryRegistry) }

android {
    namespace = "io.github.animalisland.compose.gallery"
    compileSdk = libs.versions.compileSdk.get().toInt()

    defaultConfig {
        applicationId = namespace
        minSdk = libs.versions.minSdk.get().toInt()
        targetSdk = libs.versions.targetSdk.get().toInt()
        versionCode = providers.gradleProperty("islandBuild").get().toInt()
        versionName = providers.gradleProperty("islandVersion").get()
        resValue("string", "island_build", "$versionName · $versionCode")
    }

    // Internal distribution only. Preserve local Gallery signing identity for upgrades.
    buildTypes {
        create("beta") {
            initWith(getByName("release"))
            signingConfig = signingConfigs.getByName("debug")
            isDebuggable = false
            matchingFallbacks += "release"
        }
    }

    sourceSets["main"].java.srcDir(registrySource)

    buildFeatures {
        compose = true
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

kotlin {
    compilerOptions {
        jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17)
    }
}

dependencies {
    if (providers.gradleProperty("islandRepository").isPresent) {
        implementation("${providers.gradleProperty("islandGroup").get()}:ui-kit:${providers.gradleProperty("islandVersion").get()}")
    } else {
        implementation(project(":ui-kit"))
    }
    implementation(libs.compose.ui.tooling.preview)
    implementation(platform(libs.compose.bom))
    implementation(libs.activity.compose)
    implementation(libs.compose.foundation)
}
