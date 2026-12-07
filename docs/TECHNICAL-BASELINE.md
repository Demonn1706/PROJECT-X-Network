# VELTRIX technical baseline

Last reviewed: 2026-12-07.

## Initial target

- Edition: Minecraft Java.
- Server software: Paper.
- Stable target version: 26.3.
- Runtime and compiler: Java 25.
- Initial topology: one Survival server; no proxy until scaling requires it.
- Custom plugin: VeltrixCore.

Paper's current documentation lists Java 25 for Minecraft 26.1 and newer. Paper API dependency is declared as `26.3.build.+` and should be pinned to a tested build before production release.

## Why Paper first

Paper is the baseline plugin platform. Avoid adding a fork or proxy until load testing or a concrete feature requires it.

## Compatibility gate

Before public launch:
1. Confirm the hosting provider offers Java 25.
2. Build the plugin in CI and inspect the JAR.
3. Test every third-party plugin against Paper 26.3.
4. Test spawn, permissions, restarts and config persistence.
5. Confirm world backups and restore procedure.
6. Re-check Paper's supported-version status before deployment.

## Important

Do not use a 26.4 snapshot or release candidate for the production launch. Use the stable 26.3 line until 26.4 is released and the plugin ecosystem has caught up.
