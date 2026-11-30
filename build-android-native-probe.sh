#!/usr/bin/env bash
# Cross-compile the original synthetic cartridge + runtime for Android ARM64.
# No commercial code/data or APK distribution. Run on a Linux x86_64 CI host.
set -Eeuo pipefail
[[ $# == 3 ]] || { echo 'Usage: build-android-native-probe.sh UPSTREAM GENERATED SYNTHETIC_ROM' >&2; exit 2; }
ROOT="$(cd "$(dirname "$0")/.." && pwd)"
UPSTREAM="$(realpath "$1")"; GENERATED="$(realpath "$2")"; ROM="$(realpath "$3")"
NDK="${ANDROID_NDK_HOME:-${ANDROID_HOME:?SDK required}/ndk/27.2.12479018}"
BUILD="${BN_ANDROID_NATIVE_BUILD:-$(mktemp -d)}"
[[ -f "$NDK/build/cmake/android.toolchain.cmake" && -f "$GENERATED/dispatch_table.cpp" && $(stat -c%s "$ROM") == 256 ]]
[[ "$(git -C "$UPSTREAM" rev-parse HEAD)" == f2a1e0ef4ca6f19e964348c7fd9fc1bf96bbc630 ]]
LINE='include("${BN_NATIVE_TARGETS}" OPTIONAL)'
if ! grep -Fxq "$LINE" "$UPSTREAM/CMakeLists.txt"; then printf '\n%s\n' "$LINE" >> "$UPSTREAM/CMakeLists.txt"; fi
SHA="$(sha1sum "$ROM" | cut -d' ' -f1)"
cmake -S "$UPSTREAM" -B "$BUILD" -G Ninja \
  -DCMAKE_TOOLCHAIN_FILE="$NDK/build/cmake/android.toolchain.cmake" \
  -DANDROID_ABI=arm64-v8a -DANDROID_PLATFORM=android-26 -DANDROID_STL=c++_static \
  -DCMAKE_BUILD_TYPE=Release -DGBARECOMP_USE_RAYLIB=OFF -DGBA_COSIM=OFF -DGBARECOMP_BUILD_ORACLE=OFF \
  -DGBARECOMP_ANDROID_PACKAGE=com.battlenetworkds.player \
  -DBN_NATIVE_TARGETS="$ROOT/native/host/targets.cmake" -DBN_NATIVE_KIND=synthetic \
  -DBN_GENERATED_DIR="$GENERATED" -DBN_HOST_DIR="$ROOT/native/host" -DBN_ROM_SHA1="$SHA" -DBN_GAME_NAME='Synthetic Android native probe'
cmake --build "$BUILD" --target bn_native_host --parallel 2
ELF="$BUILD/bn_native_host"; test -x "$ELF"
readelf -h "$ELF" | tee "$BUILD/elf-header.txt"
grep -Eq 'Machine:[[:space:]]+AArch64' "$BUILD/elf-header.txt"
readelf -l "$ELF" | tee "$BUILD/elf-programs.txt"
grep -Fq '/system/bin/linker64' "$BUILD/elf-programs.txt"
readelf -d "$ELF" | tee "$BUILD/elf-dynamic.txt"
if grep -Fq 'libc++_shared.so' "$BUILD/elf-dynamic.txt"; then echo 'Unexpected dynamic C++ runtime dependency' >&2; exit 1; fi
printf 'PASS: Android ARM64 synthetic native executable linked and ELF ABI checked. Android execution NOT tested.\n'
