# SafeTalk ZA — Build & Product Plan

## Phase 1: Trust + Safety release
Release target: 0.4.0 (versionCode 4). Android package: `za.co.safetalk`.

### Branding and navigation
- Preserve the supplied purple shield + chat bubble + rainbow-heart logo; no redesign.
- Keep purple theme and five bottom tabs: Home, Talk, Safety, Locker, Help.
- Community remains inside Talk; Talk, Community and SafeWord are explicitly marked Coming soon / Not live yet.
- Remove fake chat composition and any implication of live messaging.
- Home subtitle: “GBV support • South Africa • Private & Free”.
- Use Material icons and vertically scrollable content for compact screens.

### Panic and emergency actions
- Display: “This does NOT alert anyone automatically. Tap a number to call.”
- Dialler buttons: SAPS 10111, cellphone emergency 112, Ambulance / Fire 10177, GBV Command Centre 0800 428 428, Childline 116.
- Manual SMS is a draft only. The user reviews and sends it; no automatic SOS, location or SMS is claimed.

### Evidence Locker
- PIN required before viewing notes; minimum 6 digits.
- Never store PIN in plain text. Store random salt and PBKDF2-HMAC-SHA256 hash.
- No PIN recovery. Explain that forgetting the PIN means the Locker cannot be opened.
- Allow optional strong-biometric unlock after PIN setup; PIN remains fallback.
- Lock immediately when the app leaves the foreground.
- Notes remain AES-256-GCM encrypted with an Android Keystore key in app-private storage.
- Explain uninstall / clear-data loss. Share/export requires explicit warning because evidence leaves SafeTalk and may be copied or forwarded.

### Quick Exit and screen protection
- Quick Exit is present in the global header on sensitive screens.
- It locks the Locker, clears sensitive in-app screen state and switches to a neutral weather-style screen.
- Back from the neutral screen exits the activity rather than returning to sensitive content.
- Android FLAG_SECURE is set to prevent normal screenshots and Recents thumbnails while the app is open.
- These controls do not guarantee protection against external cameras, compromised devices, notification previews from other apps or device monitoring.

### Help and privacy
- Emergency numbers open the system dialler; no automatic calls.
- Counselling, legal help and NGO partners are visibly labelled “Coming soon • Not live yet”.
- Shelter support is an external link to the National Shelter Movement directory only; SafeTalk does not claim availability, intake or booking.
- Privacy screen states Phase 1 has no SafeTalk account, app cloud sync or location collection.
- “Delete all local data” removes Locker notes, PIN settings and the Android Keystore note key, with irreversible confirmation.

### Verification required
- CI compiles the debug APK and uploads the APK artifact.
- Test wrong and correct PIN, PIN change, optional biometric availability/fallback, and immediate lock after backgrounding.
- Test Quick Exit and Android Back behaviour; verify FLAG_SECURE / Recents protection.
- Test Panic dialler actions and manual SMS draft; verify no automatic send.
- Test offline launch and local screens; external links require connectivity.
- Test five-tab navigation, icons and scrolling on compact Android displays.
- CI build success is not a substitute for physical-device testing. Report any test not performed as unverified.
