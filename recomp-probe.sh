#!/usr/bin/env bash
set -Eeuo pipefail
REF=f2a1e0ef4ca6f19e964348c7fd9fc1bf96bbc630
WORK="${RECOMP_WORK:-$(mktemp -d)}"
mkdir -p "$WORK"
git init "$WORK/gbarecompx"
git -C "$WORK/gbarecompx" remote add origin https://github.com/james2doyle/gbarecompx.git
git -C "$WORK/gbarecompx" fetch --depth 1 origin "$REF"
git -C "$WORK/gbarecompx" checkout --detach FETCH_HEAD
git -C "$WORK/gbarecompx" submodule update --init --recursive
cmake -S "$WORK/gbarecompx" -B "$WORK/build" -G Ninja -DGBARECOMP_USE_RAYLIB=OFF -DGBA_COSIM=OFF -DGBARECOMP_BUILD_ORACLE=OFF -DCMAKE_BUILD_TYPE=Release
cmake --build "$WORK/build" --target gba_recompile gba_scan --parallel 2
"$WORK/build/gba_recompile" --help
printf 'Host recompilation tools built; no Battle Network native runtime has been built.\n'
