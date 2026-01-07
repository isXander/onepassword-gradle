package dev.isxander.secrets.onepassword

import dev.isxander.secrets.SecretSourceExtension
import dev.isxander.secrets.SecretSourceExtensionImpl
import org.gradle.api.logging.Logger
import org.gradle.api.model.ObjectFactory
import org.gradle.api.provider.Property
import org.gradle.api.provider.Provider
import org.gradle.api.provider.ProviderFactory
import org.gradle.kotlin.dsl.property
import javax.inject.Inject

const val ONE_PASSWORD_SCHEME = "op"

interface OnePasswordExtension : SecretSourceExtension {
    /**
     * The path to the 1Password CLI executable.
     *
     * Defaults to the value of the Gradle property
     * `dev.isxander.secrets.onepassword.executable` if set.
     * Else, `op`.
     */
    val executable: Property<String>
}

open class OnePasswordExtensionImpl @Inject constructor(
    objects: ObjectFactory,
    private val providers: ProviderFactory,
    private val cacheService: Provider<OnePasswordCacheService>,
    private val logger: Logger,
) : SecretSourceExtensionImpl(providers), OnePasswordExtension {

    override val scheme: String = ONE_PASSWORD_SCHEME

    override val executable: Property<String> = objects.property<String>()
        .convention(providers.gradleProperty("dev.isxander.secrets.onepassword.executable")
            .orElse("op"))

    override fun provider(reference: String): Provider<String> {
        val trimmed = reference.trim()
        if (!trimmed.startsWith("${ONE_PASSWORD_SCHEME}://")) {
            logger.info("Invalid 1Password reference: '$reference'. Must start with '${ONE_PASSWORD_SCHEME}://'.")
            return providers.provider { null }
        }

        return cacheService.get().provider(
            providers = providers,
            opReference = trimmed,
            opExecutable = executable,
        )
    }
}