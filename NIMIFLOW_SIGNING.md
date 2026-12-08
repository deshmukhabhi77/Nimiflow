# Nimiflow permanent signing

Reuse the existing owner-generated signing key for all release builds. Experiment 04 uses the same package ID and pinned certificate.

## Owner setup (Windows PowerShell)

Install Java 17 and GitHub CLI if needed. Android Studio is not required. Authenticate with `gh auth login`. Run the following commands locally in a private directory, not in the Git repository:

```powershell
keytool -genkeypair -storetype PKCS12 -keystore nimiflow-release.p12 -alias nimiflow -keyalg RSA -keysize 3072 -validity 10000
keytool -exportcert -storetype PKCS12 -keystore nimiflow-release.p12 -alias nimiflow -file nimiflow-cert.der
[Convert]::ToBase64String([IO.File]::ReadAllBytes((Resolve-Path nimiflow-release.p12).Path)) | gh secret set NIMIFLOW_KEYSTORE_BASE64 --repo deshmukhabhi77/Nimiflow
gh secret set NIMIFLOW_STORE_PASSWORD --repo deshmukhabhi77/Nimiflow
"nimiflow" | gh secret set NIMIFLOW_KEY_ALIAS --repo deshmukhabhi77/Nimiflow
gh secret set NIMIFLOW_KEY_PASSWORD --repo deshmukhabhi77/Nimiflow
(Get-FileHash nimiflow-cert.der -Algorithm SHA256).Hash.ToLowerInvariant() | gh secret set NIMIFLOW_CERT_SHA256 --repo deshmukhabhi77/Nimiflow
```

Use the same password for the PKCS12 store and key. If an existing production key is already in use, reuse it instead of generating a replacement. Store encrypted offline backups of the key and password separately. Never paste credentials into chat, commit them to Git, or upload them as build artifacts. Review and protect workflows that can access repository secrets.

The workflow requires all five secrets and fails closed. Gradle compiles the unsigned release without signing credentials. The separate signing step checks the owner's pinned certificate fingerprint, aligns and signs each APK, verifies the signature, alignment, package and certificate identity, and uploads only verified signed APKs. No debug fallback. Temporary signing material is deleted on exit.

Use the branch-specific Nimiflow signing workflow after setting secrets. Do not regenerate the key if already configured. Release application ID: `com.dhiyugata.nimiflow`. Previous debug package: `com.dhiyugata.nimiflow.debug`. These are different applications and data is not automatically transferred. Back up the debug app and restore using supported import options after installing the release. Keep the debug app until data restoration is verified. Future release updates require this same certificate and increasing version codes. Keep the key for the life of the application. Do not publish a release before device testing.
