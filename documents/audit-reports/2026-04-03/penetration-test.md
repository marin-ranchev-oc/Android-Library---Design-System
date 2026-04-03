# Penetration Test -- 2026-04-03

## Stamsoft Design System Library (Android / KMP)

| Field | Value |
|---|---|
| **Target** | `Android-Library---Design-System` (branch: `main`) |
| **Type** | Code-level penetration test (follow-up) |
| **Date** | 2026-04-03 |
| **Tester** | Senior Penetration Tester (Authorized Engagement) |
| **Previous Test** | 2026-02-28 |
| **Scope** | Supply chain, credential leakage, runtime safety, build integrity, intent injection, backup extraction, dependency supply chain |

---

## Executive Summary

This is a follow-up penetration test of the Stamsoft Design System Library, previously tested on 2026-02-28. Since the prior assessment, the codebase underwent a **major architectural refactor** (commit `85904c0`, 2026-03-13): the library was migrated from a single-platform Android library to a **Kotlin Multiplatform (KMP)** project targeting Android and iOS. This refactor replaced all 7 original source files with 16 new files under a `commonMain` source set and added a `sample-android` demo application.

The refactor **resolved 3 of 5 findings** from the previous test. The unsafe `Activity` cast (PT-002), the mutable `Colors.background` (PT-004), and the insecure credential fallbacks (PT-005) were eliminated during the rewrite. **2 findings persist** in modified form: the `.gitignore` is present but critically incomplete (PT-001), and the Gradle wrapper still lacks integrity verification (PT-003). **2 new findings** were identified: the sample app enables full backup extraction, and the `maven-publish` plugin is loaded without any publication configuration, creating a dangling supply chain vector.

**Result: 4 findings total** -- 2 PERSISTENT (first-found 2026-02-28), 2 NEW.

---

## Vulnerability Matrix

| ID | Title | Severity | CVSS 3.1 | Status | First Found |
|---|---|---|---|---|---|
| PT-001 | Incomplete `.gitignore` -- Credential and IDE Leakage Vector | **HIGH** | 7.7 | PERSISTENT | 2026-02-28 |
| PT-003 | Gradle Wrapper JAR Lacks Integrity Verification | **MEDIUM** | 6.3 | PERSISTENT | 2026-02-28 |
| PT-006 | Sample App Enables Full Backup Extraction (`allowBackup="true"`) | **MEDIUM** | 5.2 | NEW | 2026-04-03 |
| PT-007 | Dangling `maven-publish` Plugin Without Repository Configuration | **LOW** | 3.1 | NEW | 2026-04-03 |

### Resolved Findings from 2026-02-28

| ID | Title | Previous Severity | Status | Resolution |
|---|---|---|---|---|
| PT-002 | Unsafe `Activity` Cast in `MyApplicationTheme` | HIGH | **RESOLVED** | KMP refactor removed all platform-specific code from the theme composable. `DesignSystemTheme` and `MyApplicationTheme` in the new `DesignSystemTheme.kt` no longer access `view.context`, `Activity.window`, or status/navigation bar colors. The theme is now a pure `CompositionLocalProvider` + `MaterialTheme` wrapper with no `SideEffect` block. |
| PT-004 | Mutable `Colors.background` in Data Class | MEDIUM | **RESOLVED** | The `Colors` data class was replaced by `DSColorTokens` (in `ColorTokens.kt`). All 25 properties are declared as `val` (immutable). No mutable fields exist. |
| PT-005 | Insecure Environment Variable Fallback for Publishing Credentials | MEDIUM | **RESOLVED** | The GitHub Packages `credentials {}` block with `System.getenv("USERNAME")` and `System.getenv("GITHUB_TOKEN")` fallbacks was removed during the KMP refactor. The current `designsystem/build.gradle.kts` retains the `maven-publish` plugin but defines no `publishing {}` block with repository or credentials configuration. See PT-007 for the residual concern. |

---

