# 0.9.0 integration development — NOT a release candidate

This consolidates work without intermediate APK publication. Version 0.9.0 is a development label, not a percentage of completion. GitHub runs all three public validation jobs automatically on a push. Public jobs must never receive commercial ROMs or extracted data. The existing mGBA app remains the only supported Android execution path.

## Private game-code pipeline
On a private Linux build environment with Git, CMake, Ninja, Python 3.11+, C++ compiler and the user's own ROM files:

`bash scripts/build-private-collection.sh /private/roms /private/bn-build`

Optional `BN_LINK_GAME=1` builds the experimental desktop host per game after code generation (requires raylib build dependencies). Output and logs remain outside the repository. `private-report.json` distinguishes missing, failed, generated-not-executed and desktop-linked-not-executed. No boot success can be inferred from the latter. No Android game engine or installer for generated native binaries is provided by this script. Do not distribute any generated game code or binaries. Upstream GBARecompX is PolyForm Noncommercial.

## New Android compatibility work
BN6 exact revisions: chip names, codes, base damage, element, rarity, MB, library numbers and PA recipes parsed from ROM; no assets shipped. Fixed pages show active folder, chip library and recipes with actual read-only game flags. This does not write folder or battle state. Unsupported character codes are marked `?`; variable attack power is displayed as VAR. Patched ROMs get their own identity and saves; IPS has no native CRC so header checks are performed after application. BPS and UPS validate all CRCs. All other ROMs use existing compatibility paths.

## Final acceptance requirements (not satisfied)
- Actual ten-game AOT code generation, coverage and native boot; original campaign completion and regression comparisons against mGBA.
- Android app-integrated native session, independent displays and PET rendering, game-aware touch operations, original assets and audio with independently controlled gameplay speed.
- All 32 requested enhancements using reviewed game-specific hooks; original saves and compatibility mode preserved.
- Physical Thor validation, production signing, reproducible release, verified APK and source. Do not publish until these gates are satisfied.
