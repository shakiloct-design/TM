# TASK MANAGER — Native Android App

Production-quality, offline-first native Android application built with **Kotlin**, **Jetpack Compose**, **Material 3**, **Room**, **MVVM / Clean Architecture**, and **Android BiometricPrompt** for tracking fixed monthly recurring billing and salary work across multiple sites.

## 1. Proposed App Architecture

- **Presentation Layer (`ui/`)** — Single-activity Jetpack Compose Material 3 app hosted by `MainActivity : FragmentActivity` (required for `BiometricPrompt`). Features an orange-and-white light theme with an elegant dark slate night mode. Screen-scoped ViewModels expose immutable `StateFlow` UI state via `collectAsStateWithLifecycle()`.
- **Domain Layer (`domain/`)** — Pure Kotlin models (`TaskType`, `ThemeMode`, `DashboardSummary`, `SiteTaskItem`, `TaskSiteStatusItem`) and deterministic use cases (`CalculateDashboardUseCase`, `ResetMonthlyCycleUseCase`) with zero Android dependencies for fast JVM unit testing.
- **Data Layer (`data/`)** — Offline-first Room SQLite database (`TaskManagerDatabase`) with explicit foreign keys, composite unique indexes, TypeConverters, migration scaffolding, and reactive `Flow` DAOs wrapped by four repositories (`SiteRepository`, `TaskRepository`, `MonthlyCycleRepository`, `SettingsRepository`).
- **Security Layer (`security/`)** — `PasswordHasher` uses `PBKDF2WithHmacSHA256` (120,000 iterations, unique 16-byte random salt, constant-time `MessageDigest.isEqual`). `BiometricAuthManager` wraps `androidx.biometric.BiometricPrompt` with `BIOMETRIC_STRONG | BIOMETRIC_WEAK` and password fallback. `TaskManagerApp` observes `ProcessLifecycleOwner` to lock the app whenever it returns from background.
- **DI (`di/AppContainer.kt`)** — Manual dependency container instantiated in `TaskManagerApp` so permanent **Erase All App Data** can close, delete, and cleanly re-initialize the Room database.

## 2. Navigation Flow

1. **Gate** (`TaskManagerRoot`):
   - If no password hash exists -> **Screen 1: SetupScreen**
   - Else if locked (cold start or background return) -> **Screen 2: UnlockScreen**
   - Else -> Authenticated `NavHost` starting at **Screen 3: DashboardScreen**
2. **Authenticated Routes**:
   - `dashboard` (**Screen 3**) -> Tap Site-wise Card -> `task_wise/{taskId}` (**Screen 6**)
   - `dashboard` -> Tap Global Task Card -> `global_task/{taskId}` (**Screen 7**)
   - `dashboard` -> Sites icon -> `sites` (**Screen 4**) -> Tap Site -> `site_detail/{siteId}` (**Screen 5**)
   - `dashboard` -> Calendar icon -> `new_month_reset` (**Screen 10**)
   - `dashboard` -> Settings icon -> `settings` (**Screen 9**)
   - `settings` -> `manage_tasks` (**Screen 8**)
   - `settings` -> `new_month_reset` (**Screen 10**)
   - `settings` -> `erase_all` (**Screen 11**, returns directly to **Screen 1: SetupScreen**)

## 3. Room Database Schema

- `sites` (`id`, `name`, `code`, `location`, `contact_person`, `notes`, `is_active`, `created_at`) — Indexed on `name`, `is_active`.
- `task_definitions` (`id`, `name`, `type[SITE_WISE|GLOBAL]`, `display_order`, `is_enabled`, `is_default`) — Indexed on `display_order`, `is_enabled`. Seeded on first launch with the 8 default tasks.
- `monthly_cycles` (`id`, `month_year` UNIQUE `YYYY-MM`, `created_at`, `is_active`) — Keeps one active monthly cycle locally.
- `task_completions` (`id`, `monthly_cycle_id` FK CASCADE, `task_definition_id` FK CASCADE, `site_id` nullable FK CASCADE, `is_completed`, `completed_at`) — Unique composite index `(monthly_cycle_id, task_definition_id, site_id)`. `site_id = NULL` denotes a `GLOBAL` task completion.
- `app_settings` (`id = 1`, `password_hash`, `biometric_enabled`, `theme_mode`).

## 4. Dashboard Calculation Logic

- `activeSites = sites.filter { it.isActive }` (inactive sites are excluded from all counts).
- `enabledTasks = tasks.filter { it.isEnabled }.sortedBy { it.displayOrder }`.
- For each **`SITE_WISE`** task:
  - `totalApplicable = activeSites.size`
  - `completed = count of activeSites with isCompleted == true`
  - `pending = totalApplicable - completed` (displays `"$pending Pending"` or `"Completed"`)
- For each **`GLOBAL`** task (e.g., Task 8: `Site Details Prepared`):
  - `totalApplicable = 1`
  - `completed = 1` if completion exists with `site_id IS NULL && isCompleted == true`, else `0`
  - Displays `"1 Pending"` or `"Completed"`
- **Example (30 active sites, 7 site-wise + 1 global, none done)**:
  - Each site-wise card: **`30 Pending`**
  - Task 8 card: **`1 Pending`**
  - Overall progress: **`0 / 211`** (`30 × 7 + 1`)

## 5. Build & Run Instructions

### Prerequisites
- **Android Studio** Ladybug (2024.2+) or Meerkat (2024.3+)
- **JDK 17** (bundled with Android Studio)
- **Android SDK 35** (minSdk 26 / Android 8.0+)

### Open & Run
1. Open the `android-app/` directory in **Android Studio** (`File > Open`).
2. Allow **Gradle Sync** to download dependencies from `gradle/libs.versions.toml`.
3. Select a physical device (recommended for fingerprint/face biometrics) or an API 28+ emulator.
4. Click **Run** (`app`, `debug` build variant).
   - **Debug builds** include `BuildConfig.DEMO_MODE_AVAILABLE = true`, exposing a **Load 30 Demo Sites** button when no sites exist.
   - **Release builds** disable demo seeding automatically (`DEMO_MODE_AVAILABLE = false`) and enable R8 minification.

### Run Unit Tests
```bash
./gradlew testDebugUnitTest
```
Includes:
- `CalculateDashboardUseCaseTest` (30 sites, inactive exclusion, disabled tasks, zero sites, global vs site-wise)
- `ResetMonthlyCycleUseCaseTest` (atomic reset wiping completions while keeping sites & task definitions)
- `PasswordHasherTest` (PBKDF2WithHmacSHA256 hashing, unique salts, verification)

### Testing Biometrics on Emulator
1. Emulator **Settings > Security & privacy > Device unlock > Fingerprint**.
2. Register a test fingerprint.
3. In Android Studio **Extended Controls > Fingerprint**, click **Touch the sensor** when the `BiometricPrompt` appears.
