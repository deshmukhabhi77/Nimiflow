# Nimi Engine 2.0 — first adaptive performance candidate

Baseline: Nimiflow 1.0.7 (83), published source commit `725d195bc70df6c7335a599cfe96d259f2676508`.
Candidate: 1.0.8 (84), branch `engine-2.0-v84`. No OTA or signing authorization inferred.

## Implemented
- Settings dashboard card using existing dark/light theme, rounded surfaces, TV focus and scalable text.
- Persisted Eco, Balanced (default), Turbo preferences.
- Coil image memory budget and crossfade changes on next app-process start. Existing disk cache, data, artwork, authentication and player settings remain unchanged.
- Bounded concurrent provider searches (2/4/6), reduced suggestion churn, main-scope result collection, cancellation checks and snapshots; no provider removed.
- Low-RAM cap (6% image-cache fraction, at most two searches, no strong image references or crossfade) and Battery Saver Eco override. Search policy is evaluated per next query; image policy on singleton loader initialization.

| Normal device | Image-cache fraction of allocatable memory | Concurrent full/quick search requests | Suggestions debounce |
|---|---:|---:|---:|
| Eco | 5% | 2 | 450 ms |
| Balanced | 10% | 4 | 300 ms |
| Turbo | 14% | 6 | 250 ms |

## Verification and release
One public standard Linux build with read-only Gradle cache, no new dependencies, no key access, no release writes. Export unsigned APK and validation only after regressions and 16 KiB alignment/native-byte comparison to v83. If a native comparison fails, investigate before signing; never replace or silently reuse different native bytes.

Private signing must be configured and independently authorized after an unsigned artifact passes verification. Use the existing permanent signer and exact aligned bytes with the prior signer fingerprint. Never sign during public compilation. Verify non-signature ZIP entries remain unchanged. Do not publish an OTA before phone acceptance and explicit publication approval.

## Physical benchmark plan
Use the same phone, installed extension set, network, content queries, thermals and OS version for v83 and signed v84. Preserve user data. Record five cold starts and warm starts, time to first usable homepage, median and worst search latency, peak/steady RSS and dropped frames during identical scroll, and battery usage over a fixed browsing session. Test all modes, low-memory guard and system Battery Saver, then confirm playback, subtitles, extensions, downloads, watch history, profiles, backup and update behavior. Record raw measurements and compare; do not claim improvements before testing.

Not included in this first candidate: player buffer changes, native optimizations, DB migrations, general background-task changes or automatic disk cache cleanup.
