# What changed in this version

## Meaningful personal data model
- `PerfumeEntity` now has `ownerUid` and `remoteId`.
- Room queries are filtered by the active Firebase uid, so different accounts on one device do not see each other's collections.
- Room database version is now 3 with a 2 -> 3 migration that preserves existing local data.
- Legacy local rows are assigned to the first authenticated user after upgrade instead of being silently lost.

## Firestore personal collection
- New remote structure: `users/{uid}/perfumes/{remoteId}`.
- Sign in / restored session triggers personal collection synchronization.
- Add / edit / delete / decant updates Room immediately and queues the corresponding Firestore change.
- Manual **Cloud sync** fetches the remote collection again.
- Same Firebase account can restore its collection on another device.

## Wishlist
- Authenticated users can press **Add to Wishlist** directly on a Market product.
- Market-based wishlist items use stable ids like `market-1`, preventing duplicate saves of the same API item.
- Collection screen has All / Owned / Wishlist / Test filters.

## UI polish
- Custom ivory / wine / gold fragrance-oriented Material 3 palette.
- Redesigned Welcome, Sign In, Sign Up, Collection, Market and Profile screens.
- Collection cards show status chips and stock progress.
- Market communicates cached/offline state and personal Wishlist actions more clearly.

## Existing endterm features preserved
- Firebase Authentication + session restore.
- Firestore remote profile.
- Retrofit Market API.
- Room Market cache + Flow.
- WorkManager periodic Market refresh (restored to 24 hours).
- Low-stock notification after decant.
- Guest mode.

## Required Firebase step
Deploy the included `firestore.rules`, because the personal collection now lives in the nested `users/{uid}/perfumes/*` subcollection.
