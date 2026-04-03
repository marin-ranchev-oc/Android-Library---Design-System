# Security Audit -- 2026-04-03

**Audit Date:** 2026-04-03
**Auditor:** Senior Mobile Security Auditor
**Scope:** Full codebase review of KMP Design System library (branch: main)
**Repository:** Stamsoft-ltd/Android-Library---Design-System
**Library Version:** 0.1.0-local
**Classification:** Internal / Confidential
**Previous Audit:** 2026-02-28

---

## Executive Summary

This audit covers the Stamsoft Design System library following a major architectural rewrite since the previous audit (2026-02-28). The library has been migrated from Android-only to **Kotlin Multiplatform (KMP)** with Android and iOS targets, using JetBrains Compose Multiplatform instead of Google's Jetpack Compose BOM. The library scope remains pure UI presentation: theming, typography composables, button components, and design tokens.

**Overall Risk Assessment: LOW**

The architectural rewrite resolved several findings from the previous audit while introducing a small number of new observations. The codebase is clean, minimal, and appropriate for its purpose. The library declares no permissions, handles no networking or data storage, and contains no hardcoded secrets. The attack surface remains minimal.

### Change Summary Since Previous Audit

| Change | Impact |
|--------|--------|
| Migrated to KMP (commonMain/androidMain/iosArm64/iosSimulatorArm64) | Architecture redesign; old Android-only code removed |
| Switched from Jetpack Compose BOM to JetBrains Compose Multiplatform 1.10.0 | Resolves SEC-002 (outdated Compose BOM) |
| Removed `isMinifyEnabled = false` release block entirely | Resolves SEC-001 (R8/ProGuard disabled) |
| Added `.gitignore` file | Resolves SEC-003 (missing .gitignore) |
| Removed old `Theme.kt` with unsafe Activity cast | Resolves SEC-006 (unsafe Activity cast) |
| Adopted semantic versioning (`0.1.0-local`) | Resolves SEC-007 (non-semantic versioning) |
| Removed GitHub Packages publishing configuration with `gpr.user`/`gpr.key` | Resolves SEC-010 (generic credential variables) |
| Added `ThemeContractTest` in commonTest | Partially addresses SEC-009 (no tests) |
| Added explicit `AndroidManifest.xml` (empty) | Addresses SEC-008 |
| Added `sample-android` module for consumer validation | N/A |

### Summary Statistics

| Metric                  | Value |
|-------------------------|-------|
| Total source files reviewed | 17 Kotlin + 7 config/build |
| Kotlin source lines (library) | 938 |
| Kotlin source lines (test) | 43 |
| Critical findings       | 0 |
| High findings           | 0 |
| Medium findings         | 1 |
| Low findings            | 4 |
| Informational findings  | 4 |

---

## Findings Summary Table

