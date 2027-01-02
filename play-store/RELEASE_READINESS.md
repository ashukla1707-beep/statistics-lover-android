# Google Play release checklist — Statistics Lover

Release branch: `release/play-store-readiness`

## Build configuration completed in this branch

- Android Gradle Plugin upgraded to 8.13.0 and Gradle to 8.13.
- `compileSdk = 36` and `targetSdk = 36`, meeting the current Android phone/tablet new-app submission threshold.
- Version `1.0.46`, version code `47`.
- A dedicated `playStoreRelease` variant uses package `com.statisticslover.app` and the canonical production website.
- The Play Store variant sets `ENABLE_SELF_UPDATE=false` and removes `REQUEST_INSTALL_PACKAGES` from the merged manifest. Google Play controls app updates.
- The `directRelease` variant retains the existing user-initiated sideload APK updater. It is not the Play Store upload.
- Play Store delivery is an Android App Bundle (`.aab`), signed with the repository's upload keystore. Google Play App Signing should be enabled during first upload.
- The Play Store build workflow validates Firebase production package configuration, embedded production URL, absence of `REQUEST_INSTALL_PACKAGES`, AAB signature, and artifact upload.
- Notification permission now has an explanatory in-app rationale and a route to Android app notification settings when the system prompt has already been blocked. Returning from Settings refreshes the FCM token.
- No automatic Play Store publication is performed by CI; the AAB is an artifact for manual Play Console review/upload.

## Blocking Play Console / legal items

These require the publisher's truthful business/legal information and Play Console account access; they must not be guessed or fabricated.

- [ ] **Privacy policy URL** — provide an active, public HTTPS HTML page that identifies Statistics Lover/developer contact, describes all app/web/SDK data collected and shared (including Supabase, Firebase/FCM and payment providers where applicable), security, retention, and deletion. The same policy must be reachable from the app and Play listing.
- [ ] **Account deletion** — confirm and expose a working in-app account deletion path and a public web deletion-request path. The backend must actually delete or irreversibly de-identify associated account data according to a documented retention policy. No clear account-deletion implementation was found in the current web source audit.
- [ ] **Data safety form** — complete using actual production data flows and all third-party SDK/provider practices. Do not copy declarations from a generic template.
- [ ] **App access for review** — provide working reviewer instructions and a restricted test account for each role/restricted area reviewers need to inspect. Do not store credentials in this repository.
- [ ] **Content rating** — complete the Play questionnaire accurately.
- [ ] **Target audience and content** — select the intended age groups and answer the Families/children questions truthfully.
- [ ] **Ads declaration** — state whether the app contains ads.
- [ ] **Developer contact details** — add a monitored support email and website/contact details in Play Console.

## Store listing assets

- [ ] 512 × 512 px, 32-bit PNG app icon (maximum 1 MB).
- [ ] 2–8 genuine phone screenshots in supported dimensions showing the actual production app.
- [ ] Feature graphic (1024 × 500 px) if required by the Play Console listing flow; provide a truthful, non-misleading graphic.
- [ ] App title, short description (80-character limit), full description, category, contact details and translations as needed.
- [ ] Confirm screenshots do not show test data, private student information, Vercel preview/auth pages, or unpublished features.

## Draft listing copy (review before publishing)

**Short description**

Courses, live classes, practice tests and study resources for statistics.

**Full description**

Statistics Lover brings statistics learning resources together in one place. Access your enrolled courses and study material, attend scheduled live classes, practise with assessments, review announcements and receive important class and learning updates.

Features may include:
- Course and batch-based learning resources.
- Live-class schedules and class access.
- Practice tests and assessments.
- Announcements and study-material updates.
- Notifications for important learning activity.

Sign-in is required for enrolled learning content. Available features depend on the account's role and course access.

## Release acceptance after the AAB is built

- [ ] Upload the signed `playStoreRelease` AAB to Play Console Internal testing.
- [ ] Confirm Play Console accepts package name, version code 47, signature and target API.
- [ ] Install from the Play test track (not a sideload APK) on Android 13+ and a pre-Android 13 device.
- [ ] Verify first-time notification rationale, system permission dialog, denied-permission settings recovery and granted permission.
- [ ] Sign in with student and owner/admin test accounts; verify FCM token registration in Development/production as appropriate.
- [ ] Verify announcement, live-class and practice notification delivery and tap routing.
- [ ] Verify Vercel/production authentication stays in-app as designed and approved external intents (Drive/Meet/UPI/payment) still open correctly.
- [ ] Verify account deletion and privacy policy access from the app.
- [ ] Complete Play Console App content, Data safety and store-listing declarations before requesting review.

## Important

A successful AAB build is not the same as Play Store approval. The legal disclosures, account-deletion path, store listing assets, reviewer access and Play Console declarations remain publisher sign-off items.


## Build artifact produced — January 2, 2027

- Release branch head: `f22c9a22da78878cf657bc3292f98e04c4236b23`.
- Android Play Store AAB workflow: run `53273609563` — SUCCESS.
- Android APK workflow: run `53273609590` — SUCCESS.
- Signed AAB: `Statistics-Lover-1.0.46-Play-Store.aab` (1,964,446 bytes).
- SHA-256: `23416772557a3fd9bbd0425362ad1f9543b0112b1dc643b35524964b3e748992`.
- AAB passed ZIP integrity and `jarsigner -verify`; CI verified canonical production URL, self-updater disabled, `POST_NOTIFICATIONS` present and `REQUEST_INSTALL_PACKAGES` absent from the Play Store manifest merge report.
- Artifact remains an internal build output; no Play Console upload or release was performed.
- Android PR #6 to `main` is open, mergeable and unmerged: https://github.com/ashukla1707-beep/statistics-lover-android/pull/6.
