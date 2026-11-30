#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."
TMP=$(mktemp -d);trap 'rm -rf "$TMP"' EXIT
javac -d "$TMP" app/src/main/java/com/battlenetworkds/player/Enhancements.java tests/EnhancementsTest.java
java -cp "$TMP" com.battlenetworkds.player.EnhancementsTest
c++ -std=c++17 -Wall -Wextra -Werror -Iapp/src/main/cpp tests/EnhancementsTest.cpp -o "$TMP/gauge"
"$TMP/gauge"
