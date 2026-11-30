#!/usr/bin/env bash
# Run only on a private Linux workstation/runner with lawful local ROMs.
# Never publishes or commits ROMs, generated game code, or native game binaries.
set -Eeuo pipefail
[[ $# == 2 ]] || { echo 'Usage: build-private-collection.sh PRIVATE_ROM_DIRECTORY PRIVATE_BUILD_DIRECTORY' >&2; exit 2; }
ROOT="$(cd "$(dirname "$0")/.." && pwd)"; ROM_DIR="$(realpath "$1")"; WORK="$(realpath -m "$2")"
[[ -d "$ROM_DIR" && "$WORK" != "$ROOT" && "$WORK" != "$ROOT/"* ]] || { echo 'Use a private build directory outside the source repo' >&2; exit 2; }
umask 077; mkdir -p "$WORK"; UP="$WORK/upstream"; REF=f2a1e0ef4ca6f19e964348c7fd9fc1bf96bbc630
if [[ ! -d "$UP/.git" ]]; then git init "$UP"; git -C "$UP" remote add origin https://github.com/james2doyle/gbarecompx.git; fi
[[ "$(git -C "$UP" remote get-url origin)" == https://github.com/james2doyle/gbarecompx.git ]]
git -C "$UP" fetch --depth 1 origin "$REF"; git -C "$UP" checkout --detach FETCH_HEAD; git -C "$UP" submodule update --init --recursive
cmake -S "$UP" -B "$WORK/compiler" -G Ninja -DGBARECOMP_USE_RAYLIB=OFF -DGBA_COSIM=OFF -DGBARECOMP_BUILD_ORACLE=OFF -DCMAKE_BUILD_TYPE=Release
cmake --build "$WORK/compiler" --target gba_recompile --parallel "${BN_JOBS:-2}"
# Optional real cartridge smoke. Use an exact, locally provided BIOS dump;
# the retail recipe is pinned to its hash, never downloaded or uploaded.
if [[ "${BN_BOOT_GAME:-0}" == 1 ]]; then
  export BN_LINK_GAME=1 BN_HEADLESS=1
  BIOS="$(realpath "${BN_PRIVATE_BIOS:?Set BN_PRIVATE_BIOS to a lawful local 16 KiB BIOS}")"
  [[ $(stat -c%s "$BIOS") == 16384 ]]
  [[ $(sha1sum "$BIOS" | cut -d' ' -f1) == 300c20df6731a33952ded8c436f7f186d25d3492 ]] || { echo 'Retail BIOS recipe requires exact revision; other BIOS needs a matching config' >&2; exit 2; }
  export BN_PRIVATE_BIOS="$BIOS"
  "$WORK/compiler/gba_recompile" --bios "$BIOS" --config "$UP/bios/gba_bios.toml" --out "$UP/src/runtime/generated_bios"
  test -s "$UP/src/runtime/generated_bios/bios_recompiled.cpp"
  test -s "$UP/src/runtime/generated_bios/bios_dispatch_table.cpp"
fi
python3 "$ROOT/scripts/private-batch.py" "$ROM_DIR" "$WORK" "$ROOT" "$UP"