| ID | Severity | Category | Title | Status | File |
|----|----------|----------|-------|--------|------|
| SEC-001 | MEDIUM | Reverse Engineering | R8/ProGuard minification disabled for release builds | **RESOLVED** | Previously `designsystem/build.gradle.kts:23` |
| SEC-002 | MEDIUM | Supply Chain | Compose BOM pinned to outdated version | **RESOLVED** | Previously `gradle/libs.versions.toml:10` |
| SEC-003 | MEDIUM | Supply Chain | Missing `.gitignore` file risks credential leakage | **RESOLVED** | `.gitignore` now present |
| SEC-004 | LOW | Supply Chain | Gradle wrapper JAR integrity not verifiable | **PERSISTENT** (first-found 2026-02-28) | `gradle/wrapper/gradle-wrapper.properties` |
| SEC-005 | LOW | Build Security | Consumer ProGuard rules file is empty | **PERSISTENT** (first-found 2026-02-28) | `designsystem/consumer-rules.pro` |
| SEC-006 | LOW | Code Quality | Unsafe Activity cast in Theme composable | **RESOLVED** | Code removed in KMP rewrite |
| SEC-007 | LOW | Supply Chain | Library version uses non-semantic versioning | **RESOLVED** | Now `0.1.0-local` |
| SEC-008 | INFO | Configuration | No AndroidManifest.xml present | **RESOLVED** | `designsystem/src/androidMain/AndroidManifest.xml` now exists (empty manifest) |
| SEC-009 | INFO | Best Practice | No unit or integration tests for UI components | **RESOLVED** (partial) | `ThemeContractTest.kt` added |
| SEC-010 | INFO | Best Practice | Credential resolution via environment variables uses generic names | **RESOLVED** | Publishing block removed entirely |
| SEC-011 | INFO | Positive Finding | No hardcoded secrets or sensitive data | **PERSISTENT** (positive) | All source files |
| SEC-012 | MEDIUM | Supply Chain | Material3 Compose dependency pinned to alpha pre-release (`1.10.0-alpha05`) | **NEW** | `gradle/libs.versions.toml:8` |
| SEC-013 | LOW | Build Security | Debug variant included in published library artifacts | **NEW** | `designsystem/build.gradle.kts:20` |
| SEC-014 | LOW | Supply Chain | `.gitignore` incomplete -- missing sensitive file patterns | **NEW** | `.gitignore` |
| SEC-015 | INFO | Code Quality | Duplicate theme entry point (`MyApplicationTheme`) with no documented purpose | **NEW** | `designsystem/src/commonMain/.../DesignSystemTheme.kt:47` |
| SEC-016 | INFO | Best Practice | Test coverage remains minimal (1 test, no Compose UI tests) | **NEW** | `commonTest/` |
| SEC-017 | INFO | Positive Finding | Clean architecture with no platform-specific security risks | **NEW** | All source files |

---

## Detailed Findings

### SEC-004: Gradle Wrapper JAR Integrity Not Verifiable [LOW] -- PERSISTENT

**File:** `gradle/wrapper/gradle-wrapper.properties`

**Code:**
```properties
#Wed Jun 04 14:42:07 EEST 2025
distributionBase=GRADLE_USER_HOME
distributionPath=wrapper/dists
distributionUrl=https\://services.gradle.org/distributions/gradle-8.13-bin.zip
zipStoreBase=GRADLE_USER_HOME
zipStorePath=wrapper/dists
```

**Description:** The `gradle-wrapper.properties` file still does not include a `distributionSha256Sum` property. The Gradle version has been updated from the previous audit (now Gradle 8.13), but integrity verification remains absent. Without a SHA-256 checksum, the wrapper cannot verify the downloaded Gradle distribution. The `gradle-wrapper.jar` binary committed to the repository could be replaced with a malicious version in a supply chain attack.

**Remediation:**
- Add `distributionSha256Sum` to `gradle-wrapper.properties` with the checksum from https://gradle.org/release-checksums/
- Verify the current `gradle-wrapper.jar` against the known-good hash from Gradle's official releases
- Use the Gradle Wrapper Validation GitHub Action in CI/CD pipelines

---

### SEC-005: Consumer ProGuard Rules File is Empty [LOW] -- PERSISTENT

**File:** `designsystem/consumer-rules.pro`

**Description:** The consumer ProGuard rules file remains empty (0 bytes). Without proper keep rules, consuming apps that enable R8 may strip or rename classes accessed via reflection, potentially breaking Compose functionality or the design system's public API surface.

**Note:** In the KMP architecture, the Compose compiler plugin generates stability metadata that R8 generally respects. The risk is lower than in the previous audit but still relevant for edge cases, particularly with custom `TextStyle` instances and `staticCompositionLocalOf` usage.

**Remediation:**
- Define appropriate keep rules for all public API classes:
  ```proguard
  -keep class com.stamsoft.designsystem.** { *; }
  ```

---

### SEC-012: Material3 Dependency Pinned to Alpha Pre-release [MEDIUM] -- NEW

**File:** `gradle/libs.versions.toml`, line 8

**Code:**
```toml
material3 = "1.10.0-alpha05"
```

