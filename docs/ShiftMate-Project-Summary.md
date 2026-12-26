# ShiftMate — Security Staff Shift, Safety & Patrol App

**Rahat Gul** · Android Developer (Kotlin / Java) · MSc Information Technology with Merit, UWE Bristol
rahat9x9@gmail.com · +44 7956 516958 · github.com/Rahat9x9 · linkedin.com/in/rahat9x9

*Portfolio project — designed and built by me to solve real problems from my own work in UK security. Not a commercial product; no users or revenue claimed.*

## The problems I solved

Working in hotel and site security in the UK, I saw shifts, attendance and incident reports managed over WhatsApp and paper. Guards missed rota changes, "on site" messages were the only attendance record, incident photos got lost, and managers had no live view. Worse: a lone guard injured at 3am might not be noticed for hours, clients paid for patrols nobody could prove happened, and incident photos could be edited or re-dated, so the evidence was weak.

## What I built

One Android app for officers and managers:

- **Shifts & check-in** — officers see their rota and check in/out with timestamp + location; managers see live on-site status.
- **🚨 Lone-worker safety** — timed "I'm OK?" welfare checks during lone shifts. A missed check automatically alerts the manager with the officer's last known location. One-press SOS panic button, designed for stress.
- **📍 QR/NFC patrol checkpoints** — scanning a checkpoint code is time-stamped proof of presence; a missed patrol alerts the manager immediately, not days later in a paper logbook.
- **🤖 AI-assisted incident summary** — rough notes ("man collapsed, bleeding, gave first aid, called ambulance") become a structured professional report: type, severity, action taken, follow-up, with confidence score. On-device engine by default (no network, no invented facts, officer reviews before sending); remote AI API can plug in behind the same interface.
- **📸 Tamper-evident photo evidence** — time + GPS stamped onto the image, SHA-256 hash stored and chained to the previous record, so altering or deleting evidence is detectable.
- **📴 Offline-first everywhere** — SOS, welfare checks, patrol scans, incidents and photos all save on the phone first and sync automatically when signal returns (basements, car parks, rural sites). Timestamps are always the real event time.

## How I built it

- **Kotlin + Jetpack Compose (Material 3)**, single-Activity, Navigation Compose
- **MVVM + Repository pattern**, Clean Architecture layering; UI state via StateFlow; **Hilt** DI; **Coroutines & Flow**
- **Firebase** Auth (officer/manager roles), Firestore (real-time data), Storage (evidence photos)
- **Room** as single source of truth for reads; **WorkManager** offline sync with priority order (safety alerts first) and exponential backoff
- **CameraX + ML Kit** QR scanning, **NFC** checkpoint tags, **Fused Location** for check-in/SOS
- Pure, unit-tested domain logic for welfare escalation, patrol due/missed decisions and incident structuring

## Key engineering decisions

1. **Safety first, honestly** — SOS/welfare alerts record locally even with no signal and tell the officer whether they have actually been delivered yet. No fake "sent" ticks.
2. **Offline-first writes** — local save with `syncPending`, background upload with retry; essential where security work actually happens.
3. **Honest automation** — the summary engine shows its confidence, never invents facts, and the officer approves the final report.
4. **Verifiable evidence** — hash-chained, stamped photos can be checked, not just believed.

## What this demonstrates

End-to-end Android development from a real workplace problem: product thinking, modern Compose UI, clean architecture, real-time cloud data, offline sync, background work, location, camera/QR/NFC, cryptography for evidence integrity, and safety-critical UX — the same patterns used in production apps.

**Next steps I would add:** FCM push for rota changes and safety alerts, geofence-validated check-in, manager rota creation with CSV payroll export, client patrol PDF reports, and full test coverage with CI.
