# Security policy

## Secrets
Never commit host passwords, SSH keys, API tokens, database credentials, RCON passwords or private webhook URLs. Use the hosting panel's secret storage or GitHub Actions secrets where needed.

## Server configuration
- Keep online authentication enabled.
- Keep RCON disabled unless there is a specific operational need.
- If RCON is ever enabled, use a long unique password and restrict network access.
- Give staff only the permissions they need.
- Keep server software and plugins updated after staging tests.

## Backups
Back up world data, plugin data and configuration. Keep a separate copy outside the game host and periodically test restoration.

## Reporting
Report vulnerabilities privately to the project maintainers. Do not publish exploit instructions or player personal data in public issues.
