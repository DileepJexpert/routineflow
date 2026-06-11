# RoutineFlow 🚀

**A calm, visual daily-routine app for people with ADHD.** Android-first, offline-first, no account required.

> Working title — check Play Store / domain / social handle availability before launch.
> Why this app? See the full validated market research: [`../APP_IDEAS_RESEARCH_2026.md`](../APP_IDEAS_RESEARCH_2026.md)

## The pitch

People with ADHD struggle with **time blindness** — knowing that time is passing and how much is left. RoutineFlow turns routines into a sequence of **visual, glanceable timers** (a shrinking arc, not just digits), with gentle "no-shame" design: pausing or missing a day never destroys your progress.

**Differentiators vs Tiimo ($54/yr, iOS-first) and Inflow ($199/yr):**
- Android-native home-screen widgets (planned, week 4) — the weakest point of competitors on Android
- Offline-first: works with no account and no network
- Lower price: free tier (2 routines) + ~$29–39/year subscription
- No-shame streaks: pause, don't break

## Status: Weeks 1–4 (minus widget) ✅

Implemented so far:
- Routine list with create/**edit**/delete (confirm dialog) + sample routine ("Morning Launch")
- Routine builder: name, **emoji icon picker**, ordered steps with per-step minutes and **reordering**
- **Routine player: shrinking-arc visual timer**, step progress, next-step preview, pause/skip, completion celebration
- **Wall-clock timer engine**: no drift, survives navigation, fast-forwards correctly after doze; runs in a **foreground service with a persistent notification** (current step, time left, next step) + step-change chime and haptics
- **No-shame streaks**: per-routine completion history, 🔥 streak and "done today" badges — an unfinished today never breaks yesterday's streak
- Accessibility: labeled controls, timer arc content description, non-color "almost done" cue; screen stays awake during a routine
- Local-first storage (Room/SQLite with versioned migrations), MVVM with Jetpack Compose + Navigation
- **Unit tests** (timer engine, streak logic, builder validation) + **GitHub Actions CI** (lint, test, assemble)

## Roadmap (from the research MVP plan)

| Week | Work |
|---|---|
| 0 | Validate: post mockups/screens to r/ADHD + ADHD TikTok before investing more |
| 1–2 | ✅ Scaffold (builder, list, Room) |
| 3 | ✅ Visual countdown player · ✅ persistent notification of current step |
| 4 | ✅ No-shame streaks · ⏳ Home-screen widget (Glance) |
| 5 | Alarms/reminders + Samsung/Xiaomi battery-optimization onboarding, routine templates |
| 6 | Onboarding (max 3 screens), accessibility polish |
| 7 | Play Billing: free tier (2 routines), 7-day trial, annual subscription |
| 8 | Closed beta (50–100 r/ADHD volunteers), ASO ("ADHD visual timer", "ADHD routine planner"), launch |
| v2 | Spring Boot backend: cloud sync, family/coach sharing, web companion (premium upsells) |

## Build & run

**CLI** (JDK 17+; the Gradle wrapper is committed):

```bash
cd routineflow-android
./gradlew assembleDebug   # or: ./gradlew lint test assembleDebug
```

**Android Studio**: open `routineflow-android/` (Ladybug or newer) and run on a device/emulator with **Android 8.0+ (API 26)**.

CI runs `lint test assembleDebug` on every PR via `.github/workflows/android-ci.yml`.

## Architecture

```
app/src/main/java/com/routineflow/app/
├── RoutineFlowApp.kt          # Application: provides repository + session manager
├── MainActivity.kt            # Single-activity Compose entry point
├── data/                      # Room: Routine, RoutineStep, RoutineCompletion, DAO, repository
├── domain/                    # StreakCalculator (pure, unit-tested)
├── timer/                     # RoutineSessionManager (wall-clock engine) + foreground service
└── ui/
    ├── navigation/NavGraph.kt # routines → builder[?routineId] / player/{id}
    ├── routines/              # List screen + VM (streak badges, resume, delete confirm)
    ├── builder/               # Create/edit routine screen + VM (icons, reorder)
    ├── player/                # Visual timer screen + VM (core feature)
    └── theme/                 # Calm low-stimulation Material3 palette
```

Decisions worth keeping: **local-first** (privacy is a selling point in this niche — see Migraine Buddy's data-sharing backlash), **no login wall** (ADHD users abandon long onboarding), **single module** until the app earns complexity. The timer is driven by `SystemClock.elapsedRealtime()` deltas, never tick counting — accuracy through doze is the product.
