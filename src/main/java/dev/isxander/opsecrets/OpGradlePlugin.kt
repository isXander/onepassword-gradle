package dev.isxander.opsecrets

import org.gradle.api.Plugin
import org.gradle.api.Project

class OpGradlePlugin : Plugin<Project> {
    override fun apply(target: Project) {
        val cacheServiceProvider = target.gradle.sharedServices.registerIfAbsent(
            "opSecretsCache",
            OpCacheService::class.java
        ) { }
        val extension = target.extensions.create(
            OpGradleExtension::class.java,
            "onePassword",
            OpGradleExtensionImpl::class.java,
            target.providers,
            cacheServiceProvider,
        )
    }
}