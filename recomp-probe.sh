#!/usr/bin/env bash
set -Eeuo pipefail
REF=f2a1e0ef4ca6f19e964348c7fd9fc1bf96bbc630
WORK="${RECOMP_WORK:-$(mktemp -d)}"
mkdir -p "$WORK"
git init "$WORK/gbarecompx"
if git -C "$WORK/gbarecompx" remote get-url origin >/dev/null 2>&1; then
  [[ "$(git -C "$WORK/gbarecompx" remote get-url origin)" == https://github.com/james2doyle/gbarecompx.git ]]
else
  git -C "$WORK/gbarecompx" remote add origin https://github.com/james2doyle/gbarecompx.git
fi
git -C "$WORK/gbarecompx" fetch --depth 1 origin "$REF"
git -C "$WORK/gbarecompx" checkout --detach FETCH_HEAD
git -C "$WORK/gbarecompx" submodule update --init --recursive
cmake -S "$WORK/gbarecompx" -B "$WORK/build" -G Ninja -DGBARECOMP_USE_RAYLIB=OFF -DGBA_COSIM=OFF -DGBARECOMP_BUILD_ORACLE=OFF -DCMAKE_BUILD_TYPE=Release
cmake --build "$WORK/build" --target gba_recompile gba_scan --parallel 2
help_status=0
"$WORK/build/gba_recompile" --help > "$WORK/recompiler-help.txt" 2>&1 || help_status=$?
cat "$WORK/recompiler-help.txt"
if [[ "$help_status" != 0 && "$help_status" != 2 ]]; then exit "$help_status"; fi
grep -Fq -- 'gba_recompile --rom' "$WORK/recompiler-help.txt"
bash "$(dirname "$0")/test-codegen-smoke.sh" "$WORK/build/gba_recompile" "$WORK/synthetic"
cmake --build "$WORK/build" --target codegen_tests --parallel 2
ctest --test-dir "$WORK/build" -R '^codegen_tests$' --output-on-failure --no-tests=error
bash "$(dirname "$0")/build-native-host.sh" "$WORK/gbarecompx" "$WORK/native-build" "$WORK/synthetic/generated" "$WORK/synthetic/test.gba" synthetic
printf 'Host compiler and original synthetic cartridge native execution verified; no commercial cartridge execution verified.\n'

if [[ "${BN_PROBE_ANDROID:-0}" == 1 ]]; then
  bash "$(dirname "$0")/build-android-native-probe.sh" "$WORK/gbarecompx" "$WORK/synthetic/generated" "$WORK/synthetic/test.gba"
fi
