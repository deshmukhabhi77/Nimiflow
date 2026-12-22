# Nimi Smart Build — finalized validation policy

Dhiyugata Systems · EXP 04 · 22 December 2026

This is an opt-in, non-production validation workflow. It does not build an APK on every push, run on a schedule, publish an OTA, access production signing keys, upload APKs, or save/delete GitHub Actions caches.

## Proven configurations

| Workload | Action |
| --- | --- |
| Documentation-only change | Skip Java/Gradle/Android setup and compilation. Prefer local validation when possible. |
| App resources/assets only | Validate resource linking and asset merging; no installable APK. |
| Code, manifest, dependencies, build scripts, unknown or mixed paths | Full preview APK validation, one task lane only. |
| Installable preview specifically requested | Select full-preview even if only resources changed. |
| Signed production APK or OTA | Separately approve the existing production release workflow; never use this preview workflow to publish. |

Nimiflow: retain the original two-worker, non-parallel, no-configuration-cache retry wrapper and read-only setup-gradle. EXP 02 full preview took 3m56s; EXP 03.1 repeated successfully in 5m02s. Timing varies with runner availability and dependency resolution.

## Activation checklist

1. Confirm the account's included Actions allowance has enough headroom for the entire capped run and that the paid Actions budget is USD 0 with usage blocked. Check the live billing page each time; never enable paid usage to make a build pass.
2. Review the exact source and base commits in this repository. Both must be full commit SHAs; base must be an ancestor of source. Review any Gradle/SDK/NDK changes first. A changed cache scope or toolchain may require new review, not a blind cold build.
3. Copy `request.example.json` to `request.json` only when a build has been explicitly authorized. Supply a unique request ID, correct base and source SHAs, mode `auto` or `full-preview`, `budget_verified: true` and the actual UTC verification timestamp (within 30 minutes of job start).  The example deliberately cannot run as an approved request. The timestamp and boolean are an operator attestation, not a billing API check.
4. Push **only** the approved request and these isolated Smart Build files, if needed, on the exact cache-owning branch `release-1.0.6`. Do not push app changes on that branch as part of this activation, retarget a PR, or modify a release workflow. Check the branch head and other trigger patterns first. Never reuse an old approval or rerun without verification.
5. Inspect the run summary, exact lane, cache hits, task result and zero artifacts. Missing required dependency cache stops the run, and the standard Ubuntu runner is capped at 12 minutes. No automatic second build. A resource-only pass is not a full APK result.
6. Leave the approved request in history; do not delete the marker alone (a deletion is also a push path event). Use a fresh request ID and current verification for the next authorized run.

## Limits and safeguards

- No scheduled or generic push/PR trigger. Only `.github/nimi-smart-build/request.json` on the specified branch triggers this workflow.
- Standard runner only; contents read permissions, no production secrets, no cache saves or uploaded artifacts.
- Preserve existing cache archives; GitHub's normal automatic expiry/eviction policies still apply. Cache hits and speed are not guaranteed for changed dependencies or source.
- Separate release workflows may have their own storage and compute requirements. Recheck limits before authorizing a signed release; never assume a preview result is a release candidate.
- EXP 04 did not launch another Actions benchmark. Routing and request checks, YAML, shell syntax and real Git classification were validated locally. The first approved real update will exercise the final request mechanism.
