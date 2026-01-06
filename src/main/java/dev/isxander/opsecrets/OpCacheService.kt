package dev.isxander.opsecrets

import org.gradle.api.provider.Provider
import org.gradle.api.provider.ProviderFactory
import org.gradle.api.services.BuildService
import org.gradle.api.services.BuildServiceParameters
import org.gradle.kotlin.dsl.*
import java.util.concurrent.ConcurrentHashMap

abstract class OpCacheService : BuildService<BuildServiceParameters.None>, AutoCloseable {

    private val cachedProviders: MutableMap<String, Provider<String>> = ConcurrentHashMap()

    fun providerForOpReference(
        providers: ProviderFactory,
        opReference: String,
        opExecutable: Provider<String>,
    ): Provider<String> {
        return cachedProviders.computeIfAbsent(opReference) {
            providers.of(OpReadValueSource::class.java) {
                parameters.reference = opReference
                parameters.opExecutable = opExecutable
            }
        }
    }

    override fun close() {
        cachedProviders.clear()
    }
}