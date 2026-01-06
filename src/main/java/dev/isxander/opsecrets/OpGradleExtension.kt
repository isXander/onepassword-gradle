package dev.isxander.opsecrets

import org.gradle.api.GradleException
import org.gradle.api.model.ObjectFactory
import org.gradle.api.provider.Property
import org.gradle.api.provider.Provider
import org.gradle.api.provider.ProviderFactory
import org.gradle.kotlin.dsl.*
import javax.inject.Inject

interface OpGradleExtension {

    /**
     * The path to the 1Password CLI executable.
     *
     * Defaults to `op`, assuming it is on the system PATH.
     */
    val executable: Property<String>

    /**
     * Returns a provider that resolves the given 1Password reference.
     *
     * If the reference is not valid, an exception will be thrown when the provider is queried.
     */
    fun provider(reference: String): Provider<String>

    /**
     * Returns a provider that resolves the given 1Password reference.
     *
     * If the reference is not valid, the provider will return the original reference string.
     *
     * This behaviour is useful for optional 1Password references, when used in conjunction
     * with other methods like `gradleProperty` or `environmentVariable`.
     * ```kt
     * val password = providers.gradleProperty("dbPassword")
     *     .flatMap { onePassword.providerOrSkip(it) }
     * ```
     * will resolve the 1Password reference if the property contains one, or use the property value as-is otherwise.
     */
    fun providerOrSkip(valueOrReference: String): Provider<String>
}

open class OpGradleExtensionImpl @Inject constructor(
    objects: ObjectFactory,
    private val providers: ProviderFactory,
    private val cacheService: Provider<OpCacheService>
) : OpGradleExtension {

    override val executable: Property<String> = objects.property<String>()
        .convention("op")

    override fun provider(reference: String): Provider<String> {
        val trimmed = reference.trim()
        if (!trimmed.startsWith("op://")) {
            throw GradleException("Invalid 1Password reference: '$reference'. Must start with 'op://'.")
        }

        return cacheService.get().providerForOpReference(
            providers = providers,
            opReference = trimmed,
            opExecutable = executable,
        )
    }

    override fun providerOrSkip(valueOrReference: String): Provider<String> {
        val trimmed = valueOrReference.trim()
        if (!trimmed.startsWith("op://")) {
            return providers.provider { trimmed }
        }
        return provider(trimmed)
    }
}