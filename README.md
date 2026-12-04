# PeakPlay — Multi-Platform Soccer Academy Management System

[![PeakPlay CI](https://github.com/Guezguezahmed/peakplay-platform/actions/workflows/ci.yml/badge.svg)](https://github.com/Guezguezahmed/peakplay-platform/actions/workflows/ci.yml)

A full-stack, cross-platform **Soccer Academy & Tournament Management Platform** featuring native **Android (Kotlin + Jetpack Compose)**, native **iOS (Swift + SwiftUI)**, and a **NestJS + MongoDB** REST API.

---

## Platform Architecture

```text
peakplay-platform/
├── Android/                   # Native Android app (Kotlin, Jetpack Compose, Material 3, Retrofit)
├── IOS/                       # Native iOS app (Swift, SwiftUI, CoreData)
├── Backend/                   # NestJS 11 REST API (/api/v1, MongoDB, JWT, Swagger at /api)
├── .github/workflows/ci.yml   # Automated Backend Jest test & NestJS build CI
└── README.md
```

---

## Core Features by Role

- **Academy Owners:** Dashboard statistics, tournament creation (`coupe`), multi-category team management (`equipe`), stadium management (`terrain`), staff coordination, kit customization (`maillot`), social feed (`post`), and calendar scheduling.
- **Coaches:** Team rosters, tactical game plans & formation setup, player assignments, and team chat (`chat-equipe`).
- **Referees:** Referee invitations (`invitation_arbitre`), match schedule, and match event/stat recording (`match`).
- **Players:** Profile & avatar uploads, tournament/team participation, direct messaging (`messages`), and notifications.

---

## Tech Stack

| Component | Technologies |
|---|---|
| **Android (`Android/`)** | Kotlin, Jetpack Compose (Material 3), Navigation Compose, Retrofit 2, OkHttp, Coil, DataStore, Kotlin Coroutines |
| **iOS (`IOS/`)** | Swift, SwiftUI, CoreData (`IosDam.xcdatamodeld`), URLSession / Supabase Storage |
| **Backend (`Backend/`)** | NestJS 11, TypeScript, MongoDB (Mongoose), JWT + Google OAuth2 (Passport), Swagger (`@nestjs/swagger`), Nodemailer, Vonage OTP, Supabase Storage |
| **CI & Testing** | Jest (`@nestjs/testing`), GitHub Actions |

---

## Quick Start

### 1. Backend (`Backend/`)

```bash
cd Backend
npm install
cp .env.example .env
# Configure MONGO_URI, JWT_SECRET, and optional SUPABASE_URL / SUPABASE_KEY / OAuth values

npm run start:dev
```

- **API Base URL:** `http://localhost:3001/api/v1`
- **Swagger Docs:** `http://localhost:3001/api`

Run tests & production build:

```bash
cd Backend
npm test
npm run build
```

### 2. Android App (`Android/`)

1. Open `Android/` in **Android Studio** (JDK 17, Min SDK 24, Compile/Target SDK 36).
2. Point the API base URL in `Android/app/src/main/java/tn/esprit/dam/data/RetrofitClient.kt` (or local `10.0.2.2:3001/api/v1/` for emulator) to your running backend.
3. Build and run on an emulator or physical device.

### 3. iOS App (`IOS/`)

1. Open the iOS sources in **Xcode**.
2. Set `SUPABASE_URL`, `SUPABASE_ANON_KEY`, and `GROQ_API_KEY` in your Xcode Scheme environment variables if testing media upload or AI features.
3. Build and run on iOS Simulator or device.

---

## License

MIT License — see [LICENSE](./LICENSE).
