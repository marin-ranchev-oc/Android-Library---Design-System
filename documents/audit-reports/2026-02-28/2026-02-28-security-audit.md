# Security Audit Report: Stamsoft Design System Library (Android)

**Audit Date:** 2026-02-28
**Auditor:** Senior Mobile Security Auditor
**Scope:** Full codebase review of Android Design System library (branch: main)
**Repository:** Stamsoft-ltd/Android-Library---Design-System
**Library Version:** 1.1
**Classification:** Internal / Confidential

---

## Executive Summary

This audit covers a comprehensive security assessment of the Stamsoft Android Design System library, a Jetpack Compose UI component library distributed as a private GitHub Package. The library provides theming, typography composables, button components, and design tokens for use across Android applications.

**Overall Risk Assessment: LOW**

The library has a narrow, well-defined scope limited to UI presentation (colors, typography, buttons, spacing tokens). It does not handle networking, data storage, authentication, or sensitive data processing. No hardcoded secrets, dangerous permissions, exported components, WebView usage, or logging of sensitive data were found in the source code.

However, several build-configuration and supply-chain hygiene findings were identified that could impact consuming applications or the library's distribution integrity. These are predominantly MEDIUM and LOW severity items related to code obfuscation, dependency management, Gradle wrapper integrity, and missing security infrastructure.

### Summary Statistics

| Metric                  | Value |
|-------------------------|-------|
| Total files reviewed    | 14 (excluding .git) |
| Kotlin source files     | 7 |
| Build/config files      | 7 |
| Critical findings       | 0 |
| High findings           | 0 |
| Medium findings         | 3 |
| Low findings            | 4 |
| Informational findings  | 4 |

---

## Findings Summary Table

| ID | Severity | Category | Title | File |
|----|----------|----------|-------|------|
| SEC-001 | MEDIUM | Reverse Engineering | R8/ProGuard minification disabled for release builds | `designsystem/build.gradle.kts:23` |
| SEC-002 | MEDIUM | Supply Chain | Compose BOM pinned to outdated version (2024.04.01) | `gradle/libs.versions.toml:10` |
| SEC-003 | MEDIUM | Supply Chain | Missing `.gitignore` file risks credential leakage | Repository root |
| SEC-004 | LOW | Supply Chain | Gradle wrapper JAR integrity not verifiable | `gradle/wrapper/gradle-wrapper.properties` |
| SEC-005 | LOW | Build Security | Consumer ProGuard rules file is empty | `designsystem/consumer-rules.pro` |
| SEC-006 | LOW | Code Quality | Unsafe Activity cast in Theme composable | `designsystem/src/main/java/.../Theme.kt:176` |
| SEC-007 | LOW | Supply Chain | Library version uses non-semantic versioning | `designsystem/build.gradle.kts:45` |
| SEC-008 | INFO | Configuration | No AndroidManifest.xml present (auto-generated) | N/A |
| SEC-009 | INFO | Best Practice | No unit or integration tests for UI components | Source tree |
| SEC-010 | INFO | Best Practice | Credential resolution via environment variables uses generic names | `designsystem/build.gradle.kts:58-59` |
| SEC-011 | INFO | Positive Finding | No hardcoded secrets or sensitive data | All source files |

---

## Detailed Findings

### SEC-001: R8/ProGuard Minification Disabled for Release Builds [MEDIUM]

**File:** `designsystem/build.gradle.kts`, line 23

**Code:**
```kotlin
release {
    isMinifyEnabled = false
    proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
}
```

**Description:** Code shrinking, obfuscation, and optimization via R8 are explicitly disabled for release builds. All internal implementation details, class names, method signatures, and string constants are fully visible in the AAR artifact. Competitors or attackers can trivially reverse-engineer the library's design token system and theming architecture.

**Remediation:**
- If IP protection is a concern, consider enabling `isMinifyEnabled = true` for release builds
- At minimum, provide comprehensive `consumer-rules.pro` so consuming apps can properly optimize with R8
- Document the rationale for the current setting in the build file

---

### SEC-002: Compose BOM Pinned to Outdated Version [MEDIUM]

**File:** `gradle/libs.versions.toml`, line 10

**Code:**
```toml
composeBom = "2024.04.01"
```

