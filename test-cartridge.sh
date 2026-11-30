#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."
TMP="$(mktemp -d)"; trap 'rm -rf "$TMP"' EXIT
javac -d "$TMP" app/src/main/java/com/battlenetworkds/player/CartridgePackage.java app/src/main/java/com/battlenetworkds/player/ChipCatalog.java app/src/main/java/com/battlenetworkds/player/ChipArt.java app/src/main/java/com/battlenetworkds/player/CustomInput.java tests/CustomInputTest.java app/src/main/java/com/battlenetworkds/player/RomPatch.java tests/RomPatchTest.java tests/CartridgePackageTest.java tests/ChipCatalogTest.java
java -cp "$TMP" com.battlenetworkds.player.CartridgePackageTest "$@"

java -cp "$TMP" com.battlenetworkds.player.ChipCatalogTest "$@"

java -cp "$TMP" com.battlenetworkds.player.RomPatchTest

java -cp "$TMP" com.battlenetworkds.player.CustomInputTest
