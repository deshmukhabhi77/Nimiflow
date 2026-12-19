#!/usr/bin/env bash
# Preserve cached artifacts, use only trusted HTTPS Central endpoints, and bound retries.
set -euo pipefail
log="$(mktemp "${RUNNER_TEMP:-/tmp}/nimiflow-gradle.XXXXXX")"
trap 'rm -f "$log"' EXIT
case "${NIMIFLOW_CENTRAL_MIRROR:-canonical}" in
  google|repo1|canonical) export NIMIFLOW_CENTRAL_MIRROR="${NIMIFLOW_CENTRAL_MIRROR:-canonical}" ;;
  *) echo "::error::Invalid Maven Central endpoint selection"; exit 1 ;;
esac
for attempt in 1 2 3; do
  echo "Gradle attempt $attempt/3 (Central endpoint: $NIMIFLOW_CENTRAL_MIRROR)"
  if ./gradlew --no-configuration-cache --no-parallel --max-workers=2 --stacktrace "$@" 2>&1 | tee "$log"; then
    if [[ -n "${GITHUB_ENV:-}" ]]; then
      printf 'NIMIFLOW_CENTRAL_MIRROR=%s\n' "$NIMIFLOW_CENTRAL_MIRROR" >> "$GITHUB_ENV"
    fi
    exit 0
  fi
  if grep -Eiq 'HTTP[[:space:]]+(429|5[0-9]{2})|status code[[:space:]]+(429|5[0-9]{2})|Too Many Requests|Read timed out|Connect timed out|Connection reset|Connection timed out|Temporary failure in name resolution' "$log"; then
    echo "::warning::Transient Maven repository/network failure."
  elif grep -Eq "Plugin \[id: '(com\.codingfeline\.buildkonfig|org\.jetbrains\.dokka)'" "$log" &&
       grep -Eq "could not resolve plugin artifact '(com\.codingfeline\.buildkonfig:buildkonfig-gradle-plugin:0\.21\.2|org\.jetbrains\.dokka:org\.jetbrains\.dokka\.gradle\.plugin:2\.2\.0)'" "$log"; then
    echo "::warning::Known pinned plugin resolution failure; switching Central endpoint."
  else
    echo "::error::Gradle failed without a recognized repository/network error. Not retrying compilation or test failures."
    exit 1
  fi
  if [[ "$attempt" -eq 3 ]]; then
    echo "::error::Repository/network failure persists after all three trusted endpoints."
    exit 1
  fi
  case "$NIMIFLOW_CENTRAL_MIRROR" in
    canonical) export NIMIFLOW_CENTRAL_MIRROR=google ;;
    google) export NIMIFLOW_CENTRAL_MIRROR=repo1 ;;
    repo1) export NIMIFLOW_CENTRAL_MIRROR=canonical ;;
  esac
  if [[ "$attempt" -eq 1 ]]; then
    delay=120
  else
    delay=300
  fi
  echo "::warning::Backing off for $delay seconds before retrying via $NIMIFLOW_CENTRAL_MIRROR; keeping cached artifacts."
  sleep "$delay"
done
