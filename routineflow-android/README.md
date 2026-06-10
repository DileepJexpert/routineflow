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

## Status: Week 1–3 scaffold ✅

Implemented in this scaffold:
- Routine list with create/delete + sample routine ("Morning Launch")
- Routine builder: name + ordered steps with per-step minutes
- **Routine player: shrinking-arc visual timer**, step progress, next-step preview, pause/skip, completion celebration
- Local-first storage (Room/SQLite), MVVM with Jetpack Compose + Navigation

## Roadmap (from the research MVP plan)

| Week | Work |
|---|---|
| 0 | Validate: post mockups/screens to r/ADHD + ADHD TikTok before investing more |
| 1–2 | ✅ This scaffold (builder, list, Room) |
| 3 | ✅ Visual countdown player · ⏳ persistent notification of current step |
| 4 | Home-screen widget (Glance), no-shame streaks |
| 5 | Alarms/reminders + Samsung/Xiaomi battery-optimization onboarding, routine templates |
| 6 | Onboarding (max 3 screens), accessibility, polish |
| 7 | Play Billing: free tier (2 routines), 7-day trial, annual subscription |
| 8 | Closed beta (50–100 r/ADHD volunteers), ASO ("ADHD visual timer", "ADHD routine planner"), launch |
| v2 | Spring Boot backend: cloud sync, family/coach sharing, web companion (premium upsells) |

## Build & run

1. Open `routineflow-android/` in **Android Studio** (Ladybug or newer). Gradle sync downloads everything (AGP 8.7, Kotlin 2.0, Compose BOM 2024.12).
2. Run on a device/emulator with **Android 8.0+ (API 26)**.

No Gradle wrapper is committed; Android Studio supplies Gradle automatically (or run `gradle wrapper` once if you build from CLI).

## Architecture

```
app/src/main/java/com/routineflow/app/
├── RoutineFlowApp.kt          # Application: provides repository
├── MainActivity.kt            # Single-activity Compose entry point
├── data/                      # Room: Routine, RoutineStep, DAO, repository
└── ui/
    ├── navigation/NavGraph.kt # routines → builder / player/{id}
    ├── routines/              # List screen + VM
    ├── builder/               # Create-routine screen + VM
    ├── player/                # Visual timer screen + VM (core feature)
    └── theme/                 # Calm low-stimulation Material3 palette
```

Decisions worth keeping: **local-first** (privacy is a selling point in this niche — see Migraine Buddy's data-sharing backlash), **no login wall** (ADHD users abandon long onboarding), **single module** until the app earns complexity.
