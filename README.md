# Ceiling Warp Plate

> **Disclaimer:** This is an independent, unofficial addon mod and is **not** affiliated with, endorsed by, or maintained by **BlayTheNinth** or the official **Waystones** mod. Please report any issues with Ceiling or Wall Warp Plates to this project's issue tracker rather than the Waystones author.

A lightweight **Fabric** and **NeoForge** addon mod for [Waystones](https://modrinth.com) (supporting **Minecraft 1.21.1** and **26.3**) that lets you mount Warp Plates upside down on **ceilings** or flush against **walls**, complete with an in-game GUI for custom arrival offsets, facing directions, and momentum preservation.

## Features
- **Ceiling Placement:** Attaches cleanly to the underside of any solid block with a 180°-flipped model, flush hitbox, and safe downward arrival offset.
- **Wall Placement:** Mounts flush on all 4 horizontal wall faces (`North`, `South`, `East`, `West`) with a slightly extended trigger zone designed to work alongside bubble elevators without disturbing water columns.
- **Custom Arrival Settings GUI:** **Sneak + Right-Click** any Ceiling or Wall Warp Plate with an empty hand to customize:
  - **X / Y / Z Arrival Offset** (`-8` to `+8` blocks)
  - **Arrival Facing Direction** (`North`, `South`, `East`, `West`)
  - **Preserve Momentum** (`ON` / `OFF`) for infinite drop loops and launch setups
- **Full Waystones Integration:** Uses Waystones' Attuned Shards, cooldowns, permissions, and warp rules out of the box.

## Crafting
Cycle between all three Warp Plate orientations in any crafting grid (shapeless):

- **Ceiling Warp Plate:** `1x Warp Plate` (`waystones:warp_plate`) → `1x Ceiling Warp Plate` (`ceilingwarpplateblock:ceiling_warp_plate`)
- **Wall Warp Plate:** `1x Ceiling Warp Plate` → `1x Wall Warp Plate` (`ceilingwarpplateblock:wall_warp_plate`)
- **Standard Warp Plate:** `1x Wall Warp Plate` → `1x Warp Plate`

## Supported Versions & Branches
Source code is organized by Minecraft version and mod loader across the following branches:

| Minecraft Version | Mod Loader | Branch |
| :--- | :--- | :--- |
| **26.3** | Fabric | `26.3-fabric` (`main`) |
| **26.3** | NeoForge | `26.3-neoforge` |
| **1.21.1** | Fabric | `1.21.1-fabric` |
| **1.21.1** | NeoForge | `1.21.1-neoforge` |

## Requirements
Make sure you have the matching dependencies installed for your Minecraft version and mod loader:
- **Waystones** (along with its required libraries, **Balm** and **Shogi**)
- **Fabric API** *(required for Fabric builds only)*

## Installation
1. Install **Fabric Loader** or **NeoForge** for your Minecraft version (**1.21.1** or **26.3**).
2. Download **Waystones** (plus its required libraries), **Fabric API** (if using Fabric), and the matching **Ceiling Warp Plate** `.jar`.
3. Drop all `.jar` files into your `.minecraft/mods` folder.

## Building from Source
Check out the branch for your target Minecraft version and loader, then run:
```bash
./gradlew build
```
The compiled mod `.jar` will be generated in `build/libs/`.
