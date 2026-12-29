buildscript {
    repositories {
        google()
        mavenCentral()
        maven { url = java.net.URI("https://maven.aliyun.com/repository/google") }
    }
    dependencies {
        classpath("com.android.tools.build:gradle:9.5.3")
        classpath("org.jetbrains.kotlin:kotlin-gradle-plugin:2.2.10")
    }
}

plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.kotlin.compose) apply false
}