**Description:** The Material3 Compose dependency is pinned to `1.10.0-alpha05`, an alpha pre-release version. Alpha releases have the following security implications:

1. **API instability:** Alpha APIs may change or be removed without notice, which could break consuming apps on update
2. **Reduced review coverage:** Alpha releases undergo less extensive security review than stable releases
3. **Known issues may not be patched:** Security fixes may only be backported to stable release lines
4. **No SLA on vulnerability response:** Pre-release versions are typically not covered by Google's vulnerability disclosure timelines

**Risk context:** Since Material3 is used for the `ColorScheme` bridge and `Typography` integration, a vulnerability in Material3's theming system could directly affect consuming apps.

**Remediation:**
- Prefer a stable release of the JetBrains Compose Material3 artifact when available
- If alpha is required for feature reasons, document the rationale and monitor the release notes for security-relevant changes
- Establish a process to upgrade promptly when a stable release becomes available

---

### SEC-013: Debug Variant Included in Published Library Artifacts [LOW] -- NEW

**File:** `designsystem/build.gradle.kts`, line 20

**Code:**
```kotlin
publishLibraryVariants("debug", "release")
```

**Description:** The `publishLibraryVariants("debug", "release")` configuration publishes both the debug and release variants of the Android library. Publishing the debug variant has the following implications:

1. **Debug symbols and metadata:** The debug AAR includes additional debugging information, assertions, and potentially more verbose internal details
2. **Accidental consumption:** A consuming app could inadvertently resolve the debug variant, which may contain unoptimized code or different behavior
3. **Unnecessary exposure:** The debug build provides no value to library consumers and only increases the information available to reverse engineers

**Remediation:**
- Change to `publishLibraryVariants("release")` to publish only the release variant
- If debug publishing is needed for internal development, restrict it to snapshot/local builds only

---

### SEC-014: `.gitignore` Incomplete -- Missing Sensitive File Patterns [LOW] -- NEW

**File:** `.gitignore`

**Current contents:**
```
.gradle/
build/
**/build/
.DS_Store
```

**Description:** While the `.gitignore` file now exists (resolving SEC-003 from the previous audit), it is missing several important patterns that protect against accidental credential and sensitive file commits:

| Missing Pattern | Risk |
|-----------------|------|
| `local.properties` | Contains Android SDK path; may contain developer credentials |
| `.idea/` | IDE configuration may contain tokens, workspace paths |
| `*.jks` / `*.keystore` | Android signing keystores |
| `*.env` / `.env*` | Environment variable files with secrets |
| `gradle.properties` (local overrides) | May contain `gpr.user`/`gpr.key` or other credentials |
| `*.iml` | IntelliJ module files |

**Note:** The current build.gradle.kts does not include a publishing block with credential references, but the `maven-publish` plugin is applied. If publishing configuration is added in the future, the risk of credential leakage increases.

**Remediation:**
- Expand `.gitignore` to include:
  ```
  .gradle/
  build/
  **/build/
  .DS_Store
  local.properties
  .idea/
  *.iml
  *.jks
  *.keystore
  *.env
  .env*
  ```
- Audit git history for any previously committed sensitive files

---

### SEC-015: Duplicate Theme Entry Point [INFO] -- NEW

**File:** `designsystem/src/commonMain/kotlin/com/stamsoft/designsystem/theme/DesignSystemTheme.kt`, lines 47-67

**Code:**
```kotlin
@Composable
fun MyApplicationTheme(
    colors: DSColorTokens,
    // ... same parameters as DesignSystemTheme
) {
    DesignSystemTheme(
        colors = colors,
        // ... delegates directly
    )
}
```

**Description:** `MyApplicationTheme` is a public function that simply delegates to `DesignSystemTheme` with identical parameters. This appears to be legacy code from the migration. It expands the public API surface unnecessarily and creates ambiguity about which entry point consuming apps should use.

**Remediation:**
- Remove `MyApplicationTheme` or mark it as `@Deprecated` with a `replaceWith` annotation pointing to `DesignSystemTheme`
- If it serves a specific purpose, document it

