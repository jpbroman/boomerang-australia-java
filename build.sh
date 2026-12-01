#!/bin/sh
# Compiles the game into out/main. Requires a JDK (21 or later).
set -e
cd "$(dirname "$0")"
rm -rf out/main
mkdir -p out/main
javac -encoding UTF-8 -d out/main $(find src/main/java -name '*.java')
echo "Build OK. Start from the out/main folder, e.g.:"
echo "  cd out/main && java BoomerangAustralia 2 0"