## Detailed Findings

---

### PT-001: Incomplete `.gitignore` -- Credential and IDE Leakage Vector (PERSISTENT)

**Severity:** HIGH (downgraded from CRITICAL -- the file now exists but is insufficient)
**CVSS 3.1 Score:** 7.7 (AV:N/AC:L/PR:N/UI:N/S:C/C:H/I:N/A:N -- adjusted for partial mitigation)
**Status:** PERSISTENT (first found 2026-02-28)

**File:** `/.gitignore`

#### Description

The 2026-02-28 test found that no `.gitignore` file existed at all. This was partially remediated -- a `.gitignore` was added in commit `85904c0` (2026-03-13). However, the file contains only 4 entries:

```gitignore
.gradle/
build/
**/build/
.DS_Store
```

This is **critically incomplete** for an Android/KMP project with a `maven-publish` plugin. The following sensitive file patterns are **not excluded**:

| Missing Pattern | Risk |
|---|---|
| `local.properties` | Contains `sdk.dir` and commonly `gpr.user`/`gpr.key` GitHub PATs |
| `*.env` / `.env.*` | Environment configuration files with secrets |
| `.idea/` | IDE state, potentially workspace-specific tokens, database passwords in data source configs |
| `*.iml` | IntelliJ module files exposing local filesystem paths |
| `*.jks` / `*.keystore` | Signing keys |
| `keystore.properties` | Signing key passwords |
| `*.hprof` | Heap dumps that may contain in-memory credentials |
| `captures/` | Android Profiler captures |

#### Attack Scenario

The scenario from the original 2026-02-28 report remains valid. Although `build/` and `.gradle/` are now excluded, a developer running `git add .` will still stage `local.properties` (which is created automatically by Android Studio and commonly contains GitHub PATs for package publishing), `.idea/` contents, and any keystore files.

#### Evidence

```
$ cat .gitignore
.gradle/
build/
**/build/
.DS_Store
```

No `local.properties`, `.idea/`, `*.jks`, `*.keystore`, `*.env`, or IDE file patterns present.

#### Remediation

Extend the `.gitignore` to cover the patterns listed in the 2026-02-28 report. At minimum:

```gitignore
# Existing
.gradle/
build/
**/build/
.DS_Store

# Local configuration (contains credentials)
local.properties
*.env
.env.*

# IDE
.idea/
*.iml

# Signing
*.jks
*.keystore
keystore.properties

# Profiler
*.hprof
captures/
```

**Priority:** High. The most common credential leakage vector (`local.properties`) remains unprotected.

---

### PT-003: Gradle Wrapper JAR Lacks Integrity Verification (PERSISTENT)

**Severity:** MEDIUM
**CVSS 3.1 Score:** 6.3 (AV:N/AC:H/PR:H/UI:N/S:C/C:H/I:H/A:N)
**Status:** PERSISTENT (first found 2026-02-28)

**File:** `gradle/wrapper/gradle-wrapper.properties`

#### Description

This finding is unchanged from the 2026-02-28 report. The Gradle version was updated from 8.10.2 to 8.13 during the KMP refactor, but the `distributionSha256Sum` property was not added:

```properties
#Wed Jun 04 14:42:07 EEST 2025
distributionBase=GRADLE_USER_HOME
distributionPath=wrapper/dists
distributionUrl=https\://services.gradle.org/distributions/gradle-8.13-bin.zip
zipStoreBase=GRADLE_USER_HOME
zipStorePath=wrapper/dists
```

The `gradlew` script (185 lines) is an **older version** that lacks the `sha256sum`/`shasum` JAR validation logic present in Gradle 8.x+ generated wrapper scripts. Modern `gradlew` scripts (typically 240+ lines) include a `validate_wrapper_jar()` function. This script has none.

