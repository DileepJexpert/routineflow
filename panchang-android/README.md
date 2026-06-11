# Mera Panchang 🪔

**An offline, computed Hindi/English panchang with festival dates derived from real astronomy.** No account, no network, no permissions at all.

> Working title — check Play Store / domain / social handle availability before launch.
> Why this app? It's idea #3 in [`../APP_IDEAS_RESEARCH_2026.md`](../APP_IDEAS_RESEARCH_2026.md): the generalist devotional space is VC-saturated (Sri Mandir, $53M raised, still loss-making), but the research verdict is that a **narrow niche done deeply** is viable — and the verified persistent complaint in competitor apps is **vernacular panchang accuracy**. This scaffold's bet: own accuracy with a real ephemeris instead of lookup tables.

## The pitch

Most small panchang apps ship hardcoded date tables that go stale and contradict each other. Mera Panchang **computes** everything on-device from astronomical first principles — sun and moon longitudes (Meeus/ELP truncations), Lahiri ayanamsa, NOAA-style sunrise — so it works offline forever, for any city, including the **diaspora cities where ARPU is 10× domestic** (₹7,000 vs ₹600–800, per the research).

- All **five limbs** at local sunrise: tithi (with end time), nakshatra (with end time), yoga, karana, plus paksha, moon phase, sunrise/sunset
- **Festival dates are computed, not hardcoded**: tithi rules inside Gregorian windows (solar rules for Sankranti), so the same engine produces 2027, 2030, … with zero maintenance
- **Hindi-first**: full हिन्दी localization (tithi/nakshatra/yoga/karana names in Devanagari)
- **WhatsApp share** of today's panchang and festival countdowns — the research's verified organic channel (festival install spikes)
- 17 preset cities: 12 Indian + Dubai, Singapore, London, New York, Toronto (the subscription angle later is diaspora)

## Engine accuracy (and honesty)

- Moon: 44-term truncated ELP series (~0.005°) → tithi boundaries within ~a minute of full ephemerides
- Sun: Meeus ch. 25 (~0.01°); Lahiri ayanamsa linearized (±0.02° for 1950–2050)
- Verified in unit tests against **eclipses** (a lunar eclipse *is* a full moon), equinox/solstice instants, published Delhi sunrise bounds, and known festival dates (Diwali 2025, Dussehra 2025, Holi 2026, Raksha Bandhan 2026)
- Known limits (shown in-app): udaya-tithi reckoning can differ ±1 day from regional conventions that use midnight/pradosh prevailing rules; adhik-maas years can shift a window edge. The roadmap's lunar-month engine removes the window heuristic.

## Status: MVP scaffold ✅

Today screen (five limbs + share) · Festivals screen (20 major festivals, next 13 months, countdowns, per-festival share) · city picker · Hindi + English · 21 unit tests · CI.

## Roadmap

| Phase | Work |
|---|---|
| ✅ 0 | This scaffold: computed panchang + festivals, hi/en, share |
| 1 | Proper lunar-month + adhik-maas engine (replaces Gregorian windows); prevailing-tithi rules per festival (pradosh/midnight) |
| 2 | Pick ONE tradition/region and go deep (e.g. Purnimanta UP/Bihar set: vrat list, Ekadashi names, Chhath details) — per the research, this is the only winnable position |
| 3 | Home-screen widget (today's tithi), daily notification, muhurat times (rahu kaal, abhijit) |
| 4 | Festival-spike ASO + WhatsApp share images (not just text); diaspora cities → annual subscription for premium content |

## Build & run

```bash
cd panchang-android
./gradlew assembleDebug   # or: ./gradlew lint test assembleDebug
```

Android Studio: open `panchang-android/`, Android 8.0+ (API 26). CI builds this module in the repo's matrix.

## Architecture

```
app/src/main/java/com/merapanchang/app/
├── astro/        # Pure astronomy: Julian day, Sun (Meeus 25), Moon (44-term ELP),
│                 # Lahiri ayanamsa, NOAA-style sunrise — all unit-tested vs eclipses
├── panchang/     # PanchangCalculator (five limbs at udaya + end-time bisection),
│                 # FestivalRule/FestivalCalculator (computed dates)
├── data/         # 17 preset cities + SharedPreferences-backed settings
└── ui/           # Compose: Today + Festivals tabs, saffron theme, share intents
```

Decisions worth keeping: **everything computed, nothing fetched** (a panchang's facts don't need a server — privacy and offline are features here); **indices, not strings, cross the domain boundary** (UI resolves names from localized string-arrays, so adding a language touches one XML file); **tests anchored to eclipses** — astronomical events that cannot be wrong.
