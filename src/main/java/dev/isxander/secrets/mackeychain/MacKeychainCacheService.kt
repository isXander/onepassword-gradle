package dev.isxander.secrets.mackeychain

import org.gradle.api.provider.Provider
import org.gradle.api.provider.ProviderFactory
import org.gradle.api.services.BuildService
import org.gradle.api.services.BuildServiceParameters
import org.gradle.kotlin.dsl.*
import java.util.concurrent.ConcurrentHashMap

internal abstract class MacKeychainCacheService : BuildService<BuildServiceParameters.None>, AutoCloseable {

    private val cachedProviders: MutableMap<MacKeychainRef, Provider<String>> = ConcurrentHashMap()

    fun provider(
        providers: ProviderFactory,
        keychainRef: MacKeychainRef,
    ): Provider<String> {
        return cachedProviders.computeIfAbsent(keychainRef) {
            providers.of(MacKeychainValueSource::class.java) {
                parameters.`class` = keychainRef.`class`
                parameters.service = keychainRef.service
                parameters.account = keychainRef.account
            }
        }
    }

    override fun close() {
        cachedProviders.clear()
    }
}