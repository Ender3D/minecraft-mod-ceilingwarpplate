# Ceiling Warp Plate (NeoForge)

> **Disclaimer:** This is an independent, unofficial addon mod and is **not** affiliated with, endorsed by, or maintained by **BlayTheNinth** or the official **Waystones** mod. Please report any issues with Ceiling Warp Plates to this project's issue tracker rather than the Waystones author.

A lightweight NeoForge addon mod for [Waystones](https://modrinth.com) that introduces a **Ceiling Warp Plate**—allowing you to mount Warp Plates upside down on ceilings for hidden entrances, vertical bases, and infinite drop loops.

## Features
- **Ceiling Placement:** Attaches cleanly to the underside of any solid block (`Direction.UP` support).
- **Upside-Down Model & Hitbox:** Flips the Warp Plate model 180° and aligns its hitbox and trigger zone flush with the ceiling.
- **Safe Arrival Offset:** Automatically shifts teleport arrival coordinates downward so players and entities don't suffocate in the ceiling block above.
- **Full Waystones Integration:** Uses Waystones' Attuned Shards, cooldowns, permissions, and warp rules out of the box.

## Crafting
Convert between a standard **Warp Plate** and a **Ceiling Warp Plate** using any crafting grid (shapeless):

- **Ceiling Warp Plate:** `1x Warp Plate` (`waystones:warp_plate`) → `1x Ceiling Warp Plate` (`ceilingwarpplateblock:ceiling_warp_plate`)
- **Standard Warp Plate:** `1x Ceiling Warp Plate` → `1x Warp Plate`

## Requirements
- **Minecraft:** 26.3 / 1.21.1 *(check branch/release tag for your version)*
- **Mod Loader:** NeoForge
- **Dependencies:**
  - [Waystones](https://modrinth.com) (along with Balm & Shogi)

## Installation
1. Install **NeoForge** for your matching Minecraft version.
2. Download **Waystones** (plus its required libraries) and **Ceiling Warp Plate** for NeoForge.
3. Drop all `.jar` files into your `.minecraft/mods` folder.

## Building from Source
```bash
./gradlew build
```
The compiled mod `.jar` will be generated in `build/libs/`.
