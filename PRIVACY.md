# Nimiflow privacy and data handling

Version 1.0.0 — production source review. Maintainer: Abhishek Deshmukh, Dhiyugata Systems (under Swaraj Enterprises).

## Local information and permissions
The app stores information needed for its features, including library/bookmarks, watch history, account and sync settings, downloaded files, extension configuration, caches, and local crash diagnostics. Backups can contain personal information. Keep them private.

The existing Android manifest declares network access, file/storage access (including broad storage access for the existing extension and download system), notification access via Android's runtime permission on supported versions, permission to request APK installation, package visibility for compatibility/integration, biometric support, and TV/foreground-service related permissions. Permission availability depends on Android version, settings and user approval. The application permits cleartext connections for inherited provider/player compatibility. Such connections can expose data to the network; use trustworthy HTTPS sources where supported. Some inherited provider/network paths support relaxed certificate validation. Do not treat third-party provider traffic as uniformly secure.

## Network activity
The official update discovery client connects to the public GitHub API for this repository over HTTPS. It checks published versions on startup and periodically when enabled (approximately six hours, subject to Android scheduling). GitHub receives normal network request information. If you choose to install an update, the APK is downloaded from an approved Nimiflow release URL, and the app checks package, version and signing certificate before passing it to Android.

Other existing features may contact user-selected extension repositories, media/image providers, metadata services, optional account/sync services, casting targets and other devices/services used by the player. These services may process IP addresses, requests, account credentials or tokens, and playback or sync information as required by their functions. Extensions are third-party code; their data handling, network behavior and security vary. Only install trusted extensions and use authorized content.

The 1.0.0 production changes do not add a remote telemetry or crash-reporting service. This is not a guarantee that all inherited dependencies or installed extensions avoid telemetry. Redact credentials, tokens, URLs containing secrets, and personal information before sharing logs.

## Controls
Manage update checks and update notification permission in Settings > Updates and Backup. Remove downloads and backups using the relevant app or Android file controls. Export any data you wish to keep before clearing app storage or uninstalling. Remote account/sync data and exported backups may need separate deletion. Contact the maintainer via the official repository for app issues; support is not provided by the original CloudStream maintainers.

This notice describes inspected source paths and declared permissions, not a completed traffic capture or independent privacy certification. Review dependency and device network behavior before broad distribution.

### 1.0.1 development change
The official APK download transport now uses an independent HTTPS client and limits redirect destinations to GitHub release asset hosts. Media-provider network behavior is unchanged. This does not complete the inherited dependency or network-security review.
