#!/usr/bin/env bash
# Original synthetic ARM test program, not a commercial ROM or Nintendo logo.
set -Eeuo pipefail
[[ $# == 2 && -x "$1" ]]
COMPILER="$(realpath "$1")"; WORK="$(realpath -m "$2")"; mkdir -p "$WORK"
python3 - "$WORK/test.gba" <<'PY'
import pathlib, struct, sys
b=bytearray(256)
# ARM B to 0xc0, MOV r0,#42, MOV r1,#0x02000000, STR r0,[r1], BX lr.
struct.pack_into('<I',b,0,0xea00002e)
struct.pack_into('<IIII',b,0xc0,0xe3a0002a,0xe3a01402,0xe5810000,0xe12fff1e)
b[0xa0:0xac]=b'PETTEST     ';b[0xac:0xb0]=b'TSTE';b[0xb2]=0x96;b[0xbd]=(-25-sum(b[0xa0:0xbd]))&255
pathlib.Path(sys.argv[1]).write_bytes(b)
PY
"$COMPILER" --rom "$WORK/test.gba" --entry 0x080000c0 --out "$WORK/generated" --max-functions 32 --codegen-shards 2
test -s "$WORK/generated/recompiled.h"
test -s "$WORK/generated/dispatch_table.cpp"
compgen -G "$WORK/generated/recompiled_*.cpp" >/dev/null
printf 'Synthetic ARM cartridge code generation passed (not executed).\n'
