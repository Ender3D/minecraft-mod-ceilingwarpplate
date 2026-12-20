# Ceiling Warp Plate

> **Disclaimer:** This is an independent, unofficial addon mod and is **not** affiliated with, endorsed by, or maintained by **BlayTheNinth** or the official **Waystones** mod. Please report any issues with Ceiling Warp Plates to this project's issue tracker rather than the Waystones author.

A lightweight **Fabric** and **NeoForge** addon mod for [Waystones](https://modrinth.com) (supporting **Minecraft 1.21.1** and **26.3**) that introduces a **Ceiling Warp Plate**—allowing you to mount Warp Plates upside down on ceilings for hidden entrances, vertical bases, and infinite drop loops.

## Features
- **Ceiling Placement:** Attaches cleanly to the underside of any solid block (`Direction.UP` support).
- **Upside-Down Model & Hitbox:** Flips the Warp Plate model 180° and aligns its hitbox and trigger zone flush with the ceiling.
- **Safe Arrival Offset:** Automatically shifts teleport arrival coordinates downward so players and entities don't suffocate in the ceiling block above.
- **Full Waystones Integration:** Uses Waystones' Attuned Shards, cooldowns, permissions, and warp rules out of the box.

## Crafting
Convert between a standard **Warp Plate** and a **Ceiling Warp Plate** using any crafting grid (shapeless):

- **Ceiling Warp Plate:** `1x Warp Plate` (`waystones:warp_plate`) → `1x Ceiling Warp Plate` (`ceilingwarpplateblock:ceiling_warp_plate`)
- **Standard Warp Plate:** `1x Ceiling Warp Plate` → `1x Warp Plate`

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