The `gradle-wrapper.jar` itself (SHA-256: `e996d452d2645e70c01c11143ca2d3742734a28da2bf61f25c82bdc288c9e637`, 59,203 bytes) was carried over from the original project and was **not regenerated** when Gradle was updated from 8.10.2 to 8.13. The JAR contents listing shows only standard `org.gradle.wrapper.*` and `org.gradle.cli.*` classes with no anomalous entries, so no tampering is evident. However, the mismatch between the wrapper properties (targeting Gradle 8.13) and the JAR (from the Gradle 8.10.2 era) means the wrapper script and JAR are out of sync with the distribution.

No CI pipeline (GitHub Actions or otherwise) was found in the repository, so there is no automated Gradle Wrapper Validation action in place.

#### Evidence

```
$ grep "distributionSha256Sum" gradle/wrapper/gradle-wrapper.properties
# (no output)

$ shasum -a 256 gradle/wrapper/gradle-wrapper.jar
e996d452d2645e70c01c11143ca2d3742734a28da2bf61f25c82bdc288c9e637

$ wc -c gradle/wrapper/gradle-wrapper.jar
59203 bytes

$ grep -c "sha256\|checksum\|validate\|verify" gradlew
0
```

#### Remediation

Same as the 2026-02-28 recommendation:

1. Regenerate the wrapper to ensure JAR/script/properties are all in sync:
   ```bash
   ./gradlew wrapper --gradle-version=8.13 --distribution-type=bin
   ```

2. Add the `distributionSha256Sum` to `gradle-wrapper.properties`:
   ```properties
   distributionSha256Sum=<obtain from https://gradle.org/release-checksums/>
   ```

3. Add a GitHub Actions workflow with the Gradle Wrapper Validation action:
   ```yaml
   - name: Validate Gradle Wrapper
     uses: gradle/actions/wrapper-validation@v4
   ```

**Priority:** Medium. No signs of tampering, but the infrastructure to detect tampering is absent.

---

### PT-006: Sample App Enables Full Backup Extraction (`allowBackup="true"`) (NEW)

**Severity:** MEDIUM
**CVSS 3.1 Score:** 5.2 (AV:P/AC:L/PR:N/UI:N/S:U/C:H/I:L/A:N)
**Status:** NEW

**File:** `sample-android/src/main/AndroidManifest.xml`, line 4

#### Description

The `sample-android` module's `AndroidManifest.xml` declares `android:allowBackup="true"`:

```xml
<application
    android:allowBackup="true"
    android:label="Design System Sample"
    android:supportsRtl="true"
    android:theme="@android:style/Theme.Material.Light.NoActionBar">
```

When `allowBackup="true"`, the Android system allows any user with ADB access (USB debugging enabled) to extract the application's entire private data directory using `adb backup`. On non-rooted devices, this includes shared preferences, databases, and files in the app's internal storage.

While the sample app itself currently stores no sensitive data, the concern is twofold:

1. **Template propagation:** Developers creating new apps from this sample will inherit `allowBackup="true"` as a default, potentially exposing their application's sensitive data.
2. **Future sample expansion:** If the sample app is extended with features that store data (e.g., a token for testing GitHub Packages authentication, user preferences, cached API responses), that data becomes extractable.

Additionally, the `sample-android` app targets `targetSdk = 36`. Starting from Android 12 (API 31), Google recommends using `android:dataExtractionRules` for fine-grained backup control. The manifest does not declare this attribute, meaning the app falls back to the permissive `allowBackup` behavior.

#### Attack Scenario

1. A developer clones this repository and extends the sample app for internal testing, adding API keys or auth tokens.
2. The developer's Android device has USB debugging enabled (common during development).
3. An attacker with physical access to the device (or a malicious app with `android.permission.BACKUP` on rooted devices) extracts the app's data:
   ```bash
   adb backup -f backup.ab com.stamsoft.designsystem.sample.android
   ```
4. The attacker decompresses the backup and reads stored credentials.

#### Evidence

```xml
<!-- sample-android/src/main/AndroidManifest.xml -->
<application
    android:allowBackup="true"  <!-- LINE 4 -->
```

