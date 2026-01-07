package dev.isxander.secrets

import org.gradle.api.provider.Provider
import java.io.File
import java.io.IOException

internal fun isExecutableNotFound(exception: Exception): Boolean {
    return generateSequence<Throwable>(exception) { it.cause }
        .find { exception ->
            exception is IOException ||
                    exception.message?.contains("No such file or directory", ignoreCase = true) == true ||
                    exception.message?.contains("error=2", ignoreCase = true) == true ||
                    exception.message?.contains("CreateProcess error=2", ignoreCase = true) == true
        } != null
}

internal fun findAbsoluteExecutablePath(
    executableName: String,
    path: String = System.getenv("PATH"),
): String? {
    val pathDirs = path
        .split(File.pathSeparator)
        .map { File(it) }

    // add extra fallbacks for common directories
    val searchDirs = pathDirs + listOf(
        File("/opt/homebrew/bin"),
    )

    val searchPaths = listOf(File(executableName)) +
            searchDirs.map { File(it, executableName) }

    return searchPaths.firstOrNull { it.exists() && it.canExecute() }?.path
}