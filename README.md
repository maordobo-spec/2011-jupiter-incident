# 2011 Jupiter Incident

A basic NeoForge mod project for Minecraft **1.21.1**.

## Requirements

- Java 21
- NeoForge 21.1.x

## Development

```bash
./gradlew runClient
```

To launch a dedicated server:

```bash
./gradlew runServer
```

## Blocks

- `space_ship` - right-click to board and start a 20-second countdown. Up to 20 players inside are transported to the `jupiter_incident:space` dimension. Shift-right-click any hull block to leave the ship; right-click again inside to return to the Overworld spawn.
- `spb` - the space-themed surface block used throughout the SPACE dimension.
- `key_husk` - an aggressive Husk variant with a gold key-shaped body, eyes, and a mouth. It can appear occasionally inside an occupied ship; regular Husks there are converted to this variant.
