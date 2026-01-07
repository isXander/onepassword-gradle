package dev.isxander.secrets.mackeychain

import dev.isxander.secrets.isExecutableNotFound
import org.gradle.api.GradleException
import org.gradle.api.provider.Property
import org.gradle.api.provider.ValueSource
import org.gradle.api.provider.ValueSourceParameters
import org.gradle.process.ExecOperations
import java.io.ByteArrayOutputStream
import java.nio.charset.StandardCharsets
import javax.inject.Inject

internal abstract class MacKeychainValueSource : ValueSource<String, MacKeychainValueSource.Parameters> {

    interface Parameters : ValueSourceParameters {
        val `class`: Property<String>
        val service: Property<String>
        val account: Property<String>
    }

    @get:Inject
    abstract val execOperations: ExecOperations

    override fun obtain(): String {
        val ref = MacKeychainRef(
            parameters.`class`.get(),
            parameters.service.get(),
            parameters.account.get()
        )
        val standardOutput = ByteArrayOutputStream()
        val errorOutput = ByteArrayOutputStream()

        val execResult = try {
            execOperations.exec {
                this@exec.isIgnoreExitValue = true
                this@exec.commandLine(
                    "security", "find-${ref.`class`}",
                    "-s", ref.service,
                    "-a", ref.account,
                    "-w", // write to stdout
                )
                this@exec.standardOutput = standardOutput
                this@exec.errorOutput = errorOutput
            }
        } catch (e: Exception) {
            throw mapExecFailureToFriendlyError(ref.toString(), e)
        }

        val outputText = standardOutput.toString(StandardCharsets.UTF_8).trimEnd()
        if (execResult.exitValue == 0) {
            return outputText
        }

        val errorText = errorOutput.toString(StandardCharsets.UTF_8).trimEnd()
        throw GradleException(
            buildString {
                appendLine("Failed to resolve macOS Keychain secret via `security find-${ref.`class`}`.")
                appendLine("URI: $ref")
                appendLine("Exit code: ${execResult.exitValue}")
                if (errorText.isNotBlank()) {
                    appendLine("security stderr:")
                    appendLine(errorText.lineSequence().take(12).joinToString("\n"))
                }
                appendLine()
                appendLine("Fixes:")
                appendLine("- Ensure that the keychain key specified exists.")
            }
        )
    }

    private fun mapExecFailureToFriendlyError(
        uri: String,
        exception: Exception
    ): GradleException {

        val message = when {
            isExecutableNotFound(exception) -> """
                `security` executable not found. Maybe this isn't on macOS?
    
                The macOS Keychain provider requires macOS.
                
                URI that failed:
                  $uri
            """.trimIndent()

            else -> """
                Failed to execute while resolving a macOS Keychain item.
    
                URI:
                  $uri
    
                Underlying error:
                  ${exception.message}
            """.trimIndent()
        }

        return GradleException(message, exception)
    }
}