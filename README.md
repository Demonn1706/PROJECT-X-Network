# VELTRIX Network

**Your world. Your legacy.**

VELTRIX is a Minecraft Java Survival project focused on a polished, fair and community-driven experience.

## First release

- One Paper Survival server.
- Initial target: 20–30 players.
- Custom core plugin: `VeltrixCore`.
- Implemented core: spawn management and persistent player economy.
- Planned systems: clans, land claims, PvP, auction house, quests, crates and ranks.
- Lobby/proxy and extra modes only when the community grows enough to justify them.

## Repository layout

- `src/` — VeltrixCore Java source.
- `server/` — server properties and deployment templates.
- `plugins/configs/` — third-party plugin configuration templates.
- `docs/` — setup, operations, technical baseline and launch plan.
- `maps/` — spawn, arenas and build documentation.
- `resourcepack/` — resource-pack source and assets.
- `.github/workflows/` — automated build.

## Build VeltrixCore

Requirements: JDK 25 and Gradle 9.2.1 or compatible.

```bash
gradle clean build
```

The JAR is produced in `build/libs/`. GitHub Actions builds the plugin on pushes and pull requests.

## Current commands

- `/veltrix` and `/veltrix reload`
- `/setspawn` and `/spawn`
- `/money` and `/money <player>`
- `/pay <player> <amount>`
- `/eco <give|take|set> <player> <amount>`

## Current status

Spawn and economy modules are implemented in source. The GitHub Actions build completed the plugin compilation and uploaded the VeltrixCore JAR artifact.

Target baseline: Paper 26.3 / Java 25. Hosting and the full plugin stack still need confirmation and integration testing before launch.
