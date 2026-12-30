<div align="center">

# Talismans

**Items that give passive effects from a player's inventory.**

[![Version](https://img.shields.io/github/v/tag/Auxilor/Talismans?sort=semver&style=for-the-badge&label=version&color=2ea44f)](https://ecohub.wiki/resources/talismans)
[![Build](https://img.shields.io/github/actions/workflow/status/Auxilor/Talismans/build.yml?branch=master&style=for-the-badge&label=build)](https://github.com/Auxilor/Talismans/actions/workflows/build.yml)
[![Servers](https://img.shields.io/bstats/servers/9865?style=for-the-badge&color=informational)](https://bstats.org/plugin/bukkit/Talismans/9865)
[![Players](https://img.shields.io/bstats/players/9865?style=for-the-badge&color=informational)](https://bstats.org/plugin/bukkit/Talismans/9865)
[![Discord](https://img.shields.io/discord/452518336627081236?style=for-the-badge&label=discord&color=5865F2)](https://discord.gg/ZcwpSsE)

![Minecraft 1.21+](https://img.shields.io/badge/Minecraft-1.21+-62B47A?style=flat-square)
![Spigot, Paper and Folia](https://img.shields.io/badge/Spigot%20%7C%20Paper%20%7C%20Folia-supported-F7CF0D?style=flat-square)
[![License](https://img.shields.io/badge/license-GPLv3-lightgrey?style=flat-square)](LICENSE.md)

[Buy](#buy) · [Documentation](https://ecohub.wiki/wiki/talismans) · [Features](#features) · [Build](#build) · [Discord](https://ecohub.wiki/discord) · [Donate](https://ecohub.wiki/donate)

</div>

---

## Features

- **Works from storage.** Talismans count in the inventory, ender chest and shulker boxes.
- **Talisman bag.** A bag for each player, with its size set by permission.
- **Any effect.** Each talisman is a config file built on the eco effects system.
- **Levels.** Link talismans as levels, so only the strongest one a player holds is active.
- **Craftable.** Give each talisman its own recipe and texture.

## Buy

| | |
| --- | --- |
| **Talismans** | [EcoHub](https://ecohub.wiki/resources/talismans), [SpigotMC](https://www.spigotmc.org/resources/87377/), [BuiltByBit](https://builtbybit.com/resources/23937/) or [VoxelShop](https://polymart.org/resource/611) |
| **Requires** | [eco](https://ecohub.wiki/resources/eco) 2027.01 or newer |
| **Minecraft** | 1.21 or newer |
| **Server** | Paper (recommended), Spigot or Folia |

Put Talismans and eco in `plugins/` and restart.

> [!IMPORTANT]
> **Coming from a version before 2027.01?** Back up your server and database, then update eco and all of your eco plugins
> together. Old and new versions do not work with each other. The [eco README](https://github.com/Auxilor/eco#download) has the
> details.

## Documentation

The [wiki](https://ecohub.wiki/wiki/talismans) covers everything. Good places to start:

- [How to Make a Talisman](ecohub/talismans/how-to-make-a-custom-talisman.md)
- [Commands and Permissions](ecohub/talismans/commands-and-permissions.md)
- [Plugin Config](ecohub/talismans/plugin-config.md)
- [PlaceholderAPI](ecohub/talismans/placeholderapi.md)

## Build

You need Java 25 or newer to run Gradle.

```bash
git clone https://github.com/Auxilor/Talismans
cd Talismans
./gradlew build
```

### API

`build.gradle.kts`

```kotlin
repositories {
    maven("https://ecohub.wiki/maven/api/")
}

dependencies {
    compileOnly("wiki.ecohub:Talismans:2027.01")
}
```

Questions are welcome in the [Discord](https://ecohub.wiki/discord).

## License

Talismans is licensed under the [GNU GPLv3](LICENSE.md).

---

<div align="center">

### Our hosting partner

<a href="https://bearded.wtf/eco"><img src="https://ecohub.wiki/api/public/media/beardedhost-wide" alt="BeardedHost"></a>

</div>
