# SSC Comeback v4 — Liquid Glass Aurora Edition (Kotlin + Jetpack Compose)

An organized, fast, offline-first **SSC Exam Preparation** Android app built with **Kotlin + Jetpack Compose** using a custom **Liquid Glass — Obsidian Aurora** design system (`#05070D` deep aurora canvas, frosted translucent glass cards with specular rims, Electric Ice Cyan `#38BDF8`, Emerald Aurora `#10B981`, and Signal Coral `#FF4557` for live timers & alarms).

All UI text uses natural **English + Bangla mixed** copy with **strictly English digits (`0-9`)** everywhere.

## What's New in v4
- **Background Alarm Ring Fix (`AlarmManager.setAlarmClock` + `AlarmRingingService` + `AlarmRingActivity`):**
  - Replaced plain notification alerts with a dedicated foreground **`AlarmRingingService`** looping alarm ringtone + vibration + `WakeLock`.
  - Added full-screen **`AlarmRingActivity`** (`showWhenLocked` + `turnScreenOn`) with **Stop Alarm** & **Snooze 5 min** controls.
  - Added **MY_PACKAGE_REPLACED** in `BootReceiver` + one-tap **Exact Alarms** and **No Battery Kill** settings buttons inside `SettingsScreen`.
- **Liquid Glass — Obsidian Aurora UI:** Unique frosted glass cards (`GlassCard`) over a subtle layered aurora glow (`AuroraGlassBackground`) across every screen.
- **Forest-Style Focus Tree + Fabulous-Style Daily Rituals (`Focus` tab):**
  - Watch an animated growing tree (`ForestTreeCanvas`) bloom as you focus; abandon early and it withers!
  - Unlock 5 species purely by study time (**Pine 0m**, **Bamboo 60m**, **Sakura 180m**, **Banyan 360m**, **Golden Oak 600m**).
  - Track Morning / Afternoon / Evening micro-habits with animated completion progress and auto daily reset.
- **Upgraded Tutorial Animations:** Enhanced `AnimatedBoyCanvas` and `AnimatedExerciseCanvas` with aurora halos, floating knowledge particles, breathing breath rings, glowing jawline targets, and live rep progress bars.
- **Clean 5-Tab App Architecture:**
  - `Home` — Live isolated countdown clock, daily study time bar, quick cards for **Subject Timer**, **Dua & Mistakes**, **Fitness**, and **Settings**.
  - `Study` — Complete 11-subject / 126-chapter syllabus, search & filter, offline Blurting note photo capture.
  - `Focus` — **Forest Tree Garden** + **Daily Rituals** + **12 Study Methods**.
  - `Plan` — **Routine Planner** + **Study Alarms** (all scheduling together).
  - `Revise` — **Evidence-based Adaptive `1-3-7-14-30` (SM-2 style)** spaced repetition with `Forgot`/`Hard`/`Good`/`Easy` recall grading + manual Delay picker.
- **Hardened Signed APK Workflow (`.github/workflows/build-apk.yml`):** Compiles, `zipalign`s, signs (`PKCS12`, alias `Reikuron`, GitHub Secrets supported), and verifies `SSC-Comeback-Signed-APK`.

## Tech Stack
- **Language / UI:** Kotlin `2.0.0`, Jetpack Compose BOM `2024.09.00`
- **Android SDK:** `compileSdk 34`, `targetSdk 34`, `minSdk 24`
- **Build:** Gradle `8.7`, Android Gradle Plugin `8.5.2`, JDK `17`
- **Storage:** 100% offline (`SharedPreferences` + `org.json` + local app files)
