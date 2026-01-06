plugins {
    `kotlin-dsl`
    `java-gradle-plugin`
    id("com.gradle.plugin-publish") version "2.0.0"
}

group = "dev.isxander"
version = "0.1.0"

repositories {
    mavenCentral()
}

gradlePlugin {
    website = "https://github.com/isXander/onepassword-gradle"
    vcsUrl = "https://github.com/isXander/onepassword-gradle.git"

    plugins {
        create("onePasswordGradle") {
            id = "dev.isxander.onepassword-gradle"
            implementationClass = "dev.isxander.opsecrets.OpGradlePlugin"

            displayName = "1Password Gradle Plugin"
            description = "Fetches secrets from 1Password CLI for use in builds."
            tags = listOf("1password", "secrets", "security", "credentials", "cli")
        }
    }
}