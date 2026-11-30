#!/usr/bin/env bash
set -Eeuo pipefail
if [[ $# != 2 ]]; then echo "Usage: $0 /absolute/path/to/gba_recompile /path/to/owned.gba-or-zip" >&2; exit 2; fi
COMPILER="$(realpath "$1")"; ROM="$(realpath "$2")"
[[ -x "$COMPILER" && -f "$ROM" ]]
ROOT="$(cd "$(dirname "$0")/.." && pwd)"
mkdir -p "$ROOT/private-generated"
OUT="$(mktemp -d "$ROOT/private-generated/discovery.XXXXXXXX")"
python3 "$ROOT/scripts/native-profiles.py" "$ROM" --output "$OUT"
"$COMPILER" --rom "$OUT/cartridge.gba" --config "$OUT/game.toml" --out "$OUT/generated" 2>&1 | tee "$OUT/recompile.log"
test -s "$OUT/generated/recompiled.h"
test -s "$OUT/generated/dispatch_table.cpp"
compgen -G "$OUT/generated/recompiled_*.cpp" >/dev/null
printf 'Private generated output: %s\nCode generation only; no runnable Android game. Never commit or distribute these files.\n' "$OUT"
