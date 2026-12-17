pluginManagement {
    repositories {
        google()
        maven { url = java.net.URI("https://maven.aliyun.com/repository/google") }
        mavenCentral()
        maven { url = java.net.URI("https://maven.aliyun.com/repository/public") }
        gradlePluginPortal()
    }
}
plugins {
    id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"
}
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        maven { url = java.net.URI("https://maven.aliyun.com/repository/google") }
        mavenCentral()
        maven { url = java.net.URI("https://maven.aliyun.com/repository/public") }
    }
}

rootProject.name = "Salname"
include(":app")
