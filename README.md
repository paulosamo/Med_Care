<p align="center">
  <img src="docs/banner.svg" alt="MedCare — Your Health, Simplified, by Paul Osamo" width="100%" />
</p>

<p align="center">
  <img alt="Android" src="https://img.shields.io/badge/Android-3DDC84?logo=android&logoColor=white">
  <img alt="Kotlin" src="https://img.shields.io/badge/Kotlin-2.0.21-7F52FF?logo=kotlin&logoColor=white">
  <img alt="Jetpack Compose" src="https://img.shields.io/badge/Jetpack%20Compose-Material%203-4285F4?logo=jetpackcompose&logoColor=white">
  <img alt="Firebase Auth" src="https://img.shields.io/badge/Firebase-Authentication-FFCA28?logo=firebase&logoColor=black">
  <img alt="Cloud Firestore" src="https://img.shields.io/badge/Firebase-Cloud%20Firestore-FFCA28?logo=firebase&logoColor=black">
  <img alt="Min SDK" src="https://img.shields.io/badge/minSdk-24-7c5cff">
  <img alt="Target SDK" src="https://img.shields.io/badge/targetSdk-36-7c5cff">
</p>

<p align="center">
  <strong>Your Health, Simplified.</strong><br />
  An Android healthcare companion for onboarding, Firebase sign-in, appointments, records, medication reminders, and a home dashboard.
</p>

MedCare is an Android healthcare companion built with Kotlin and Jetpack Compose. The app covers onboarding, Firebase email and Google sign-in, a home dashboard, appointments, an editable health profile, medical records, a doctor directory, medication reminders with local notifications, and demo billing.

This project is a client-side Android application. Patient data is stored in Cloud Firestore under each signed-in user. Firebase Authentication is the live sign-in backend. Billing is a demonstration and never charges money.

## Screenshots

<p align="center">
  <img src="docs/screenshots/showcase.png" alt="MedCare onboarding and sign-in screens in phone frames" width="100%" />
</p>

These captures come from a local debug build of the earlier launch flow. The rebuilt app keeps onboarding and sign-in, then opens the full navigation graph.

| Onboarding | Sign in |
| --- | --- |
| ![MedCare onboarding screen](docs/screenshots/onboarding.png) | ![MedCare login screen](docs/screenshots/login.png) |

After sign-in, the home dashboard and the other feature screens are registered on the active navigation graph, with back navigation and a bottom bar for Home, Visits, Doctors, Meds, and Profile.

## Features

### In the current launch flow

<table>
  <tr>
    <td align="center" width="25%">
      <strong>Onboarding</strong><br />
      Introduction carousel for appointments, medical records, and medication reminders.
    </td>
    <td align="center" width="25%">
      <strong>Sign in</strong><br />
      Email and password against Firebase Authentication, with a persistent session and password reset.
    </td>
    <td align="center" width="25%">
      <strong>Register</strong><br />
      Firebase account creation. The form also collects full name and phone number.
    </td>
    <td align="center" width="25%">
      <strong>Home dashboard</strong><br />
      Greeting, next upcoming appointment, quick actions, and shortcuts to records, billing, and emergency.
    </td>
  </tr>
  <tr>
    <td align="center">
      <strong>Material 3</strong><br />
      Edge-to-edge layout and light/dark color schemes.
    </td>
    <td align="center">
      <strong>Appointments</strong><br />
      Book a doctor, date, and time. View upcoming and past visits, and cancel an upcoming visit.
    </td>
    <td align="center">
      <strong>Health profile</strong><br />
      Editable personal info stored in Cloud Firestore for the signed-in user.
    </td>
    <td align="center">
      <strong>Medications</strong><br />
      Saved medicines, mark-as-taken, and local reminder notifications, including after reboot and before first unlock.
    </td>
  </tr>
  <tr>
    <td align="center">
      <strong>Doctor directory</strong><br />
      Searchable doctor list from Firestore, with a bundled JSON fallback, then booking.
    </td>
    <td align="center">
      <strong>Medical records</strong><br />
      Add and delete visit, lab, and vaccine records for the signed-in user.
    </td>
    <td align="center">
      <strong>Demo billing</strong><br />
      Sample charges only. Recording a demo payment never charges money.
    </td>
    <td align="center">
      <strong>Google Sign-In</strong><br />
      Credential Manager sign-in with Firebase Auth, using the Web client ID from Firebase.
    </td>
  </tr>
</table>

### Screens on the active navigation graph

These Compose screens are registered on the graph that `MainActivity` launches.

| Screen | Package | What the UI does |
| --- | --- | --- |
| Onboarding | `ui.screens` | Introduction pages, then navigates to login |
| Login / Sign up | `ui.screens` | Firebase email/password auth, password reset, and Google sign-in |
| Home | `ui.screens` | Dashboard with the next appointment and quick actions |
| Appointments | `ui.screens` | Upcoming and past visits, booking, and cancel |
| Health profile | `ui.screens` | View and edit the signed-in user's profile |
| Medications | `ui.screens` | Saved medicines and local reminder times |
| Doctor directory | `ui.screens` | Search doctors and start a booking |
| Medical records | `ui.screens` | Add and delete the user's records |
| Demo billing | `ui.screens` | Sample bills marked as a demo; no real payment |
| Profile | `ui.screens` | Account links and logout |
| Emergency | `ui.screens` | Dial emergency numbers |

