#!/usr/bin/env bash
# Reuse the existing dependency cache; retry only transient repository/network failures.
set -euo pipefail
log="$(mktemp "${RUNNER_TEMP:-/tmp}/nimiflow-gradle.XXXXXX")"
trap 'rm -f "$log"' EXIT
for attempt in 1 2 3; do
  if ./gradlew --no-configuration-cache --no-parallel --max-workers=2 --stacktrace "$@" 2>&1 | tee "$log"; then
    exit 0
  fi
  if ! grep -Eiq 'HTTP[[:space:]]+(429|5[0-9]{2})|status code[[:space:]]+(429|5[0-9]{2})|Too Many Requests|Read timed out|Connect timed out|Connection reset|Connection timed out|Temporary failure in name resolution' "$log"; then
    echo "::error::Gradle failed without a recognized transient network error. Not retrying compilation or test failures."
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
