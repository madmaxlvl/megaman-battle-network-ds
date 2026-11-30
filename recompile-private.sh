#!/usr/bin/env bash
set -Eeuo pipefail
if [[ $# != 2 ]]; then echo "Usage: $0 /absolute/path/to/gba_recompile /path/to/owned.gba" >&2; exit 2; fi
COMPILER="$(realpath "$1")"; ROM="$(realpath "$2")"
[[ -x "$COMPILER" && -f "$ROM" ]]
SHA="$(sha256sum "$ROM" | cut -d' ' -f1)"
ROOT="$(cd "$(dirname "$0")/.." && pwd)"
OUT="$ROOT/private-generated/$SHA"; mkdir -p "$OUT"
"$COMPILER" --rom "$ROM" --out "$OUT" 2>&1 | tee "$OUT/recompile.log"
printf 'Private generated output: %s\nNot a runnable Android game. Do not commit or distribute generated cartridge code.\n' "$OUT"