No `android:dataExtractionRules` or `android:fullBackupContent` attribute is present.

#### Remediation

Disable backup or define explicit extraction rules:

**Option A -- Disable backup (recommended for sample/demo apps):**
```xml
<application
    android:allowBackup="false"
    ...>
```

**Option B -- Fine-grained rules (for production apps using this as a template):**
```xml
<application
    android:allowBackup="true"
    android:dataExtractionRules="@xml/data_extraction_rules"
    android:fullBackupContent="@xml/backup_rules"
    ...>
```

**Priority:** Medium. The sample app is not a production artifact, but it serves as a template that developers will copy.

---

### PT-007: Dangling `maven-publish` Plugin Without Repository Configuration (NEW)

**Severity:** LOW
**CVSS 3.1 Score:** 3.1 (AV:L/AC:H/PR:L/UI:N/S:U/C:N/I:L/A:N)
**Status:** NEW

**File:** `designsystem/build.gradle.kts`, line 8

#### Description

The `designsystem/build.gradle.kts` applies the `maven-publish` plugin on line 8:

```kotlin
plugins {
    alias(libs.plugins.kotlinMultiplatform)
    alias(libs.plugins.androidLibrary)
    alias(libs.plugins.composeMultiplatform)
    alias(libs.plugins.composeCompiler)
    id("maven-publish")  // LINE 8
}
```

However, no `publishing {}` block with repository configuration or credentials exists in the file. The old GitHub Packages configuration was removed during the KMP refactor (resolving PT-005), but the plugin declaration was left behind.

The Kotlin Multiplatform plugin, combined with `maven-publish`, automatically creates publication tasks. The `publishLibraryVariants("debug", "release")` on line 20 configures which Android variants to publish. Without a `repositories {}` block, the only default target is `mavenLocal` (`~/.m2/repository`).

This creates two concerns:

1. **Accidental local repository poisoning:** Running `./gradlew publishToMavenLocal` publishes `com.stamsoft:designsystem:0.1.0-local` to the local Maven cache. If another project on the same machine depends on `com.stamsoft:designsystem`, it may silently resolve to this local artifact instead of the intended remote one. The version string `0.1.0-local` mitigates this somewhat but does not eliminate the risk if a consuming project uses a loose version range.

2. **Incomplete removal invites re-addition:** A developer seeing the `maven-publish` plugin may add a `publishing {}` block re-introducing the insecure credential pattern (PT-005) without reviewing the prior security findings.

#### Evidence

```kotlin
// designsystem/build.gradle.kts
plugins {
    // ...
    id("maven-publish")  // Plugin applied
}

group = "com.stamsoft"
version = "0.1.0-local"

kotlin {
    androidTarget {
        publishLibraryVariants("debug", "release")  // Publications configured
    }
    // ...
}

// No publishing {} block -- no repositories, no credentials
```

#### Remediation

Either remove the `maven-publish` plugin entirely (if publishing is not currently needed), or add a properly secured `publishing {}` block:

**Option A -- Remove (recommended if not actively publishing):**
```kotlin
plugins {
    alias(libs.plugins.kotlinMultiplatform)
    alias(libs.plugins.androidLibrary)
    alias(libs.plugins.composeMultiplatform)
    alias(libs.plugins.composeCompiler)
    // Remove: id("maven-publish")
}
```
Also remove `publishLibraryVariants("debug", "release")` from the `androidTarget` block.

**Option B -- Configure securely (if publishing is needed):**
```kotlin
publishing {
    repositories {
        maven {
            name = "GitHubPackages"
            url = uri("https://maven.pkg.github.com/Stamsoft-ltd/Android-Library---Design-System")
            credentials {
                username = project.findProperty("gpr.user") as String?
                    ?: System.getenv("GPR_USER")
                    ?: throw GradleException("Publishing credentials not configured.")
                password = project.findProperty("gpr.key") as String?
                    ?: System.getenv("GPR_KEY")
                    ?: throw GradleException("Publishing credentials not configured.")
            }
        }
    }
}
```

