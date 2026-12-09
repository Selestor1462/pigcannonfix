# Pig Cannon Fix

A lightweight server-side Fabric mod that restores lazy-chunk pig cannons on Minecraft 26.4.

## Overview

Boats and rideable minecarts can pick up pigs across the border of a non-entity-ticking (lazy) chunk. Pigs displaced from their seats can accumulate boat pushes and TNT knockback while still linked to a vehicle in a lazy chunk.

The server sends linked pigs’ positions when players start tracking them and as they move. A displaced pig that is the vehicle’s only passenger appears at its actual position without a chunk reload.

## Requirements

- Minecraft **26.4**
- Fabric Loader **>=0.20.1**
- Java **25**

## Installation

1. Install [Fabric Loader](https://fabricmc.net/use/) for Minecraft 26.4.
2. Place the 26.4 mod JAR in the server's `mods` folder. For singleplayer, use the instance's `mods` folder.

## Building from Source

From a checkout of the repository:

```bash
./gradlew clean build    # On macOS/Linux
.\gradlew clean build    # On Windows
```

The mod JAR is written to `build/libs/`.
