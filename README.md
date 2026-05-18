# Renter Utilities Pay

Android app for **individual renters** to view and pay utility bills linked to their lease. Property owners and managers use a **separate** portal and API; this app never exposes owner dashboards, tenant rosters, or payout settings.

## Features (MVP)

- Renter sign-in with email, password, and lease code
- List of linked utility providers (electric, gas, water, internet, etc.)
- Pay a bill and view confirmation receipts
- Payment history for the signed-in renter only
- Demo backend included so you can run the UI before your API exists

## Owner vs renter separation

| Surface | Renter app (this repo) | Owner portal (not in this repo) |
|--------|-------------------------|----------------------------------|
| Users | Tenants on a lease | Landlords / property managers |
| API base | `/tenant/v1/` | `/owner/v1/` (different host recommended) |
| JWT role | `renter` | `owner` / `admin` |
| Client header | `X-Client-App: renter-android` | `owner-web` or `owner-android` |

See [docs/ARCHITECTURE.md](docs/ARCHITECTURE.md) for backend and security expectations.

## Requirements

- [Android Studio](https://developer.android.com/studio) Ladybug or newer
- JDK 17 (bundled with Android Studio)
- Android SDK 35

## Run locally

1. Clone the repo and open the project folder in Android Studio.
2. Let Gradle sync (Android Studio will download the Gradle wrapper if needed).
3. Use an emulator or device (API 26+).
4. Run the **app** configuration.

**Demo login:** any non-empty email, password, and lease code.

## Connect to your backend

1. Set `useDemoBackend = false` in `AppContainer.kt`.
2. Set `API_BASE_URL` in `app/build.gradle.kts` (`buildConfigField`) to your tenant API.
3. Implement endpoints defined in `TenantApi.kt` under `/tenant/v1/`.
4. Issue renter-scoped JWTs only; reject owner tokens on tenant routes.

## Project structure

```
app/src/main/java/com/renterutilities/pay/
├── data/          # API, session, demo repository
├── domain/        # Models
└── ui/            # Compose screens & navigation
```

## License

MIT (add your license file if you prefer another license.)
