---
name: version-ops-dev
description: >-
  Development guidelines, architecture conventions, and workflows for version-ops plugins 
  (conventions, version-tagging, and version-updates).
---

# Version Ops Development Guidelines

## Project Architecture & Plugin Responsibilities

1. **Gradle Multi-Project & Composite Build Integration**:
   - `settings.gradle.kts` uses `pluginManagement { includeBuild("plugins/conventions"); includeBuild("plugins/version-tagging"); includeBuild("plugins/version-updates") }` for live in-memory plugin compilation without `publishToMavenLocal`.
   - `settings.gradle.kts` also uses `include("plugins:conventions", "plugins:version-tagging", "plugins:version-updates")` so standard Gradle tasks (`publishToMavenLocal`, `check`, `build`) execute natively across all 3 plugin subprojects.

2. **Maven Repository (`mavenLocal`)**:
   - Local Maven repository path is configured in `~/.m2/settings.xml` (`<localRepository>/Users/kurtg/work/m2/repository</localRepository>`).
   - Standard `mavenLocal()` automatically resolves dependencies from `~/work/m2/repository`.

3. **Plugins & DSL Extensions**:
   - **`version-ops-conventions`** (`ConventionsPlugin`): Settings plugin applied in `settings.gradle.kts`. Maps subproject build file names (`${subproject.name}.gradle.kts`) and auto-applies `ConventionProjectPlugin` to all projects. Extension DSL block: `conventions { applyKtsBuildFileNames.set(true) }`.
   - **`version-ops-project-conventions`** (`ConventionProjectPlugin`): Project plugin applied in `build.gradle.kts`. Configures JUnit Platform, `junit-platform-launcher` dependencies, IDEA model test sources (`src/testFunctional`), and `testFunctional` tasks.
   - **`version-ops-tagging` / `version-ops-settings-tagging`** (`VersionTaggingPlugin`): Calculates SemVer version from Git tags/status, applies `project.version`, logs `>> Version: <version>` once for the root project, and handles release tagging and pushing. Extension DSL block: `versionOpsTagging { defaultVersion.set("0.0.0"); strictSemVer.set(true); logVersion.set(true); bumpLevel.set("patch"); createTag(); pushTag(enabled = true, remote = "origin") }`.
   - **`version-ops-updates`** (`VersionsPlugin`): Updates TOML catalogs (`libs.versions.toml`) using a YAML hit/miss cache stored at `.gradle/version-ops/repo-cache.yml`. Extension DSL block: `versionOps { minAgeHours.set(24); ignoreMaturationForRepos.set(...); bypassMaturationForKeys.set(...) }`.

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
- **Publish all plugin subprojects to mavenLocal**:
  ```bash
  ./gradlew publishToMavenLocal
  ```
- **Update TOML dependencies**:
  ```bash
  ./gradlew updateDependencies
  ```
- **Clean repository cache**:
  ```bash
  ./gradlew cleanVersionCache
  ```
- **Trigger release build & tag**:
  ```bash
  ./gradlew publishToMavenLocal -Pvops.release=patch
  ```
