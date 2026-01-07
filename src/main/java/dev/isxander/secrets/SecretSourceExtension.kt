package dev.isxander.secrets

import org.gradle.api.provider.Provider
import org.gradle.api.provider.ProviderFactory
import javax.inject.Inject

interface SecretSourceExtension {

    /**
     * The URI scheme for this source
     */
    val scheme: String

    /**
     * Returns a provider that resolves the given reference.
     *
     * If the reference is not valid, the provider will return null and log on the info level.
     */
    fun provider(reference: String): Provider<String>

    /**
     * Returns a provider that resolves the given reference.
     *
     * If the reference is not valid, the provider will return null and log on the info level.
     *
     * Shorthand for [provider].
     */
    operator fun get(key: String): Provider<String> {
        return provider(key)
    }

    /**
     * Fetches the given property using [ProviderFactory.gradleProperty]
     * and attempts to resolve it as a secret reference.
     *
     * If [passthrough] is true, returns the property value as-is
     * if it is not a valid secret reference.
     * If [passthrough] is false, returns null in that case.
     */
    fun gradleProperty(
        property: String,
        passthrough: Boolean = true
    ): Provider<String>

    /**
     * Fetches the given environment variable using [ProviderFactory.environmentVariable]
     * and attempts to resolve it as a secret reference.
     *
     * If [passthrough] is true, returns the environment variable value as-is
     * if it is not a valid secret reference.
     * If [passthrough] is false, returns null in that case.
     */
    fun environmentVariable(
        property: String,
        passthrough: Boolean = true
    ): Provider<String>
}

abstract class SecretSourceExtensionImpl @Inject constructor(
    private val providers: ProviderFactory,
) : SecretSourceExtension {
    override fun gradleProperty(
        property: String,
        passthrough: Boolean
    ): Provider<String> {
        return providers.gradleProperty(property)
            .flatMap { value ->
                provider(value)
                    .let { if (passthrough) it.orElse(value) else it }
            }
    }

    override fun environmentVariable(
        property: String,
        passthrough: Boolean
    ): Provider<String> {
        return providers.environmentVariable(property)
            .flatMap { value ->
                provider(value)
                    .let { if (passthrough) it.orElse(value) else it }
            }
    }
}