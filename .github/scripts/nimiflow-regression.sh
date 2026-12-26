#!/usr/bin/env bash
# Discover the test task registered by this checkout and Android Gradle plugin.
set -euo pipefail
mkdir -p build
list=build/nimiflow-test-task-list.txt
bash .github/scripts/nimiflow-gradle.sh :app:tasks --all --console=plain | tee "$list"

# Prefer the stable release unit tests. If AGP only exposes debug unit tests,
# the same regression test sources run on that variant. Never skip test execution.
task=""
for candidate in testStableReleaseUnitTest testStableReleaseHostTest testStableDebugUnitTest testStableDebugHostTest testReleaseUnitTest testDebugUnitTest; do
  if awk -v wanted="$candidate" '$1 == wanted || $1 == ":app:" wanted { found=1 } END { exit !found }' "$list"; then
    task="$candidate"
    break
  fi
done
if [[ -n "$task" ]]; then
  echo "Selected app test task: $task"
  bash .github/scripts/nimiflow-gradle.sh ":app:$task" \
    --tests 'com.lagradost.cloudstream3.ui.player.DecoderRecoveryPolicyTest' \
    --tests 'com.lagradost.cloudstream3.ui.ExtensionHealthTest' \
    --tests 'com.lagradost.cloudstream3.utils.NimiEnginePolicyTest' \
    --tests 'com.lagradost.cloudstream3.utils.NimiflowUpdateSecurityTest' \
    --tests 'com.lagradost.cloudstream3.ui.APIRepositoryObserverTest' \
    --tests 'com.lagradost.cloudstream3.ui.settings.SettingsDashboardLayoutTest' \
    --tests 'com.lagradost.cloudstream3.ui.NimiflowOrbNavigationTest' \
    --tests 'com.lagradost.cloudstream3.ui.home.OrbCinemaGeometryTest'
elif awk '$1 == "test" || $1 == ":app:test" { found=1 } END { exit !found }' "$list"; then
  echo "No variant-specific test task found. Running all app local unit tests."
  bash .github/scripts/nimiflow-gradle.sh :app:test
else
  echo "::error::No supported local app test task is registered. See uploaded Gradle task listing. APK signing blocked."
  exit 1
fi

