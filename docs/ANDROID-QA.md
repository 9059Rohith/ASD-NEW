# VaakMitra Android 2.0 verification

9 December 2026 · ASD-NEW · codex/vaakmitra-android

## Decision

Suitable for a supervised engineering demonstration with synthetic data. The binary is a research prerelease. Do not treat an exercise match as a clinical finding or introduce identifiable child data before reviewing the server deployment, retention and permissions. The signed APK targets the existing hosted service. Backend code in this branch was tested against isolated local MongoDB and was not deployed to that host.

## Evidence and scope

- Android 15 / API 35 x86_64 headless emulator. Configured with 2,560 MB RAM and four cores, 720 × 1520 at 280 dpi. Host camera and audio passthrough disabled. This does not measure performance on an entry-level ARM phone.
- Gradle 8.14.1, Android Gradle Plugin 8.5.2, JDK 17, SDK 34, min API 26. Debug, minified release, release vital lint and unit tests succeeded. 11 Android JVM tests passed with zero skips. The v2 signatures of both APKs were checked with apksigner. Release is signed by VaakMitra Development, not an established production key. Debug uses Android Debug. No keystore is committed.
- 374 backend tests passed with 37 warnings in 70.66 seconds in the final regression run. A clean checkout initially lacked the phoneme vocabulary. The tests used local trained model directories supplied by the existing project, outside version control. The installed scikit-learn version warned about model serialization version differences. Pin compatible dependencies and revalidate for deployment.
- Local integration ran with a dedicated database, randomized synthetic identities, loopback-only HTTP, and development OTP mode. It verified invalid and duplicate registration, sign-in, profile updates and readback, lesson retrieval, cross-account denial, invalid receipt rejection, unscorable input, real evaluation, duplicate receipt handling, summary, parent guidance, recovery, OTP replay rejection, rejection of a pre-reset token, new login and logout. WAV and Android-style AAC uploads were exercised. No real family account was created on the hosted service.
- The emulator microphone produced noise. The app displayed the server’s unscorable response without assigning a score. For a separate positive test a known human Tamil அ reference was transcoded to mono 44.1 kHz AAC and copied into the debug recording cache with adb run-as, with byte equality checked before the upload. The Android app submitted the clip to the real service, displayed the match, saved it and showed one session on the progress screen. This is a fixture test. No child spoke in these tests.
- All 16 bundled examples returned a scorable result and receipt locally. The initial five long vowels were classified as short under the evaluator’s one-second exercise boundary. Tempo adjustment retained the existing recordings and yielded voiced durations of 1.18–1.20 seconds. The 12 vowel examples then matched at 95–100%. The four synthetic words scored 66.67, 33.33, 40 and 20 percent in the order amma, appa, maram and pazham. These are example-specific feedback scores on known material, **not recognition accuracy**. They reveal a serious word-alignment limitation. Keep word practice optional and do not use the results to judge a child's ability.
- The first minified APK crashed when opening a letter because the lifecycle composition local was missing. The corrected implementation takes the lifecycle from the view tree, preserves the Compose bridge in R8 and was rebuilt and reinstalled. The failed build is excluded from the downloads.

## Feature checklist

