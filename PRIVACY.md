# Nimiflow data handling — release-candidate review

Nimiflow is maintained by Dhiyugata Systems (under Swaraj Enterprises), Abhishek Deshmukh.

The current app supports local library/bookmarks, watch history, account settings, downloads, extension configuration, and backups. The app stores information needed for those features on the device, including caches and local crash diagnostics. Backups may contain personal settings and history; store them securely.

The app can connect to GitHub to check for updates, to configured extension repositories, to content and image providers, and to optional account or sync services chosen by the user. Those services may receive normal network information, requests and account information required for their functionality. Extensions are third-party code and their privacy behavior varies. Their own policies and permissions apply. Only use trusted sources.

The app retains existing local diagnostics; the candidate does not add remote crash-reporting or analytics services. This does not constitute a complete audit of every dependency or extension. Review or redact logs before sharing them. You can remove downloaded files and backups through the app or Android file management, and clear app storage or uninstall to remove app-private data (export any data you want to keep first). External files and remote sync data may require separate removal.

Contact the repository maintainer through the official Nimiflow repository for application concerns. Before public distribution, verify this notice against the final dependency and network behavior audit.
