#!/usr/bin/env bash
set -Eeuo pipefail
trap 'echo "::error::mGBA build failed at line $LINENO: $BASH_COMMAND"' ERR
cd "$(dirname "$0")/.."
: "${ANDROID_SDK_ROOT:=${ANDROID_HOME:-}}"
: "${ANDROID_SDK_ROOT:?Set ANDROID_SDK_ROOT or ANDROID_HOME}"
NDK="$ANDROID_SDK_ROOT/ndk/27.2.12479018"
CMAKE="$ANDROID_SDK_ROOT/cmake/3.22.1/bin/cmake"
NINJA="$ANDROID_SDK_ROOT/cmake/3.22.1/bin/ninja"
WORK="$(mktemp -d)"
trap 'rm -rf "$WORK"' EXIT
REF="${MGBA_REF:-7a12d6d4b9acb14c0ae62c9166b6a2f3d08007f6}"
git init "$WORK/mgba"
git -C "$WORK/mgba" remote add origin https://github.com/libretro/mgba.git
git -C "$WORK/mgba" fetch --depth 1 origin "$REF"
git -C "$WORK/mgba" checkout --detach FETCH_HEAD
git -C "$WORK/mgba" submodule update --init --recursive
SHA="$(git -C "$WORK/mgba" rev-parse HEAD)"
echo "Building mGBA libretro revision $SHA with Android CMake"
"$CMAKE" -S "$WORK/mgba" -B "$WORK/build" -G Ninja \
  -DCMAKE_MAKE_PROGRAM="$NINJA" \
  -DCMAKE_TOOLCHAIN_FILE="$NDK/build/cmake/android.toolchain.cmake" \
  -DANDROID_ABI=arm64-v8a -DANDROID_PLATFORM=android-26 \
  -DANDROID_SUPPORT_FLEXIBLE_PAGE_SIZES=ON \
  -DCMAKE_BUILD_TYPE=Release -DBUILD_LIBRETRO=ON -DSKIP_LIBRARY=ON \
  -DBUILD_QT=OFF -DBUILD_SDL=OFF -DBUILD_GL=OFF -DBUILD_GLES2=OFF -DBUILD_GLES3=OFF \
  -DDISABLE_DEPS=ON -DENABLE_SCRIPTING=OFF -DENABLE_DEBUGGERS=OFF -DENABLE_GDB_STUB=OFF \
  -DBUILD_LTO=OFF -DUSE_EPOXY=OFF
"$CMAKE" --build "$WORK/build" --target mgba_libretro --parallel 2
CORE="$WORK/build/mgba_libretro.so"
HEADER="$WORK/mgba/src/platform/libretro/libretro.h"
test -s "$CORE"
test -s "$HEADER"
READELF="$NDK/toolchains/llvm/prebuilt/linux-x86_64/bin/llvm-readelf"
"$READELF" -h "$CORE" | grep -i 'AArch64'
"$READELF" --dyn-syms "$CORE" | grep -E 'retro_(init|run|load_game)$'
mkdir -p app/src/main/jniLibs/arm64-v8a app/src/main/assets/upstream build-output
cp "$CORE" app/src/main/jniLibs/arm64-v8a/libmgba_core.so
cp "$HEADER" app/src/main/cpp/libretro.h
cp "$WORK/mgba/LICENSE" app/src/main/assets/upstream/mGBA-LICENSE.txt
printf 'mGBA libretro core\nSource: https://github.com/libretro/mgba/tree/%s\nCommit: %s\nLicense: see mGBA-LICENSE.txt and upstream file notices.\n' "$SHA" "$SHA" > app/src/main/assets/upstream/mGBA-source.txt
cp app/src/main/assets/upstream/mGBA-source.txt build-output/
tar --exclude=.git -C "$WORK" -czf build-output/mgba-corresponding-source.tar.gz mgba
