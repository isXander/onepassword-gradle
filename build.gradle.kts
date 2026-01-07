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
    website = "https://github.com/isXander/secrets-gradle"
    vcsUrl = "https://github.com/isXander/secrets-gradle.git"

    plugins {
        create("secrets") {
            id = "dev.isxander.secrets"
            implementationClass = "dev.isxander.secrets.SecretsGradlePlugin"

            displayName = "Secrets Gradle Plugin"
            description = "Fetches secrets various sources, such as 1Password CLI or macOS Keychain."
            tags = listOf("1password", "secrets", "security", "credentials", "cli")
        }
    }
}

java {
    toolchain.languageVersion.set(JavaLanguageVersion.of(21))
}