**Priority:** Low. No immediate exploit, but the dangling plugin increases the risk of misconfiguration.

---

## Additional Observations (Informational)

### OBS-005: No CI/CD Pipeline Detected

**Severity:** Informational

No `.github/workflows/`, `.gitlab-ci.yml`, or other CI configuration was found in the repository or its git history. The absence of CI means:
- No automated build verification on PRs.
- No automated Gradle Wrapper Validation (reinforcing PT-003).
- No automated dependency vulnerability scanning.
- No linting or static analysis enforcement.

For a library consumed by other applications, CI is an important supply chain integrity measure.

### OBS-006: `staticCompositionLocalOf` Used for All Theme Locals

**File:** `designsystem/src/commonMain/kotlin/com/stamsoft/designsystem/theme/Locals.kt`
**Severity:** Informational

All 6 `CompositionLocal` declarations use `staticCompositionLocalOf`, which does not trigger recomposition on value changes. This is intentional and correct for design system tokens that are set once at the theme root. The `LocalDSColors` entry has an error-throwing default (`error("DSColorTokens must be provided")`), which will crash at runtime if the theme is not provided. The other 5 locals have safe defaults. This is a reasonable design choice but consuming apps should be aware of the hard requirement to provide color tokens.

### OBS-007: Identical Dark/Light Color Scheme Mapping

**File:** `designsystem/src/commonMain/kotlin/com/stamsoft/designsystem/theme/ColorScheme.kt`
**Severity:** Informational

The `DSColorTokens.toColorScheme()` function produces identical `darkColorScheme()` and `lightColorScheme()` output -- both branches use the same token values. The only difference is the Material 3 base defaults that `darkColorScheme()` vs. `lightColorScheme()` provide for any colors not explicitly overridden. Since all 23 color slots are explicitly set, the `isDarkTheme` parameter effectively has no impact on the resulting `ColorScheme`. This suggests the library expects consuming apps to provide separate `DSColorTokens` instances for light and dark themes, but there is no API guidance or enforcement for this pattern.

### OBS-008: `MyApplicationTheme` Is a Direct Delegation to `DesignSystemTheme`

**File:** `designsystem/src/commonMain/kotlin/com/stamsoft/designsystem/theme/DesignSystemTheme.kt`, lines 46-67
**Severity:** Informational

`MyApplicationTheme` is an exact pass-through to `DesignSystemTheme` with no additional behavior. The name `MyApplicationTheme` is a template-style name that consumers may copy verbatim, leading to naming confusion when multiple apps use the library. Consider removing this convenience alias or renaming it to something clearly marked as a sample (e.g., `SampleTheme`).

### OBS-009: Redundant Status Bar Color Logic (from OBS-002) -- RESOLVED

The redundant `if (darkTheme) Base100.toArgb() else Base100.toArgb()` pattern and the deprecated `window.statusBarColor` / `window.navigationBarColor` APIs identified in OBS-002 and OBS-004 of the 2026-02-28 report are no longer present. The KMP refactor removed all window decoration manipulation from the theme.

---

## Remediation Priority Matrix

| Priority | ID | Title | Status | Effort |
|---|---|---|---|---|
| **1 -- High** | PT-001 | Extend `.gitignore` with credential/IDE patterns | PERSISTENT | Low (< 30 min) |
| **2 -- Medium** | PT-003 | Regenerate Gradle wrapper + add SHA-256 checksum | PERSISTENT | Low (< 30 min) |
| **3 -- Medium** | PT-006 | Disable `allowBackup` in sample app manifest | NEW | Low (< 10 min) |
| **4 -- Low** | PT-007 | Remove dangling `maven-publish` plugin or configure securely | NEW | Low (< 30 min) |

---

