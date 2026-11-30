# Internal 0.6.0 checkpoint — not a final APK

The 0.5.0 corrected native desktop execution test passed (run 46355873381). This checkpoint adds ARM64 Linux native execution and Android NDK cross-link/ELF validation gates, plus a read-only BN6 active-folder/deck snapshot. These new CI gates have not yet run. The current APK still launches mGBA; native gameplay, separate rendering and all enhancements are incomplete. Historical sections below describe older checkpoints and are not current instructions.

See NATIVE-ROADMAP.md for status and limitations.

# BattleNetworkDS 0.3.0-dev

See NATIVE-ROADMAP.md for the new ROM installation foundation and limitations. This release still uses mGBA.

# Mega Man Battle Network DS — 0.1.0-dev

Independent, unofficial Android development milestone for the AYN Thor. This is source code, not a finished APK. It contains a real libretro frontend, native JNI core bridge, locally imported ROM library, fixed-page PET-inspired UI, dual-display Presentation attempt and single-display fallback. No commercial ROMs or artwork are included.

## Build

The workflow `.github/workflows/android.yml` installs the Android SDK/NDK, clones and builds the mGBA libretro core, builds the debug APK and verifies its package contents/signature. It uploads the APK and matching mGBA source as separate artifacts. The source script follows upstream libretro/mgba unless `MGBA_REF` is set; every built artifact records the exact upstream commit. For local compilation use JDK 17, Gradle 8.9, Android SDK 35, NDK 27.2.12479018 and CMake 3.22.1, then `bash scripts/prepare-core.sh` and `gradle :app:assembleDebug`.

Debug signing is for testing. Separate hosted builds can have different signing keys. Do not uninstall an earlier build before exporting its saves. Production signing and a persistent secure key have not been configured.

## Use

1. Install the debug APK once compiled. Import a legally obtained GBA ROM or a ZIP with exactly one `.gba` file; the app makes its own private copy. No ROM or BIOS is supplied.
2. Select the title in ROM Library. PET System has Pause, speed, swap, battery save flush, state save/load, save import/export and close. Fast-forward is muted; pitch-corrected audio is not implemented.
3. L/R arrows navigate four fixed PET pages. The input panel supplies basic touch buttons. Physical A/B, D-pad, L/R, Start/Select map to GBA controls. Y or MODE toggles controller PET focus; when in PET focus, D-pad and A navigate, L/R switch pages, B returns focus to game. Actual Thor button routing needs hardware testing.
4. The app attempts to show the PET on an available Android presentation display. If Android will not expose/allow it, a side-by-side view is used. Launch from either display and reconnection are not verified. The Swap button exchanges views when a presentation display is available.
5. Use the original game's save command first, then Flush Save. Battery data is written automatically on changes every ~15 seconds, pause/stop, and close. Up to three prior copies are kept locally. Import/export uses the Android file picker. Save states are core-version dependent and are not substitutes for battery saves.
6. Diagnostics has a copyable report. Include it plus Actions logs if reporting problems.

## Status / limitations

All code in this bundle is uncompiled on the target Android toolchain and untested on a real Thor. Actual ROM launch, sound, save compatibility and display behavior are unverified. No ROMs were available for testing. No game-specific memory writes or asset decoding are implemented; the ROM header/hash is read, not the chip tables. The fixed-page interface uses original generic PET-inspired graphics, not extracted artwork. There is no custom battle chip menu, live chip data, maps, guide integration, Navi Customizer, e-Reader, or cheat implementation. The original GBA menus remain on gameplay screen. This is an initial development foundation, not the complete requested game experience. See `SCOPE.md` for all planned enhancements.

## Licensing

The mGBA core is upstream open source; its license, exact revision and corresponding source are generated at build time. See https://github.com/libretro/mgba and https://github.com/mgba-emu/mgba. This project is not affiliated with Capcom. Do not commit user ROMs, saves, extracted proprietary art or signing secrets to a public repository.

## 0.2.0-dev update (supersedes 0.1.0 instructions above)

- Launcher tries to put the main activity on the largest public display; peer presentation uses all active public displays and falls back to a separate activity when Android rejects a presentation. Display role can be swapped in System. One emulator session owns both surfaces. No root permissions. Thor hardware behavior remains unverified; enable both displays in the Thor system settings. If only one display is exposed, the app uses its single-display split layout. LINK > COPY REPORT lists IDs, flags, resolution, and connection path.
- Removed virtual gamepad page. Physical gamepad handles gameplay. Y switches PET UI focus, X manually routes the current real GBA frame to the PET screen and back. In the experimental BN6 US rev 0 adapters, original PET and Custom Screen frames route automatically; top shows the last gameplay frame while the original GBA menu occupies its only framebuffer. Touching the original PET root row or the ROM-derived shortcut attempts selection through actual GBA inputs. In other ROMs, Open PET sends START and routes manually (use X to return). This is genuine native menu rendering, not independent simultaneous game rendering. Original lists retain their own in-game paging/scrolling; app pages have no scroll containers. Full custom touch menus and independent top rendering remain future work.
- Fast-forward feeds all generated audio to AudioTrack and requests speed with pitch 1.0. If the device rejects a setting, the old speed is restored; use explicit 1x–4x buttons in System. This preserves pitch, not original music tempo; independent music timing is not implemented. Audible smoothness and supported speed range need device tests.
- All original save paths and package ID are retained. GitHub hosted debug signing keys can differ between runs. Export battery saves before replacing the installed APK; if Android rejects an update for signature mismatch, do not uninstall until saves and ROMs are backed up. Save states are core-specific and not a substitute for battery save backups.
- Native BN6 asset extraction and menu adapter evidence: ROM-ANALYSIS.md. New build has not been compiled or tested on Thor at packaging time.

## 0.9.0 consolidated internal integration
See [RELEASE-GATE.md](RELEASE-GATE.md) for the new private batch conversion, ROM-patch support, BN6 chip catalog and live tracker, and remaining release gates. Android gameplay remains mGBA. No intermediate APK is distributed.

## 0.9.1 private conversion and gameplay assists
See LOCAL-CONVERSION.md for the local compiler artifact and private code-generation workflow. This update adds opt-in BN6 Always Run and faster Custom Gauge (1x–4x) to the compatibility engine, with per-ROM settings. Fixture tested only. Android native gameplay is not implemented; no intermediate APK published.
