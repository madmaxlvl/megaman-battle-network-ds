#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."
TMP="$(mktemp -d)"; trap 'rm -rf "$TMP"' EXIT
javac -d "$TMP" app/src/main/java/com/battlenetworkds/player/CartridgePackage.java tests/CartridgePackageTest.java
java -cp "$TMP" com.battlenetworkds.player.CartridgePackageTest "$@"