## Scope Notes: Areas Tested With Negative Results

The following attack vectors were explicitly tested and found to be **not applicable** to the current codebase:

| Vector | Result |
|---|---|
| **Intent injection in sample activity** | `MainActivity` is `exported="true"` as a launcher activity (correct). It accepts no intent extras, deep links, or URI parameters. No injectable surface. |
| **WebView exploitation** | No WebView usage found anywhere in the codebase. |
| **Hardcoded credentials in source** | All 16 Kotlin source files reviewed. No API keys, tokens, passwords, or secrets found. |
| **Hardcoded credentials in git history** | All 14 commits inspected via `git log --all -p`. No credential leakage in any commit. `local.properties` was never committed. |
| **Dependency confusion / typosquatting** | Dependencies use standard JetBrains Compose and AndroidX coordinates from `google()` and `mavenCentral()` repositories. No custom/internal repository URLs. Version catalog (`libs.versions.toml`) pins exact versions. |
| **Exported components beyond launcher** | Only one Activity (`MainActivity`) in the sample app, correctly scoped as a launcher. The library module's `AndroidManifest.xml` is an empty `<manifest />` declaring no components. |
| **Dangerous permissions** | No permissions declared in either manifest. |
| **Dynamic code loading** | No `DexClassLoader`, `PathClassLoader`, reflection-based class loading, or native library loading found. |
| **Cleartext traffic** | No network operations in the library or sample app. No `android:usesCleartextTraffic` attribute. |

---

## Methodology

This penetration test was conducted as a code-level security assessment focusing on:

1. **Static analysis** of all source files: 16 Kotlin files (library), 1 Kotlin file (sample app), 5 Gradle/build files, 2 ProGuard files, 2 `AndroidManifest.xml` files, 1 version catalog, 1 `.gitignore`, and 2 wrapper files.
2. **Git history analysis** of all 14 commits for credential leakage, deleted files, and security-relevant changes. Full diff analysis of the KMP refactor commit (`85904c0`) to verify resolution of prior findings.
3. **Binary integrity analysis** of the Gradle wrapper JAR (SHA-256 hash, file size, full JAR contents listing).
4. **Android manifest analysis** for exported components, backup configuration, permissions, and intent filter attack surface.
5. **Supply chain attack surface mapping** including dependency analysis via `libs.versions.toml`, repository configuration in `settings.gradle.kts`, and publishing configuration in `designsystem/build.gradle.kts`.
6. **Delta analysis** against the 2026-02-28 penetration test report to classify each prior finding as RESOLVED, PERSISTENT, or NEW.

**Tools used:** SHA-256 checksums, JAR content listing, git log/diff forensics, regex-based credential scanning, manual code review.

**Limitations:** This was a code-level assessment only. No dynamic testing, APK compilation, network interception, or runtime analysis was performed. The Gradle wrapper JAR hash could not be verified against the official Gradle checksum database in this environment.

---

## Conclusion

The KMP refactor (2026-03-13) significantly improved the security posture of the Stamsoft Design System Library. The most impactful changes were:

- **Elimination of the unsafe `Activity` cast** (PT-002, previously HIGH) by removing all platform-specific window manipulation from the theme.
- **Elimination of mutable shared state** (PT-004, previously MEDIUM) by using all-`val` data classes for color tokens.
- **Removal of insecure credential fallbacks** (PT-005, previously MEDIUM) by dropping the GitHub Packages repository configuration.

However, two findings from the original test persist (the incomplete `.gitignore` and the unverified Gradle wrapper), and two new findings were introduced (backup extraction in the sample app and the dangling `maven-publish` plugin). All four findings require minimal effort to remediate (under 30 minutes each).

The library's attack surface remains minimal -- it is a pure UI component library with no network operations, data storage, exported components, WebViews, or dynamic code loading. The primary security concern continues to be **supply chain integrity**: ensuring that build tools are verified, credentials are protected, and the publishing pipeline is secure.
