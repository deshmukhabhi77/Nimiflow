# Nimiflow 1.0.0 publication checklist

## Build gate (GitHub Actions)
- [ ] All eight required regression tests execute successfully.
- [ ] Compile the stable release; signing secrets available only to the signing step.
- [ ] Collect resolved runtime dependency report, tracked license paths, exact source archive and build provenance.
- [ ] Verify APK alignment, package com.dhiyugata.nimiflow, version code 75, version name 1.0.0, pinned permanent certificate and APK SHA-256.
- [ ] Record exact successful run and commit. Do not use a different build or change APK contents after signing.

## Device gate (owner)
- [x] Owner reported that the signed RC 2 (04.3) works fine on their device.
- [ ] Install the production APK over RC 2 without uninstalling, preferably on a separate test device for later update testing; check existing data, playback, downloads, extensions and navigation. Retain an RC 2 test device for the actual public updater test.
- [ ] Confirm latest-version dialog and update notification permission. Check TV and other screen sizes/Android versions separately.
- [ ] Verify backup/restore and failure/offline cases. Record performance measurements if publishing performance claims.

## Legal, privacy and repository gate
- [x] Original GPL-3.0 and tracked Apache-2.0 / MIT notices identified in source.
- [x] Version, package, release URL protocol and prior signing pipeline reviewed.
- [ ] Review resolved dependencies for license compatibility, required notices and complete corresponding source including applicable third-party/native source and build scripts. Attach missing materials. Do not equate a dependency tree with a complete license clearance.
- [ ] Review final permissions and network behavior, particularly inherited cleartext/relaxed TLS and extension traffic. Update privacy notice if needed.
- [ ] Confirm exact release tag maps to tested commit; use signed APK and source archive. Owner may set production default branch and enable Issues; do not change master contents.
- [ ] Owner creates draft release, inspects assets and publishes only after checks are accepted.

## Actual official update verification
- [ ] On retained RC 2 device, enable Show app updates and grant notification permission.
- [ ] After stable 1.0.0 is published, launch RC 2 or manually check updates; verify official update is offered. Test periodic notification (Android scheduling may defer it).
- [ ] Tap the update, verify Android installs version 1.0.0, data remains, and a subsequent check reports the latest version.
- [ ] If regression found, stop distributing the faulty APK and fix with a higher version code. Never downgrade or replace an already published signed release asset.

## 1.0.1 release record

- [x] Owner explicitly requested the public update.
- [x] RC1 CI passed eleven tests and permanent signing checks.
- [ ] Stable build 77 tests, compilation and signing verification (automated gate).
- [ ] Exact source, checksum and uploaded assets verified (automated gate).
- [ ] Real-device update from 1.0.0 and RC1, backup/restore and later updater behavior.
- [ ] Full third-party license/source and privacy/network review.

The owner-authorized workflow gates publication on automated build and artifact checks; manual device and comprehensive legal/privacy checks are not marked complete.

## 1.0.2 (build 78) candidate gates

- [ ] Fourteen regression checks including progress, stage representation and build 78 selection.
- [ ] Stable compile, package com.dhiyugata.nimiflow, exact version and pinned permanent certificate.
- [ ] Complete review of exact source and dependency inventory before distribution.
- [ ] Install the exact APK over 1.0.1; verify settings, library, playback and extensions survive.
- [ ] Verify loading, latest version, available version, unknown length, download failure, cancellation, checksum/signature verification, Android install prompt and notification on physical devices.
- [ ] Separately authorize publication of the exact verified APK and source. Do not replace published versions.
