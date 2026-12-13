# Abhorrence
### A unique minecraft modpack with knowledge-based Metaprogression.
![screenshot1](assets/screenshot1.png)

## Core Concept
A hardcore Minecraft modpack built around exploration, discovery, and knowledge-based metaprogression.

There are no traditional quests, no conventional recipe viewers, and no predefined progression paths. Players must explore the world, experiment with unknown materials, discover crafting recipes, and gradually build their own understanding of the game's systems. Items have no predefined display names: players identify and name them themselves as they learn more about their properties and uses.

Death permanently ends a run, destroying the world and all material progress. However, knowledge survives: discovered materials, recorded recipes, research, and experience carry over into future runs.

Each new run allows players to progress faster through previously understood technologies and reach content they have never encountered before.

The player does not become stronger. The player becomes more knowledgeable.

The goal is to make exploration and curiosity the primary driving forces of progression, keeping the world full of mysteries even after hundreds of hours of gameplay.

## Current state
The modpack is still under active development and is not meant to be played in its current state

## Mods
16 external mods, 18 total. [Detailed modlist](modlist.md)

Game version: `1.16.5`, Modloader: `Forge 36.2.34`

## Shaders

This modpack uses **iterationT 3.2.0 Abhorrence**. A modified fork of **iterationT 3.2.0** by **Tahnass**.

All original code and intellectual property belong to Tahnass. This fork is maintained for the Abhorrence modpack and is distributed free of charge, with no commercial intent.

See [here](shaders/credits.md) for full attribution.

## Developers
- [Lutsic](https://github.com/Lutsic/) - Lead Developer
- [Artian](https://t.me/Artian21) - Music Composer

## Build script
The build script is intended for development, not for regular players. The script was written for Arch Linux, but it can also be used on other linux distributions. Make sure your system have Python and zip utility. If you still want to try it, here are the instructions:

1. You need a launcher that supports multiple game instances. If you don't have one, we recommend using [Prism](https://prismlauncher.org/). Create a new instance with game version 1.16.5 and modloader Forge 36.2.34. Copy the path to its .minecraft folder.

2. Change the target .minecraft folder path in `build.config`. This is where the modpack will be installed:
```
# Target .minecraft folder
/path/to/your/.minecraft/folder/
```
3. Run the script:
```bash
python build.py
```
You can skip certain parts of the build process using arguments:
```bash
--no_resourcepacks # Skips resourcepacks
--no_chemistry # Skips chemistry mod compilation
--no_core # Skips core mod compilation
--no_shaders # Skips shaderpack 
--no_external # Skips external files downloading
```
4. If the build finished without errors, you can launch the game. 
You can access detailed log file at `build/build.log`

## Credits & Attribution
- [AE2 textures backport](resourcepacks/AE2Textures/credits.md)
- [Mods in game_files/mods](game_files/mods/credits.md)
- [iterationT 3.2.0 Abhorrence](shaders/credits.md)