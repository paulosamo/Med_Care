<p align="center">
  <img src="docs/banner.svg" alt="MedCare — Your Health, Simplified, by Paul Osamo" width="100%" />
</p>

<p align="center">
  <img alt="Android" src="https://img.shields.io/badge/Android-3DDC84?logo=android&logoColor=white">
  <img alt="Kotlin" src="https://img.shields.io/badge/Kotlin-2.0.21-7F52FF?logo=kotlin&logoColor=white">
  <img alt="Jetpack Compose" src="https://img.shields.io/badge/Jetpack%20Compose-Material%203-4285F4?logo=jetpackcompose&logoColor=white">
  <img alt="Firebase Auth" src="https://img.shields.io/badge/Firebase-Authentication-FFCA28?logo=firebase&logoColor=black">
  <img alt="Min SDK" src="https://img.shields.io/badge/minSdk-24-7c5cff">
  <img alt="Target SDK" src="https://img.shields.io/badge/targetSdk-36-7c5cff">
</p>

<p align="center">
  <strong>Your Health, Simplified.</strong><br />
  An Android healthcare companion for onboarding, Firebase sign-in, and a home dashboard — with more Compose screens already in the repo.
</p>

MedCare is an Android healthcare companion built with Kotlin and Jetpack Compose. The app currently covers onboarding, Firebase email-and-password authentication, and a home dashboard, with additional Compose screens in the repository for appointments, health records, medications, a doctor directory, and billing.

This project is a client-side Android application. Most clinical and operational screens render sample data in the UI layer. Firebase Authentication is the live backend integration.

## Screenshots

<p align="center">
  <img src="docs/screenshots/showcase.png" alt="MedCare onboarding and sign-in screens in phone frames" width="100%" />
</p>

These captures come from a local debug build of the current launch flow.

| Onboarding | Sign in |
| --- | --- |
| ![MedCare onboarding screen](docs/screenshots/onboarding.png) | ![MedCare login screen](docs/screenshots/login.png) |

The home dashboard is part of the launch flow. Additional feature screens exist in source and can be captured after they are registered on the active navigation graph.

## Features

### In the current launch flow

<table>
  <tr>
    <td align="center" width="25%">
      <strong>Onboarding</strong><br />
      Four-page carousel: appointments, medical records, medication reminders, and specialist chat.
    </td>
    <td align="center" width="25%">
      <strong>Sign in</strong><br />
      Email and password against Firebase Authentication.
    </td>
    <td align="center" width="25%">
      <strong>Register</strong><br />
      Firebase account creation. The form also collects full name and phone number in the UI.
    </td>
    <td align="center" width="25%">
      <strong>Home dashboard</strong><br />
      Greeting, sample upcoming appointment, quick actions, sample vitals, and health tips.
    </td>
  </tr>
  <tr>
    <td align="center">
      <strong>Material 3</strong><br />
      Edge-to-edge layout, light/dark color schemes, and dynamic color on Android 12+.
    </td>
    <td align="center">
      <strong>Appointments UI</strong><br />
      Upcoming/past lists, filters, and a booking sheet. Present in source.
    </td>
    <td align="center">
      <strong>Health profile</strong><br />
      Sample personal info, lab reports, vaccines, and visits. Present in source.
    </td>
    <td align="center">
      <strong>Medications</strong><br />
      Sample reminders, mark-as-taken, refill card, and add-medication sheet.
    </td>
  </tr>
  <tr>
    <td align="center">
      <strong>Doctor directory</strong><br />
      Searchable sample doctor list, rating, and booking sheet.
    </td>
    <td align="center">
      <strong>Patient record</strong><br />
      Sample visit history, lab results, and allergies.
    </td>
    <td align="center">
      <strong>Hospital billing</strong><br />
      Sample patients, doctors, appointments, and simulated M-Pesa checkout.
    </td>
    <td align="center">
      <strong>Google Sign-In</strong><br />
      UI action and Play Services Auth dependency. Handler currently shows “coming soon”.
    </td>
  </tr>
