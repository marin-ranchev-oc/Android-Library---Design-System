# Penetration Test Report
## Stamsoft Design System Library (Android)

| Field | Value |
|---|---|
| **Target** | `Android-Library---Design-System` (branch: `main`) |
| **Type** | Code-level penetration test |
| **Date** | 2026-02-28 |
| **Tester** | Senior Penetration Tester (Authorized Engagement) |
| **Scope** | Supply chain, credential leakage, runtime safety, build integrity, component injection |

---

## Executive Summary

This penetration test assessed the Stamsoft Design System Library, a Jetpack Compose UI component library distributed via GitHub Packages. The library consists of 7 Kotlin source files providing theming, typography, buttons, and design tokens.

The codebase is small in surface area and does not handle user data, network requests, or persistent storage directly. However, as a **supply chain dependency** consumed by downstream applications, vulnerabilities here have amplified impact -- any issue is inherited by every consuming application.

**Key findings:** 5 vulnerabilities were identified spanning supply chain integrity, runtime stability, and build security. One is rated CRITICAL (missing `.gitignore` enabling credential leakage), one HIGH (unsafe Activity cast causing application crashes), and three MEDIUM (Gradle wrapper integrity, mutable theme state, insecure environment variable fallback). No hardcoded credentials were found in the current codebase or git history.

---

## Vulnerability Matrix

| ID | Title | Severity | CVSS 3.1 | File | Line(s) |
|---|---|---|---|---|---|
| PT-001 | Missing `.gitignore` -- Credential Leakage Vector | **CRITICAL** | 8.6 | Repository root | N/A |
| PT-002 | Unsafe `Activity` Cast in `MyApplicationTheme` -- Application Crash (DoS) | **HIGH** | 7.1 | `Theme.kt` | 176 |
| PT-003 | Gradle Wrapper JAR Lacks Integrity Verification | **MEDIUM** | 6.3 | `gradle-wrapper.properties` | All |
| PT-004 | Mutable `Colors.background` in Data Class | **MEDIUM** | 4.3 | `Theme.kt` | 48 |
| PT-005 | Insecure Environment Variable Fallback for Publishing Credentials | **MEDIUM** | 5.3 | `designsystem/build.gradle.kts` | 58-59 |

---

## Detailed Findings

---

### PT-001: Missing `.gitignore` -- Credential Leakage Vector

**Severity:** CRITICAL
**CVSS 3.1 Score:** 8.6 (AV:N/AC:L/PR:N/UI:N/S:C/C:H/I:N/A:N)

**File:** Repository root (no `.gitignore` file exists)

#### Description

The repository has **no `.gitignore` file** at any level. This was confirmed by:
1. Searching the filesystem: zero `.gitignore` files found outside `.git/`.
2. Searching git history: no `.gitignore` was ever committed or deleted.

This is a critical supply chain risk for an Android library project. Standard Android `.gitignore` files exclude sensitive files such as:
- `local.properties` (contains `sdk.dir` path and commonly `gpr.user`/`gpr.key` credentials)
- `.gradle/` directory (may contain cached credentials)
- `build/` directories (may contain signed artifacts)
- `.env` files
- IDE-specific files containing environment paths

#### Attack Scenario

1. A developer working on the library creates a `local.properties` file (as is standard practice) containing their GitHub PAT for publishing:
   ```properties
   gpr.user=developer-username
   gpr.key=ghp_xxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxx
   ```
2. Without a `.gitignore`, `git add .` or `git add -A` stages this file.
3. Developer commits and pushes. The GitHub PAT is now in the public git history.
4. An attacker scrapes the repository, obtains the PAT, and uses it to:
   - **Publish malicious library versions** to GitHub Packages under the `com.stamsoft` group.
   - **Access private repositories** in the Stamsoft organization (depending on PAT scope).
   - **Inject backdoored code** into all consuming applications via a poisoned library update.

#### Proof of Concept

```bash
# Simulate what happens when a developer follows the README instructions
cd /path/to/Android-Library---Design-System

# Developer creates local.properties as is standard for Android projects
echo "gpr.user=developer" > local.properties
echo "gpr.key=ghp_REAL_TOKEN_HERE" >> local.properties

# No .gitignore exists to protect against accidental commit
git add .
git status
# Output: new file: local.properties   <-- TOKEN STAGED FOR COMMIT

# If committed and pushed, the token is permanently in git history
```

#### Evidence

