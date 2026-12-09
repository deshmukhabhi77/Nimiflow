# Experiment 06 — 1.0.1 development candidate

Baseline: production commit 05f9ea8a9f15c51a45b0dcd90cf580db59f7d2b8 (public release nimiflow-v75). Branch experiment-06. Version 1.0.1-rc.1, code 76. Package com.dhiyugata.nimiflow, permanent owner signing identity unchanged.

## Gates
- Run the eight updater security tests and three existing metadata cache tests.
- Compile stable release; inspect source and resolved dependency inventory; verify pinned certificate, version code and APK SHA-256.
- Upload signed test APK and reports to Actions only. Workflow has contents: read and does not publish releases.
- Owner tests installation over version 75, existing data and navigation, playback/extensions, manual latest-version check, long/empty release notes, large font settings, TV remote focus and failure/cancellation behavior. Real network download of a higher version cannot be tested from the RC until a suitable controlled release exists.
- Keep the current public release and master unchanged. Dependency-license and broader privacy review remain publication gates. A final release should use a strictly higher code than all signed tester builds.
