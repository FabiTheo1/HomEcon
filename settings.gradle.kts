pluginManagement {
    includeBuild("build-logic")
    repositories {
        google {
            content {
                includeGroupByRegex("com\\.android.*")
                includeGroupByRegex("com\\.google.*")
                includeGroupByRegex("androidx.*")
            }
        }
        mavenCentral()
        gradlePluginPortal()
    }
}

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
    }
}

rootProject.name = "HomEcon"

include(":app")
include(":core:model")
include(":core:database")
include(":core:cloud")
include(":core:security")
include(":core:work")
include(":core:network")
include(":core:ui")
include(":feature:home")
include(":feature:finance")
// Remaining :feature:* modules will be included in Phase 6.
