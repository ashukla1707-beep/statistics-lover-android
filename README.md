# Statistics Lover Android

Dedicated repository for the Statistics Lover **true native Android client**.

## Current architecture

- The app uses a hybrid architecture: a native Android shell and WebView load the Statistics Lover web experience.
- Public navigation follows the website structure: Home, Courses, Free Content, Test Series, PYQs, Study Material, About, and Student Login/Dashboard.
- Authenticated navigation uses the same web-style menu pattern instead of the earlier bottom-tab shell.

- Launcher flow: `SplashActivity -> NativeMainActivity`
- Native Android shell, splash screen, notification bridge, permissions and external-intent handling around the Statistics Lover web experience.
- Native screens currently cover sign-in/sign-up/recovery, dashboard, enrolled courses, subject/module/lecture learning hierarchy, notifications, orders, store/order creation, teacher scope, and a role-aware operations shell.
- Google Meet/Google Drive lecture actions open as external provider links.
- Session state is stored locally and the API client supports access-token refresh.
- `FLAG_SECURE` is enabled as a screenshot/screen-recording deterrent.
- Mobile backend adapter: Supabase Edge Function `native-api`, tracked in this repository under `supabase/functions/native-api/`.

## Build

Requires Java 17. GitHub Actions builds the debug APK automatically.

Local build with Gradle 8.10.2:

```bash
gradle --no-daemon assembleDebug
```

APK output:

```
app/build/outputs/apk/debug/app-debug.apk
```

## Source

This repository was split from `ashukla1707-beep/statistics-lover` develop branch after Android checkpoint A3. The original web repository remains untouched during migration.

See `PROJECT_CONTEXT.md` for the Android handoff state and next validation steps.


## In-app auto updates

Statistics Lover now follows the Stat Archive update pattern:

1. On launch, the app checks `downloads/version.json` from this repository.
2. If `versionCode` is newer than the installed build, an **Update available** dialog is shown.
3. The APK is downloaded to private app cache.
4. APK size and SHA-256 metadata are verified when present.
5. Android's **Allow from this source** permission is requested when necessary.
6. The downloaded APK is opened through a `FileProvider` and Android's normal package installer.

The release workflow is prepared to publish:

- `downloads/statistics-lover.apk`
- `downloads/version.json`

A persistent signing key is mandatory for Android updates. Configure these GitHub Actions secrets in this repository before using the self-update release channel:

- `KEYSTORE_BASE64`
- `KEYSTORE_PASSWORD`
- `KEY_ALIAS`
- `KEY_PASSWORD`

After those secrets are present, qualifying `main` builds automatically create the signed release APK and refresh the update metadata. Increment `versionCode` for each version that should be offered as an update.

**Important:** the debug APK uses the `.debug` application ID and debug signing. Install the signed release APK once to enter the persistent self-update channel; a debug APK cannot reliably update itself across fresh GitHub-hosted runners.


## Important mobile push notifications (1.0.44)

- Android push uses Firebase Cloud Messaging (FCM). In-app notifications remain the source of truth.
- The app explains the notification value before requesting Android notification permission after sign-in, provides a Settings recovery route after the system prompt is blocked, obtains an FCM token, and registers it through the authenticated web session.
- Notifications open their associated in-app route when tapped.
- Firebase configuration is intentionally not committed. Register Android package `com.statisticslover.app` in Firebase and provide `app/google-services.json` locally, or use the private GitHub Actions secret `FIREBASE_GOOGLE_SERVICES_JSON`.
- The backend FCM service-account JSON must be stored as the Supabase Edge Function secret `FCM_SERVICE_ACCOUNT_JSON`; never include it in the APK or repository.


## Development preview APK

Debug APKs built from `feat/mobile-push-notifications` load the main web repository's `develop` preview at:

`https://statistics-lover-git-develop-statistics-lover.vercel.app/app-start`

Both debug and signed test APKs built from `feat/mobile-push-notifications` load the web `develop` preview. The signed release URL defaults to the canonical production site, and the Android CI selects the web develop preview only for feature-branch test artifacts. Self-update APK publication remains restricted to Android `main`. The Android repository branch and the web deployment branch are separate concepts.


## Google Play release variant (1.0.46)

- Play Store submissions use the `playStoreRelease` product flavor and a signed Android App Bundle (AAB), not the sideload APK.
- The Play Store target compiles and targets API 36.
- The Play Store flavor excludes `REQUEST_INSTALL_PACKAGES` and disables the self-updater. Google Play manages updates for this variant.
- The `directRelease` flavor remains for private direct distribution and keeps the existing user-initiated APK updater.
- The Play Store AAB is built against the canonical production website, while direct/debug previews can point at web develop.
- See `play-store/RELEASE_READINESS.md` for Play Console requirements that still need publisher completion.
