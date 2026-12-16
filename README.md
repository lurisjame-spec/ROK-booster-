# RoK Booster — All-in-One Android Game Booster Control Center

**Developer By Monster 💩**  
**Version:** `1.0.0-beta` • **Targets:** Android 10–16 (Min SDK 24 / Target SDK 36) • **No Root Required**

**RoK Booster** is a futuristic Dark AMOLED Glass Gaming Control Center built in **Kotlin**, **Jetpack Compose**, and **MVVM**—engineered for **Rise of Kingdoms** and all major Android games across Xiaomi, Samsung, OnePlus, OPPO, vivo, realme, and Google Pixel devices without Root access.

---

## Core Modules & 6-Tab Navigation

### 1. Home — Gaming Control Center Cockpit
- **24-Segment Animated Boost Reactor:** One-click optimization pipeline (`SystemOptimizer.runBoost`) executing background memory trim, optional DND Gaming Focus, Wi-Fi Low-Latency lock, sustained performance mode, brightness/timeout/rotation management, and hardware display refresh rate targeting.
- **Power Mode Selector:** Switch instantaneously between **Battery Saver (60Hz cap)**, **Balanced (90Hz cap)**, and **Gaming Power (144Hz cap)** profiles.
- **4-Sensor Telemetry Matrix:** Real-time cards for **RAM Memory**, **CPU / Load**, **Render FPS / Panel Hz**, and **Thermal / Battery**.
- **Quick Game Launcher & Control Shortcuts:** Launch pinned games directly from Home or open the **Quick Floating HUD**, **Network Diagnostics**, or **Storage Cleaner**.

### 2. Games — Premium Game Launcher
- **Auto-Detected Game Library:** Discovers installed games (`CATEGORY_GAME` and popular titles) via policy-compliant `<queries>` declarations with **Rise of Kingdoms** pinned as the primary profile.
- **Per-Game Custom Profiles:** Assign individual Graphics Tiers (`Low`, `Balanced`, `High`, `Ultra`) and target Refresh Rates (`60/90/120/144Hz` where hardware-supported) plus 5 specialized Battle Presets (**KvK**, **Sunset & Lost Canyon**, **Ark of Osiris**, **Open Field**, **Heavy Troop & Rallies**).
- **Searchable Add Game Picker & Playtime Stats:** Add any installed app/game and inspect daily playtime when Usage Access is granted.

### 3. Performance — Hardware Monitor, Display & Battery/RAM
- **Real Telemetry (Zero Fake Numbers):**
  - **GPU Hardware Info:** Reads real OpenGL ES vendor, renderer, and GLES version via `EGL14` / `GLES20`.
  - **CPU & Cores:** Core count, ABI architecture, per-core frequencies (`scaling_cur_freq`), and `/proc/stat` utilization where permitted by Android SELinux.
  - **Render FPS & Frame Pacing:** Live `Choreographer.FrameCallback` FPS, frame time (ms), and jank event counter.
  - **Live Sparkline Charts:** Real-time Canvas graphs for FPS, Device Temperature (`°C`), and RAM Load (`%`).
- **Graphics, Refresh Rate, Resolution & Brightness:** Apply supported `Display.Mode` refresh rates and resolution modes, adjust brightness directly (`WRITE_SETTINGS`), or jump to System Display Settings.
- **Battery & Thermal Guardian:** Monitors battery temperature, voltage (mV), health, charge source, and configurable thermal warning threshold (`40°C–44°C`).
- **Background App Manager:** Ranks active non-game apps (`UsageStatsManager`), offers 1-tap `Trim` / `Trim All`, and links to App Info for manual Force Stop.

### 4. Network — Latency, Stability & Speed Diagnostics
- **Live TCP Ping & Sparkline:** Real-time latency probes and history graph.
- **Wi-Fi Signal & Band Monitor:** Displays RSSI (`dBm`), link speed (`Mbps`), and frequency band (`2.4 GHz` / `5 GHz` / `6 GHz`).
- **Wi-Fi Low-Latency Lock:** Holds `WifiManager.WIFI_MODE_FULL_LOW_LATENCY` during active boost sessions.
- **10-Sample Network Stability Test:** Measures min/avg/max ping, jitter (`ms`), and packet loss (`%`).
- **On-Demand Download Speed Test:** Measures real HTTPS throughput (`Mbps`) when connected.
- **Mobile Data Counter & DNS Shortcuts:** Reads `TrafficStats` session/boot counters and links directly to Android **Private DNS**, **Wi-Fi**, and **Data Usage** settings.

