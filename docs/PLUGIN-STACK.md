# VELTRIX plugin stack

The first server targets Paper 26.3 / Java 25 with 4 GB RAM and 20–30 player capacity. Keep the stack small; do not install overlapping plugins.

| Category | Selection | Status |
|---|---|---|
| Core systems | VeltrixCore (this repository) | Built in CI; requires live-server test |
| Permissions | LuckPerms (free, open source) | Selected; install/configure on host |
| Anti-cheat | GrimAC (free, open source) | Selected; install and tune on host |
| Backups | QuickSave (free) or host-provided backups | Select one; configure off-host copy and test restore |
| Economy, claims, clans, auction, quests, moderation | VeltrixCore | Implemented; requires staging/live test |

## Official project pages

- LuckPerms: https://modrinth.com/plugin/luckperms
- GrimAC: https://modrinth.com/plugin/grimac
- QuickSave: https://modrinth.com/plugin/quick-save

The projects list Paper 26.3 compatibility. Always download the Paper/Bukkit artifact from the official project page, not an unofficial mirror. Pin the exact JAR version after the first successful server test.

## Setup

Follow [LUCKPERMS-SETUP.md](LUCKPERMS-SETUP.md) for staff groups, permissions, anti-cheat and backup guidance.

## Rules for choosing

1. Confirm Paper 26.3 and Java 25 compatibility for the exact downloaded build.
2. Prefer actively maintained projects with public documentation and a clear license.
3. Check dependencies and configuration before installing.
4. Test interactions between permissions, claims, clans, auction, anti-cheat and moderation.
5. Keep a copy of every installed JAR and config version in the server backup.
6. Do not enable automatic punishments until false positives have been reviewed.
