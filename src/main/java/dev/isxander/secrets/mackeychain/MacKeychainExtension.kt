package dev.isxander.secrets.mackeychain

import dev.isxander.secrets.SecretSourceExtension
import dev.isxander.secrets.SecretSourceExtensionImpl
import org.gradle.api.logging.Logger
import org.gradle.api.provider.Provider
import org.gradle.api.provider.ProviderFactory
import javax.inject.Inject

const val MAC_KEYCHAIN_SCHEME = "mac-keychain"

interface MacKeychainExtension : SecretSourceExtension {
    // no configuration options for this one
}

internal open class MacKeychainExtensionImpl @Inject constructor(
    private val providers: ProviderFactory,
    private val cacheService: Provider<MacKeychainCacheService>,
    private val logger: Logger
) : SecretSourceExtensionImpl(providers), MacKeychainExtension {
    override val scheme: String = MAC_KEYCHAIN_SCHEME

    override fun provider(reference: String): Provider<String> {
        val trimmed = reference.trim()
        if (!trimmed.startsWith("${MAC_KEYCHAIN_SCHEME}://")) {
            logger.info("Invalid Mac Keychain reference: '$reference'. Must start with '${MAC_KEYCHAIN_SCHEME}://'. Returning null.")
            return providers.provider { null }
        }

        val ref = MacKeychainRef.parse(trimmed)

        return cacheService.get().provider(
            providers = providers,
            keychainRef = ref,
        )
    }
}