```
$ find /Users/marin.ranchev.ai/Projects/Audits/Android-Library---Design-System/ \
    -name ".gitignore" -not -path "*/.git/*"
# (no output -- zero .gitignore files found)

$ git log --all -p -- "*.gitignore"
# (no output -- never existed in any commit)
```

#### Remediation

Create a `.gitignore` in the repository root with at minimum:

```gitignore
# Built outputs
/build/
/designsystem/build/

# Local configuration (contains credentials)
local.properties
*.env
.env.*

# Gradle
.gradle/
gradle-app.setting

# IDE
.idea/
*.iml
.DS_Store

# Signing
*.jks
*.keystore
keystore.properties
```

**Priority:** Immediate. This must be addressed before any contributor makes their next commit.

---

### PT-002: Unsafe `Activity` Cast in `MyApplicationTheme` -- Application Crash (DoS)

**Severity:** HIGH
**CVSS 3.1 Score:** 7.1 (AV:L/AC:L/PR:N/UI:N/S:C/C:N/I:N/A:H)

**File:** `/Users/marin.ranchev.ai/Projects/Audits/Android-Library---Design-System/designsystem/src/main/java/com/designssystem/designsystem/Theme.kt`
**Line:** 176

#### Description

The `MyApplicationTheme` composable contains an unsafe cast on line 176:

```kotlin
val window = (view.context as Activity).window
```

This performs an unchecked cast of `view.context` to `android.app.Activity`. In Android, a `View`'s context is not always an `Activity`. It can be:
- A `ContextThemeWrapper` (common in Compose navigation, dialogs, and fragments)
- An `Application` context (when views are inflated outside an Activity)
- A `Service` context

When this cast fails, it throws a `ClassCastException`, which is uncaught and propagates up to crash the consuming application.

#### Attack Scenario

Since this is a library consumed by other applications, the vulnerability is triggered whenever a consuming app uses `MyApplicationTheme` in a non-Activity context:

1. A consuming app uses this library's `MyApplicationTheme` inside a `Dialog`, `Fragment`, or custom `ContextWrapper`.
2. The composable executes, `view.context` returns a `ContextThemeWrapper`.
3. The cast `(view.context as Activity)` throws `ClassCastException`.
4. The application crashes immediately.
5. If this code path is critical to app startup (which it typically is, as the theme wraps the entire app UI), the app enters a crash loop.

This is especially dangerous because:
- The crash occurs in the **theme provider**, which wraps the entire UI tree.
- Library consumers may not understand why their app is crashing since the exception originates inside the library.
- Compose preview in Android Studio also uses non-Activity contexts, breaking developer tooling.

#### Proof of Concept

```kotlin
// In a consuming app -- using the library theme inside a DialogFragment
class MyDialogFragment : DialogFragment() {
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return ComposeView(requireContext()).apply {
            setContent {
                // CRASH: view.context here is a ContextThemeWrapper, not Activity
                MyApplicationTheme(content = {
                    Text("This will crash")
                })
            }
        }
    }
}
```

**Expected crash:**
```
java.lang.ClassCastException: androidx.appcompat.view.ContextThemeWrapper
    cannot be cast to android.app.Activity
    at com.designssystem.designsystem.ThemeKt$MyApplicationTheme$1.invoke(Theme.kt:176)
```

#### Evidence

The vulnerable code at line 176 of `Theme.kt`:
```kotlin
SideEffect {
    val window = (view.context as Activity).window  // LINE 176 -- unsafe cast
    window.statusBarColor = if (darkTheme) Base100.toArgb() else Base100.toArgb()
    window.navigationBarColor = Base100.toArgb()
}
```

#### Remediation

Replace the unsafe cast with a safe context unwrapping pattern:

```kotlin
import android.content.ContextWrapper

fun Context.findActivity(): Activity? {
    var context = this
    while (context is ContextWrapper) {
        if (context is Activity) return context
        context = context.baseContext
    }
    return null
}

// Then in MyApplicationTheme:
SideEffect {
    view.context.findActivity()?.let { activity ->
        activity.window.statusBarColor = if (darkTheme) Base100.toArgb() else Base100.toArgb()
        activity.window.navigationBarColor = Base100.toArgb()
    }
}
```

**Priority:** High. This is a latent crash that activates when consuming apps use the library in common Android patterns (dialogs, fragments, navigation).

---

### PT-003: Gradle Wrapper JAR Lacks Integrity Verification

