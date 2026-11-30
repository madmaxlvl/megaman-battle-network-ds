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

## Integration-plus build
- BN6 ROM-derived chip icons and card artwork decoded locally from exact cartridges.
- Independent bottom-screen Custom Screen presentation; touch translates to verified original cursor input and A only at the target. Unsupported mode or unstable cursor falls back or cancels. Top screen remains frozen at last gameplay frame, not simultaneous live rendering.
- Private real-game boot smoke: `BN_BOOT_GAME=1 BN_PRIVATE_BIOS=/private/gba_bios.bin bash scripts/build-private-collection.sh /private/roms /private/bn-build`. Requires the exact retail BIOS revision accepted by the pinned upstream recipe, or implementation of a matching clean-room BIOS configuration. No BIOS is supplied. This uses the native desktop headless host, not Android. A run must reach 600 PPU frames, produce a valid nonuniform framebuffer and produce coverage diagnostics; even a pass is not campaign validation or proof of fully static coverage. No real ROM execution has been run here.
- 1.0 remains blocked by native Android game-session integration, full campaign validation, complete gameplay enhancements and independent audio/dual-screen runtime.

## 0.9.1 private conversion
Public ARM64 job packages the pinned native Linux compiler tools, without ROMs or generated game code. Local conversion accepts exact ROMs and writes private source and a sanitized summary outside the repo. Still requires compatible Linux userspace. Always Run and faster Custom Gauge are experimental, exact BN6 only; unit tested, not game tested. The final acceptance requirements above remain open.
