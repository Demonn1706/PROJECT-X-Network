# VeltrixCore — legacy folder note

The active VeltrixCore Gradle project currently lives at the repository root:
- Main class: `src/main/java/ru/veltrix/core/VeltrixCore.java`
- Economy persistence: `src/main/java/ru/veltrix/core/EconomyManager.java`
- Plugin descriptor and config: `src/main/resources/`
- Build files: `build.gradle` and `settings.gradle`

Implemented:
- Spawn save and teleport.
- Persistent YAML-backed player balances.
- Balance lookup, player-to-player payments and staff balance controls.

This folder is retained temporarily to avoid breaking earlier repository links. Do not add a second copy of the plugin source here.
