#!/bin/bash

# $1 - Target path
# $2 - no_resourcepacks
# $3 - no_chemistry
# $4 - no_external
# $5 - no_shaders

log() {
    echo "$1"
}

print() {
    echo "$1" >&3
}

set -e

log "[General] Deleting old build directory and creating new one."
rm -rf build
mkdir -p build
log "[General] Successfully created build directory."

LOG_FILE="$(pwd)/build/build.log"

exec 3>&1
exec >> "$LOG_FILE" 2>&1

log "[General] Copying game files into build directory."
cp -a game_files/. build
log "[General] Successfully copied game files into build directory."

print "[General] Game files copied into build directory."

if [ $2 == "0" ]; then
    log "[Resourcepacks] Creating resourcepacks directory."

    mkdir -p build/resourcepacks
    log "[Resourcepacks] Created resourcepacks directory."

    cd resourcepacks/AE2Textures

    log "[Resourcepacks] Zipping AE2Textures."
    zip -r -9 "../../build/resourcepacks/AE2 textures backport.zip" .
    cd ../../
    print "[Resourcepacks] Added AE2Textures to build."
    log "[Resourcepacks] Successfully added AE2Textures to build."
fi

if [ $5 == "0" ]; then
    log "[Shaderpacks] Creating shaderpacks directory."

    mkdir -p build/shaderpacks

    log "[Shaderpacks] Created shaderpacks directory."

    log "[Shaderpacks] Zipping IterationT-Abhorrence."

    zip -r -9 "build/shaderpacks/IterationT-Abhorrence.zip" shaders

    print "[Shaderpacks] Added IterationT-Abhorrence to build."
    log "[Shaderpacks] Successfully added IterationT-Abhorrence to build."
fi

if [ $3 == "0" ]; then
    log "[Chemistry] Started compiling mod."
    print "[Chemistry] Compiling mod..."
    cd chemistry
    ./gradlew build
    log "[Chemistry] Finished compiling mod."

    log "[Chemistry] Copying mod into build directory."
    cd ..
    mkdir -p build/mods/
    cp chemistry/build/libs/chemistry-*.jar build/mods/
    log "[Chemistry] Mod compiled and added to build"
    print "[Chemistry] Mod compiled and added to build" >&3
fi

if [ $4 == "0" ]; then
    log "[External] Started downloading external files."
    python modpack_builder/external.py >&3
    log "[External] Finished downloading external files."
fi

log "[General] Copying build files to target directory."
cp -a build/. "$1"
log "[General] Files copied to target directory."