**Severity:** MEDIUM
**CVSS 3.1 Score:** 6.3 (AV:N/AC:H/PR:H/UI:N/S:C/C:H/I:H/A:N)

**File:** `/Users/marin.ranchev.ai/Projects/Audits/Android-Library---Design-System/gradle/wrapper/gradle-wrapper.properties`

#### Description

The `gradle-wrapper.properties` file does not include the `distributionSha256Sum` property. This means the Gradle wrapper does not verify the integrity of the Gradle distribution ZIP it downloads.

Current contents:
```properties
distributionBase=GRADLE_USER_HOME
distributionPath=wrapper/dists
distributionUrl=https\://services.gradle.org/distributions/gradle-8.10.2-bin.zip
zipStoreBase=GRADLE_USER_HOME
zipStorePath=wrapper/dists
```

Additionally, the `gradle-wrapper.jar` (SHA-256: `e996d452d2645e70c01c11143ca2d3742734a28da2bf61f25c82bdc288c9e637`, 59,203 bytes) is committed to the repository. While the JAR contents appear to contain standard Gradle wrapper classes (confirmed by listing the JAR entries), there is no automated mechanism to verify this JAR has not been tampered with.

The `gradlew` shell script is also an older version that lacks the `WRAPPER_JAR` checksum validation present in newer Gradle wrapper scripts (missing `sha256sum` validation logic).

#### Attack Scenario

**Scenario A -- Distribution MITM:**
1. An attacker performs a man-in-the-middle attack on the Gradle distribution download (e.g., via DNS poisoning on a corporate network or compromised CDN).
2. A malicious `gradle-8.10.2-bin.zip` is served instead of the legitimate one.
3. Without `distributionSha256Sum`, the wrapper accepts the tampered distribution.
4. The malicious Gradle executes arbitrary code during the build of the library.
5. A backdoor is injected into the compiled library AAR, which propagates to all consuming applications.

**Scenario B -- Wrapper JAR replacement:**
1. An attacker with commit access (or via a compromised CI pipeline) replaces `gradle-wrapper.jar` with a trojaned version.
2. The trojaned wrapper executes on every `./gradlew` invocation, running arbitrary code as the build user.
3. The JAR could exfiltrate environment variables (including `GITHUB_TOKEN`), inject build artifacts, or establish persistence.

#### Evidence

```
$ grep "distributionSha256Sum" gradle/wrapper/gradle-wrapper.properties
# (no output -- property is missing)

$ shasum -a 256 gradle/wrapper/gradle-wrapper.jar
e996d452d2645e70c01c11143ca2d3742734a28da2bf61f25c82bdc288c9e637

$ wc -c gradle/wrapper/gradle-wrapper.jar
59203 bytes
```

Note: The file size (59,203 bytes) is consistent with legitimate Gradle 8.x wrapper JARs. The JAR contents listing shows only standard `org.gradle.wrapper.*` and `org.gradle.cli.*` classes. No anomalous entries were detected. However, the absence of a verification mechanism means future tampering would go undetected.

#### Remediation

1. Add the `distributionSha256Sum` to `gradle-wrapper.properties`:
   ```properties
   distributionSha256Sum=<obtain from https://gradle.org/release-checksums/>
   ```

