#!/usr/bin/env bash
# Reuse the existing dependency cache; retry network failures and the known pinned BuildKonfig resolution failure.
set -euo pipefail
log="$(mktemp "${RUNNER_TEMP:-/tmp}/nimiflow-gradle.XXXXXX")"
trap 'rm -f "$log"' EXIT
for attempt in 1 2 3; do
  if ./gradlew --no-configuration-cache --no-parallel --max-workers=2 --stacktrace "$@" 2>&1 | tee "$log"; then
    if [[ -n "${GITHUB_ENV:-}" ]]; then
      printf 'NIMIFLOW_BUILDKONFIG_MIRROR=%s\n' "${NIMIFLOW_BUILDKONFIG_MIRROR:-}" >> "$GITHUB_ENV"
    fi
    exit 0
  fi
  if grep -Fq "Plugin [id: 'com.codingfeline.buildkonfig', version: '0.21.2'" "$log" &&
     grep -Fq "could not resolve plugin artifact 'com.codingfeline.buildkonfig:buildkonfig-gradle-plugin:0.21.2'" "$log"; then
    # Gradle can summarize an unavailable artifact as UnknownPluginException without an HTTP code.
    # Switch the scoped repository for the next attempt, keeping the same pinned coordinates.
    case "$attempt" in
      1) if [[ "${NIMIFLOW_BUILDKONFIG_MIRROR:-}" == google ]]; then
           export NIMIFLOW_BUILDKONFIG_MIRROR=repo1
         else
           export NIMIFLOW_BUILDKONFIG_MIRROR=google
         fi ;;
      2) export NIMIFLOW_BUILDKONFIG_MIRROR=google ;;
    esac
    echo "::warning::Pinned BuildKonfig resolution failed; retrying with a documented Central endpoint."
  elif ! grep -Eiq 'HTTP[[:space:]]+(429|5[0-9]{2})|status code[[:space:]]+(429|5[0-9]{2})|Too Many Requests|Read timed out|Connect timed out|Connection reset|Connection timed out|Temporary failure in name resolution' "$log"; then
    echo "::error::Gradle failed without a recognized repository/network error. Not retrying compilation or test failures."
    exit 1
  fi
  if [[ "$attempt" -eq 3 ]]; then
    echo "::error::Repository/network failure persists after bounded retries. Check provider rate limits and cache availability."
    exit 1
  fi
  if [[ "$attempt" -eq 1 ]]; then
    delay=120
  else
    delay=300
  fi
  echo "::warning::Transient dependency/network failure. Backing off for $delay seconds; keeping all cached artifacts."
  sleep "$delay"
done
