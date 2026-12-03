# RoK Booster — All-in-One Android Game Booster (Beta Version)

**Developer By Monster 💩**  
**Version:** `1.0.0-beta` • **Targets:** Android 14, 15 & 16 (Min SDK 24 / Target SDK 36)

**RoK Booster** is a futuristic dark cyber gaming performance utility engineered primarily for **Rise of Kingdoms (RoK)** while supporting other Android strategy and action games—without requiring Root access.

---

## Core Features

### 1. One-Click Game Booster & Gaming Mode
- **Centerpiece Animated BOOST Reactor:** One tap runs a multi-step optimization pipeline (`SystemOptimizer.runBoost`) and displays exact before/after telemetry results.
- **Background Memory Trim:** Requests memory cleanup across eligible non-game background processes via `ActivityManager.killBackgroundProcesses()` and reports real reclaimed RAM (`availMem` delta in MB).
- **Do Not Disturb Gaming Focus:** Enables `INTERRUPTION_FILTER_PRIORITY` when Notification Policy Access is granted, silencing disruptive alerts during rallies and open-field fights.
- **Brightness & Refresh Rate Lock:** Optionally applies target screen brightness (`WRITE_SETTINGS`) and window refresh rate (`preferredDisplayModeId`), with persistent **Gaming Mode ON/OFF** control.

### 2. Rise of Kingdoms (RoK) Dual Profiles & Battle Mode
Dedicated tuning inside the **Booster** and **Games** tabs with separate saved configurations in DataStore:
- **Normal Gameplay Profile:** Tuned for city management, barbarian chaining, gathering, and daily events.
- **Large Battles Profile:** Tuned for sustained stability during alliance warfare.
- **5 Specialized Battle Mode Presets:**
  - **KvK Battles** — Multi-hour thermal stability, 60Hz steady pacing, DND focus.
  - **Sunset & Lost Canyon** — High refresh rate (up to 120Hz) for rapid formation swaps.
  - **Ark of Osiris** — 60-minute competitive match stability & RAM retention.
  - **Large-Scale Open Field** — Minimizes frame drops during 100+ march murderballs.
  - **Heavy Troop & Rally Defense** — Garrison swap responsiveness and charging heat warnings.
- **Recommended In-Game RoK Settings:** Dynamic guide for Frame Rate, Graphics Quality, Simple Display, and Battle Particles matching each selected tier.

### 3. Graphics & Refresh Rate Booster
- **4 Graphics Tiers:** `Low (Battery & Thermal)`, `Balanced`, `High Performance`, and `Ultra Tactical`.
- **Hardware Refresh Rate Detection:** Reads `Display.supportedModes` to detect every real panel mode (`60Hz`, `90Hz`, `120Hz`, `144Hz`, etc.), applies the selected mode to the app window immediately, saves it per profile, and links directly to Android System Display Settings.

### 4. Real-Time FPS, CPU, RAM & Thermal Monitor
Zero fake numbers—every metric is read directly from Android OS APIs and hardware nodes:
- **Live Render FPS & Frame Time (ms):** Measured via `Choreographer.FrameCallback` with jank event counting.
- **RAM Telemetry:** Real `ActivityManager.MemoryInfo` (`used MB`, `available MB`, `total MB`, `%`).
- **Device & Battery Temperature:** Real `BatteryManager` temperature (`°C`), charge state, and battery current (`mA`).
- **Thermal Status & Headroom:** Android `PowerManager.currentThermalStatus` and `getThermalHeadroom(10)` (API 30+).
- **CPU Clocks & Temperature:** Reads `/sys/class/thermal/thermal_zone*`, `/sys/devices/system/cpu/cpu*/cpufreq/scaling_cur_freq`, and `/proc/stat` where permitted by Android SELinux (honestly reporting OS restrictions when blocked).
- **Live Telemetry Graphs:** Real-time Canvas sparkline charts for FPS, Temperature, and RAM %.

### 5. RAM Booster & Safe Cache Cleaner
- **RAM Booster:** Ranks recently active background apps (using `UsageStatsManager` when granted) with 1-tap `Trim` and direct `App Info -> Force Stop` shortcuts.
- **Safe Cache Cleaner:** Scans internal storage (`StatFs`), cleans only safe local temporary cache (`cacheDir`, `codeCacheDir`, `externalCacheDir`)—**never touching game accounts, OBB files, or saved progress**—and inspects per-app cache sizes via `StorageStatsManager` with quick links to manage heavy app caches.

### 6. Gaming Dashboard & Automatic Game Mode
- **Auto-Detected Game Library:** Uses policy-compliant `<queries>` intents to discover installed games (`CATEGORY_GAME` and known strategy titles) with **Rise of Kingdoms** pinned as the primary target, plus real installed app icons and a searchable **Add Game** picker.
- **Individual Game Profiles:** Assign custom Graphics Tiers and Refresh Rates per game with 1-tap **Quick Launch**.
- **Automatic Game Mode Service (`GameMonitorService`):** A low-power Android 14+ `specialUse` foreground service that detects when a tracked game enters the foreground (`UsageEvents`), applies your profile, logs session duration/peak temperature/RAM freed to Room, and **automatically restores** previous DND and brightness settings on exit.

