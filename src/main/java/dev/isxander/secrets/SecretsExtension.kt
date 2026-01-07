package dev.isxander.secrets

import dev.isxander.secrets.mackeychain.MacKeychainExtension
import dev.isxander.secrets.onepassword.OnePasswordExtension
import org.gradle.api.GradleException
import org.gradle.api.provider.Provider
import org.gradle.api.provider.ProviderFactory
import javax.inject.Inject

interface SecretsExtension : SecretSourceExtension {
    /**
     * 1Password CLI secret source.
     *
     * This source uses the 1Password "Secret Reference" format for references.
     * An example reference is `op://Personal Vault/My Item/field`
     *
     * To use this source, you must have 1Password Desktop and 1Password CLI installed,
     * with the desktop app running in the background, since it is used for authentication.
     */
    val onePassword: OnePasswordExtension

    /**
     * macOS Keychain secret source.
     *
     * This source uses a custom URI scheme for references.
     * An example reference is `mac-keychain://generic-password/com.example.service#account
     */
    val macKeychain: MacKeychainExtension


}

open class SecretsExtensionImpl @Inject constructor(
    private val providers: ProviderFactory,
    override val onePassword: OnePasswordExtension,
    override val macKeychain: MacKeychainExtension
) : SecretSourceExtensionImpl(providers), SecretsExtension {
    override val scheme: String
        get() = throw GradleException("All sources secret provider does not have a scheme")

    private val byScheme: Map<String, SecretSourceExtension> = listOf(
        onePassword,
        macKeychain
    ).associateBy { it.scheme }

    override fun provider(reference: String): Provider<String> {
        val trimmed = reference.trim()
        val scheme = trimmed.substringBefore("://", missingDelimiterValue = "").lowercase()

        val source = byScheme[scheme] ?: return providers.provider { null }
        return source.provider(reference)
    }
}