**Description:** The Compose BOM is pinned to `2024.04.01`, approximately 22 months old at audit time. Outdated Compose versions may contain known vulnerabilities in text rendering, input handling, or accessibility services.

**Remediation:**
- Update Compose BOM to the latest stable version (minimum `2025.01.01` or later)
- Establish a quarterly dependency update cadence
- Integrate automated dependency vulnerability scanning (Dependabot, Renovate, or OWASP Dependency-Check)

---

### SEC-003: Missing `.gitignore` File Risks Credential Leakage [MEDIUM]

**File:** Repository root (absent)

**Description:** The repository contains no `.gitignore` file. The `build.gradle.kts` references credentials via `project.findProperty("gpr.user")` and `project.findProperty("gpr.key")` (lines 58-59). Without a `.gitignore`, files such as `local.properties`, `.gradle/`, `build/`, `.idea/`, and potentially `gradle.properties` with embedded credentials could be accidentally committed.

**Attack Scenario:** A developer adds their GitHub PAT to `local.properties`, forgets there is no `.gitignore`, and commits it. The token is then exposed in the repository history.

**Remediation:**
- Add a comprehensive `.gitignore` immediately:
  ```
  *.iml
  .gradle/
  build/
  local.properties
  .idea/
  *.jks
  *.keystore
  ```
- Audit git history for any previously committed sensitive files
- Consider using git-secrets or pre-commit hooks to prevent credential commits

---

### SEC-004: Gradle Wrapper JAR Integrity Not Verifiable [LOW]

**File:** `gradle/wrapper/gradle-wrapper.properties`

**Description:** The `gradle-wrapper.properties` file does not include a `distributionSha256Sum` property. Without a SHA-256 checksum, the wrapper cannot verify the integrity of the downloaded Gradle distribution. The `gradle-wrapper.jar` binary committed to the repository could be replaced with a malicious version in a supply chain attack.

**Remediation:**
- Add `distributionSha256Sum` to `gradle-wrapper.properties`
- Verify the current `gradle-wrapper.jar` against the known-good hash
- Use the Gradle Wrapper Validation GitHub Action in CI/CD pipelines

---

### SEC-005: Consumer ProGuard Rules File is Empty [LOW]

**File:** `designsystem/consumer-rules.pro`

**Description:** The consumer ProGuard rules file is empty (0 rules defined). Without proper rules, consuming apps that enable R8 may strip or rename classes accessed via reflection, breaking Compose functionality.

**Remediation:**
- Define appropriate keep rules for all public API classes:
  ```proguard
  -keep class com.designssystem.designsystem.** { *; }
  ```

---

### SEC-006: Unsafe Activity Cast in Theme Composable [LOW]

**File:** `designsystem/src/main/java/com/designssystem/designsystem/Theme.kt`, line 176

**Code:**
```kotlin
val window = (view.context as Activity).window
```

**Description:** Unchecked cast of `view.context` to `Activity` will throw a `ClassCastException` if used in a `Service`, `Application` context, or wrapped `ContextThemeWrapper`, crashing the consuming application.

**Remediation:**
```kotlin
val activity = view.context as? Activity
activity?.window?.let { window ->
    window.statusBarColor = if (darkTheme) Base100.toArgb() else Base100.toArgb()
    window.navigationBarColor = Base100.toArgb()
}
```

---

### SEC-007: Library Version Uses Non-Semantic Versioning [LOW]

**File:** `designsystem/build.gradle.kts`, line 45

**Code:**
```kotlin
version = "1.1"
```

**Description:** Two-part version number instead of Semantic Versioning (`1.1.0`) makes it difficult to determine if updates contain breaking changes, new features, or security fixes.

**Remediation:** Adopt Semantic Versioning 2.0.0 (`1.1.0` format) and document the versioning policy.

---

### SEC-008: No AndroidManifest.xml Present (Auto-Generated) [INFO]

No `AndroidManifest.xml` was found. The AGP auto-generates a minimal manifest. The library declares no permissions, exports no components, and registers no intent filters. **This is appropriate and represents a good security posture.**

---

### SEC-009: No Unit or Integration Tests [INFO]

Test dependencies are declared but no actual tests exist. No automated verification of composable behavior, edge cases, or security-relevant scenarios (see SEC-006).

