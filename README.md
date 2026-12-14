# inoutin for Android

The native Android app for [inoutin.com](https://inoutin.com): plan trips with real travel times, find a day out near you, explore places, things to do and restaurants, keep trips offline, and write reviews.

- Kotlin, Jetpack Compose, Material 3. Android 8.0 (API 26) and newer; targets API 36.
- Talks to the inoutin.com app API (`/api/app/v1`, see `AppApiController.php` in the website repo). Sign-in uses a token kept on the phone (DataStore); kept trips are cached as files for offline use.
- Brand: Hibiscus `#F0306E`, Ink `#0E1024`, Plus Jakarta Sans (SIL Open Font License).

## Builds

Every push to `main` builds on GitHub Actions (`.github/workflows/build.yml`):

- a debug APK to install on a phone (attached to a "Test build" on the Releases page),
- a release app bundle (`.aab`) for Google Play, signed when the signing secrets are set.

The build log of the latest run is pushed to the `ci-logs` branch.

### Release signing (Google Play upload key)

Add these repository secrets (Settings, Secrets and variables, Actions):

| Secret | Value |
|---|---|
| `KEYSTORE_BASE64` | the upload keystore file, base64-encoded |
| `KEYSTORE_PASSWORD` | keystore password |
| `KEY_ALIAS` | key alias |
| `KEY_PASSWORD` | key password |

Keep the keystore and passwords somewhere safe outside GitHub too. With Play App Signing, Google holds the app signing key and this is only the upload key.

## Building locally

Open the folder in Android Studio (Narwhal or newer) and run the `app` configuration, or `./gradlew assembleDebug`.
