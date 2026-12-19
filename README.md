# Ceiling Warp Plate

A lightweight Fabric addon mod for [Waystones](https://modrinth.com/mod/waystones) that introduces a **Ceiling Warp Plate**—allowing you to mount Warp Plates upside down on ceilings for hidden entrances, vertical bases, and infinite drop loops.

## Features
- **Ceiling Placement:** Attaches cleanly to the underside of any solid block (`Direction.UP` support).
- **Upside-Down Model & Hitbox:** Flips the Warp Plate model 180° and aligns its hitbox and trigger zone flush with the ceiling.
- **Safe Arrival Offset:** Automatically shifts teleport arrival coordinates downward so players and entities don't suffocate in the ceiling block above.
- **Full Waystones Integration:** Uses Waystones' Attuned Shards, cooldowns, permissions, and warp rules out of the box.

## Crafting
Place a standard **Warp Plate** anywhere in a crafting grid (shapeless) to convert it into a **Ceiling Warp Plate**:

- **Input:** `1x Warp Plate` (`waystones:warp_plate`)
- **Output:** `1x Ceiling Warp Plate` (`ceilingwarpplateblock:ceiling_warp_plate`)

## Requirements
- **Minecraft:** 26.3
- **Mod Loader:** Fabric Loader (`>=0.19.5`)
- **Dependencies:**
  - [Fabric API](https://modrinth.com/mod/fabric-api)
  - [Waystones](https://modrinth.com/mod/waystones) (along with Balm & Shogi)

## Installation
1. Install **Fabric Loader** for Minecraft **26.3**.
2. Download **Fabric API**, **Waystones** (plus its required libraries), and **Ceiling Warp Plate**.
3. Drop all `.jar` files into your `.minecraft/mods` folder.

## Building from Source
```bash
./gradlew build
```
The compiled mod `.jar` will be generated in `build/libs/`.
