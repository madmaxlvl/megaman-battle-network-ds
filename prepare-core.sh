#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."
: "${ANDROID_SDK_ROOT:=${ANDROID_HOME:-}}"
: "${ANDROID_SDK_ROOT:?Set ANDROID_SDK_ROOT or ANDROID_HOME}"
NDK="$ANDROID_SDK_ROOT/ndk/27.2.12479018"
WORK="$(mktemp -d)"
trap 'rm -rf "$WORK"' EXIT
# The default follows the libretro port. Set MGBA_REF to an immutable commit to reproduce a build.
git clone --recurse-submodules https://github.com/libretro/mgba.git "$WORK/mgba"
if [[ -n "${MGBA_REF:-}" ]]; then git -C "$WORK/mgba" checkout --detach "$MGBA_REF"; git -C "$WORK/mgba" submodule update --init --recursive; fi
SHA="$(git -C "$WORK/mgba" rev-parse HEAD)"
JNI="$WORK/mgba/libretro-build/jni"
test -f "$JNI/Android.mk"
"$NDK/ndk-build" -C "$JNI" NDK_PROJECT_PATH="$JNI" APP_BUILD_SCRIPT="$JNI/Android.mk" NDK_APPLICATION_MK="$JNI/Application.mk" APP_ABI=arm64-v8a APP_PLATFORM=android-26 APP_SUPPORT_FLEXIBLE_PAGE_SIZES=true NDK_OUT="$WORK/obj" NDK_LIBS_OUT="$WORK/libs" -j"$(nproc)"
CORE="$(find "$WORK/libs/arm64-v8a" -maxdepth 1 -type f -name '*retro*.so' -print -quit)"
test -n "$CORE"
HEADER="$(find "$WORK/mgba" -type f -name libretro.h -print -quit)"
test -n "$HEADER"
mkdir -p app/src/main/jniLibs/arm64-v8a app/src/main/assets/upstream build-output
cp "$CORE" app/src/main/jniLibs/arm64-v8a/libmgba_core.so
# Package any runtime dependency installed by ndk-build (e.g. libc++_shared).
for f in "$WORK/libs/arm64-v8a"/*.so; do if [[ "$f" != "$CORE" ]]; then cp "$f" app/src/main/jniLibs/arm64-v8a/; fi; done
cp "$HEADER" app/src/main/cpp/libretro.h
cp "$WORK/mgba/LICENSE" app/src/main/assets/upstream/mGBA-LICENSE.txt
printf 'mGBA libretro core\nSource: https://github.com/libretro/mgba/tree/%s\nCommit: %s\nLicense: see mGBA-LICENSE.txt and upstream file notices.\n' "$SHA" "$SHA" > app/src/main/assets/upstream/mGBA-source.txt
cp app/src/main/assets/upstream/mGBA-source.txt build-output/
# Corresponding source for the built core, including checked-out submodules.
tar --exclude=.git -C "$WORK" -czf build-output/mgba-corresponding-source.tar.gz mgba
