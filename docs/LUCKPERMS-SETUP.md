# VELTRIX permissions and staff groups

Use LuckPerms (free, open source) with Paper 26.3 / Java 25. Install the Paper/Bukkit build from the official project page: https://modrinth.com/plugin/luckperms

Run these commands in the server console (without the leading slash):

```text
lp creategroup moderator
lp group moderator parent add default
lp group moderator permission set veltrix.moderation.notify true
lp group moderator permission set veltrix.moderation.warn true
lp group moderator permission set veltrix.moderation.freeze true
lp group moderator permission set veltrix.staffchat true

lp creategroup admin
lp group admin parent add moderator
lp group admin permission set veltrix.admin true
lp group admin permission set veltrix.economy.admin true
lp group admin permission set veltrix.economy.view-others true
lp group admin permission set veltrix.claims.admin true
lp group admin permission set veltrix.auction.admin true
lp group admin permission set veltrix.crate.admin true
lp group admin permission set veltrix.rank.admin true
lp group admin permission set veltrix.arena.admin true
```

Assign a player (replace the name):

```text
lp user PLAYER parent set moderator
lp user PLAYER parent set admin
```

The second command is for a full administrator; use only one assignment per player. Keep the default group as the baseline for ordinary players. Do not give operator status just to grant a VELTRIX command.

## VELTRIX rank labels

`/rank set PLAYER vip|mvp|legend` changes the cosmetic tab-list label only. It does not grant LuckPerms permissions. This separation is intentional: a cosmetic rank must not automatically become staff access.

## Moderation commands

- `/report PLAYER reason` — any player can submit a report about an online player.
- `/warn PLAYER reason` — moderator/admin.
- `/freeze PLAYER` and `/unfreeze PLAYER` — moderator/admin; movement lock ends on disconnect.
- `/staffchat message` — moderator/admin.
- `/arena set NAME` and `/arena remove NAME` — admin only.

Moderation actions are recorded in `plugins/VeltrixCore/moderation.yml`. Reports notify online staff who have `veltrix.moderation.notify`.

## Anti-cheat and backups

- GrimAC is a free, open-source anti-cheat with a Paper 26.3 build line: https://modrinth.com/plugin/grimac
- QuickSave is a free backup option that lists Paper 26.3 compatibility: https://modrinth.com/plugin/quick-save

Install third-party JARs only from their official project pages. After installation, test on a staging copy first; keep automatic bans disabled until staff have reviewed false positives. Configure backups to include all worlds, `plugins/VeltrixCore`, `plugins/LuckPerms`, and server configuration. Keep a second copy off the game host and test restoring it.
