# VELTRIX launch checklist

## Before the host is ordered
- [ ] Confirm Java 25 support.
- [ ] Confirm at least 4 GB RAM, SSD storage, DDoS protection and automated backups.
- [ ] Confirm player slots, CPU allocation, region and support response.
- [ ] Check cancellation and refund terms.

## Server setup
- [ ] Install Paper 26.3 stable build.
- [ ] Set online-mode=true and enforce-secure-profile=true.
- [ ] Keep whitelist enabled during setup.
- [ ] Configure server.properties from the example template.
- [ ] Install only reviewed plugins with pinned versions.\n- [ ] Install GrimAC for anti-cheat and LuckPerms for permission groups; test on staging first.\n- [ ] Configure the backup plugin or host backups and verify an off-host copy.
- [ ] Configure permission groups and staff roles using `docs/LUCKPERMS-SETUP.md`.\n- [ ] Set arena locations with `/arena set <name>` after building them.
- [ ] Set spawn using /setspawn.
- [ ] Configure backups and test a restore.
- [ ] Test restart, crash recovery and update procedure.

## Closed beta
- [ ] Test with staff accounts.
- [ ] Test claims, economy, clans, PvP, auction, quests, arenas and moderation together.
- [ ] Test performance with a representative player load.
- [ ] Publish rules, privacy notice and support/appeal process.
- [ ] Resolve critical and high-severity issues.

## Public launch
- [ ] Disable setup-only access.
- [ ] Re-check whitelist policy and connection address.
- [ ] Announce the exact supported client version.
- [ ] Monitor logs, TPS/MSPT, memory and player reports.
