# VaakMitra • Android audit and design review

Baseline cccc20f, 9 December 2026. The Kotlin companion shares bearer authentication, MongoDB-backed lessons, signed evaluation receipts and progress with the FastAPI web app. Ajey95/final_year_project is an earlier web-oriented speech system. Ajey95/VaakMitra contains an audio processor. No external code or model replaces the canonical evaluator.

## What needs fixing

Android points to Render, although the README identifies the active Hugging Face service. Login validation differs from the server, logout only touches a property, the first launch blocks on preferences, child names are persisted unencrypted and a failed refresh is invisible. The recorder uploads immediately and no playback review is possible. Tamil playback assumes a system voice. The game and badges have no unified activity history. Android lacks the web service's profile editing, password reset and caregiver rollup. The server creates reset codes without delivery. The existing hosted service can sleep. Never turn a service failure into a successful attempt.

## Product map and acceptance criteria

1. A warm paper welcome with a circular garden illustration, an offline exploration path, caregiver sign-in, account creation, recovery and clear privacy choices. No microphone prompt at startup.
2. A consistent Home, Learn, Progress, Family dock. Home highlights one next action and an achievable daily goal. Learning opens lessons and predictable untimed activities. Child instructions never rely solely on color or sound.
3. Practice has a large Tamil glyph, listening aid, tip, record, stop, playback, retake, erase, explicit upload and a receipt-verified result. Cancel recording on interruption. Keep microphone work separate from the learning games. Preserve candle play.
4. The progress garden shows actual completions, rolling seven and thirty day totals, daily history and earned milestones. Distinguish local activity from server speech statistics and identify missing or unavailable values. Family contains an editable caregiver and one child per account, weekly recommendation, settings, recovery, privacy and sign out.
5. Visual system uses ivory, deep evergreen, mint, light apricot and soft lavender, with rounded 22–30 dp surfaces, 18–24 dp page margins, stable icon labels, minimum 48 dp controls and generous Tamil line height. Use the repository's Pippin garden and word artwork. Motion is brief, triggered by actions and optional. Avoid background loops or fireworks. No speed scoring.
6. Design review caught three risks. A guest must never inherit account progress. A lesson list must remain usable without the network. Audio submission must require an adult decision, without implying clinical accuracy. Use account-scoped local storage, bundled listening examples and visible opt-in.
7. Test the real service contracts with a separate database and synthetic profiles. Check the native app on the emulator, including permission denial, restart, disconnect, deletion, small layouts, release networking, secrets and signed artifacts. Report any unverified behavior explicitly.
