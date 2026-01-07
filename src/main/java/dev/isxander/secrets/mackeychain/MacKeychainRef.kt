package dev.isxander.secrets.mackeychain

import org.gradle.api.GradleException
import java.net.URI
import java.net.URISyntaxException

internal data class MacKeychainRef(
    val `class`: String,
    val service: String,
    val account: String,
) {
    override fun toString(): String {
        return "${MAC_KEYCHAIN_SCHEME}://${`class`}/$service#$account"
    }

    companion object {
        fun parse(uriString: String): MacKeychainRef {
            val uri = try {
                URI(uriString)
            } catch (_: URISyntaxException) {
                throw IllegalArgumentException("Invalid URI: '$uriString'.")
            }

            if (uri.scheme != MAC_KEYCHAIN_SCHEME) {
                throw IllegalArgumentException("Invalid uri: '$uri'. Must be 'mackeychain' scheme.")
            }
            val `class` = uri.authority
            if (`class` !in listOf("generic-password", "internet-password")) {
                throw GradleException("Invalid class: '${`class`}. Must be `internet-password` or `generic-password`.")
            }

            val path = uri.path.substring(1)
            val pathSegments = path.split('/')

            if (pathSegments.size != 2) {
                throw GradleException("Invalid path: '$uriString'.")
            }

            val service = pathSegments[0]
            val account = pathSegments[1]

            return MacKeychainRef(`class`, service, account)
        }
    }
}