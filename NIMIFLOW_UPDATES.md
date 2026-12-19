# Official Nimiflow update channel

Experiment 03.2.1 accepts only stable, non-draft releases from deshmukhabhi77/Nimiflow with tag `nimiflow-v<versionCode>` and a single matching universal APK asset `Nimiflow-v<versionCode>.apk`. Version code 70 is this build. Future release codes must strictly increase. Publish tested signed assets manually on GitHub Releases using the matching tag. Actions artifacts alone are not releases.

The updater checks the exact initial HTTPS asset URL, package ID, archive version code, and the SHA-256 fingerprints of the installed and downloaded signing certificates before either installation method is given the APK. Android performs its own installation verification as well. The separate inherited pre-release channel is disabled until a Nimiflow-specific channel is implemented. No automatic publication. Existing release signing secrets remain unchanged.

Experiment 03.2.2 corrects the active Compose GithubReleases/GithubViewModel/ApkUpdater path as well as retaining the legacy updater restrictions. Version code 71. The empty official release channel is treated as no update available.

Experiment 04 release candidate: version code 73, version name 1.0.0-rc.1. Keep candidates in Actions artifacts or marked pre-releases; stable updater ignores prereleases. Publish a final tested APK under a new higher code, with the matching tag and filename. Keep the exact corresponding source commit available.

## Experiment 04.3 (1.0.0-rc.2, version code 74)

The stable app checks at startup when Show app updates is enabled. WorkManager also checks approximately every six hours with network connectivity (Android may defer execution). Allow notifications in Settings > Updates and Backup > Manage update notifications. Notification taps open the manual update dialog. A new stable release must have a higher version code, a matching `nimiflow-v<code>` tag and `Nimiflow-v<code>.apk` asset, and the same permanent signing certificate. Do not publish a candidate as a stable release. Uploading a file to the repository or Actions alone does not trigger an update. Actual installation requires the existing verification and Android installation approval. A network error is not treated as the latest version.

## Version 1.0.0 (code 75)

Production tag: `nimiflow-v75`; asset: `Nimiflow-v75.apk`; title: `Nimiflow 1.0.0`. Release must be stable and published (not draft or prerelease). Use the exact successful production build commit. RC 2 (code 74) will detect this release if the owner publishes it after review. Keep version codes increasing for all later releases. Do not rename the APK or change the permanent signing key. See PUBLISH_RELEASE.md.

## 1.0.1 development candidate

Version 1.0.1-rc.1, code 76, is available only as a signed Actions artifact for owner testing. The public updater remains on 1.0.0 (75). The candidate uses a dedicated HTTPS download client with manual redirects to approved GitHub asset hosts and does not reuse media-provider cookies, custom TLS settings or request headers. Test downloads, cancel, storage/error handling and certificate verification with a controlled higher-version test release before publishing. Never replace the existing v75 asset. For a later final 1.0.1 build use code 77 or higher to upgrade RC testers.

## Stable 1.0.1 (code 77)

The owner authorized publication after the RC build succeeded. The one-time release workflow must pass regression, compilation, signing and asset verification before publishing `nimiflow-v77` / `Nimiflow-v77.apk`. It cannot publish from other branches or later ordinary pushes. The previous release is not replaced. Physical-device validation, complete dependency-license review and broader network-security review remain outstanding.

## 1.0.2 OTA redesign (build 78)

Candidate branch: release-1.0.2, based on the exact published 1.0.1 source. The Compose OTA screen uses a scoped AMOLED theme, version comparison, size, progress and average transfer rate, explicit verification and installer handoff. The existing updater security validation and WorkManager notification behavior are preserved. The build-only workflow must execute fourteen minimum regression checks, assemble and sign with the permanently configured certificate, verify package ID/version and retain exact source and checksums. It cannot publish a release. Test the exact candidate over 1.0.1 before promoting it as `nimiflow-v78` / `Nimiflow-v78.apk`; confirm data preservation and the next update cycle. Until separately promoted, 1.0.1 remains the public stable OTA.
