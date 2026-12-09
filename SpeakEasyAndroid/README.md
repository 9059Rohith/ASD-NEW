# VaakMitra for Android

VaakMitra is the native Kotlin and Jetpack Compose companion for ASD-NEW. Pippin introduces Tamil practice to a child and their caregiver. The guest garden works in airplane mode. An account adds online speech evaluation and family progress using this repository’s FastAPI service and MongoDB.

## Install

Use Android 8.0 or later. Install the signed release APK from the Android prerelease. Open the APK from Files, allow installation from that source if needed and turn that permission off afterwards. With USB debugging enabled you can instead run `adb install -r VaakMitra-2.0.apk`. An existing com.team96.speakeasy build signed by another key cannot be upgraded in place. Back up anything important before changing installations. The separate debug package ends in .debug.

Start with **Explore offline**. Open Learn → Tamil sounds → அ. Play the example. Record, stop, play back or erase the clip. Finish without scoring or use a caregiver account to request evaluation. Open Progress for device history and Family for settings and caregiver tools. The parent and learner share one family account, with one editable child. There is no therapist portal in the Android app.

## Architecture

- The NavHost controls a four-tab garden and nested activities. Screens consume AppViewModel, with account entry in AuthViewModel. The repository uses Retrofit, Moshi and the API service. The app contains no WebView.
- The canonical 16 lessons are packaged in assets/lessons.json and checked against the remote curriculum after sign-in. The reference audio and garden illustrations come from frontend/public/assets. See app/src/main/assets/ATTRIBUTION.md and the original Tamil reference manifest.
- Audio stays in a private cache until erased or submitted. The recorder uses AAC in MPEG-4, mono, 44.1 kHz. The app deletes completed submissions, cancels interrupted recordings and sweeps abandoned files on startup. Raw speech is excluded from app logs. The candle responds to microphone peaks and cannot distinguish breathing from other sounds.
- Only a scorable, finite 0–100 result with a receipt can enter the save path. The server authenticates the receipt, checks ownership and upserts by its identifier. A save retry reuses the receipt. A failed upload requires a new recording. The app never awards a fallback score.
- Per-garden device activity dates, categories and attempt counts live in private preferences under a hashed account identifier or a guest key. History is capped at 5,000 events. Profile and bearer token are encrypted with Android Keystore and persisted in DataStore. Speech totals and recent matches come from the server. Erasing local activities does not delete online records. Preferences are shared on the device. Daily reminders are approximate and rescheduled when the app starts after reboot.
- The learning activities, badges, feedback and automated matches do not constitute a clinical assessment. Word alignment and vowel duration thresholds need independent validation. A single adult checkbox is a disclosure and consent step, not identity verification.

## Build and test

Use JDK 17 and Android SDK 34. From this directory on Windows run

```powershell
.\gradlew.bat testDebugUnitTest assembleDebug
.\gradlew.bat assembleRelease
```

The debug default is http://10.0.2.2:8000/. The delivered debug APK is built with `-PdebugBackendUrl=http://127.0.0.1:18696/` for `adb reverse tcp:18696 tcp:18696`. Start the backend on that port with a separate MongoDB database and model files using the project backend instructions. Use synthetic profiles only for local HTTP. Release defaults to https://ajeya95-researchcopilot.hf.space/ and accepts an HTTPS-only `-PbackendUrl` override. Supply VM_STORE pointing to a keystore containing alias garden and VM_PASS for its store and key passwords through a secure build environment. Without those variables Gradle produces an unsigned release. Never commit a keystore or credentials.

The release uses an independent development signature. It is a research build. Review the voice and image redistribution rights, consent, retention, clinical safety, target SDK and signing before distribution to families or commercial use. Publishing this source branch does not redeploy the hosted service.

Use `python qa/device.py` with a dedicated clean Android 15 emulator set to 720×1520 and 280 dpi. Set ANDROID_SERIAL and QA_OUTPUT as needed. The script checks the release UI and captures PNGs. Run `python qa/games.py` from Home for additional game paths. For the local service only, use `python ../backend/tests/android_live_check.py` with an isolated database and EXPOSE_DEV_CODES enabled for that test instance. The script creates synthetic accounts. The development OTP switch must remain disabled in production. Run `python qa/corpus.py` to test the audio contract across all 16 examples. Examples are not held-out evaluation data.

Configure SMTP_HOST, SMTP_PORT, SMTP_FROM and provider credentials on the updated server for password recovery. Port 465 uses implicit TLS, other ports require STARTTLS. No provider credentials are bundled. Password changes invalidate earlier bearer tokens on the updated backend.

See [the verification report](../docs/ANDROID-QA.md) and [the design review](../docs/ANDROID-DESIGN.md).
