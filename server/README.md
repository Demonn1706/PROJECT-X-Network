# Server deployment

This directory will contain version-controlled deployment templates for the first Survival server.

## Planned files
- `server.properties.example` — safe baseline settings.
- `paper-global.yml.example` and `paper-world-defaults.yml.example` — only after the target Paper version is selected.
- `start.sh.example` — launch template with memory settings supplied by the host.

Do not commit live worlds, player data, logs, credentials or production secrets.

## Deployment checklist
1. Confirm host plan, RAM, storage, backup policy and supported Java version.
2. Select a Minecraft/Paper version compatible with the required plugins.
3. Install plugins from their official project pages.
4. Apply configs and test on a staging instance.
5. Verify backups, permissions, whitelist and restart behavior before opening the server.
