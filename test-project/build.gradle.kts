plugins {
    id("dev.isxander.secrets")
}

secrets.gradleProperty("modrinth.key").get().let { println(it) }

// provider that directly fetches from macOS keychain
macKeychain["mac-keychain://generic-password/dev.isxander.test/key2"]
// provider that directly fetches from 1Password CLI
onePassword["op://Dev/Modrinth/key"]

// provider that fetches a gradle property
// if that gradle property matches one of the source schemas,
// if fetches, else, provides the gradle property directly
providers.gradleProperty("modrinth.key")
    .flatMap { secrets[it].orElse(it) }

