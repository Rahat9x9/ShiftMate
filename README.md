# ShiftMate — Security Staff Shift & Incident App

**Built by Rahat Gul** · Android Developer (Kotlin / Java) · MSc Information Technology with Merit, UWE Bristol
GitHub: [github.com/Rahat9x9](https://github.com/Rahat9x9) · LinkedIn: [linkedin.com/in/rahat9x9](https://www.linkedin.com/in/rahat9x9)

> A portfolio project. ShiftMate is not a commercial product and has no claimed users or revenue.
> It was designed and built to solve a real operational problem I saw while working in UK
> hotel and site security: shifts, attendance and incident reporting managed over WhatsApp and paper.

---

## The problem

In many small and mid-size security teams, day-to-day operations still run on group chats and paper:

- **Shifts** are sent as screenshots or messages. Guards miss changes, double-book, or turn up at the wrong site.
- **Check-in / check-out** is a message in a group chat ("on site 👍"). There is no reliable record of who arrived, when, or where — a problem for payroll, lone-worker safety, and client billing.
- **Incident reports** are written on paper or typed into chat. Photos get lost, details are incomplete, and managers cannot search or audit what happened.
- **Managers** have no live view. To know who is on site right now, they scroll through hundreds of chat messages.
- **Lone workers are unprotected.** A guard alone on a night shift who is injured, ill or attacked may not be noticed for hours — there is no check-in timer and no panic button.
- **Patrols cannot be proved.** Clients pay for hourly patrols, but a paper logbook can be filled in from the office. There is no proof the officer was at each checkpoint, and a missed patrol is only found days later.
- **Incident photos prove little.** A normal phone photo can be edited or re-dated, so evidence is weak when an insurer, client or court asks questions.

The result: missed shifts, disputed hours, weak incident evidence, and a lot of manager time spent chasing updates.

## The solution

ShiftMate replaces the group chat with one focused Android app for guards and managers:

| Who | What they can do |
|---|---|
| **Security officer (guard)** | See upcoming shifts, check in/out with time + location, answer timed welfare checks, press SOS in an emergency, scan QR/NFC patrol checkpoints, submit an incident report with tamper-evident photo in under a minute |
| **Manager / supervisor** | Publish shifts, see live on-site status, receive automatic alerts for SOS / missed welfare checks / missed patrols with last known location, review incident reports with photos and timestamps |

Everything is timestamped, searchable, and stored centrally — so hours can be verified, incidents can be audited, and nobody has to scroll a chat to find out who is on site.

## Features

- **Authentication & roles** — Firebase Auth sign-in; each user has a role (`OFFICER` or `MANAGER`) that controls what they see.
- **Shift list** — upcoming and past shifts with site, date, start/end time and status; updates in real time from Firestore.
- **Check-in / check-out** — one-tap check-in records timestamp and device location; status changes (`SCHEDULED → CHECKED_IN → COMPLETED`) are visible to managers immediately.
- **Incident reporting** — structured form (type, severity, description) with photo attachment uploaded to Firebase Storage; works offline and syncs when back online.
- **Manager dashboard** — live list of who is on site, today's shifts, and latest incidents.
- **Offline-first** — shifts and incidents are cached in Room; the app stays usable in basements, car parks and other low-signal sites, then syncs automatically.

### Safety & proof features (v2)

- **🚨 Lone-worker safety** — during a lone shift the app asks "I'm OK?" on a timer (default hourly). Confirming stores a fresh location. If a check is missed past a grace period, the app **escalates by itself**: a manager alert is raised with the officer's last known location. A huge one-press **SOS panic button** works with no signal — the alert is recorded with time + location and sent automatically when coverage returns, and the officer is told honestly whether it has been delivered yet.
- **📍 QR/NFC patrol checkpoints** — each checkpoint is a printed QR code or NFC tag fixed at a location (e.g. "Car Park B – Level 2"). Scanning is time-stamped proof the officer was physically there. If a checkpoint is not visited within its interval + grace, a **missed-patrol alert** reaches the manager while there is still time to act — not days later in a logbook. Manual code entry is the fallback for a damaged code.
- **🤖 AI-assisted incident summary** — the officer types rough notes ("man collapsed near reception, bleeding, gave first aid, called ambulance") and the app structures them into a professional report: type, severity, what happened, action taken, follow-up, with a confidence score. **Honest design:** the default engine is on-device and rule/template-based (keyword classification + sentence structuring) — no network, no cost, no data leaves the phone, and it never invents facts. A remote AI API can be plugged in behind the same interface later. The officer always reviews and can edit before submitting.
- **📴 Offline-first, everywhere** — every feature (check-in, SOS, welfare checks, patrol scans, incidents, photos) writes to Room first with `syncPending = true`. A WorkManager sync engine uploads in priority order (safety alerts first) when connectivity returns, with exponential backoff. Timestamps are always the real event time, not the upload time.
- **📸 Tamper-evident photo evidence** — capture time and GPS location are stamped onto the image pixels (not just editable EXIF), then a SHA-256 hash of the stamped file is stored and chained to the previous evidence record. Altering, deleting or reordering photos breaks the hash chain, so evidence can be *verified*, not just believed.

## Tech stack

| Layer | Technology |
|---|---|
| Language | Kotlin |
| UI | Jetpack Compose (Material 3), single-Activity, Navigation Compose |
| Architecture | MVVM + Repository pattern, Clean Architecture layering (UI → ViewModel → Repository → Data) |
| Async | Coroutines & Flow (StateFlow for UI state) |
| Dependency injection | Hilt |
| Backend | Firebase Authentication, Cloud Firestore (real-time data), Firebase Storage (incident photos) |
| Local storage | Room (offline cache) |
| Location | Fused Location Provider (Play Services) for check-in, welfare checks, SOS |
| Background work | WorkManager (offline sync, welfare/patrol escalation checks) |
| Scanning | CameraX + ML Kit barcode scanning (QR), NFC (NfcAdapter) for patrol checkpoints |
| Evidence integrity | SHA-256 hash + hash-chaining of stamped photos |
| Testing | JUnit, Mockito, Espresso (test structure included) |

## Architecture

```
┌─────────────────────────────────────────────────────┐
│  UI layer (Jetpack Compose screens)                 │
│  Login · Dashboard · Shifts · Check-in · Incident   │
│  Manager                                            │
└──────────────────────┬──────────────────────────────┘
                       │ StateFlow<UiState>
┌──────────────────────▼──────────────────────────────┐
│  ViewModels (MVVM)                                  │
│  Hold UI state, handle user actions, no Android     │
│  framework code → unit-testable                     │
└──────────────────────┬──────────────────────────────┘
                       │
┌──────────────────────▼──────────────────────────────┐
│  Repositories                                       │
│  ShiftRepository · IncidentRepository · AuthRepo    │
│  Single source of truth: merges Firestore + Room    │
└───────────┬──────────────────────────┬──────────────┘
            │                          │
┌───────────▼───────────┐  ┌───────────▼──────────────┐
│  Firebase             │  │  Room (local cache)      │
│  Auth · Firestore ·   │  │  Offline shifts &        │
│  Storage              │  │  pending incidents       │
└───────────────────────┘  └──────────────────────────┘
```

Key decisions, and why:

- **MVVM + StateFlow** — UI is a pure function of state; ViewModels survive rotation and are easy to unit test.
- **Repository as single source of truth** — screens never talk to Firebase directly, so the backend can change without touching UI code.
- **Offline-first with Room** — security sites often have poor signal. Check-ins and incidents are saved locally first (`syncPending = true`) and uploaded when connectivity returns, so no report is ever lost.
- **Role-based UI** — one codebase serves officers and managers; navigation and actions adapt to the signed-in user's role.
- **Pure domain logic** — lone-worker escalation, patrol due/missed decisions and incident structuring live in `domain/` with no Android/Firebase dependencies, so they are unit-tested directly (`LoneWorkerMonitorTest`, `PatrolAndSummaryTest`).
- **Honest automation** — the incident-summary engine shows its confidence and never invents facts; SOS tells the officer if it is still waiting for signal. Trust matters more than magic in a safety app.

## Screenshots

> Placeholder — add real screenshots here before sharing publicly.
> Suggested set (capture on a Pixel emulator, light theme):
>
> 1. `docs/screenshots/01-login.png` — Login screen with role-aware sign-in
> 2. `docs/screenshots/02-dashboard.png` — Officer dashboard: next shift + check-in button
> 3. `docs/screenshots/03-shifts.png` — Shift list with status chips
> 4. `docs/screenshots/04-checkin.png` — Check-in confirmation with time and location
> 5. `docs/screenshots/05-incident.png` — Incident report form with photo attached
> 6. `docs/screenshots/06-manager.png` — Manager view: live on-site list + latest incidents
> 7. `docs/screenshots/07-safety.png` — Lone-worker screen: welfare countdown + SOS button
> 8. `docs/screenshots/08-patrol.png` — Patrol checkpoints with scan history
> 9. `docs/screenshots/09-summary.png` — Auto-structured incident report preview

## Project structure

```
shiftmate/
├── README.md
├── docs/
│   └── ShiftMate-Project-Summary.md      ← one-page summary for employers
└── app/src/main/java/com/rahatgul/shiftmate/
    ├── MainActivity.kt                   ← single Activity, Compose NavHost
    ├── ShiftMateApp.kt                   ← Application class (Hilt)
    ├── data/
    │   ├── model/        User · Shift · Incident · Safety (welfare/SOS)
    │   │                 Patrol (checkpoints/scans) · PhotoEvidence
    │   ├── repository/   Auth · Shift · Incident · Safety · Patrol
    │   ├── local/        AppDatabase (Room v2) · Shift/Incident/Safety/
    │   │                 Patrol/Evidence DAOs
    │   ├── remote/       FirebaseDataSource.kt
    │   └── sync/         OfflineSyncWorker.kt (WorkManager)
    ├── domain/           LoneWorkerMonitor · PatrolMonitor
    │                     IncidentSummaryEngine (on-device + optional AI API)
    │                     PhotoEvidenceStamper (stamp + SHA-256 chain)
    ├── di/               AppModule.kt (Hilt providers)
    └── ui/
        ├── login/        LoginScreen.kt · LoginViewModel.kt
        ├── dashboard/    DashboardScreen.kt · DashboardViewModel.kt
        ├── shifts/       ShiftsScreen.kt · ShiftsViewModel.kt
        ├── checkin/      CheckInScreen.kt · CheckInViewModel.kt
        ├── incident/     IncidentReportScreen · IncidentViewModel
        │                 IncidentSummaryPreview (structured report)
        ├── safety/       SafetyScreen (SOS + welfare) · SafetyViewModel
        ├── patrol/       PatrolScreen (QR/NFC) · PatrolViewModel
        ├── manager/      ManagerScreen.kt · ManagerViewModel.kt
        └── theme/        Theme.kt
```

## How to run

1. Clone the repository and open it in **Android Studio** (Hedgehog or newer).
2. Create a free Firebase project at [console.firebase.google.com](https://console.firebase.google.com):
   - Enable **Authentication → Email/Password**
   - Create **Cloud Firestore** (start in test mode for local development)
   - Enable **Storage**
   - Register an Android app with package name `com.rahatgul.shiftmate` and download **`google-services.json`** into the `app/` folder.
3. Sync Gradle (dependencies are declared in `app/build.gradle.kts` — see `docs/build-setup.md` for the full list and versions).
4. Run on an emulator or device (API 26+). Create two test users in Firebase Auth and add matching documents in the `users` Firestore collection with `role: "OFFICER"` and `role: "MANAGER"` to see both experiences.

### Firestore data model

```
users/{uid}        { name, email, role: OFFICER | MANAGER, phone }
shifts/{shiftId}   { officerId, siteName, siteAddress, startTime, endTime,
                     status: SCHEDULED | CHECKED_IN | COMPLETED | MISSED,
                     checkInTime, checkInLat, checkInLng, checkOutTime }
incidents/{id}     { officerId, shiftId, type, severity, description,
                     roughNotes, structuredSummary, actionTaken, followUp,
                     photoUrl, evidenceSha256, createdAt }
welfare_checks/{id} { officerId, shiftId, dueAt, confirmedAt,
                     status: PENDING | CONFIRMED_OK | MISSED | ESCALATED,
                     lastLat, lastLng }
safety_alerts/{id} { officerId, officerName, shiftId, siteName,
                     type: SOS_PANIC | MISSED_WELFARE_CHECK | MISSED_PATROL,
                     status: ACTIVE | ACKNOWLEDGED | RESOLVED, lat, lng,
                     createdAt }   ← Cloud Function sends FCM to managers
patrol_checkpoints/{id} { siteName, label, code, intervalMinutes, graceMinutes }
patrol_scans/{id}  { checkpointId, officerId, shiftId, method: QR | NFC |
                     MANUAL_CODE, scannedAt, lat, lng }
photo_evidence/{id} { incidentId, officerId, photoUrl, capturedAt,
                     lat, lng, sha256, previousHash }
```

## What I would build next

- Push notifications for new/changed shifts and safety alerts (Firebase Cloud Messaging + Cloud Functions)
- Geofence validation on check-in (warn if checking in far from site)
- Manager shift-creation UI and rota export (CSV) for payroll
- Client patrol report export (PDF) generated from checkpoint scans
- Optional remote AI summary behind the existing `IncidentSummaryEngine` interface (server-side key, data-protection review first)
- Full unit/UI test coverage and CI

## About the developer

I am an Android developer with 3 years of experience building native apps in Kotlin and Java
(Jetpack Compose, MVVM/MVI, Clean Architecture, REST APIs, Firebase, automated testing), strong
Python and JavaScript, and an MSc in Information Technology with Merit from UWE Bristol. I also
have UK security industry experience (SIA Door Supervisor, hotel and site security), which is
where the idea for ShiftMate came from: I have lived the WhatsApp-rota problem myself.