Google Sign-In uses Android Credential Manager and Firebase Auth. It needs Google enabled in Firebase and a `google-services.json` that includes the Web client ID.

## Tech stack

<p align="center">
  <img src="https://skillicons.dev/icons?i=kotlin,androidstudio,firebase,gradle,git" alt="Kotlin, Android Studio, Firebase, Gradle, Git" />
</p>

| Layer | Choice |
| --- | --- |
| Language | Kotlin 2.0.21 |
| UI | Jetpack Compose, Material 3, Material Icons Extended |
| Navigation | Navigation Compose |
| Architecture | MVVM with repositories and StateFlow |
| Auth | Firebase Authentication and Credential Manager |
| Data | Cloud Firestore, with bundled `doctors.json` fallback |
| Google services | Google Services Gradle plugin 4.4.2, applied when `google-services.json` is present |
| Android Gradle Plugin | 8.13.2 |
| Gradle | 8.13 |
| JDK | 17 bytecode target; Android Studio / JDK 17+ recommended |
| Min / target / compile SDK | 24 / 36 / 36 |
| Application ID | `com.paulosa.medcare` |

## Architecture

MedCare is a single-module Android app (`:app`). Compose screens observe ViewModels. ViewModels call repository interfaces. Firebase implementations talk to Auth and Firestore. Medication reminders are scheduled locally and restored after reboot, including Direct Boot before the user first unlocks the phone.

```mermaid
flowchart TD
  MainActivity["MainActivity"] --> Theme["MedCareTheme"]
  Theme --> Nav["MedCareApp navigation graph"]
  Nav --> Onboarding["onboarding"]
  Onboarding --> Login["login"]
  Login --> Firebase["Firebase Auth email / password / Google"]
  Firebase --> Home["home"]
  Home --> Appointments["appointments"]
  Home --> Doctors["doctors"]
  Home --> Meds["medications"]
  Home --> Profile["profile"]
  Home --> Records["records"]
  Home --> Billing["demo billing"]
  Home --> Emergency["emergency"]
  Appointments --> Firestore["Cloud Firestore users/{uid}"]
  Profile --> Firestore
  Meds --> Alarms["local medication alarms"]
```

```
MedCare/
├── app/
│   ├── google-services.json.example   # Firebase template (real file is local-only)
│   └── src/main/
│       ├── AndroidManifest.xml
│       ├── assets/doctors.json
│       ├── java/com/paulosa/medcare/
│       │   ├── MainActivity.kt
│       │   ├── ui/                    # Compose screens, navigation, ViewModels
│       │   ├── data/                  # repositories, Firebase, local stores
│       │   ├── notifications/         # medication alarms and boot receiver
│       │   └── auth/                  # Credential Manager Google sign-in
│       └── res/
├── docs/
│   ├── banner.svg
│   ├── social-preview.png
│   └── screenshots/
├── firestore.rules
├── firestore-tests/           # Security rules tests against the Firestore emulator
├── firebase.json
├── gradle/libs.versions.toml
└── README.md
```

Runtime navigation launched by `MainActivity`:

```
onboarding  →  login  →  home
                         ├── visits / book appointment
                         ├── doctors
                         ├── medications
                         ├── profile / health profile
                         ├── records
                         ├── demo billing
                         └── emergency
```

`MainActivity` hosts one `MedCareApp` graph. Signed-out users see onboarding or login. Signed-in users land on home, with bottom navigation for Home, Visits, Doctors, Meds, and Profile.

Authentication uses Firebase Auth. A successful login, registration, or Google sign-in keeps the session and opens home. Logout returns to login.

## Getting started

<details>
<summary><strong>Prerequisites, Firebase setup, build, and tests</strong></summary>

### Prerequisites

- Android Studio Ladybug or newer, or a command-line Android SDK
- JDK 17 or newer
- Android SDK Platform 36 and matching build tools
- A Firebase project with an Android app registered for package `com.paulosa.medcare`

### 1. Clone the repository

```bash
git clone https://github.com/paulosamo/Med_Care.git
cd Med_Care
```

### 2. Configure the Android SDK path

Android Studio writes `local.properties` automatically. For command-line builds, copy the example and set your SDK path:

```bash
cp local.properties.example local.properties
```

```properties
sdk.dir=/path/to/Android/sdk
```

`local.properties` is gitignored.

### 3. Add Firebase configuration

`./gradlew assembleDebug` succeeds without `google-services.json`. Until that file is added, the app opens and explains that Firebase setup is required. Sign-in and Firestore need the real file.

The Google Services plugin runs when `app/google-services.json` is present. That file contains Firebase project identifiers and API keys, so it is **not** committed.

