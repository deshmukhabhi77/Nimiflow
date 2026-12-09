# Changelog

## 1.0.1 (77) — stable update

- Promote the successful 1.0.1 RC1 source; preserve package and permanent signing identity.
- Increase version code to 77 so signed RC1 testers can upgrade.
- Owner-authorized, one-time publication gated on all eleven regression tests, compilation, pinned signature, source provenance and artifact verification. No further playback or UI changes.

## 1.0.1-rc.1 (76) — Experiment 06 — unpublished testing

- Compact update dialog with short heading, installed/new version information, optional APK size, bounded scrollable release notes and two fixed main actions.
- Separate verification status after transfer and clear download/check failure messages, including failures after a startup update prompt.
- Prevent repeated update taps from restarting a download. Bind updater actions to ViewModel lifecycle.
- Dedicated HTTPS APK download client with limited redirects to approved GitHub release-asset hosts, bounded timeouts and retained version/package/signature verification.
- Correct checksum stream cleanup and preserve cancellation propagation.
- Three additional updater regression tests (eleven required tests total).
- Preserve navigation, data schema, package, media player, extension interfaces and existing signing key. No public release or tag is created.

## 1.0.0 (75) — Experiment 05

- Promote the tested 1.0.0-rc.2 source to the first production version.
- Preserve existing navigation, features, package identity, signing and official updater.
- Update source/support links to the production branch; document publication and privacy review.
- Retain the eight regression tests and add production dependency and exact-source audit artifacts.
- No new playback, extension, storage, or performance behavior is introduced in this promotion.

## 1.0.0-rc.2 (74) — Experiment 04.3

- Increase phone navigation minimum height and measure system insets without clipping labels.
- Improve latest-version and update error dialogs; share release discovery between both updater paths.
- Add periodic official release notifications and notification permission settings. Tap an alert to review the signed update.
- Add regression coverage for release selection and invalid APK assets.

## 1.0.0-rc.1 (73) — Experiment 04, candidate

- Five labeled phone navigation tabs with consistent outline icons; existing navigation IDs and TV rail remain unchanged.
- Dedicated non-clickable company/maintainer information and independent links; retained GPL and upstream attribution.
- Rename newly created backup files only; retain storage paths, restore logic and schema.
- Correct duplicate homepage pagination listener registration, prevent duplicate item append, guard provider switches and preview loading.
- Bound the existing in-memory metadata cache, avoid repeated extension initialization, clean partial failed plugin registration.
- Adapt image memory-cache retention to low-RAM devices and reduce transition duration; avoid stale null-image binding.
- Limit repeated automatic crash restarts; retain local crash logs.
- Independent connectivity check and throttled, cancellation-aware verified APK downloads.
- Remove obsolete upstream-specific and previous experimental workflows from the candidate branch; retain them in earlier branches/history.
- Add targeted updater URL/version and response-cache regression tests, and require verified signed APKs.

No claims of measured performance gains are made until on-device tests. APK shrinking, persistent offline metadata caching and broader dependency/extension audit remain follow-up work.