---

### SEC-016: Test Coverage Remains Minimal [INFO] -- NEW

**File:** `designsystem/src/commonTest/kotlin/com/stamsoft/designsystem/ThemeContractTest.kt`

**Description:** While the addition of `ThemeContractTest` is a positive improvement over the previous audit (SEC-009), test coverage remains minimal:

- **1 test:** Verifies that `DSColorTokens` preserves provided color values
- **0 Compose UI tests:** No tests verify composable rendering, accessibility, or interaction behavior
- **0 tests for:** Button components, Typography composables, token defaults, `ColorScheme` mapping, or the `DesignSystem` accessor object

The Compose UI tests are important because button components use custom click handling (manual `clickable` modifier instead of `Button` composable), which should be verified for correct behavior.

**Remediation:**
- Add Compose UI tests using `@OptIn(ExperimentalTestApi::class)` and `runComposeUiTest`
- Test button enabled/disabled states, press state color changes, and accessibility semantics
- Test `DesignSystem` accessor outside of `DesignSystemTheme` to verify the error is thrown
- Test `toColorScheme()` for both light and dark theme mapping

---

### SEC-017: Positive Finding -- Clean Architecture with No Platform-Specific Security Risks [INFO] -- NEW

A thorough review of all 17 Kotlin source files confirmed:

- **No hardcoded API keys, secrets, passwords, or tokens** in any file
- **No logging statements** (`Log.*`, `println`, `Timber`, etc.) in any library source
- **No WebView components** or JavaScript interfaces
- **No network operations** or HTTP clients
- **No file I/O, SharedPreferences, DataStore, or database operations**
- **No dangerous Android permissions** -- the library manifest is empty
- **No exported Android components** in the library module
- **No third-party SDKs** beyond standard JetBrains Compose and AndroidX libraries
- **No `Activity` casts** or Android platform coupling in the library source (the previous unsafe cast has been eliminated in the KMP rewrite)
- **No use-after-free or memory management risks** -- all state is managed via Compose's `CompositionLocal` system
- **Package namespace corrected** from `com.designssystem.designsystem` (previous audit) to `com.stamsoft.designsystem`

The KMP migration improved the security posture by:
1. Moving all library code to `commonMain`, eliminating platform-specific risks
2. Removing the `Activity` dependency from the theme system
3. Making colors a required parameter with no default, preventing accidental use of placeholder values
4. Using `staticCompositionLocalOf` with explicit error for missing `DSColorTokens`, ensuring fail-fast behavior

---

## OWASP Mobile Top 10 Assessment

| OWASP Category | Applicability | Status | Notes |
|----------------|--------------|--------|-------|
| M1: Improper Platform Usage | Low | PASS | No platform API misuse; KMP architecture isolates platform concerns |
| M2: Insecure Data Storage | N/A | PASS | Library stores no data |
| M3: Insecure Communication | N/A | PASS | No network communication |
| M4: Insecure Authentication | N/A | PASS | No authentication |
| M5: Insufficient Cryptography | N/A | PASS | No cryptography |
| M6: Insecure Authorization | N/A | PASS | No authorization |
| M7: Client Code Quality | Low | PASS | Previous unsafe cast eliminated; clean Compose patterns |
| M8: Code Tampering | Low | ADVISORY | No code signing verification; debug variant published (SEC-013) |
| M9: Reverse Engineering | Low | ADVISORY | No release build type configured in library module |
| M10: Extraneous Functionality | Low | PASS | No debug/test code in release; `MyApplicationTheme` is non-functional duplicate (SEC-015) |

---

## Supply Chain Risk Assessment

| Risk Factor | Status | Details |
|-------------|--------|---------|
| Dependency source | LOW RISK | All dependencies from Google Maven / Maven Central / JetBrains |
| Compose Multiplatform currency | LOW RISK | v1.10.0 is current (released 2025) |
| Material3 stability | MEDIUM RISK | Pinned to alpha pre-release `1.10.0-alpha05` (SEC-012) |
| Gradle wrapper integrity | LOW RISK | No SHA-256 verification (SEC-004, persistent) |
| .gitignore coverage | LOW RISK | Present but incomplete (SEC-014) |
| Distribution channel | LOW RISK | `maven-publish` plugin applied but no repository configured yet |
| Kotlin/AGP versions | LOW RISK | Kotlin 2.3.0, AGP 8.13.2 -- both current |

