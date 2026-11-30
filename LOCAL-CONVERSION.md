# Local ROM conversion (experimental, noncommercial)

Keep the GitHub repository public. Public builds contain tools, source and original synthetic tests only; do not upload cartridges, BIOS images, derived graphics, generated cartridge C++ or executable game binaries. The ARM64 Linux recompiler tools artifact is built from the pinned GBARecompX commit and carries upstream license and attribution. It is NOT an APK and does not run directly under Android's Bionic libc. Use an Ubuntu 24.04 ARM64 Linux environment (including a compatible Termux/proot setup, which has not been device-tested) or build the compiler locally on Linux. Extract this source ZIP and the `BattleNetworkDS-local-tools-linux-arm64` artifact into private home directories, not the public repo. Install Python 3.11+ if necessary. On Linux:

```sh
cd ~/bn-tools
sha256sum -c SHA256SUMS
chmod +x gba_recompile gba_scan
python3 ~/bn-source/scripts/local-convert.py "$HOME/bn-tools/gba_recompile" "$HOME/roms" "$HOME/bn-private-build"
```

Place the owned `.gba` or single-ROM `.zip` files in the local ROM directory (use the actual directory path). Defaults to Falzar and Gregar; append `--all` for all ten exact known revisions. No network transfers occur in this script. `summary.json` contains only cartridge codes, exit states and shard counts; share that summary, not the private generated code/logs. The process can be memory/CPU-intensive. Code generation is not linking, Android execution, or gameplay validation. Existing `scripts/build-private-collection.sh` is the Linux desktop private host-link/boot pipeline, with the optional lawful BIOS requirement. No final APK is produced.

## App update
Exact BN6 revisions only: experimental Always Run (input assist) and 1x–4x Custom Gauge multiplier (bounded writes only when the game itself increases the gauge during the fight phase). Both default off/original, persist per cartridge, and can be reset. No modifications are applied to unsupported or patched ROM revisions. These assist fixtures do not establish live game compatibility. Current gameplay remains mGBA; fast-forward does not preserve original music tempo. Native Android session integration remains unfinished.