2. Integrate the [Gradle Wrapper Validation GitHub Action](https://github.com/gradle/actions/tree/main/wrapper-validation) into CI:
   ```yaml
   - name: Validate Gradle Wrapper
     uses: gradle/actions/wrapper-validation@v4
   ```

3. Update the Gradle wrapper to the latest version, which includes built-in JAR validation:
   ```bash
   ./gradlew wrapper --gradle-version=8.12 --distribution-type=bin
   ```

**Priority:** Medium. Requires an attacker with elevated access or network positioning, but the impact of a successful supply chain compromise through this vector is severe.

---

### PT-004: Mutable `Colors.background` Property in Data Class

**Severity:** MEDIUM
**CVSS 3.1 Score:** 4.3 (AV:L/AC:L/PR:N/UI:N/S:U/C:N/I:L/A:L)

**File:** `/Users/marin.ranchev.ai/Projects/Audits/Android-Library---Design-System/designsystem/src/main/java/com/designssystem/designsystem/Theme.kt`
**Line:** 48

#### Description

The `Colors` data class declares the `background` property as `var` (mutable), while all other properties are `val` (immutable):

```kotlin
data class Colors(
    var background: Color,   // LINE 48 -- mutable
    val primary1: Color,     // all others are val
    val primary2: Color,
    // ...
)
```

This allows any code in any consuming application (or any library in the dependency tree) to mutate the background color of the shared theme at runtime without going through controlled theme update mechanisms.

#### Attack Scenario

1. A malicious or compromised third-party library in the same application process accesses the theme's `Colors` instance.
2. It modifies `background` to `Color.Transparent` or a deceptive color.
3. The UI renders with a manipulated background, potentially enabling:
   - **UI redressing / clickjacking:** Transparent background reveals content from underlying activities or system UI.
   - **Visual spoofing:** Background changed to mimic system dialogs or other trusted applications.
   - **Denial of service:** Background set to match text color, making UI unreadable.

Additionally, because `Colors` is a `data class` with a mutable field, the generated `copy()`, `equals()`, and `hashCode()` methods can produce inconsistent results if `background` is mutated concurrently, leading to subtle bugs.

#### Evidence

```kotlin
// Theme.kt line 47-48
data class Colors(
    var background: Color,  // ONLY mutable property -- inconsistent with the rest
    val primary1: Color,
    // ...
)
```

#### Proof of Concept

```kotlin
// Any code in the consuming app or a co-loaded library:
val theme = LocalDSTheme.current
theme.colors.background = Color.Transparent  // Mutates shared state globally
// All UI recompositions now use the tampered background
```

#### Remediation

Change `var` to `val` on line 48:

```kotlin
data class Colors(
    val background: Color,  // Make immutable like all other properties
    val primary1: Color,
    // ...
)
```

If runtime background mutation is a deliberate feature, it should be managed through the existing `DSTheme.update()` method with a new `Colors` instance, not through direct field mutation.

**Priority:** Medium. Requires co-located code in the same process, but the inconsistency suggests this is an unintentional oversight rather than a design decision.

---

### PT-005: Insecure Environment Variable Fallback for Publishing Credentials

**Severity:** MEDIUM
**CVSS 3.1 Score:** 5.3 (AV:L/AC:L/PR:L/UI:N/S:U/C:H/I:N/A:N)

**File:** `/Users/marin.ranchev.ai/Projects/Audits/Android-Library---Design-System/designsystem/build.gradle.kts`
**Lines:** 58-59

#### Description

The publishing credentials configuration uses a fallback chain that is insecure:

```kotlin
credentials {
    username = project.findProperty("gpr.user") as String? ?: System.getenv("USERNAME")
    password = project.findProperty("gpr.key") as String? ?: System.getenv("GITHUB_TOKEN")
}
```

Two issues exist:

1. **`System.getenv("USERNAME")`:** On Windows systems, `USERNAME` is a standard environment variable containing the Windows login username of the current user. This means on Windows, if `gpr.user` is not set, the build silently uses the Windows login username as the GitHub username. This is information disclosure -- the Windows login name is leaked to GitHub's API during authentication attempts.

2. **`System.getenv("GITHUB_TOKEN")`:** While using `GITHUB_TOKEN` is standard practice in CI environments (GitHub Actions automatically sets this), the silent fallback means:
   - Developers may not realize their CI token is being used for publishing.
   - If `GITHUB_TOKEN` is set in a developer's local shell profile, it will be used automatically without explicit consent.
   - The environment variable is accessible to all processes in the same session, including other build tools, scripts, or malware.

#### Attack Scenario

1. A developer has `GITHUB_TOKEN` set in their shell profile for other purposes (e.g., GitHub CLI).
2. They run `./gradlew publish` without configuring `gpr.key`, intending to get an error.
3. Instead, the build silently uses their shell's `GITHUB_TOKEN` to publish to GitHub Packages.
4. If the token has `write:packages` scope, an unintended library version is published.
5. On a compromised machine, malware sets `GITHUB_TOKEN` to an attacker-controlled token, redirecting published artifacts.

#### Evidence

```kotlin
// designsystem/build.gradle.kts lines 57-60
credentials {
    username = project.findProperty("gpr.user") as String? ?: System.getenv("USERNAME")
    password = project.findProperty("gpr.key") as String? ?: System.getenv("GITHUB_TOKEN")
}
```

#### Remediation

Remove the silent fallback. Fail explicitly when credentials are not configured:

```kotlin
credentials {
    username = project.findProperty("gpr.user") as String?
        ?: throw GradleException("GitHub username not configured. Set 'gpr.user' in gradle.properties.")
    password = project.findProperty("gpr.key") as String?
        ?: throw GradleException("GitHub token not configured. Set 'gpr.key' in gradle.properties.")
}
```

Alternatively, if CI support via environment variables is needed, use dedicated CI-only variable names:

```kotlin
credentials {
    username = project.findProperty("gpr.user") as String?
        ?: System.getenv("GPR_USER")
        ?: throw GradleException("Publishing credentials not configured.")
    password = project.findProperty("gpr.key") as String?
        ?: System.getenv("GPR_KEY")
        ?: throw GradleException("Publishing credentials not configured.")
}
```

**Priority:** Medium. The current behavior creates ambiguity about which credentials are used for publishing, and the `USERNAME` fallback leaks local system information.

---

## Additional Observations (Informational)

### OBS-001: `isMinifyEnabled = false` for Release Builds

**File:** `designsystem/build.gradle.kts`, line 23
**Severity:** Informational

Release builds do not enable code minification or obfuscation. While this is common for library modules (to avoid breaking consumer ProGuard rules), it means the library's full source structure is visible in the AAR, making reverse engineering trivial. For a design system library this is acceptable, but it should be a conscious decision.

### OBS-002: Redundant Status Bar Color Logic

**File:** `Theme.kt`, line 178
**Severity:** Informational

```kotlin
window.statusBarColor = if (darkTheme) Base100.toArgb() else Base100.toArgb()
```

The ternary condition is redundant -- both branches produce the same value (`Base100.toArgb()`). This is not a security issue, but it suggests copy-paste error and may indicate the light/dark theme differentiation was not completed, which could lead to UI confusion.

### OBS-003: No AndroidManifest.xml Present

**Severity:** Informational

No `AndroidManifest.xml` was found in the source tree. The Android Gradle Plugin generates a minimal manifest for library modules, but an explicit manifest allows declaring library-specific permissions, exported components, or `<queries>` elements. The absence of a manifest means the library declares no permissions, which is correct for a pure UI component library.

### OBS-004: Deprecated `window.statusBarColor` and `window.navigationBarColor`

**File:** `Theme.kt`, lines 178-179
**Severity:** Informational

These APIs are deprecated in favor of `WindowInsetsControllerCompat` and edge-to-edge mode in modern Android (API 35+). The library targets `compileSdk = 35`, so using these deprecated APIs may produce warnings or unexpected behavior on the latest Android versions.

---

## Remediation Priority Matrix

| Priority | ID | Title | Effort |
|---|---|---|---|
| **1 -- Immediate** | PT-001 | Add comprehensive `.gitignore` | Low (< 1 hour) |
| **2 -- High** | PT-002 | Fix unsafe Activity cast | Low (< 1 hour) |
| **3 -- Medium** | PT-003 | Add Gradle wrapper integrity checks | Low (< 1 hour) |
| **4 -- Medium** | PT-004 | Make `Colors.background` immutable | Low (< 30 min) |
| **5 -- Medium** | PT-005 | Remove insecure credential fallbacks | Low (< 1 hour) |

---

## Methodology

This penetration test was conducted as a code-level security assessment focusing on:

1. **Static analysis** of all source files (7 Kotlin files, 4 Gradle/build files, 1 properties file).
2. **Git history analysis** of all commits (9 commits) for credential leakage and security-relevant changes.
3. **Binary integrity analysis** of the Gradle wrapper JAR (SHA-256 hash, file size, JAR contents listing).
4. **Supply chain attack surface mapping** including dependency analysis, publishing configuration, and build tool integrity.
5. **Runtime behavior analysis** of Compose theme infrastructure for crash vectors and state manipulation.

**Tools used:** SHA-256 checksums, JAR content listing, git log forensics, regex-based credential scanning, manual code review.

**Limitations:** This was a code-level assessment only. No dynamic testing, network interception, or compiled artifact analysis was performed. The Gradle wrapper JAR hash was compared against known file sizes but could not be verified against the official Gradle checksum database in this environment.

---

## Conclusion

The Stamsoft Design System Library has a small attack surface appropriate for a UI component library. No malicious code, hardcoded credentials, or active vulnerabilities were identified. However, five security weaknesses were found that could enable supply chain attacks, application crashes, or credential leakage under specific conditions.

The most urgent finding (PT-001, missing `.gitignore`) is a structural gap that creates risk for every developer who contributes to the project. Combined with the GitHub Packages publishing configuration, an accidentally committed PAT could lead to a full supply chain compromise affecting all consuming applications.

All identified issues require minimal effort to remediate (under 1 hour each) and should be addressed before the next library release.
