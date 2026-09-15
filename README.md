<div align="center">

# Khyaal (ख्याल)
### An app for families coordinating an aging parent's care, together

*ख्याल — Hindi for "care" or "looking after."*

**▶️ [Try the live demo](https://appetize.io/app/b_smpbvr2bevx6tv7pso7qqy4nue)** — run the app in your browser, no install needed.

</div>

## Demo

https://github.com/user-attachments/assets/09145aba-877c-48b8-8129-d7d56aa3d502

## Screenshots

<table>
<tr>
<td align="center" width="33%"><img src="screenshots/onboarding_1_one_place.jpeg" width="220"/><br/><sub>Onboarding: one place for parents' care</sub></td>
<td align="center" width="33%"><img src="screenshots/onboarding_2_never_miss_dose.jpeg" width="220"/><br/><sub>Onboarding: never miss a dose</sub></td>
<td align="center" width="33%"><img src="screenshots/onboarding_3_everyone_sees.jpeg" width="220"/><br/><sub>Onboarding: everyone sees the same picture</sub></td>
</tr>
<tr>
<td align="center"><img src="screenshots/family_circle_setup.jpeg" width="220"/><br/><sub>Family Circle setup</sub></td>
<td align="center"><img src="screenshots/home_dashboard.jpeg" width="220"/><br/><sub>Home dashboard</sub></td>
<td align="center"><img src="screenshots/family_timeline.jpeg" width="220"/><br/><sub>Family Care Timeline</sub></td>
</tr>
<tr>
<td align="center"><img src="screenshots/doctors_and_visits.jpeg" width="220"/><br/><sub>Doctors & Visits</sub></td>
<td align="center"><img src="screenshots/emergency_id_card.jpeg" width="220"/><br/><sub>Medical Emergency ID</sub></td>
<td align="center"><img src="screenshots/weekly_digest_dark.jpeg" width="220"/><br/><sub>Weekly Care Digest (dark theme)</sub></td>
</tr>
</table>

---

## What problem is this solving?

Most Indian families look after their aging parents together — but without any real system for it. One sibling knows the medicine schedule, another remembers the doctor's last advice, and nobody has the full picture. Things get missed: a dose, a follow-up, a warning sign. It's not that nobody cares — it's that there's no shared place to keep track of any of it.

This gets harder with distance, but distance isn't the real problem. Even a son living five minutes away from his parents runs into the same gap.

## Why build this instead of just another health app?

Before building this, I looked at what already exists for Indian families: Anvayaa, Samarth, Care247, Health4Silvers. All of them solve this by selling you a **person** — a paid care manager who tracks everything for you, usually ₹15,000–30,000 a month, mostly aimed at NRIs.

Nobody is building the simple version: free software that just gives a family one shared place to see what's going on. That's what Khyaal is.

## Who is this for?

- **The child coordinating care** — usually living nearby, the one everyone calls when something's needed, currently keeping track of everything through memory and WhatsApp
- **The sibling who lives far away** — wants to know what's happening without having to ask every time
- **The parent themselves** — may not be very comfortable with apps, so they only see a simple, large-text medicine checklist, not the full app

## How the app is designed to feel

- **One shared record, not five separate conversations.** Every dose, doctor visit, and note lives in one place everyone in the family can see.
- **Easy to log things.** Scanning a prescription with the camera is much easier than typing it all in by hand.
- **Two different experiences for two different people.** The dashboard is built for the adult child managing things. The medicine checklist is a separate, much simpler screen built for the parent.
- **Calm, not alarming.** A missed dose just shows up quietly in the timeline. Red is only used for the actual emergency card — nowhere else.

## What's in the app

- **Onboarding** — three short screens explaining what the app does
- **Family Circle setup** — add the parent's profile, add family members, and give each one a role (Owner, Editor, or Viewer)
- **Home dashboard** — greets you by time of day, shows today's medicine progress, the next doctor's appointment, and recent activity
- **Medicine Checklist** — a separate, large-text screen made for the elderly parent to mark off their own doses
- **Add Prescription** — opens the real camera, takes a photo, and uses Gemini AI to read the medicine name, dosage, frequency, and doctor from it. If that fails, you can just type it in instead
- **Family Timeline** — everything that's happened, filterable by Meds / Vitals / Visits / Family
- **Doctors & Visits** — every doctor connected to the family, with the next appointment, a call button, and visit history
- **Weekly Digest** — a simple weekly summary, good for a sibling checking in from far away
- **Emergency ID card** — blood group, allergies, current medicines, and emergency contacts, shareable with a QR code for paramedics
- **Dark mode** — a full dark theme, switchable in Settings

## How it's built

- **Language:** Kotlin
- **UI:** Jetpack Compose (Material 3)
- **Pattern:** MVVM — a ViewModel and Repository layer sitting between the UI and the database
- **Database:** Room, storing the parent's profile, family members, medications, medication logs, doctors, timeline entries, and vitals
- **Settings storage:** Jetpack DataStore (for things like the dark mode toggle)
- **Reminders:** WorkManager runs a check every 15 minutes. If a dose isn't marked taken within 2 hours of its scheduled time, it's automatically marked missed and logged to the timeline
- **AI:** Gemini API reads prescription photos and pulls out the medicine details as structured data. If there's no API key, or the photo can't be read, it falls back to a default instead of breaking
- **Camera:** Uses the real device camera (not a placeholder), and asks for camera permission the first time you scan a prescription
- **Notifications:** Asks for notification permission on Android 13 and above, so reminders can actually show up

Minimum Android version supported: Android 7.0 (API 24).

### Project structure

```
app/src/main/java/com/example/
├── api/                    # Gemini OCR client for reading prescriptions
├── data/                   # Room database, entities, repository, preferences
├── ui/                     # All screens, theme, ViewModel, navigation
└── worker/                 # The medication reminder background job
```

## The trade-off

The hard choice was shipping a real, working single-device version now instead of waiting to build the shared backend first. The alternative rejected: hold the whole app back until Firebase-backed real-time sync was in place, so every family member's phone stays in sync from day one.

What that cost: right now, the "Family Circle" — different members, different roles — is real and stored properly, but it doesn't actually sync between different people's phones yet. That undercuts the core premise ("one shared record, not five separate conversations") until sync is built. The data model is already structured to support it; it just isn't connected. Shipping the single-device version first was a bet that a working, well-designed app was worth more to build and test against than a half-finished multi-device one.

## How I would measure it

**North star: % of missed doses that get a family response within 2 hours.** The whole point of a shared timeline is that a missed dose doesn't just sit unnoticed — someone in the family circle sees it and does something. If that response time is slow or nobody reacts, the coordination premise isn't actually working, no matter how complete the feature list looks.

Supporting metrics:

- **% of family members who open the app at least once a week** — tests whether this is genuinely a *shared* tool, not just something the primary caregiver uses alone.
- **% of prescriptions successfully read by the AI scanner without falling back to manual entry** — a direct proxy for whether the camera-first logging is actually reducing friction, or just adding a failed attempt before typing anyway.
- **Weekly Digest open rate** — the feature built specifically for a distant sibling "checking in without having to ask" — if it's not being opened, that user need isn't actually being met.

## What this is — and isn't — built for, right now

Being upfront about this, since it matters:

- **This works on one device at a time.** The "Family Circle" with different family members and roles is real and stored properly, but right now it doesn't sync between different people's phones. To make that real, the next step would be a shared backend (like Firebase) so a note one sibling adds actually shows up on another sibling's phone. The data is already structured to support this — it just isn't connected yet.
- **No telemedicine, billing, or insurance features** — left out on purpose, not forgotten.
- **No smartwatch or health-device integration** — vitals are entered by hand for now.

## Running it yourself

**You'll need:** [Android Studio](https://developer.android.com/studio)

1. Clone this repo and open it in Android Studio, and let it sync.
2. Create a file named `.env` in the project's root folder with:
   ```
   GEMINI_API_KEY=your_key_here
   ```
   (see `.env.example`). Without a key, prescription scanning just falls back to default sample data — everything else in the app works fine without it.
3. Run it on an emulator or a real device. Allow camera and notification permissions when asked, to use everything the app offers.

The app comes pre-loaded with sample data — a parent profile, family members, medicines, doctors, and a week of activity — so there's nothing you need to type in to explore it.

## Things to clean up before this goes anywhere public

- The app's internal package name is still `com.example` (an AI Studio default) and the project is still called `"My Application"` internally — totally fine for a portfolio project, but would need renaming before any real release
- No automated testing pipeline set up yet
