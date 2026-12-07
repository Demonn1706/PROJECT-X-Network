# VELTRIX Network

**Your world. Your legacy.**

VELTRIX is a Minecraft Java Survival project focused on a polished, fair and community-driven experience.

## First release

- One Paper Survival server.
- Initial target: 20–30 players.
- Custom core plugin: `VeltrixCore`.
- Planned gameplay systems: economy, clans, land claims, PvP, auction house, quests, crates and ranks.
- Lobby/proxy and extra modes only when the community grows enough to justify them.

## Repository layout

- `src/` — VeltrixCore Java source.
- `server/` — server properties and deployment templates.
- `plugins/configs/` — third-party plugin configuration templates.
- `plugins/ProjectXCore/` — legacy documentation path; active plugin source is in the root Gradle project.
- `maps/` — spawn, arenas and build documentation.
- `resourcepack/` — resource-pack source and assets.
- `docs/` — setup, operations, technical baseline and launch plan.
- `.github/workflows/` — automated build.

## Build VeltrixCore

Requirements: JDK 25 and Gradle 9.2.1 or compatible.

```bash
gradle clean build
```

The JAR is produced in `build/libs/`. GitHub Actions also builds the plugin on pushes and pull requests.

## Current status

The repository and first plugin skeleton are in place. The core currently provides `/veltrix`, `/veltrix reload`, `/setspawn` and `/spawn`. Economy, clans, claims, auction and quests are planned, not yet implemented.

Target baseline: Paper 26.3 / Java 25. Hosting and the full plugin stack still need confirmation and integration testing before launch.
