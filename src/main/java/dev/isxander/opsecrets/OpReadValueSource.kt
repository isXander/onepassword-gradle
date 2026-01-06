package dev.isxander.opsecrets

import org.gradle.api.GradleException
import org.gradle.api.provider.Property
import org.gradle.api.provider.ValueSource
import org.gradle.api.provider.ValueSourceParameters
import org.gradle.process.ExecOperations
import java.io.ByteArrayOutputStream
import java.nio.charset.StandardCharsets
import javax.inject.Inject

abstract class OpReadValueSource : ValueSource<String, OpReadValueSource.Parameters> {

    interface Parameters : ValueSourceParameters {
        val reference: Property<String>
        val opExecutable: Property<String>
    }

    @get:Inject
    abstract val execOperations: ExecOperations

    override fun obtain(): String {
        val reference = parameters.reference.get()
        val opExecutable = parameters.opExecutable.getOrElse("op")

        val standardOutput = ByteArrayOutputStream()
        val errorOutput = ByteArrayOutputStream()

        val execResult = try {
            execOperations.exec {
                this@exec.isIgnoreExitValue = true
                this@exec.commandLine(opExecutable, "read", reference)
                this@exec.standardOutput = standardOutput
                this@exec.errorOutput = errorOutput
            }
        } catch (e: Exception) {
            throw mapExecFailureToFriendlyError(opExecutable, reference, e)
        }

        val outputText = standardOutput.toString(StandardCharsets.UTF_8).trimEnd()
        if (execResult.exitValue == 0) {
            return outputText
        }

        val errorText = errorOutput.toString(StandardCharsets.UTF_8).trimEnd()
        throw GradleException(
            buildString {
                appendLine("Failed to resolve 1Password secret via `op read`.")
                appendLine("Reference: $reference")
                appendLine("Exit code: ${execResult.exitValue}")
                if (errorText.isNotBlank()) {
                    appendLine("op stderr:")
                    appendLine(errorText.lineSequence().take(12).joinToString("\n"))
                }
                appendLine()
                appendLine("Fixes:")
                appendLine("- Ensure the 1Password CLI is installed and on PATH.")
                appendLine("- Ensure 1Password desktop app integration is enabled and you’re authorised.")
                appendLine("- Or set OP_SERVICE_ACCOUNT_TOKEN for headless runs.")
            }
        )
    }

    private fun mapExecFailureToFriendlyError(
        executable: String,
        reference: String,
        exception: Exception
    ): GradleException {

        val message = when {
            isExecutableNotFound(exception) -> """
                1Password CLI executable '$executable' was not found.
    
                This plugin requires the 1Password CLI to be installed and available on PATH.
    
                Ubuntu / Debian:
                  sudo apt install 1password-cli
    
                macOS (Homebrew):
                  brew install 1password-cli
                  
                Windows:
                  winget install 1password-cli
    
                Verify installation with:
                  $executable --version
    
                Reference that failed:
                  $reference
            """.trimIndent()

            else -> """
                Failed to execute '$executable read' while resolving a 1Password secret.
    
                Reference:
                  $reference
    
                Underlying error:
                  ${exception.message}
            """.trimIndent()
        }

        return GradleException(message, exception)
    }

    private fun isExecutableNotFound(exception: Exception): Boolean {
        return generateSequence<Throwable>(exception) { it.cause }
            .find { exception ->
                exception is java.io.IOException ||
                        exception.message?.contains("No such file or directory", ignoreCase = true) == true ||
                        exception.message?.contains("error=2", ignoreCase = true) == true ||
                        exception.message?.contains("CreateProcess error=2", ignoreCase = true) == true
            } != null
    }
}