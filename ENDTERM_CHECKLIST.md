# Endterm completion checklist

## Implemented in code

- Existing midterm CRUD/navigation/forms retained
- Loading, empty, success and error states
- Firebase Email/Password sign-up and sign-in
- Logout and Firebase session restoration
- Firestore-backed remote Profile screen
- Guest and Authenticated User roles
- Restricted collection/decant functionality
- Retrofit + Coroutines remote Market
- Room cache for remote Market data
- Offline access to previously retrieved Market data
- Manual Market refresh and Retry
- Room 3 `@Relation` used by Perfume Details
- Room database migration 1 -> 2
- Flow -> StateFlow -> lifecycle-aware Compose collection
- DTO -> Entity -> Domain separation for Market
- WorkManager `CoroutineWorker` for daily Market cache sync
- Work constraints: connected network + battery not low
- Worker retry/failure handling
- Notification channel
- Android 13+ notification permission request
- Low-stock notification after an actual decant event
- README updated for the endterm architecture/features
- Firebase config excluded from Git

## Required one-time local setup before the defense

1. Create/open a Firebase project.
2. Add Android app package `com.example.perfumestockmanager`.
3. Enable Authentication -> Email/Password.
4. Create Cloud Firestore.
5. Download Firebase `google-services.json` and place it at `app/google-services.json`.
6. Enable Email/Password Authentication and create Cloud Firestore in Firebase Console.
7. Apply the included `firestore.rules` in Firebase Console.
8. Gradle Sync and Run.
9. Create a new account through the app (do not add demo credentials to README/GitHub).
10. Capture final screenshots of every screen and add them to `screenshots/` and README.
11. Test airplane/offline mode after Market has been cached.
12. Test low-stock notification by decanting an owned perfume to <= 10 ml.
13. Verify app restart keeps the authenticated Firebase session and local Room data.
14. Commit/push, submit GitHub link, and press **Turn In** before the deadline.

## Defense demo order

1. Launch app and show restored authenticated session (or sign up a fresh account).
2. Open Profile and explain Firestore remote profile retrieval.
3. Add/edit a perfume and show Room persistence.
4. Record a decant and show history + `@Relation` data on details.
5. Decant to <= 10 ml and show notification.
6. Open Market online and refresh it.
7. Turn network off and reopen Market to show cached Room data.
8. Explain WorkManager background Market synchronization and constraints.
9. Walk through UI -> ViewModel -> Repository -> Room/Retrofit/Firebase architecture.

## Personal cloud collection upgrade
- [x] Authenticated collection is partitioned locally by Firebase `ownerUid`.
- [x] Personal perfumes are stored remotely under `users/{uid}/perfumes/{remoteId}` in Cloud Firestore.
- [x] Same account can restore its collection on another device through Cloud sync.
- [x] Legacy pre-cloud Room rows are claimed by the first authenticated uid after migration 2 -> 3.
- [x] Market items can be saved directly to the authenticated user's Wishlist.
- [x] Guest can browse Market but cannot modify a personal collection.
- [x] Firestore rules restrict personal profile/collection access to the matching uid.