### 5. Tools — Gaming Utilities, Benchmarks & Storage Cleaner
- **Gaming Session Stopwatch Timer & History:** Live timer that logs completed sessions (duration, profile, peak temperature, RAM freed) to Room.
- **Quick Floating Control HUD & Notification Bar Actions:** In-app HUD dialog plus ongoing `GameMonitorService` notification actions (`Trim RAM`, `Restore`) while playing.
- **Focus & Capture Shortcuts:** DND toggle, System Notification Channels, Screen Recorder launcher (multi-OEM detection), and Screenshot gallery shortcut.
- **Real Interactive Benchmarks:**
  - **6s FPS Frame-Pacing Benchmark:** Real Canvas + `Choreographer` stress test reporting Avg FPS, 1% Low FPS, and jank frames.
  - **Touch Response & Sampling Test:** Measures real pointer event intervals (`ms`) and estimated touch sampling rate (`Hz`).
  - **Device Hardware Specifications:** Full summary of CPU, GPU, Display panel, Android SDK, and Sustained Performance support.
- **Storage Analyzer & Zero-Permission SAF Cleaner:**
  - Safe local cache cleanup (`cacheDir`, `codeCacheDir`, `externalCacheDir`)—never modifies game saves or OBBs.
  - Per-app cache inspector (`StorageStatsManager`).
  - **Storage Access Framework (`OpenDocumentTree`) Scanner:** Detects `.tmp`/`.log`/`.bak`/0-byte **Junk files**, **Large files (`>= 10 MB`)**, and **SHA-256 Duplicate files** in user-chosen folders without broad storage permissions.

### 6. Settings — Automation, Multi-OEM Guide & Transparency
- **Automatic Game Mode (`GameMonitorService`):** Detects foreground game launches via `UsageEvents`, auto-applies boost settings, monitors thermal thresholds, and automatically restores previous DND, Wi-Fi lock, brightness, timeout, and rotation settings on exit.
- **Multi-OEM Optimization Guides:** Tailored non-root tips and direct Game Suite launchers for **Xiaomi (HyperOS/MIUI Game Turbo)**, **Samsung (One UI Gaming Hub)**, **OnePlus / OPPO / realme (HyperBoost / Games)**, **vivo / iQOO (Ultra Game Mode)**, and **Google Pixel**.

---

## UI & Design System

| Element | Design Specification |
| --- | --- |
| **Theme** | True Dark AMOLED (`#020408`) + Smoked Slate Glass (`#090E18`) |
| **Accent Palette** | Electric Blue (`#3B82F6`), Cobalt Bright (`#60A5FA`), Cyber Cyan (`#22D3EE`), Electric Purple (`#8B5CF6`), Violet Pulse (`#A855F7`) |
| **Status Vitals** | Optimal Emerald (`#10B981`), Warm Amber (`#F59E0B`), Thermal Alert Crimson (`#EF4444`) |
| **Typography** | Local Google Fonts: **Rajdhani** (Display/Headers), **Plus Jakarta Sans** (UI/Body), **JetBrains Mono** (Telemetry) |
| **Adaptive Navigation** | 6-tab Floating AMOLED Dock (**Home**, **Games**, **Performance**, **Network**, **Tools**, **Settings**) switching automatically to a `NavigationRail` on tablets/foldables (`>= 700.dp`) |

---

## Permissions & Play Policy Compliance

| Permission | Purpose | Scope |
| --- | --- | --- |
| `KILL_BACKGROUND_PROCESSES` | Safe background memory trim requests | Normal install-time |
| `INTERNET` & `ACCESS_NETWORK_STATE` / `ACCESS_WIFI_STATE` | Ping, Wi-Fi signal/band, stability & speed diagnostics | Normal install-time |
| `PACKAGE_USAGE_STATS` | Foreground game detection, playtime & app cache inspection | Optional (Special Access) |
| `ACCESS_NOTIFICATION_POLICY` | Priority Do Not Disturb focus & auto-restore | Optional (Special Access) |
| `WRITE_SETTINGS` | Brightness, screen timeout & rotation lock/restore | Optional (Special Access) |
| `POST_NOTIFICATIONS` | Foreground Auto Game Mode quick-action HUD notification | Runtime (Android 13+) |

> **Zero Broad Storage / Overlay Permissions:** Uses Android's zero-permission **Storage Access Framework (`OpenDocumentTree`)** for folder scanning and in-app/notification HUD controls—avoiding restricted `READ_MEDIA_*` / `MANAGE_EXTERNAL_STORAGE` / `SYSTEM_ALERT_WINDOW` permissions.

---

## GitHub Actions CI/CD & APK Releases

- `.github/workflows/release.yml` (**Build & Release Android APK**): Runs unit tests (`ExampleUnitTest`), builds signed Release APK & AAB (`RoK-Booster-<tag>-release.apk` / `.aab`) with SHA-256 checksums, uploads artifacts, and publishes GitHub Releases on pushes/tags/manual dispatch.
- `.github/workflows/pr-check.yml` (**Android PR Check**): Runs unit tests and verifies `assembleDebug` on pull requests.
