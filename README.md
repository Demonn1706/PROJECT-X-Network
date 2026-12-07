# PROJECT X Network

Minecraft Java Survival network inspired by the quality-of-life systems of large survival servers.

## First release

- One Paper/Purpur Survival server.
- Initial target: 20–30 players.
- Planned systems: economy, clans, land claims, PvP, auction house, quests, crates, ranks, anti-cheat, spawn and resource pack.
- Add a lobby/proxy and extra modes only when the player base requires them.

## Repository layout

- `server/` — server properties and deployment templates.
- `plugins/ProjectXCore/` — custom PROJECT X plugin source.
- `plugins/configs/` — third-party plugin configuration templates.
- `maps/` — spawn, arenas and build documentation.
- `resourcepack/` — resource-pack source and assets.
- `docs/` — setup, operations and player documentation.
- `.github/workflows/` — build and validation workflows.

## Development principles

1. Keep the first deployment simple and maintainable.
2. Prefer documented, actively maintained plugins.
3. Never commit passwords, API keys, bot tokens or other secrets.
4. Test every configuration change before production deployment.

## Status

Repository initialized. Hosting provider, exact Minecraft version and plugin stack must be confirmed before deployment.
