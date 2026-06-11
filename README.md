# Solo App Portfolio — June 2026

Apps built from the validated market research in [`APP_IDEAS_RESEARCH_2026.md`](APP_IDEAS_RESEARCH_2026.md) (5 research agents + 3 adversarial fact-checkers over 25 load-bearing claims).

| Rank | App | Directory | Status |
|---|---|---|---|
| 🥇 | **RoutineFlow** — ADHD visual routine timer | [`routineflow-android/`](routineflow-android/) | Weeks 1–4 done (minus widget): durable wall-clock timer + foreground notification, editing, no-shame streaks, tests, CI |
| 🥈 | **DoseMate** — senior medication reminder + family sharing | [`dosemate-android/`](dosemate-android/) | MVP scaffold: exact-alarm reminders with Taken/Skip notification actions, senior-simple Today screen, adherence, WhatsApp share |
| 3 | **Mera Panchang** — offline computed panchang + festivals (hi/en) | [`panchang-android/`](panchang-android/) | MVP scaffold: Meeus/ELP ephemeris engine (eclipse-verified tests), five limbs with end times, 20 computed festivals, diaspora cities, WhatsApp share |

Both are Kotlin + Jetpack Compose + Room, offline-first, no login wall, single module, with committed Gradle wrappers and a shared GitHub Actions matrix CI (`lint test assembleDebug` per app).

**Shared v2 direction:** Spring Boot backends as the paid tier (cloud sync / family-coach sharing for RoutineFlow, caregiver alert dashboard for DoseMate).
