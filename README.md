# Obsidian World

A Fabric 1.21.x Minecraft mod that converts loaded/generated Overworld, Nether, and End blocks into obsidian.

## Features

- Replaces terrain and structure blocks with obsidian.
- Keeps villagers, Iron Golems, crafting tables, spawners, containers, and vanilla block entities functional.
- Protects End portals, gateway blocks, dragon-island center area, and bedrock by default.
- Creates `config/obsidian-world.json` on first launch.

## Build

```bash
./gradlew build
```

## Run

Use the Fabric Minecraft 1.21.1 development environment or place the generated jar into a Fabric 1.21.1 instance.

## Configuration

```json
{
  "replaceOverworld": true,
  "replaceNether": true,
  "replaceEnd": true,
  "replaceExistingChunks": false,
  "protectEndPortal": true,
  "protectEndCrystals": true,
  "protectDragonIsland": true
}
```
