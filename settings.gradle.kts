pluginManagement { repositories { google(); mavenCentral(); gradlePluginPortal() } }
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories { google(); mavenCentral() }
}
rootProject.name = "Hokmdooni"
include(":app", ":core:designsystem", ":core:game", ":core:data", ":feature:home", ":feature:players", ":feature:teams", ":feature:finance", ":feature:trophies")
