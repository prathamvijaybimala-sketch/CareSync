# CareSync

**CareSync** is a local-first Android companion app built for boyfriends and husbands who want to show up thoughtfully across every phase of their partner's cycle — without accounts, cloud tracking, or paywalled date fixes.

Built with **Kotlin** and **Jetpack Compose (Material 3)**.

---

## Key Features

### Cycle & Prediction Engine
- **Cycle Halo Ring:** At-a-glance 360-degree phase ring displaying current cycle day, phase progress, days until next period, PMS countdown, and date-night energy score.
- **Adaptive Cycle Length:** Automatically learns her real rolling cycle average once you log 2+ period starts, while ignoring huge missed-log gaps.
- **One-Tap Realignment:** Tap **Period Today** (or any date on the calendar) to resync instantly with zero lockouts.
- **Multi-Month Planning Calendar:** Forecast months ahead with color-coded phase dots, fertile window toggle, important-date pins, and per-day Date Night ratings.

### Supportive Partner Guidance
- **Daily Phase-Timed Plays:** Actionable 2-to-15-minute moves tailored to her active phase (Menstrual, Follicular, Ovulation, Luteal) with completion tracking and a **Support Streak** counter.
- **Adaptive Feedback Loop:** Thumbs-up plays that landed well so they rank first next cycle; thumbs-down plays that aren't her vibe.
- **Phase Playbooks:** Concise guides covering *What's Happening*, *Best Supportive Moves*, *What to Skip*, and a tappable *Pre-Phase Prep Checklist*.
- **Copyable Check-In Scripts:** Natural, empathetic text ideas with one-tap clipboard copy and *why it lands* notes.
- **Phase-Matched Date Ideas:** Curated date suggestions tagged by energy and budget.

### Care Kit, Dates & Privacy
- **Her Comfort Kit:** Save her exact favorite snacks, drinks, pain relief, and gestures so you never have to guess.
- **Important Dates Tracker:** Track anniversaries, birthdays, and milestones with countdown badges and advance notifications.
- **Discreet Mode:** One-tap toggle swaps phase titles and lock-screen reminders to calm, neutral wording (*Rest & Recharge*, *Fresh Momentum*, *Peak Glow*, *Gentle Care*).
- **100% Local + Portable JSON Backup:** Everything stays on your phone in local storage with one-tap JSON export/import.

---

## Design Philosophy

CareSync's UI was crafted using mobile-first human-centered design principles:
- **60/30/10 Color Rule:** Warm alabaster canvas (`#FAF6F2`), deep espresso ink (`#1F1A1C`) with 100%/80%/65% opacity hierarchy, and phase-specific soft accents (Rose, Sage, Amber, Lavender).
- **8-Point Spacing Grid:** Strict 4/8/12/16/24/32dp rhythm across every card, button, and section.
- **Thumb-Zone Ergonomics:** Primary CTAs and bottom navigation sit comfortably in the lower third with generous touch targets.
- **Peak-End Emotional Design:** Celebratory micro-feedback banners affirm every supportive action and streak milestone.

---

## Project Structure

```text
CareSync/
├── app/src/main/java/com/caresync/app/
│   ├── MainActivity.kt
│   ├── domain/
│   │   ├── CycleModels.kt
│   │   ├── CycleCalculator.kt
│   │   └── PartnerContentLibrary.kt
│   ├── data/
│   │   ├── CareSyncSerializer.kt
│   │   └── CareSyncRepository.kt
│   ├── notifications/
│   │   └── ReminderWorker.kt
│   └── ui/
│       ├── CareSyncViewModel.kt
│       ├── theme/Theme.kt
│       ├── components/CycleComponents.kt
│       └── screens/
│           ├── OnboardingScreen.kt
│           ├── TodayScreen.kt
│           ├── CalendarScreen.kt
│           ├── PlaybookScreen.kt
│           └── CareVaultScreen.kt
├── app/src/test/java/com/caresync/app/
│   ├── CycleCalculatorTest.kt
│   ├── CareSyncSerializerTest.kt
│   └── PartnerContentLibraryTest.kt
└── .github/workflows/
    ├── ci-test.yml
    └── build-apk.yml
```

---

## Building Locally or via GitHub Actions

### Run Tests & Build APK Locally
Requires **JDK 17** and **Android SDK 35** (or open directly in Android Studio):

```bash
gradle testDebugUnitTest
gradle assembleDebug
```

The debug APK is generated at `app/build/outputs/apk/debug/app-debug.apk`.

### Automated Tests & APK Builds (GitHub Actions)
- **`.github/workflows/ci-test.yml`**: Runs JVM unit tests (`testDebugUnitTest`) and Android Lint (`lintDebug`) on every push and PR, uploading HTML reports as artifacts.
- **`.github/workflows/build-apk.yml`**: Runs unit tests, builds both `CareSync-debug.apk` and `CareSync-release-unsigned.apk`, uploads them as downloadable artifacts, and publishes a GitHub Release automatically when you push a `v*` tag (e.g., `v1.0.0`).
