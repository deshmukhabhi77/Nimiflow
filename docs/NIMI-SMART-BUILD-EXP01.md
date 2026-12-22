# Nimi Smart Build — EXP 01 (Nimiflow)

## Scope and safety

Baseline: `release-1.0.6` at `7fd1188ca5ff6eb40ffaa3684a31cd65a8e09d10` (1.0.6).
The isolated `experiment-smart-build-exp01` branch adds a non-production preview benchmark. Existing release workflows, source, APK signatures, OTA manifests, published release assets, historical artifacts and cache entries are unchanged. No default-branch merge, release, cache deletion, cache write, or artifact upload is performed by this pilot. The GitHub account's existing $0 Actions hard-stop and 10 GB per-repository cache limit remain unchanged. GitHub may still automatically expire/evict caches; cache visibility is branch/ref scoped, so a new pilot branch might not restore PR- or release-branch entries.

## Modes

- Express: existing stable debug variant (different application ID; never promote as an official release).
- Incremental: existing branding/navigation checks, regression tests and stable debug preview. These are development checks, not production clearance.
- Full Production: deliberately NOT implemented as a shortcut in EXP 01. Continue the existing signed candidate + full verification + exact artifact OTA promotion workflow until a later explicitly approved rollout.

The preview uses the current toolchain and bounded existing dependency retries, installs only missing SDK packages, restores permitted Gradle entries with writes disabled, and records elapsed Gradle seconds plus FROM-CACHE / UP-TO-DATE task lines in the job summary. Runner-local output is temporary; no APK artifact is retained.

## Run and acceptance

1. Check the live account billing dashboard and the $0 hard-stop budget. For private repositories, do not run if free compute is insufficient for the 40-minute standard Ubuntu timeout. Storage is already at its included allowance; this benchmark uploads no artifacts. Do not enable larger or paid runners.
2. The workflow is isolated to this pilot branch. A separately committed `.github/smart-build-exp01/benchmark-request.txt` containing exactly `EXP01_EXPRESS_FREE_BUDGET_VERIFIED` intentionally starts one Express benchmark; no automatic build is triggered by ordinary code changes. Manual workflow_dispatch is usable only after GitHub registers this workflow on the default branch, which is outside EXP 01.
3. Capture the one-build duration, Gradle cache restore result and task reuse evidence. For future rollout, benchmark against the existing 1.0.6 build and repeat only if included budget permits. A new branch's cold cache is not evidence of a production regression; check cache scope before changing any release pipeline.
4. Acceptance requires a successful preview, no cache writes, no stored artifacts, no other workflow starts or paid usage, no release or signing changes. A timeout or cache miss is a finding, not approval to bypass the budget.
5. Rollback: stop the pilot (do not send another benchmark request). Existing production workflows remain available unchanged. No cache, artifact or branch deletion is required.

Future options, after evidence and explicit approval: one controlled cache writer on the trusted reusable baseline; routine previews restore-only; selective source-change routing; shorter retention only for NEW non-release artifacts; and exact signed artifact promotion for OTA. Never skip integrity, license/source, signing, upgrade-data or runtime checks for releases. No promise of a fixed build duration: dependency changes, cache eviction and exhausted free compute can slow/block builds.
