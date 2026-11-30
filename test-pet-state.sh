#!/usr/bin/env bash
set -Eeuo pipefail
cd "$(dirname "$0")/.."
WORK="$(mktemp -d)"; trap 'rm -rf "$WORK"' EXIT
c++ -std=c++17 -Wall -Wextra -Werror -Iapp/src/main/cpp tests/PetStateTest.cpp -o "$WORK/pet-state-test"
"$WORK/pet-state-test"
