# Personal cloud collection upgrade

The authenticated perfume collection is now user-specific.

## Firestore structure

```text
users/{uid}                 -> UserProfile
users/{uid}/perfumes/{id}   -> personal perfume documents
```

`uid` comes from Firebase Authentication. Firestore security rules allow users to read/write only their own profile and perfume subcollection.

## Local / remote behavior

- Firestore stores the portable personal collection.
- Room stores a local per-user cache (`ownerUid`) for offline use.
- `remoteId` links a Room perfume to the same Firestore document on every device.
- On sign-in / restored session the app activates that uid, claims legacy local rows from the old app version, queues them to Firestore, then merges cloud perfumes into Room.
- Local CRUD updates Room immediately and queues the corresponding Firestore write/delete.
- A manual **Cloud sync** button re-fetches the personal collection.
- Market data remains public/common and is cached separately in Room.
- Authenticated users can add a Market fragrance directly to their personal Wishlist.

## Important before testing

Deploy `firestore.rules` in Firebase Console (Firestore Database -> Rules) so the nested `perfumes` subcollection is allowed.

Test with two accounts:
1. Sign in as Account A, add a perfume / Market Wishlist item.
2. Sign out and sign in as Account B: A's collection must not appear.
3. On another device/emulator, sign in as Account A and use Cloud sync: A's Firestore collection should appear.
