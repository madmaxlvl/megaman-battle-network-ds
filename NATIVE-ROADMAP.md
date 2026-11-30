# 0.6.0 Android cross-link repair

GitHub run 46356593768 passed Android APK compilation and native synthetic execution on x86_64 and ARM64 Linux. Android cross-compilation stopped at mobile_platform.cpp because the vendored android_native_app_glue.h directory was not on the runtime include path. The target configuration now adds it explicitly. A standalone synthetic CLI-only Android shim provides a null GetAndroidApp() so the upstream runtime does not require a raylib NativeActivity for the probe. It is not linked into the real game or Android APK. Strict original CPU/memory/ELF checks remain unchanged. Cross-linking and device execution still require validation.

# 0.6.0 internal checkpoint — not a player release

## Verified baseline
GitHub run 46355873381 passed Android and native host jobs. Native synthetic ARM output: R0=42, RAM=42, PC=080000e0, return depth 0 -> 0. No commercial game has executed natively. Android game sessions still use mGBA.

## New gates (not yet executed in CI)
- On x86_64 Linux: repeat the tested generated-code execution and upstream tests, then cross-compile the same generated C++ and runtime into an Android ARM64 executable with NDK 27.2.12479018. Verify ELF machine AArch64 and Android linker64, reject an unexpected dynamic C++ runtime dependency. This verifies compilation/linking only, not Android execution.
- On ubuntu-24.04-arm: assert host uname is aarch64 and run the original generated-code and CPU/RAM/return assertions. This verifies ARM64 Linux, not Android or Thor.
- No commercial ROMs, generated commercial code or intermediate APKs are uploaded. The synthetic executable stays on the CI runner. The opt-in manual native probe flag runs both gates.
- The BN6 state snapshot now appends active folder index, 30 raw folder entries and 30 raw battle-deck slots. Entries with invalid IDs/codes/sentinels are reported unavailable. Validate the exact toolkit folder pointer; no writes. The addresses/packing derive from `src/emu/bn6.h` and `src/emu/bn6_chips.h` in https://github.com/saschb2b/Mega-Man-Battle-Network-Cyberworld-Endless and are limited to the existing exact-hash gate. Live gameplay layout and slot meanings remain to be tested; raw deck slots are not a confirmed list of selectable chips. There is no new touchscreen folder editor yet.
- Local tests passed for the cartridge parser, all ten ROM hashes/rejection, and shared state fixtures. Upstream network and Android NDK unavailable locally. New cross-link/runtime results require CI.

## Next gate
Private real ROM code generation, coverage review, and desktop boot followed by Android-native library/JNI lifecycle and actual device execution; no claim of complete conversion yet. Preserve original saves and mGBA fallback. Independent gameplay/PET rendering, direct menu interaction, independent audio timing, 32 enhancements, all campaigns and final APK remain required.

## Previous checkpoint notes (historical)
# 0.5.0 internal native development checkpoint — not a player release

## Evidence and scope
The 0.4.0 GitHub run 46354132802 passed both Android compilation and synthetic code generation. No real Battle Network cartridge has yet run through the recompiler. Android remains on the existing mGBA compatibility runtime. The 0.5.0 changes add a host linking/execution gate, a private desktop host build path, verified BN6 discovery roots, and a portable read-only PET state reader. They do not create a native Android game.

The exact ten ROM profiles and mutation rejection have been retested locally. For the supplied BN6 USA revisions, the main subsystem pointer at 0x08000348 points to a 21-word table at 0x0800034c; there are 18 non-null THUMB entries in Falzar and 19 in Gregar. The Falzar layout was identified in https://github.com/dism-exe/bn6f/blob/master/asm/main.s and checked directly against both supplied ROMs. Native TOML files now exclude the table's data range and use the non-null addresses as named discovery seeds. More code-copy mappings, indirect tables and observed runtime roots are needed; this does not prove full function coverage.

The shared C++ PET reader has locally passed fixture tests for absent state, exploration, menus, battle phase, Custom Screen and invalid HP. The same read-only code is used by Android JNI and is runtime-neutral so a future native host can supply a bounded bus reader. Fields include map ID components, Custom Gauge and current chip cursor/picked count/mode. These addresses are restricted to the exact BN6 game hashes. They are informed by https://github.com/saschb2b/Mega-Man-Battle-Network-Cyberworld-Endless/blob/main/src/emu/bn6.h and verified disassembly structure in https://github.com/dism-exe/bn6f; live behavior has not yet been tested. No new memory writes, cheats or touchscreen Custom Screen selection are claimed.

## Native CI gate
The optional recompiler job builds the pinned tools, generates C++ from a synthetic ARM fixture that stores 42 into EWRAM, builds/runs the upstream codegen differential unit tests and then builds a linked host executable from the generated fixture. It executes the original synthetic program and asserts R0, RAM and return PC. The new execution test has not been run in this environment (upstream sources cannot be fetched from this container); GitHub will provide the result. The job never receives commercial game data. No player APK is published by this internal workflow.

## Private game host (developer-only; Linux host)
1. `RECOMP_WORK=/absolute/private/work bash scripts/recomp-probe.sh`
2. `bash scripts/recompile-private.sh /absolute/private/work/build/gba_recompile /path/to/owned.gba-or-zip`
3. Using the printed discovery directory as OUT, run `bash scripts/build-native-host.sh /absolute/private/work/gbarecompx "$OUT/host-build" "$OUT/generated" "$OUT/cartridge.gba" game`.
4. The experimental desktop executable uses upstream run_game and exact ROM SHA-1. A working boot additionally needs the upstream-supported BIOS configuration and reviewed generated coverage. This is not an Android executable. Host compilation and real cartridge boot are unverified.

Generated files/ROMs must remain local and not be committed, or uploaded to a public Actions job/artifact. GBARecompX uses PolyForm Noncommercial 1.0.0; review distribution terms. No ROM content or generated commercial cartridge source is included in this archive.

## Final release gate (outstanding)
- Actual private ROM codegen and native boot/complete campaign parity on ARM64 Android for all ten versions. BIOS, IRQ, relocated code, saves, game-state traces and mGBA comparison.
- True independently rendered Thor displays and native PET menus: folder editing, library, status, items, map, mail, NaviCust and Custom Screen. Paginated, touch interactive, no virtual gamepad.
- Separate music tempo/pitch from gameplay speed, all 32 requested enhancements, verified original game compatibility, stable saves and backup/migration.
- Thor hardware acceptance and final signed APK. Do not confuse a host test or intermediate mGBA app with a complete native game.
