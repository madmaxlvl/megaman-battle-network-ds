#!/usr/bin/env bash
set -euo pipefail
[[ $# == 2 ]] || exit 2
WORK=$(realpath "$1");OUT=$(realpath -m "$2")
[[ $(uname -m) == aarch64 ]]
[[ $(git -C "$WORK/gbarecompx" rev-parse HEAD) == f2a1e0ef4ca6f19e964348c7fd9fc1bf96bbc630 ]]
mkdir -p "$OUT"; cp "$WORK/build/gba_recompile" "$WORK/build/gba_scan" "$OUT/"
cp "$WORK/gbarecompx/LICENSE" "$WORK/gbarecompx/THIRD_PARTY_ATTRIBUTION.md" "$OUT/"
printf '%s\n' 'Linux ARM64 tools; requires compatible glibc (Ubuntu 24.04 ARM64). Not Android APKs.' 'Noncommercial only. Source: https://github.com/james2doyle/gbarecompx/tree/f2a1e0ef4ca6f19e964348c7fd9fc1bf96bbc630' > "$OUT/README.txt"
(cd "$OUT"; sha256sum gba_recompile gba_scan > SHA256SUMS; readelf -h gba_recompile | grep -E 'Machine:.*AArch64'; ldd gba_recompile > runtime-dependencies.txt)
