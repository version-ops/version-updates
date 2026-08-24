# Version Ops Updates Plugin

`version-updates` is a Gradle plugin for managing and updating dependency versions in `gradle/libs.versions.toml` catalog files and `gradle.properties`.

> **Note**: For project conventions and Git version tagging, see the standalone [`version-conventions`](../version-conventions) and [`version-tagging`](../version-tagging) repositories.

---

## Features

- **Version Catalog Updates**: Scans dependency declarations and updates version properties in `gradle/libs.versions.toml`.
- **Property File Updates**: Updates version definitions in `gradle.properties`.
- **Configurable Update Levels**: Supports selectively allowing major, minor, or patch version updates.

---

## Usage

### Apply to Project (`build.gradle.kts`)

```kotlin
plugins {
    id("version-ops-updates") version "0.1.0-SNAPSHOT"
}

versionOps {
    tomlFiles.setFrom(file("gradle/libs.versions.toml"))
}
```

---

## Extension Properties Reference

| Property | Type | Default | Description |
| :--- | :--- | :--- | :--- |
| `tomlFiles` | `ConfigurableFileCollection` | `"gradle/libs.versions.toml"` | Version catalog TOML files to scan and update. |

---

## Building and Testing

### Run Tests

```bash
./gradlew check
```

### Publish to Local Maven Repository

```bash
./gradlew publishToMavenLocal
```
