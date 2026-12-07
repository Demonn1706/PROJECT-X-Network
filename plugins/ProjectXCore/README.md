# VeltrixCore

The custom core plugin for the VELTRIX Survival server.

## Current commands

| Command | Permission | Description |
|---|---|---|
| `/veltrix` | none | Show core version |
| `/veltrix reload` | `veltrix.admin` | Reload plugin configuration |
| `/setspawn` | `veltrix.admin` | Save the current location as spawn |
| `/spawn` | `veltrix.spawn` | Teleport to the saved spawn |

## Build

Requires JDK 25 and Gradle 9.2.1 or compatible.

```bash
gradle clean build
```

The plugin JAR is created in `build/libs/`.

## Notes

The spawn point is not preconfigured. An operator must join the server and run `/setspawn`. Economy, claims, clans, auction and quests are planned modules and are not represented as implemented yet.
