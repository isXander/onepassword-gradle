package dev.isxander.secrets

import dev.isxander.secrets.mackeychain.MacKeychainCacheService
import dev.isxander.secrets.mackeychain.MacKeychainExtension
import dev.isxander.secrets.mackeychain.MacKeychainExtensionImpl
import dev.isxander.secrets.onepassword.OnePasswordCacheService
import dev.isxander.secrets.onepassword.OnePasswordExtension
import dev.isxander.secrets.onepassword.OnePasswordExtensionImpl
import org.gradle.api.Plugin
import org.gradle.api.Project

class SecretsGradlePlugin : Plugin<Project> {
    override fun apply(target: Project) {
        // 1Password
        val onePasswordExt = target.extensions.create(
            OnePasswordExtension::class.java,
            "onePassword",
            OnePasswordExtensionImpl::class.java,
            target.providers,
            target.gradle.sharedServices.registerIfAbsent(
                "onePasswordSecretsCache",
                OnePasswordCacheService::class.java
            ),
            target.logger,
        )

        // macOS Keychain
        val macKeychainExt = target.extensions.create(
            MacKeychainExtension::class.java,
            "macKeychain",
            MacKeychainExtensionImpl::class.java,
            target.providers,
            target.gradle.sharedServices.registerIfAbsent(
                "macKeychainSecretsCache",
                MacKeychainCacheService::class.java
            ),
            target.logger,
        )

        // Main secrets extension
        target.extensions.create(
            SecretsExtension::class.java,
            "secrets",
            SecretsExtensionImpl::class.java,
            target.providers,
            onePasswordExt,
            macKeychainExt,
        )
    }
}