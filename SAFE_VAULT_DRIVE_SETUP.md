# Safe Vault Google Drive Setup

Safe Vault now stores file bytes in each user's personal Google Drive and keeps Firestore as the metadata index:

`users/{uid}/vault_files/{fileId}`

The app requests only:

`https://www.googleapis.com/auth/drive.file`

It does not request full Drive access and it does not store a client secret in the APK.

## Google Cloud Console

1. Open the Firebase-linked Google Cloud project.
2. Enable **Google Drive API**.
3. Configure the OAuth consent screen.
4. Add the Android OAuth client with the app package name and SHA-1 certificate.
5. Add or verify the Web OAuth client used by Firebase Auth.
6. Download the latest `google-services.json` and place it at `app/google-services.json`.
7. In Firebase Authentication, enable **Google** as a sign-in provider.

## Firestore Rules

Use user-scoped metadata only:

```text
rules_version = '2';
service cloud.firestore {
  match /databases/{database}/documents {
    match /users/{uid}/vault_files/{fileId} {
      allow read, write: if request.auth != null && request.auth.uid == uid;
    }
  }
}
```

The old root `vault_documents` collection should be read only during migration, then locked down or removed.

## Runtime Flow

1. The vault asks for biometric/device credential unlock.
2. The user signs in with Google and grants `drive.file`.
3. Uploads run in `WorkManager`.
4. The worker creates `My Drive / Safe Vault` if needed.
5. The worker uploads using Drive API v3 resumable upload.
6. Firestore receives the metadata document.
7. Room caches metadata for offline listing.
8. The vault UI loads from Room and refreshes Firestore only when needed.

## Migration

Tap the Safe Vault cloud sync action to enqueue `FirebaseToDriveMigrationWorker`.

The migration worker:

1. Reads legacy root `vault_documents` metadata.
2. Downloads each Firebase Storage object to cache.
3. Uploads it to the user's `Safe Vault` Drive folder.
4. Writes the new user-scoped Firestore metadata document.
5. Marks the legacy Firestore document as migrated.
6. Deletes the Firebase Storage object after the Drive upload succeeds.

Run migration only after the user has signed in with the Google account that should own the Drive files.

## Notes

- Access tokens are not manually stored. `GoogleAccountCredential` obtains and refreshes OAuth tokens for the selected signed-in account.
- The app stores only the selected account identifiers in encrypted shared preferences.
- Drive links should be treated as user-private links. Firestore rules prevent cross-user metadata access.
- Upload retries use WorkManager plus Drive request retry logic for transient quota/network failures.
