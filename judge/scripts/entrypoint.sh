#!/usr/bin/env bash
set -euo pipefail

echo "[judge] Bootstrapping submission workspace..."

if [[ $# -lt 1 ]]; then
  echo "[judge] Expected path to submission bundle."
  exit 1
fi

SUBMISSION_ARCHIVE="$1"
WORK_DIR="/tmp/submission"

rm -rf "${WORK_DIR}"
mkdir -p "${WORK_DIR}"

tar -xf "${SUBMISSION_ARCHIVE}" -C "${WORK_DIR}"

echo "[judge] Placeholder entrypoint. Replace with compile/run orchestration."

exec sleep infinity
