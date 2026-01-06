# onepassword-gradle

A Gradle plugin to integrate 1Password secrets into your build process.

- Completely lazy with Gradle's `Provider` API
- Configuration-cache friendly

When a `onepassword-gradle` provider is resolved, it will invoke the 1Password CLI to fetch the secret value.
1Password Desktop will open a window prompting you to unlock your vault if it is locked.

## Usage

```kts
plugins {
    id("dev.isxander.onepassword-gradle") version "0.1.0"
}

onePassword {
    // Optional: override default path to the 1Password CLI executable (defaults to "op" assuming it's in your PATH)
    executable = "/path/to/op"
}

myCoolPublishingPlugin {
    // Use the 1Password provider to lazily fetch the API key at build time
    apiKey = onePassword.provider("op://Vault/my_item/api_key")
    
    // Pair with Gradle's other providers
    // The following will read the Gradle property, and then fetch the secret from 1Password
    // if the property is not a 1Password reference, it will return the value of the property directly.
    // hence "providerOrSkip".
    apiKey = providers.gradleProperty("api.key")
        .flatMap { onePassword.providerOrSkip(it) }
}
```