---

## Previous Audit Finding Disposition

| Previous ID | Previous Severity | Previous Title | Disposition | Notes |
|-------------|------------------|----------------|-------------|-------|
| SEC-001 | MEDIUM | R8/ProGuard disabled | **RESOLVED** | No release build type in library module; minification is now the consuming app's responsibility (appropriate for a KMP library) |
| SEC-002 | MEDIUM | Compose BOM outdated | **RESOLVED** | Replaced with JetBrains Compose Multiplatform 1.10.0 (current) |
| SEC-003 | MEDIUM | Missing .gitignore | **RESOLVED** | `.gitignore` added (though incomplete, see SEC-014) |
| SEC-004 | LOW | Gradle wrapper integrity | **PERSISTENT** | Still no `distributionSha256Sum`; Gradle updated to 8.13 |
| SEC-005 | LOW | Empty consumer ProGuard rules | **PERSISTENT** | Still empty |
| SEC-006 | LOW | Unsafe Activity cast | **RESOLVED** | Code removed in KMP rewrite |
| SEC-007 | LOW | Non-semantic versioning | **RESOLVED** | Now `0.1.0-local` |
| SEC-008 | INFO | No AndroidManifest.xml | **RESOLVED** | Explicit empty manifest at `androidMain/AndroidManifest.xml` |
| SEC-009 | INFO | No tests | **RESOLVED** (partial) | 1 unit test added; see SEC-016 for remaining gaps |
| SEC-010 | INFO | Generic credential variable names | **RESOLVED** | Publishing block with credentials removed entirely |
| SEC-011 | INFO | No hardcoded secrets (positive) | **PERSISTENT** (positive) | Confirmed again; see SEC-017 |

---

## Remediation Roadmap

### Immediate (0-7 days)
1. **SEC-014:** Expand `.gitignore` to cover `local.properties`, `.idea/`, `*.jks`, `*.keystore`, `*.iml`, `*.env`
2. **SEC-004:** Add `distributionSha256Sum` to `gradle-wrapper.properties` for Gradle 8.13

### Short-term (7-30 days)
3. **SEC-012:** Evaluate replacing Material3 `1.10.0-alpha05` with a stable release when available
4. **SEC-013:** Change `publishLibraryVariants("debug", "release")` to `publishLibraryVariants("release")`
5. **SEC-005:** Define consumer ProGuard rules for the public API surface
6. **SEC-015:** Remove or deprecate `MyApplicationTheme`

### Medium-term (30-90 days)
7. **SEC-016:** Add Compose UI tests for button components, typography, and theme contract
8. Integrate automated dependency vulnerability scanning (Dependabot, Renovate, or OWASP Dependency-Check)
9. Configure Gradle Wrapper Validation in CI/CD

---

## Conclusion

The Stamsoft Design System library has undergone a significant positive transformation since the 2026-02-28 audit. The migration to Kotlin Multiplatform resolved 7 of 11 previous findings, including all three MEDIUM-severity items (disabled R8, outdated Compose BOM, missing .gitignore) and the unsafe Activity cast.

The new findings are lower severity: one MEDIUM (alpha Material3 dependency), three LOW (debug variant publishing, incomplete .gitignore, persistent items), and three INFO items. The library's attack surface remains minimal and appropriate for a pure UI component library.

No critical or high-severity issues were found. The overall security posture has improved from the previous audit.

---

*Report generated: 2026-04-03*
*Previous audit: 2026-02-28*
*Next audit recommended: 2026-10-03 (6-month cycle)*
*Methodology: Manual code review, static analysis, OWASP Mobile Top 10 mapping, delta analysis against previous audit*
