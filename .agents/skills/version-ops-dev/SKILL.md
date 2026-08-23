---
name: version-ops-dev
description: >-
  Development guidelines, architecture conventions, and workflows for version-ops plugins 
  (conventions, version-tagging, and version-updates).
---

# Version Ops Development Guidelines

## Project Architecture & Plugin Responsibilities

1. **Gradle Composite Builds (`includeBuild`)**:
   - `settings.gradle.kts` uses `pluginManagement { includeBuild("plugins/conventions"); includeBuild("plugins/version-tagging"); includeBuild("plugins/version-updates") }`.
   - Plugins compile live from source on every build execution without requiring version numbers (`version "..."`) or `publishToMavenLocal` steps.

2. **Maven Repository (`mavenLocal`)**:
   - Local Maven repository path is configured in `~/.m2/settings.xml` (`<localRepository>/Users/kurtg/work/m2/repository</localRepository>`).
   - Standard `mavenLocal()` automatically resolves dependencies from `~/work/m2/repository`.

3. **Plugins & Responsibilities**:
   - **`version-ops-settings-conventions`** (`ConventionsSettingsPlugin`): Settings plugin applied in `settings.gradle.kts`. Maps subproject build file names (`${subproject.name}.gradle.kts`) and auto-applies `ConventionsPlugin` to all projects.
   - **`version-ops-conventions`** (`ConventionsPlugin`): Project plugin. Configures JUnit Platform, `junit-platform-launcher` dependencies, IDEA model test sources (`src/testFunctional`), and `testFunctional` tasks.
   - **`version-ops-tagging` / `version-ops-settings-tagging`** (`VersionTaggingPlugin`): Calculates SemVer version from Git tags/status, applies `project.version`, and logs `>> Version: <version>` once for the root project.
   - **`version-ops-updates`** (`VersionsPlugin`): Updates TOML catalogs (`libs.versions.toml`) using a YAML hit/miss cache stored at `.gradle/version-ops/repo-cache.yml`.

4. **Repository Cache System (`.gradle/version-ops/repo-cache.yml`)**:
   - **Hits**: Maps `group:artifact` $\rightarrow$ `repoUrl` for $O(1)$ fast lookups.
   - **Misses**: Records unlisted/missing coordinates to skip unnecessary HTTP requests.
   - **Automatic Invalidation**: Automatically clears the cache if `configured-repos` list changes.
   - **Persistence**: Survives `./gradlew clean` and remains uncommitted in Git.

---

## Core Development Tasks

- **Run all checks & tests**:
  ```bash
  ./gradlew check
  ```
- **Update TOML dependencies**:
  ```bash
  ./gradlew updateDependencies
  ```
- **Clean repository cache**:
  ```bash
  ./gradlew cleanVersionCache
  ```