</table>

### Screens implemented in source

These Compose screens exist in the codebase. Several are not yet registered on the navigation graph that `MainActivity` launches, so they are currently reachable from previews or from a secondary graph rather than from the home dashboard.

| Screen | Package | What the UI currently does |
| --- | --- | --- |
| Onboarding | `splash_screen` | Four-page introduction, then navigates to login |
| Login / Sign up | `login_signup` | Firebase email/password auth; Google button is a placeholder |
| Home | `Home_Screen` | Dashboard with sample appointment, stats, and tips |
| Appointments | `Appointment_Screen` | Upcoming/past lists, filters, and a booking sheet |
| Health profile | `HealthProfile` | Sample personal info, lab reports, vaccines, and visits |
| Medications | `Medication_Reminders` | Sample reminders, mark-as-taken, refill card, add-medication sheet |
| Doctor directory | `HospitalDirectory` | Searchable sample doctor list, rating, and booking sheet |
| Patient record | `Profile` | Sample visit history, lab results, and allergies |
| Hospital billing | `Billing` | Sample patients, doctors, appointments, and simulated M-Pesa checkout |

Google Sign-In is present as a UI action and a Play Services Auth dependency. The current handler shows a “coming soon” message and continues to the home screen.

## Tech stack

<p align="center">
  <img src="https://skillicons.dev/icons?i=kotlin,androidstudio,firebase,gradle,git" alt="Kotlin, Android Studio, Firebase, Gradle, Git" />
</p>

| Layer | Choice |
| --- | --- |
| Language | Kotlin 2.0.21 |
| UI | Jetpack Compose, Material 3, Material Icons Extended |
| Navigation | Navigation Compose |
| Auth | Firebase Authentication (`firebase-auth-ktx`, Firebase BoM 33.1.2) |
| Google services | Google Services Gradle plugin 4.4.2; Play Services Auth 21.2.0 |
| Android Gradle Plugin | 8.13.2 |
| Gradle | 8.13 |
| JDK | 11 bytecode target; Android Studio / JDK 17+ recommended |
| Min / target / compile SDK | 24 / 36 / 36 |
| Application ID | `com.example.medcare` |

## Architecture

MedCare is a single-module Android app (`:app`). UI is written as Compose screens grouped by feature package. There is no separate data, domain, or repository layer yet: screens keep local Compose state and, where needed, in-memory sample lists.

```mermaid
flowchart TD
  MainActivity["MainActivity"] --> Theme["MedCareTheme"]
  Theme --> Nav["MediCareNavGraph splash_screen"]
  Nav --> Onboarding["onboarding"]
  Onboarding --> Login["login"]
  Login --> Firebase["FirebaseAuth email / password"]
  Firebase --> Home["home"]
  Home -.-> Unwired["Home actions emit routes not yet on this graph"]
  Unwired -.-> Appointment["appointment"]
  Unwired -.-> Profile["health_profile"]
  Unwired -.-> Medicine["medicine"]
  Unwired -.-> Other["records / payment / profile / setting / emergency"]

  AltGraph["Alternate NavHost in Navigation package"] --> Auth2["auth"]
  AltGraph --> Home2["home"]
  AltGraph --> Health2["health_profile"]
  AltGraph --> Appt2["appointment"]
```

```
MedCare/
├── app/
│   ├── google-services.json.example   # Firebase template (real file is local-only)
│   └── src/main/
│       ├── AndroidManifest.xml
│       ├── java/com/example/medcare/
│       │   ├── MainActivity.kt        # Compose entry point
│       │   ├── Splash_Screen/         # Onboarding + active NavHost
│       │   ├── LogIn_SignIn/          # Firebase auth UI
│       │   ├── Home_Screen/           # Dashboard
│       │   ├── Appointment_Screen/
│       │   ├── HealthProfile/
│       │   ├── Medication_Reminders/
│       │   ├── HospitalDirectory/
│       │   ├── Profile/               # Patient EMR-style record
│       │   ├── Billing/               # Hospital overview and billing UI
│       │   ├── Navigation /           # Alternate NavHost (not launched by MainActivity)
│       │   └── ui/theme/              # Material 3 theme
│       └── res/
├── docs/
│   ├── banner.svg
│   ├── social-preview.png
│   └── screenshots/
├── gradle/libs.versions.toml
└── README.md
```

