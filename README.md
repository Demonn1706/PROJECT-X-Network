# VELTRIX Network

**Your world. Your legacy.**

VELTRIX is a Minecraft Java Survival project focused on a polished, fair and community-driven experience.

## First release

- One Paper Survival server.
- Initial target: 20–30 players.
- Custom core plugin: `VeltrixCore`.
- Core systems: spawn management, persistent economy, homes, teleport requests, private messages, starter kit, daily rewards, protected claims, clans, item shop, player auction, reward crates, ranks, PvP opt-out, quests, arena warps and moderation tools.
- No paid dependency or subscription is required for these core systems.
- Lobby/proxy and extra modes only when the community grows enough to justify them.

## Repository layout

- `src/` — VeltrixCore Java source.
- `server/` — server properties and deployment templates.
- `docs/` — setup, operations, technical baseline and launch plan.
- `maps/` — spawn, arenas and build documentation.
- `resourcepack/` — resource-pack source and assets.
- `.github/workflows/` — automated build.

## Build VeltrixCore

Requirements: JDK 25 and Gradle 9.2.1 or compatible.

```bash
gradle clean build
```

The JAR is produced in `build/libs/`. GitHub Actions compiles the plugin on pushes and pull requests and publishes the JAR as a workflow artifact.

## Player commands

- `/veltrix` — core information.
- `/spawn`, `/setspawn` — spawn.
- `/money`, `/pay <player> <amount>` — economy.
- `/shop` — item shop.
- `/ah`, `/ah sell <price>`, `/ah buy <id>`, `/ah cancel <id>` — player auction.
- `/crate key`, `/crate open` — keys and reward crates.
- `/rank` — view ranks.
- `/quest` — mining and zombie-hunting quests; `/quest claim <miner|hunter>` pays in-game currency.
- `/arena list`, `/arena <name>` — arena warps; staff use `/arena set|remove <name>`.
- `/pvp [on|off]` — personal PvP preference; player-vs-player damage is cancelled if either participant has PvP disabled.
- `/claim`, `/unclaim`, `/claiminfo`, `/trust`, `/untrust` — land protection.
- `/clan create|invite|accept|leave|kick|info|disband` — clans.
- `/sethome [name]`, `/home [name]`, `/delhome <name>`, `/back` — homes.
- `/tpa <player>`, `/tpaccept`, `/tpdeny`, `/msg`, `/r` — player communication.
- `/kit starter`, `/daily`, `/menu`, `/rules` — starter experience.

## Staff commands and permissions

- `/eco <give|take|set> <player> <amount>` — `veltrix.economy.admin`.
- `/crate give <player> [amount]` — `veltrix.crate.admin`.
- `/rank set <player> <default|vip|mvp|legend>` — `veltrix.rank.admin`.
- `/ah cancel <id>` for any listing — `veltrix.auction.admin`.
- `/report <player> <reason>` — player reports; `/warn`, `/freeze`, `/unfreeze`, `/staffchat` — moderation tools.
- `/veltrix reload`, `/setspawn` — `veltrix.admin`.
- Moderation permissions: `veltrix.moderation.notify`, `.warn`, `.freeze`, and `veltrix.staffchat`; arena setup: `veltrix.arena.admin`.


Ranks are manually assigned by staff; no real-money checkout, payment processor or paid subscription is built into the plugin. Crate keys are granted by staff. Player balances, claims, clans, auction listings, crate keys, ranks, PvP preferences, quest progress, arena points and moderation logs are stored in the plugin data folder.

## Release status

The source is built with Java 25 against Paper API 26.3. CI confirms compilation; a live integration test on the hosted server is still required before public launch. The physical spawn and arena builds, resource pack, dedicated anti-cheat installation/tuning, LuckPerms setup, backup/restore test and 20–30-player performance test remain launch tasks.

Target baseline: Paper 26.3 / Java 25.
