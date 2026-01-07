# `dev.isxander.secrets`

A Gradle plugin to integrate with various native secret providers.

- Completely lazy with Gradle's `Provider` API
- Configuration-cache friendly
- Per-build caching of secrets
- Supports multiple secret providers

## Usage

```kts
plugins {
    id("dev.isxander.secrets") version "0.1.0"
}

// fetches the passphrase from a gradle property
// if the property is a secret URI for any source, it will be resolved accordingly
// if it is a plain value, it will be used as-is
val passphrase: Provider<String> = secrets.gradleProperty("passphrase")
// the above is equivalent to
providers.gradleProperty("passphrase")
    .flatMap { secrets[it].orElse(it) }

// using the standard 1Password secret reference URI
val awsToken: Provider<String> = onePassword["op://Dev/AWS Token/password"]

// using the mac keychain
// supports both generic-password and internet-password
val secretKey: Provider<String> = macKeychain["mac-keychain://generic-password/com.example.keys/secret"]
```

## Providers

### 1Password

Uses [1Password CLI](https://developer.1password.com/docs/cli/) to fetch secrets from your 1Password vault.

Uses the [1Password Secret Reference](https://developer.1password.com/docs/cli/secret-references/) format.

```kt
onePassword {
    // optional, defaults to "op"
    executable = "/path/to/op"
}
```

Upon resolution, a prompt may be shown to unlock the 1Password vault if it is locked.

### macOS Keychain

Uses the native macOS Keychain to fetch secrets.

A custom URI scheme is used to reference secrets:
```
mac-keychain://<record-type>/<service>/<account>
```
- Where `<record-type>` is either `generic-password` or `internet-password`.
- Where `<service>` is the service name associated with the keychain item. E.g. `com.example.keys`.
- Where `<account>` is the account name associated with the keychain item. E.g. `secret`.

Upon resolution, a system prompt may be shown to enter the user's password to unlock the keychain item.

## Limitations

### Laziness

This plugin is designed to be completely lazy, and it wouldn't work very well if it wasn't.

Eagerly fetching secrets at configuration time would lead to unnecessary prompts and violation of
configuration cache rules.

This means that any consumer of secrets must also be lazy, which excludes some common use-cases,
such as `maven-publish`, where credentials are expected to be available at configuration time.

## Alternatives

- [**1Password Environments**](https://developer.1password.com/docs/environments/local-env-file) allows you to
  have dedicated environments you can then mount to a local `.env` file, which can be read by Gradle both
  eagerly and lazily.
- **CI Publishing** removes any need for local secrets management, as the CI environment can provide
  the necessary secrets directly to the build process.