Runtime navigation launched by `MainActivity`:

```
onboarding  →  login  →  home
```

`MainActivity` hosts `MediCareNavGraph` from the `splash_screen` package. That graph registers `onboarding`, `login`, and `home`. Home action buttons already emit routes such as `appointment`, `health_profile`, `medicine`, `records`, `payment`, `profile`, `setting`, and `emergency`. Those destinations still need to be added to the active graph.

A second `MediCareNavGraph` in the `Navigation` package registers `auth`, `home`, `health_profile`, and `appointment`. `MainActivity` does not use that graph.

Authentication talks directly to `FirebaseAuth.getInstance()`. Successful login or registration navigates to `home` and clears the auth back stack.

## Getting started

<details>
<summary><strong>Prerequisites, Firebase setup, build, and tests</strong></summary>

### Prerequisites

- Android Studio Ladybug or newer, or a command-line Android SDK
- JDK 17 or newer (the project compiles to Java 11 bytecode)
- Android SDK Platform 36 and matching build tools
- A Firebase project with an Android app registered for package `com.example.medcare`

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

The Google Services plugin requires `app/google-services.json`. That file contains Firebase project identifiers and API keys, so it is **not** committed.

1. Open the [Firebase console](https://console.firebase.google.com/).
2. Create or select a project.
3. Add an Android app with package name `com.example.medcare`.
4. Enable **Authentication → Sign-in method → Email/Password**.
5. Download `google-services.json`.
6. Place it at `app/google-services.json`.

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

If a previous revision of this repository included a real `google-services.json`, restrict or rotate that Firebase Android API key in the Google Cloud / Firebase console and confirm Email/Password remains the intended sign-in method.

### 4. Build and run

From Android Studio: open the project, sync Gradle, then run the `app` configuration on an emulator or device (API 24+).

From the command line:

```bash
./gradlew assembleDebug
./gradlew installDebug
```

The debug APK is written to `app/build/outputs/apk/debug/`.

Release builds currently leave minification disabled:

```bash
./gradlew assembleRelease
```

### 5. Tests

```bash
./gradlew test
./gradlew connectedAndroidTest
```

The repository currently includes the default example unit and instrumented tests.

</details>

## Configuration and secrets

| Name | Location | Committed |
| --- | --- | --- |
| Android SDK path (`sdk.dir`) | `local.properties` | No |
| Firebase config (`google-services.json`) | `app/google-services.json` | No |
| Firebase template | `app/google-services.json.example` | Yes, placeholders only |
| Signing keystore (`*.jks`, `*.keystore`) | local machine | No |
| Keystore passwords | `keystore.properties` / `local.properties` | No |

`.gitignore` covers `local.properties`, `google-services.json`, Gradle and module build outputs, and keystores.

## Roadmap

- [ ] Register the remaining feature screens on the `MainActivity` navigation graph.
- [ ] Persist appointments, medications, and profile data instead of sample in-memory lists.
- [ ] Complete Google Sign-In with Firebase Auth.
- [ ] Implement forgot-password, profile editing, and the remaining home actions (records, emergency, settings).
- [ ] Connect billing to a real payment flow; the current M-Pesa path is simulated in the UI.
- [ ] Add a data layer so screens are not bound directly to sample lists.
- [ ] Capture the home dashboard and remaining feature screens under `docs/screenshots/`.

## License

No license file is included in this repository yet. All rights reserved by the author unless a license is added later.

---

<p align="center">
  Built by <a href="https://paulosamo.vercel.app"><strong>Paul Osamo</strong></a><br />
  Paul Nyariki · Android and web developer · Kenya<br />
  <a href="https://github.com/paulosamo">GitHub</a>
</p>
