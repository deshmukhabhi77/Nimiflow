# Release acceptance checks

## Candidate CI gates
- [ ] Targeted updater URL/version and API response-cache unit tests.
- [ ] Stable release compilation.
- [ ] Alignment, permanent certificate fingerprint, package ID, version code and version name verification.
- [ ] Signed APK artifact and recorded SHA-256/size.

## Device acceptance (manual)
- [ ] Fresh install and update over signed Nimiflow 03.2.3; existing library/history/settings/extensions retained.
- [ ] Phone navigation icons, labels, selected state, back behavior, rotation and light/dark themes.
- [ ] Android TV remote focus, playback, captions, casting and downloads.
- [ ] Load installed trusted extensions, switch providers and accounts, pagination and resume watching.
- [ ] Check updater with no official release and verify rejection of upstream/mismatched releases; validate the actual official update flow using a controlled test release.
- [ ] Back up and restore current and older backup files.
- [ ] Compare cold startup, memory, frame jank and poster load behavior with the prior working build on representative devices.
- [ ] Test low-memory and offline transitions and crash recovery.
- [ ] Review full dependency notices, privacy/network behavior and repository settings.

## Before publishing 1.0.0
- [ ] Confirm the above with testers; fix regressions.
- [ ] Choose the next unused version code, build with same certificate and verify matching release tag/APK.
- [ ] Preserve master. Owner configures default branch, description, Issues and branch protections.
- [ ] Publish stable APK only with exact corresponding source commit, GPL and required third-party notices.
- [ ] Keep experimental APKs separate from stable updater.
