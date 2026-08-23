# Version Ops Gradle Plugins

A collection of Gradle plugins for version management, project conventions, and release automation.

---

## Included Plugins

### 1. Settings Conventions Plugin (`version-ops-settings-conventions`)

Applied in `settings.gradle.kts` to handle settings-level conventions such as automatic subproject build script name
detection.

```kotlin
plugins {
    id("version-ops-settings-conventions")
}

versionOps {
    // Enable or disable subproject build file name auto-detection (defaults to true)
    applyKtsBuildFileNames.set(true)
}
```

* **Build Script Auto-Detection**: Auto-detects `${subproject.name}.gradle.kts`, `${subproject.name}.gradle`,
  `build.gradle.kts`, or `build.gradle`. Logs a warning if no build file is found.

---

### 2. Version Conventions Plugin (`version-ops-conventions`)

Configures test conventions when `java` (or `kotlin("jvm")`) plugin is applied, including functional test source sets,
JUnit Platform defaults, and IDE/Gradle Plugin integrations.

```kotlin
plugins {
    id("version-ops-conventions")
}

versionOps {
    // Enable or disable functional test source set and task creation (defaults to true)
    enableFunctionalTestSourceSet.set(true)

    // Customize functional test source set and task name (defaults to "testFunctional" 
    // so main, test, and testFunctional sort alphabetically in the IDE)
    functionalTestName.set("testFunctional")

    // Enable or disable automatic creation of source directories on disk if missing (defaults to true)
    createSourceDirectories.set(true)

    // Enable or disable automatic JUnit Platform configuration & launcher dependency (defaults to true)
    useJUnitPlatform.set(true)

    // Enable or disable IntelliJ IDEA test sources integration (defaults to true)
    configureIdea.set(true)
}
```

* **Conditional Activation**: Only configures conventions when the `java` plugin (or `kotlin("jvm")` /
  `java-gradle-plugin`) is applied.
* **Source Set & Task**: Registers the configured source set (default `testFunctional`) and `Test` task.
* **Configurations**: Sets up configuration inheritance (`testFunctionalImplementation` extends `testImplementation`,
  `testFunctionalRuntimeOnly` extends `testRuntimeOnly`).
* **JUnit Platform**: Automatically configures `useJUnitPlatform()` for all `Test` tasks and adds
  `org.junit.platform:junit-platform-launcher` to `testRuntimeOnly`.
* **IDE & Gradle Plugin**: Automatically configures IntelliJ IDEA test sources (`idea`) and `java-gradle-plugin`
  metadata if enabled.

---

### 3. Version Tagging Plugin (`version-ops-tagging`)

Automatically calculates the project `version` using JGit based on Git branch tags and working tree status.

```kotlin
// In settings.gradle.kts (Recommended) or build.gradle.kts
plugins {
    id("version-ops-tagging")
}

versionOps {
    // Default base version when no Git tags exist on current branch (defaults to "0.0.0")
    defaultVersion.set("0.0.0")

    // Strips leading 'v'/'V' from Git tags (e.g., v1.0.0 -> 1.0.0) for strict SemVer compatibility (defaults to true)
    stripVPrefix.set(true)

    // Enable or disable console lifecycle log ">> Version: <version>" (defaults to true)
    logVersion.set(true)
}
```

* **Settings & Project Plugin Dual Support**: Can be applied in `settings.gradle.kts` (recommended for multi-project
  builds) or in `build.gradle.kts`.
* **Git `v`-Tag Support**: Automatically discovers standard Git `v`-prefixed tags (e.g., `v1.0.0`, `v0.0.1`).
* **Strict SemVer Compliance**: Strips leading `'v'` by default so `project.version` is a valid numerical SemVer version
  string (`v1.0.0` $\rightarrow$ `1.0.0`).
* **Clean Working Tree**: Sets `project.version = "<latest-tag>"` (e.g., `1.0.0`).
* **Dirty Working Tree**: Sets `project.version = "<latest-tag-next-patch>-SNAPSHOT"` (e.g., `1.0.1-SNAPSHOT`).

---

### 4. Version Updates Plugin (`version-ops-updates`)

Scans dependency declarations and updates version properties in `gradle/libs.versions.toml` and `gradle.properties`.

```kotlin
plugins {
    id("version-ops-updates")
}

versionOps {
    updateMajor.set(false)
    updateMinor.set(true)
    updatePatch.set(true)
}
```

---

## Building and Testing

### Run Tests Across All Modules

```bash
./gradlew check
```

### Publish Plugins to Local Maven Repository

```bash
./gradlew publishToMavenLocal
```
