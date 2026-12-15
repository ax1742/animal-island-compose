pluginManagement {
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        providers.gradleProperty("islandRepository").orNull?.let { path ->
            exclusiveContent {
                forRepository { maven { url = uri(file(path)) } }
                filter { includeGroup(providers.gradleProperty("islandGroup").get()) }
            }
        }
        google()
        mavenCentral()
    }
}

rootProject.name = "animal-island-compose"
include(":app", ":ui-kit", ":tokens", ":motion")
