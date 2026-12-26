#!/usr/bin/env bash
# Builds the game and runs it in the browser at http://localhost:8090 (needs Java 21 and Node)
# "./web.sh build" only builds it (used by Vercel)
set -e
cd "$(dirname "$0")"
rm -rf out/web
javac --release 21 -encoding UTF-8 -d out/web src/*/*.java
jar --create --file out/game.jar --main-class main.Main -C out/web . \
  -C res maps -C res monster -C res npc -C res objects -C res player -C res tiles
if [ "$1" != "build" ]; then
  npx --yes http-server . -a 127.0.0.1 -p 8090 -c-1
fi
