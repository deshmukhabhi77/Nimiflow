# Publish Nimiflow 1.0.0 (owner, Windows or GitHub web)

Do not publish until the production CI build is successful, the exact APK is device-tested and the legal/privacy gates in RELEASE_CHECKLIST.md are accepted. There is no automatic publication.

1. Open GitHub Actions for experiment-05. Select the successful **Nimiflow Experiment 05 - Production 1.0.0** run. Download artifacts Nimiflow-1.0.0, Nimiflow-1.0.0-source-and-audit, and Nimiflow-1.0.0-regression-reports. Extract the APK and audit artifacts; verify SHA-256 using apk-sha256.txt and build-provenance.txt. Do not change the signed APK.
2. Open https://github.com/deshmukhabhi77/Nimiflow/releases/new. Create tag nimiflow-v75 targeting the exact tested commit from build-provenance.txt (if the UI requires a branch, verify experiment-05 HEAD equals that commit; otherwise use CLI to target the full SHA). Title Nimiflow 1.0.0. Paste RELEASE_NOTES.md. Attach Nimiflow-v75.apk, the exact corresponding source archive and completed required source/notice materials. Attach the APK checksum. Save as draft.
3. Confirm the tag, target commit and filenames, then publish as a stable release, NOT prerelease, and mark latest. The draft cannot trigger automatic updates. Never overwrite a published release with a different build; use a higher code.
4. Optional owner settings: set default branch to experiment-05 (preserve master), enable Issues, set repository description to "Nimiflow — Android media player by Dhiyugata Systems, under Swaraj Enterprises", and protect the release branch and tags. These administrative settings are separate from publication.
5. Keep a separate RC 2 test device. After publication, check for updates there and install the signed update. Verify notification, data retention and latest-version message.

## CLI alternative

Use authenticated GitHub CLI. Replace RUN_ID and FULL_SHA with the actual successful production build values; do not use an earlier candidate. Download the artifacts with:

    gh run download RUN_ID -R deshmukhabhi77/Nimiflow -n Nimiflow-1.0.0 -D release
    gh run download RUN_ID -R deshmukhabhi77/Nimiflow -n Nimiflow-1.0.0-source-and-audit -D release
    Get-FileHash release/Nimiflow-v75.apk -Algorithm SHA256

Compare the hash with apk-sha256.txt. Complete the source/notice obligations and attach any additional required files before publishing.

    gh release create nimiflow-v75 release/Nimiflow-v75.apk release/Nimiflow-1.0.0-source.zip release/apk-sha256.txt -R deshmukhabhi77/Nimiflow --target FULL_SHA --title "Nimiflow 1.0.0" --notes-file release/RELEASE_NOTES.md --draft

Verify the draft and assets. Only after owner acceptance:

    gh release edit nimiflow-v75 -R deshmukhabhi77/Nimiflow --draft=false --prerelease=false --latest

Keep the signing key and passwords private, including encrypted offline backups. The APK signature is the permanent update identity.