1. Open the [Firebase console](https://console.firebase.google.com/).
2. Create or select a project.
3. Add an Android app with package name `com.paulosa.medcare`. The earlier app id was `com.example.medcare`, so register the new id even if the Firebase project already exists.
4. Enable **Authentication → Sign-in method → Email/Password**.
5. Enable **Authentication → Sign-in method → Google**, and set a support email.
6. Add the debug SHA-1 for the machine that builds the app:
   ```bash
   keytool -list -v -keystore ~/.android/debug.keystore -alias androiddebugkey -storepass android -keypass android
   ```
   In Firebase: Project settings → Your apps → `com.paulosa.medcare` → Add fingerprint. Download `google-services.json` again so it includes the OAuth client.
7. Create a **Cloud Firestore** database.
8. Publish the rules from [`firestore.rules`](firestore.rules). A signed-in user can read and write only `users/{theirUid}` and its subcollections. Writes must include the fields the app stores, with the expected types. The profile `uid` must match the signed-in user and cannot be changed later. Nested appointment, record, medication, and bill documents are owned through the `users/{uid}` path. The `doctors` collection is readable by signed-in users and is not writable from the app.
9. Download `google-services.json` and place it at `app/google-services.json`.
10. Optional: add documents to the `doctors` collection. If that collection is empty or unreachable, the app uses `app/src/main/assets/doctors.json`.

You can also start from the committed template:

```bash
cp app/google-services.json.example app/google-services.json
```

Then replace every placeholder with values from your Firebase project. The file includes these fields:

- `project_info.project_number`
- `project_info.project_id`
- `project_info.storage_bucket`
- `client.client_info.mobilesdk_app_id`
- `client.oauth_client.client_id`
- `client.api_key.current_key`

Do not commit `app/google-services.json`, API keys, OAuth client IDs, keystores, or `local.properties`.

If a previous revision of this repository included a real `google-services.json`, restrict or rotate that Firebase Android API key in the Google Cloud / Firebase console.

### 4. Build and run

From Android Studio: open the project, sync Gradle, then run the `app` configuration on an emulator or device (API 24+).

From the command line:

```bash
./gradlew assembleDebug
./gradlew installDebug
```

The debug APK is written to `app/build/outputs/apk/debug/`.

On Android 13 and newer, allow notifications when MedCare asks, otherwise medication reminders cannot appear.

### Medication reminders

MedCare schedules a local alarm for each enabled medication time and restores those alarms after reboot. `BootReceiver` and `MedicationAlarmReceiver` are Direct Boot aware, so reminders can be rescheduled and shown even before the user first unlocks the phone. The reminder cache lives in device-protected storage and keeps only the medication id, name, dose, and time needed to fire a notification. Firestore and credential-encrypted storage are used after unlock.

Release builds currently leave minification disabled:

```bash
./gradlew assembleRelease
```

### 5. Tests

```bash
./gradlew test
./gradlew connectedAndroidTest
```

`./gradlew test` runs ViewModel and repository tests with fakes, plus a Robolectric Compose navigation test that opens the main destinations.

### Firestore security rules tests

The rules in [`firestore.rules`](firestore.rules) are covered by emulator tests in [`firestore-tests/`](firestore-tests/). They check that an owner can read and write their own data, that a second signed-in account cannot, that signed-out users cannot read or write, that documents missing required fields are rejected, that the profile `uid` cannot be reassigned, and that the doctor directory is readable when signed in and never writable from the app.

You need Node.js 20+, a JDK, and network access the first time the Firebase emulator downloads.

```bash
cd firestore-tests
npm install
npm run test:rules
```

`npm run test:rules` starts the Firestore emulator with the local rules file, runs the Vitest suite, then shuts the emulator down. These tests use the demo project id `demo-medcare` and do not need `google-services.json` or a live Firebase project.

</details>

## Configuration and secrets

| Name | Location | Committed |
| --- | --- | --- |
| Android SDK path (`sdk.dir`) | `local.properties` | No |
| Firebase config (`google-services.json`) | `app/google-services.json` | No |
| Firebase template | `app/google-services.json.example` | Yes, placeholders only |
| Firestore rules | `firestore.rules` | Yes |
| Firestore rules tests | `firestore-tests/` | Yes |
| Signing keystore (`*.jks`, `*.keystore`) | local machine | No |
| Keystore passwords | `keystore.properties` / `local.properties` | No |

`.gitignore` covers `local.properties`, `google-services.json`, Gradle and module build outputs, IDE files, logs, and keystores.

## Roadmap

- [x] Register the remaining feature screens on the `MainActivity` navigation graph.
- [x] Persist appointments, medications, and profile data in Cloud Firestore.
- [x] Complete Google Sign-In with Firebase Auth.
- [x] Implement forgot-password, profile editing, and the remaining home actions (records, emergency, profile).
- [x] Keep billing clearly marked as a demo that never charges money.
- [x] Add a data layer so screens are not bound directly to sample lists.
- [ ] Capture the home dashboard and remaining feature screens under `docs/screenshots/`.

## License

No license file is included in this repository yet. All rights reserved by the author unless a license is added later.

---

<p align="center">
  Built by <a href="https://paulosamo.vercel.app"><strong>Paul Osamo</strong></a><br />
  Paul Nyariki · Android and web developer · Kenya<br />
  <a href="https://github.com/paulosamo">GitHub</a>
</p>
