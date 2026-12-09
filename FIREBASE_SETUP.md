# Firebase setup

This project uses Firebase Authentication and Cloud Firestore.

## 1. Firebase project
The included `app/google-services.json` is processed by the Google Services Gradle plugin.

## 2. Authentication
In Firebase Console -> Authentication -> Sign-in method, enable **Email/Password**.

## 3. Firestore
Create/enable Cloud Firestore. The app stores:

```text
users/{uid}
users/{uid}/perfumes/{perfumeId}
```

The profile document contains display name/email metadata. The `perfumes` subcollection is the authenticated user's portable collection.

## 4. Rules
Deploy the supplied `firestore.rules`. They restrict both the profile and nested perfume collection to the matching authenticated uid.

## 5. Offline design
Firestore is the remote user source. Room is still used as a per-user local cache and for local transactions, while the public Market has its own Retrofit -> Room cache.