| Feature | Implementation and integration | Executed checks | Limits |
|---|---|---|---|
| Welcome and home | Native guest or caregiver routes, personalized goal and next practice | Emulator guest entry, registration and signed-in home | English navigation with Tamil exercises |
| Authentication | FastAPI registration, login, logout, encrypted DataStore session | Debug UI create, force-stop/restart, edit, logout, login, expired session return | Sign-out clears local credentials. Existing bearer copies live until expiration or password change |
| Recovery | Email request, code and new password, TLS SMTP backend | Screen opened, local API tested including reuse and stale token | Live email delivery and hosted update pending |
| Family | Caregiver, one editable child, weekly recommendation | Local API readback and UI name edit | One learner per account, no separate clinician login |
| Speech | Local examples, optional AAC capture, playback and review, explicit upload, authenticated server receipt | Debug denial, permission grant, recording, playback control, erase, background cancellation, noisy audio rejection, positive fixture, saved progress | Physical microphone, perceptual audio quality and real child speech unverified |
| Lessons | 12 Tamil vowels and 4 words, bundled offline with signed-in catalog refresh | All examples submitted locally and offline letter opened | No independent dialect validation |
| Picture pairs | Four randomized picture-to-vocabulary cards | Four-card emulator round completed and local history opened | Four words |
| Listening | Offline word playback, image choices, retry clues | Four-card emulator round with retry path completed | Audio output not audited by ear |
| Candle | Local microphone amplitude controls the flame, manual stop and bounded capture | Start and manual stop on emulator | Real breath-triggered completion unverified |
| Privacy | Keystore, app-private scoped histories, cleartext limited to debug loopback/emulator, optional clip submission, no camera permission | Denial and cache deletion checked, package permissions inspected | Shared-device adult consent checkbox is not a parental lock. Server retention needs review |
| Backend | Live service contracts shared with the web app | Local MongoDB integration plus hosted readiness and invalid-credential probes | No external deployment changes or hosted authenticated writes |
| Feeling faces | Four illustrated emotions, repeatable clues and completion feedback | Signed release completed all four cards after an intentional wrong choice | Illustrative facial cues cannot determine an individual’s feelings |
| Progress and badges | Per-garden date counts, 7 and 30 day summaries, activities, attempts, badges, server history | Signed release showed two activities and earned badges. The debug account showed the server result | Device history is local and capped. No month-long study |
| Preferences and help | Daily goal, reduced motion, slower playback, reminder, Android permissions, privacy, credits and local erasure | Release controls exercised for goal, audio and motion, opened privacy. Goal and history persisted across force-stop. Debug erase was confirmed by the empty progress state | Reminder delivery and full TalkBack traversal remain unverified |
| Connectivity | Offline guest path and retry messaging | Signed release completed the airplane-mode script. Offline login displayed a connection error | Hosted login rejected randomized credentials as expected. Variable cellular latency and packet loss untested |

## Final release run

The signed release was uninstalled and then installed cleanly on the dedicated emulator. The corrected app completed the scripted path in airplane mode, including the previously failing practice route, reference playback control, unscored finish, next lesson, game, retry, history, badges, family, preferences and privacy. The release crash buffer was empty after these checks. A separate force-stop and relaunch retained 2 activities against the new goal of 4. Home and Learn were also opened at 640 × 1136, 320 dpi and 115% text. The recording is a silent, accelerated 3× screen capture with startup trimmed. It decoded successfully as 1,099 frames over 45.79 seconds. It demonstrates the offline experience. The screenshot archive distinguishes release screens from local debug checks.

The final debug APK was reinstalled and exercised through recording, stopping, erasing a clip and clearing synthetic guest history. One automation attempt had reused an old accessibility dump while the activity was starting. The runner now retries failed dumps and the empty progress state was checked again.

## Engineering assessment

| Area | Points | Basis for deductions |
|---|---:|---|
| UI and visual quality | 22 / 25 | Two screen configurations, no supervised usability study |
| Features | 16 / 20 | Word scoring, single learner and hosted recovery limitations |
| Android | 13 / 15 | Emulator evidence only, no ARM battery or performance measurements |
| Backend | 12 / 15 | Local end-to-end integration, hosted deployment and SMTP not verified end to end |
| Testing | 12 / 15 | Real microphone, interruption matrix, device diversity and reminder delivery remain |
| Accessibility and security | 8 / 10 | No independent accessibility or security audit and no parental lock |
| **Total** | **83 / 100** | Internal engineering judgment. The 95-point launch target remains unmet |

## Fixes

Replaced the old Render default, separated debug and release URLs, corrected registration requirements, added OTP delivery support and replay protection, stopped retaining plaintext profile fields in DataStore, removed synchronous session startup and client-generated score fallback, restored the child age from the profile endpoint, and made saved speech retries reuse the signed receipt. Added local content when sync is unavailable, review before upload, bounded capture, disabled backup and separated guest progress. Replaced repeated visual effects with short optional transitions.

## Reproduction

See [the Android guide](../SpeakEasyAndroid/README.md). Run Python backend tests in the backend directory with the project dependencies and trained model paths available. The scripts in SpeakEasyAndroid/qa use a dedicated emulator and the local test API. Neither the APK nor this report contains a test credential.
