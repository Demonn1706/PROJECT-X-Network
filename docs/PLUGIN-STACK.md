# VELTRIX plugin stack — selection plan

The first server should stay lean. Do not install several plugins that solve the same problem.

## Required categories

| Category | Purpose | Selection status |
|---|---|---|
| Permissions | Groups and least-privilege access | To select and test |
| Economy | Currency and balances | To select and test |
| Claims | Protect player builds | To select and test |
| Clans | Player communities | To select and test |
| Auction | Player-to-player trading | To select and test |
| Anti-cheat | Detect unfair play | To select and test |
| Backups | Recover worlds and data | Host + plugin strategy to decide |
| Moderation | Reports, punishments and audit logs | To select and test |

## Rules for choosing

1. Confirm the plugin supports Paper 26.3 and Java 25.
2. Prefer actively maintained projects with public documentation.
3. Check license and redistribution terms.
4. Check dependencies and database requirements.
5. Test interactions between economy, claims, clans and auction plugins.
6. Pin exact versions after a successful staging test.

Do not copy random plugin JAR files into the repository. Store configuration templates and a dependency/version manifest instead.
