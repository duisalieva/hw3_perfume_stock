# Perfume Stock Manager — Endterm

Perfume Stock Manager is an Android application for managing a personal perfume collection and decant sales, browsing a remote fragrance market, using cached market data offline, and receiving low-stock alerts.

The endterm version extends the original midterm/homework project with authentication, a remote profile, role-based functionality, offline-first network caching, Room relationships and migration, WorkManager background synchronization, and notifications.

## Purpose

The application helps perfume collectors and decant sellers keep track of bottles, remaining volume, decant sales and revenue. It also provides a remote fragrance Market that stays available from Room cache when the network is unavailable.

## Roles

### Guest
- Open the application without an account.
- Browse the remote fragrance Market.
- View previously cached Market data while offline.
- Refresh Market data when a network connection is available.
- Navigate to Sign in.

### Authenticated User
Includes all Guest functionality, plus:
- Add, edit and delete perfumes.
- View perfume details.
- Record decant sales.
- View decant history and totals.
- Receive low-stock notifications.
- Open a Profile screen backed by Cloud Firestore.
- Logout.

## Authentication and Profile

Firebase Authentication is used for email/password sign-up, sign-in and logout. Firebase keeps the authentication session across application restarts.

Cloud Firestore stores the user's remote profile:
- uid
- display name
- email
- registration timestamp

No demo-user credentials are included in the project.

## Local Persistent Data

Room 3 stores:
- perfume collection
- decant transactions
- cached Market products

The application uses `Flow` so Room changes automatically update `StateFlow` in the ViewModel and recompose the Compose UI.

`PerfumeWithTransactions` uses a Room `@Relation` to retrieve a perfume together with its decant transactions. The Detail screen uses this relation to show recent sales for the selected perfume.

Database version 2 adds the `market_products` table through an explicit `Migration(1, 2)`, preserving the existing collection and history.

## Network Integration

Retrofit calls the free DummyJSON fragrance endpoint:

`GET https://dummyjson.com/products/category/fragrances`

Gson converts JSON into `MarketProductDto`. DTOs are mapped to `MarketProductEntity` for Room and then to the domain model `MarketProduct` for the UI.

Architecture for Market refresh:

```text
Compose UI
    ↓
ViewModel
    ↓
Repository
    ↓
Retrofit / REST API
    ↓
DTO
    ↓
Room cache
    ↓
Flow
    ↓
StateFlow
    ↓
Compose UI
```

## Offline Functionality

Collection management and decant history are local Room features and remain available across restarts.

For Market data, the UI reads from Room cache rather than directly from Retrofit. A successful network refresh replaces the cache. If a later refresh fails, previously retrieved Market products remain visible and the UI displays that cached data is being used.

## Background Processing

`MarketSyncWorker` is a `CoroutineWorker` scheduled with WorkManager once every 24 hours.

Constraints:
- network connection required
- battery must not be low

The Worker refreshes the remote Market and writes the result into Room. Network and server failures can return `Result.retry()` while non-recoverable failures return `Result.failure()`.

## Notifications

When an authenticated user records a decant and an owned perfume reaches 10 ml or less, the application triggers a low-stock notification.

The application:
- creates a notification channel
- declares `POST_NOTIFICATIONS`
- requests notification permission on Android 13+
- checks permission before posting a notification

## Loading, Empty, Success and Error States

The application handles:
- local loading and empty collection
- authentication loading and authentication errors
- profile loading and remote profile errors
- Market loading
- Market empty state
- successful Market cache display
- network errors with Retry
- cached fallback when a network refresh fails
- form validation and Snackbar feedback

## Architecture

The project follows MVVM and Repository patterns:

```text
UI (Jetpack Compose)
        ↓
ViewModel + StateFlow
        ↓
Repository
     /      \
 Room      Retrofit
 local      remote

Authentication/Profile
        ↓
AuthRepository
     /        \
FirebaseAuth  Firestore
```

Background work:

```text
WorkManager
    ↓
MarketSyncWorker
    ↓
Repository
    ↓
Retrofit → Room cache
```

## Main Technologies

- Kotlin
- Jetpack Compose
- Material 3
- Navigation Compose
- MVVM
- Repository pattern
- ViewModel
- StateFlow
- Flow
- Kotlin Coroutines
- Room 3
- SQLite
- Retrofit 3
- Gson
- Firebase Authentication
- Cloud Firestore
- WorkManager
- Android Notifications

## Main Screens

1. Welcome / Role selection
2. Sign In
3. Sign Up
4. My Perfume Collection
5. Add / Edit Perfume
6. Perfume Details
7. Decant History
8. Market
9. Profile

## Firebase Setup

1. Create a Firebase project.
2. Add an Android app with package name `com.example.perfumestockmanager`.
3. Download `google-services.json` and place it at `app/google-services.json`.
4. Enable **Email/Password** in Firebase Authentication.
5. Create Cloud Firestore and deploy `firestore.rules`.
6. Sync Gradle and run the application.

The project uses the standard Google Services Gradle plugin. No `firebase.properties` file is required. The real `app/google-services.json` is ignored by Git and should not be committed to a public repository.


## v3.0 — Personal cloud collection

The endterm upgrade now connects authentication to the actual perfume collection. Firebase Auth provides the uid, Firestore stores `users/{uid}/perfumes/*`, and Room keeps a per-user offline cache via `ownerUid` + `remoteId`. This means two accounts on the same phone no longer share a collection, and the same account can restore its collection on another device. Market fragrances can also be saved directly to Wishlist.

See `CLOUD_COLLECTION_SETUP.md` and deploy the updated `firestore.rules` before testing cross-device synchronization.
