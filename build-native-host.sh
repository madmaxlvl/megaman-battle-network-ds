#!/usr/bin/env bash
# Runs only with explicit private inputs; no ROMs uploaded by this script.
set -Eeuo pipefail
[[ $# == 5 ]] || { echo 'Usage: build-native-host.sh UPSTREAM BUILD GENERATED ROM synthetic|game' >&2; exit 2; }
ROOT="$(cd "$(dirname "$0")/.." && pwd)"
UPSTREAM="$(realpath "$1")"; BUILD="$(realpath -m "$2")"; GENERATED="$(realpath "$3")"; ROM="$(realpath "$4")"; KIND="$5"
[[ -f "$UPSTREAM/CMakeLists.txt" && -f "$GENERATED/dispatch_table.cpp" && -f "$ROM" ]]
[[ "$KIND" == synthetic || "$KIND" == game ]]
# Pin the same audited upstream commit used by the compiler.
[[ "$(git -C "$UPSTREAM" rev-parse HEAD)" == f2a1e0ef4ca6f19e964348c7fd9fc1bf96bbc630 ]]
SHA="$(sha1sum "$ROM" | cut -d' ' -f1)"
if [[ "$KIND" == game ]]; then
  # Check generation inputs against the same exact ROM and manifest.
  python3 - "$ROOT" "$ROM" "$GENERATED" <<'PY'
import pathlib,sys,importlib.util,json
root,rom,gen=map(pathlib.Path,sys.argv[1:]); s=importlib.util.spec_from_file_location('profiles',root/'scripts/native-profiles.py');m=importlib.util.module_from_spec(s);s.loader.exec_module(m)
code,p=m.inspect(m.read_rom(rom)); manifest=json.loads((gen.parent/'identity.json').read_text());assert manifest['sha1']==p['sha1'] and manifest['code']==code
assert (gen.parent/'cartridge.gba').resolve()==rom.resolve()
print('Private native host identity verified:',code)
PY
fi
# Add only a guarded include to the private checkout, once. Keep framework files otherwise untouched.
LINE='include("${BN_NATIVE_TARGETS}" OPTIONAL)'
if ! grep -Fxq "$LINE" "$UPSTREAM/CMakeLists.txt"; then printf '\n%s\n' "$LINE" >> "$UPSTREAM/CMakeLists.txt"; fi
RAYLIB=OFF; if [[ "$KIND" == game && "${BN_HEADLESS:-0}" != 1 ]]; then RAYLIB=ON; fi
cmake -S "$UPSTREAM" -B "$BUILD" -G Ninja -DCMAKE_BUILD_TYPE=Release -DGBARECOMP_USE_RAYLIB="$RAYLIB" -DGBA_COSIM=OFF -DGBARECOMP_BUILD_ORACLE=OFF \
  -DBN_NATIVE_TARGETS="$ROOT/native/host/targets.cmake" -DBN_NATIVE_KIND="$KIND" -DBN_GENERATED_DIR="$GENERATED" -DBN_HOST_DIR="$ROOT/native/host" -DBN_ROM_SHA1="$SHA" -DBN_GAME_NAME='Battle Network DS (private experiment)'
cmake --build "$BUILD" --target bn_native_host --parallel 2
if [[ "$KIND" == synthetic ]]; then timeout 30 "$BUILD/bn_native_host" "$ROM"; else printf 'Private experimental host: %s/bn_native_host\nNo campaign or Android support verified.\n' "$BUILD"; fi