### 7. Xiaomi 14 & HyperOS Optimization
- Detects Xiaomi/Redmi/POCO devices and HyperOS/MIUI version properties.
- Includes direct **Xiaomi Game Turbo** launch integration (with safe fallback), LTPO 120Hz display guidance, and HyperOS App Battery Saver (`No restrictions`) setup tips.

---

## UI & Design System

Built with **Jetpack Compose** and **Material Design 3** using a dark cyber gaming aesthetic:

| Token / Element | Design Specification |
| --- | --- |
| **Background Surfaces** | Obsidian Black `#07090F`, Carbon Dark `#0D111A`, Elevated Slate `#141A28` |
| **Primary Accents** | Cyber Cyan `#06F2FF`, Neon Blue `#3B82F6`, Electric Purple `#A855F7` |
| **RoK Highlight Accent** | Imperial Gold `#F5C451` (reserved for Rise of Kingdoms & Battle crests) |
| **Status Colors** | Optimal Emerald `#10B981`, Warm Amber `#F59E0B`, Thermal Alert Crimson `#EF4444` |
| **Typography** | Local bundled Google Fonts: **Rajdhani** (display/headers), **Plus Jakarta Sans** (UI/body), **JetBrains Mono** (live telemetry) |
| **Custom Visuals** | Animated dual-ring `CyberBoostReactor`, animated `CircularTelemetryMeter` gauges, `CyberBackgroundBox` HUD grid, `TelemetrySparklineChart`, custom adaptive icon, and generated RoK/Battle hero banners |
| **Navigation** | 5-tab adaptive bottom `NavigationBar` (**Home**, **Games**, **Booster**, **Monitor**, **Settings**) switching automatically to a `NavigationRail` on tablets/foldables (`>= 700.dp`) |

---

## Architecture & Tech Stack

- **Pattern:** MVVM (`BoosterViewModel` + `StateFlow`) + Repository (`BoosterRepository`)
- **UI:** Jetpack Compose, Material 3, Navigation Compose, Edge-to-Edge (`enableEdgeToEdge()` + `WindowInsets.safeDrawing`)
- **Local Persistence:**
  - **Room Database (`BoosterDatabase`):** Stores per-game profiles (`game_profiles`) and recorded gaming sessions (`game_sessions`).
  - **DataStore Preferences (`BoosterPreferencesStore`):** Stores RoK Normal/Battle profiles, Battle Mode presets, Auto Game Mode toggles, and cumulative boost counters.
- **Background Execution:** `GameMonitorService` (`foregroundServiceType="specialUse"`) with adaptive 3-second polling only when Auto Game Mode is enabled.

---

## Permissions & Non-Root Transparency

| Permission | Purpose | Required? |
| --- | --- | --- |
| `KILL_BACKGROUND_PROCESSES` | Normal install-time permission for memory trim requests | Automatic |
| `PACKAGE_USAGE_STATS` | Detects foreground game launches, playtime stats, and app cache sizes | Optional (Special Access) |
| `ACCESS_NOTIFICATION_POLICY` | Enables Priority Do Not Disturb and restores it on game exit | Optional (Special Access) |
| `WRITE_SETTINGS` | Applies and restores display brightness per profile | Optional (Special Access) |
| `POST_NOTIFICATIONS` | Displays Auto Game Mode active foreground status (Android 13+) | Runtime (when Auto Mode enabled) |

> **Non-Root Boundaries:** On Android 14–16 without Root, apps cannot overclock CPU/GPU clocks, alter kernel governors, or directly delete another app's private cache directory. RoK Booster performs only real, OS-compliant operations and links directly to Android System/Xiaomi Settings where OS user action is required.

---

## GitHub Auto-Run Workflow & Release APK

The repository includes `.github/workflows/release.yml` (**Build & Release Android APK**) and `.github/workflows/pr-check.yml` (**Android PR Check**):

- **Automatic Triggers:**
  - Every push to any branch (publishes a `v1.0.0-beta.<run_number>` release on GitHub)
  - Every `v*` tag push (e.g., `v1.0.0-beta`)
  - Pull requests (runs `ExampleUnitTest` & verifies `assembleDebug` APK build)
  - Manual trigger via **Actions -> Build & Release Android APK -> Run workflow**
- **Pipeline Steps:**
  1. Sets up JDK 21, Android 36 SDK (`platforms;android-36`, `build-tools;36.0.0`), and Gradle 9.3.1.
  2. Decodes or generates `debug.keystore` and runs unit tests (`gradle :app:testDebugUnitTest --tests "com.example.ExampleUnitTest"`).
  3. Builds signed `RoK-Booster-<tag>-release.apk`, `RoK-Booster-<tag>-release.aab`, and SHA-256 checksums.
  4. Uploads workflow artifacts (`RoK-Booster-packages`) and publishes a visible GitHub Release with the APK & AAB attached.
- **Optional Production Signing Secrets:**
  Add `KEYSTORE_BASE64`, `STORE_PASSWORD`, and `KEY_PASSWORD` (key alias `upload`) in **GitHub Repository Settings -> Secrets and variables -> Actions**. If omitted, the workflow automatically generates a temporary CI signing key so Beta APK builds still complete.
