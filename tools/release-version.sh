#!/usr/bin/env bash
set -euo pipefail
tag="${1:-}"
if [[ ! "$tag" =~ ^v(0|[1-9][0-9]{0,3})\.(0|[1-9][0-9]{0,2})\.(0|[1-9][0-9]{0,2})$ ]]; then
  echo "Expected vMAJOR.MINOR.PATCH (minor and patch <= 999)." >&2
  exit 1
fi
major="${BASH_REMATCH[1]}"
minor="${BASH_REMATCH[2]}"
patch="${BASH_REMATCH[3]}"
code=$((major * 1000000 + minor * 1000 + patch + 5))
if (( code > 2100000000 || code < 5 )); then
  echo "Android versionCode outside supported range." >&2
  exit 1
fi
printf 'RELEASE_VERSION_NAME=%s\nRELEASE_VERSION_CODE=%s\n' "${tag#v}" "$code"
