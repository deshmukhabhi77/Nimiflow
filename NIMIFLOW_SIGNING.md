# Nimiflow permanent release signing

The application is a GPL CloudStream fork. Keep the original license and source attribution. The internal namespace and extension API remain unchanged.

The independent release package is `com.dhiyugata.nimiflow`. Test builds use `com.dhiyugata.nimiflow.debug` and are not interchangeable with the release package. Existing CloudStream installations and test data are not automatically migrated.

## One-time owner setup

Generate a private PKCS12 keystore on a trusted machine with Java installed (Android Studio is not required):

```sh
keytool -genkeypair -storetype PKCS12 -keystore nimiflow-release.p12 -alias nimiflow -keyalg RSA -keysize 3072 -validity 10000
```

Use a strong unique password. Keep an offline backup of the keystore and password. Never commit either to the repository or upload them as artifacts. Create a base64 representation locally and add the following repository Actions secrets in Settings → Secrets and variables → Actions:

- NIMIFLOW_KEYSTORE_BASE64: base64 of the PKCS12 file
- NIMIFLOW_STORE_PASSWORD: keystore password
- NIMIFLOW_KEY_ALIAS: nimiflow
- NIMIFLOW_KEY_PASSWORD: key password (normally the same as the store password for PKCS12)

With all four secrets present, the Experiment 02 workflow builds a signed stable release APK and verifies its package and signature. If no secrets are present it builds a temporary debug APK instead. If only some secrets are present, it fails instead of silently changing the signing identity. To trigger the updated build after adding secrets, use a new commit on experiment-02 or rerun the workflow. Compare the signing certificate SHA-256 printed in build logs for all later releases. Preserve this key and increment the version code for every release.

The workflow does not publish a release automatically. Do not distribute the debug APK as a production release.
