# DoseMate 💊

**A senior-simple medication reminder with family sharing.** Android-first, offline-first, no account required.

> Working title — check Play Store / domain / social handle availability before launch.
> Why this app? It's the 🥈 runner-up in [`../APP_IDEAS_RESEARCH_2026.md`](../APP_IDEAS_RESEARCH_2026.md): Medisafe went paid-only in January 2026 and its free users are actively looking for alternatives.

## The pitch

Seniors need two things existing apps fail at: **reminders that actually fire at the right time** on aggressive Android OEMs, and **an interface readable at arm's length** with one obvious action per dose. Their adult children (who pay) need to know it happened.

**Differentiators vs Medisafe ($4.99/mo paywall) and the post-CareZone vacuum:**
- Senior-simple by design: 20sp+ type, high-contrast palette, giant Taken/Skip buttons, two tabs total
- Exact-time reminders (`setExactAndAllowWhileIdle`) with Taken/Skip actions right on the notification
- Offline-first, no login wall — the senior never sees an account screen
- Family wedge with zero backend: share today's dose status to WhatsApp in one tap
- **Monetization (planned):** senior side stays free; adult child pays $4.99–9.99/mo for the caregiver dashboard + missed-dose alerts (v2, Spring Boot)

## Status: MVP scaffold ✅

- Medication CRUD: name, dose text, multiple daily reminder times (Material 3 time picker)
- **Today screen**: every dose for the day as a large card — Taken / Skip / tap-to-undo, "Time to take" highlight, trailing 7-day adherence count
- **Exact-alarm engine**: one armed alarm for the next dose across all meds; fires a high-priority notification with Taken/Skip actions; re-arms itself; reschedules on boot, time, and timezone changes; falls back gracefully when exact-alarm access is denied
- Permission UX: in-context cards for POST_NOTIFICATIONS and SCHEDULE_EXACT_ALARM with settings deep-links
- "Share today with family" → plain-text status via any messaging app
- Room (schema exported + committed), MVVM, Compose, unit-tested dose planner & adherence math, CI

## Roadmap

| Phase | Work |
|---|---|
| ✅ 0 | This scaffold (meds, today, exact alarms, share) |
| 1 | Photo dose confirmation (CameraX) · missed-dose detection (dose still pending N min after time → escalate) |
| 2 | Samsung/Xiaomi battery-optimization onboarding (the OEM alarm-killer problem is the moat) |
| 3 | Caregiver backend (Spring Boot): family accounts, push alerts on missed doses, web dashboard — the paid tier |
| 4 | Play Billing for the family plan · closed beta via r/AgingParents + caregiver Facebook groups |

## Build & run

```bash
cd dosemate-android
./gradlew assembleDebug   # or: ./gradlew lint test assembleDebug
```

Android Studio: open `dosemate-android/`, run on Android 8.0+ (API 26). CI builds this module on every PR (matrix with `routineflow-android`).

## Architecture

```
app/src/main/java/com/dosemate/app/
├── DoseMateApp.kt            # Application: repository + alarm scheduler
├── MainActivity.kt           # Re-arms the alarm on every launch
├── data/                     # Room: Medication, MedTime, DoseLog (composite-key, idempotent)
├── domain/                   # DosePlanner + AdherenceCalculator (pure, unit-tested)
├── reminders/                # AlarmScheduler, Reminder/DoseAction/Boot receivers, notifications
└── ui/
    ├── navigation/           # Bottom bar: Today / My medicines (+ editor route)
    ├── today/                # The senior-facing screen (core feature)
    ├── meds/                 # Manage medicines
    ├── editor/               # Add/edit medicine with time picker
    └── theme/                # Large-type, high-contrast Material 3
```

Decisions worth keeping: **one armed alarm** (the next dose) instead of N scheduled alarms — simpler to reason about, reschedules atomically; **missing log row = pending** — Taken/Skip taps are idempotent upserts keyed on (med, day, minute); **wall-clock domain logic is pure** and tested without Android.