**Remediation:** Add Compose UI tests using `createComposeRule()`, unit tests for conversion functions, and snapshot/screenshot testing for visual regression.

---

### SEC-010: Credential Resolution Uses Generic Variable Names [INFO]

**File:** `designsystem/build.gradle.kts`, lines 58-59

**Code:**
```kotlin
username = project.findProperty("gpr.user") as String? ?: System.getenv("USERNAME")
```

The fallback `USERNAME` is a standard Windows system variable (OS username), not a GitHub username. This causes confusing authentication failures rather than clear errors.

**Remediation:** Replace with `System.getenv("GITHUB_USERNAME")` or `System.getenv("GPR_USER")`. Add build validation that fails with a descriptive error if credentials are not configured.

---

### SEC-011: Positive Finding — No Hardcoded Secrets [INFO]

A thorough search confirmed:
- No hardcoded API keys, secrets, passwords, or tokens
- No logging statements in any Kotlin source files
- No WebView components or JavaScript interfaces
- No network operations or HTTP clients
- No file I/O, SharedPreferences, or database operations
- No dangerous Android permissions
- No exported Android components
- No third-party SDKs beyond standard AndroidX/Jetpack libraries

The library's attack surface is minimal and appropriate for its purpose.

---

## OWASP Mobile Top 10 Assessment

| OWASP Category | Applicability | Status | Notes |
|----------------|--------------|--------|-------|
| M1: Improper Platform Usage | Low | PASS | No platform API misuse |
| M2: Insecure Data Storage | N/A | PASS | Library stores no data |
| M3: Insecure Communication | N/A | PASS | No network communication |
| M4: Insecure Authentication | N/A | PASS | No authentication |
| M5: Insufficient Cryptography | N/A | PASS | No cryptography |
| M6: Insecure Authorization | N/A | PASS | No authorization |
| M7: Client Code Quality | Low | ADVISORY | Unsafe Activity cast (SEC-006) |
| M8: Code Tampering | Low | ADVISORY | No code signing verification |
| M9: Reverse Engineering | Medium | ADVISORY | Minification disabled (SEC-001) |
| M10: Extraneous Functionality | Low | PASS | No debug/test code in release |

---

## Supply Chain Risk Assessment

| Risk Factor | Status | Details |
|-------------|--------|---------|
| Dependency source | LOW RISK | All dependencies from Google Maven / Maven Central |
| Compose BOM currency | MEDIUM RISK | 22 months behind latest stable (SEC-002) |
| Gradle wrapper integrity | LOW RISK | No SHA-256 verification (SEC-004) |
| Missing .gitignore | MEDIUM RISK | Potential credential leakage (SEC-003) |
| Distribution channel | LOW RISK | Private GitHub Packages with PAT authentication |

---

## Remediation Roadmap

### Immediate (0-7 days)
1. **SEC-003:** Add `.gitignore` file to prevent accidental credential commits
2. **SEC-004:** Add `distributionSha256Sum` to Gradle wrapper properties

### Short-term (7-30 days)
3. **SEC-002:** Update Compose BOM to latest stable version
4. **SEC-006:** Fix unsafe Activity cast in `Theme.kt`
5. **SEC-005:** Define consumer ProGuard rules for public API
6. **SEC-007:** Adopt semantic versioning (`1.1.0`)

### Medium-term (30-90 days)
7. **SEC-001:** Evaluate enabling R8 for release builds
8. **SEC-009:** Implement automated testing for UI components
9. **SEC-010:** Improve credential resolution with explicit variable names
10. Integrate automated dependency vulnerability scanning
11. Configure Gradle Wrapper Validation in CI/CD

---

## Conclusion

The Stamsoft Design System library demonstrates a fundamentally sound security posture for its intended purpose as a pure UI component library. The codebase is lean, focused, and free from the most common mobile security vulnerabilities including hardcoded credentials, insecure data storage, dangerous permissions, and exposed components.

The identified findings are primarily related to build configuration hygiene and supply chain management best practices rather than exploitable vulnerabilities. No critical or high-severity issues were found.

---

*Report generated: 2026-02-28*
*Next audit recommended: 2026-08-28 (6-month cycle)*
*Methodology: Manual code review, static analysis, OWASP Mobile Top 10 mapping*
