# VELTRIX staff quick guide

## First server setup
1. Start Paper once and accept the Minecraft EULA on the host only after reviewing it.
2. Stop the server and apply the reviewed server.properties template.
3. Start the server with the whitelist still enabled.
4. Join as an operator and run `/setspawn` at the prepared spawn location.
5. Test `/spawn` with a normal player account.
6. Assign only the required permissions to each staff group.

## VeltrixCore commands

| Command | Who can use it | Purpose |
|---|---|---|
| `/veltrix` | Everyone | Show core version |
| `/veltrix reload` | Operator / veltrix.admin | Reload config |
| `/setspawn` | Operator / veltrix.admin | Save spawn |
| `/spawn` | Players with veltrix.spawn | Return to spawn |
| `/money` | Everyone | View own balance |
| `/money <player>` | veltrix.economy.view-others | View online player's balance |
| `/pay <player> <amount>` | Everyone | Transfer money to an online player |
| `/eco <give|take|set> <player> <amount>` | veltrix.economy.admin | Manage online player's balance |

New players receive the configured starting balance on first join. Balances are stored in the plugin's `balances.yml` file. Back it up together with the world and other plugin data.

## Recovery
- Stop the server before restoring a world backup.
- Restore plugin data from the same backup point as the world.
- Keep the original backup untouched until the restored server is verified.
