#!/bin/sh
set -e
ART="$HOME/blockbench/more_doors"
mkdir -p "$ART/vanilla"
[ -d "$ART/.venv" ] || python3 -m venv "$ART/.venv"
"$ART/.venv/bin/pip" -q install pillow numpy
JAR=$(ls "$HOME"/.gradle/caches/fabric-loom/1.21.1/minecraft-client.jar)
unzip -q -o "$JAR" 'assets/minecraft/textures/block/*' 'assets/minecraft/models/block/*' -d "$ART/vanilla"
echo "Art folder ready at $ART"
