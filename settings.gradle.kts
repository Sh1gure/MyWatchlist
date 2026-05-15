pluginManagement {
    includeBuild("build-logic")
    repositories {
        google()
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

rootProject.name = "MyWatchlist"
include(":app")
include(":core:data")
include(":core:domain")
include(":core:network")
include(":core:model")
include(":core:testing")
include(":core:ui")
include(":core:database")
include(":feature:home")
include(":feature:detail")
include(":feature:search")
include(":feature:lists")
