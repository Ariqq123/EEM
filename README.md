# EEM – Enchant & Effect Manager

> A lightweight, powerful Paper Minecraft plugin that lets server administrators set **maximum enchantment levels** and **disable specific potion effects** — compatible with Minecraft 1.18 through the latest version.

[![GitHub Release](https://img.shields.io/github/v/release/Ariqq123/EEM?style=for-the-badge&logo=github&color=4A90D9&label=Download)](https://github.com/Ariqq123/EEM/releases/latest)
[![License: MIT](https://img.shields.io/badge/License-MIT-brightgreen?style=for-the-badge)](LICENSE)
[![Java 17+](https://img.shields.io/badge/Java-17%2B-orange?style=for-the-badge&logo=openjdk)](https://adoptium.net/)
[![Minecraft 1.18+](https://img.shields.io/badge/Minecraft-1.18%2B-62B47A?style=for-the-badge&logo=minecraft)](https://papermc.io/)
[![Paper API](https://img.shields.io/badge/API-Paper-004C97?style=for-the-badge)](https://papermc.io/)

---

## Features

- 🔒 **Cap Enchantment Levels** — Set a maximum allowed level for any enchantment (e.g. limit Sharpness to III)
- 🚫 **Disable Enchantments** — Set a limit of `0` to completely block an enchantment from being obtained
- ⚗️ **Block Potion Effects** — Prevent specific potion effects from being applied to any entity
- 🔁 **Cross-Version Support** — Works on Paper/Spigot 1.18 through 1.21+
- ⚡ **Live Reload** — Reload configuration without restarting the server using `/eem reload`
- 🪄 **Anvil & Enchanting Table** — Restrictions apply to both Enchanting Tables and Anvils (including Enchanted Books)

---

## Installation

1. Download the latest `EEM-x.x.x.jar` from [Releases](../../releases).
2. Place it in your server's `plugins/` directory.
3. Start or restart the server.
4. Edit `plugins/EEM/config.yml` to configure your enchantment limits and disabled effects.
5. Run `/eem reload` to apply changes without a restart.

---

## Configuration

```yaml
# EEM (Enchant & Effect Manager) Configuration
# Author: azreyzaako

# Map of enchantment limits. Use their namespaced IDs.
# Setting the value to 0 completely disables the enchantment.
enchantment-limits:
  "minecraft:mending": 0          # Fully disabled
  "minecraft:sharpness": 3        # Max level III
  "minecraft:protection": 2       # Max level II

# List of disabled potion effects. Use their namespaced IDs.
disabled-effects:
  - "minecraft:invisibility"
  - "minecraft:strength"
```

> [!TIP]
> All standard Minecraft enchantment and potion effect IDs are supported.
> You can find a full list of IDs in the [Minecraft Wiki – Enchantments](https://minecraft.wiki/w/Enchanting) and [Status Effects](https://minecraft.wiki/w/Effect).

---

## Commands & Permissions

| Command        | Description                                     | Permission      |
|----------------|-------------------------------------------------|-----------------|
| `/eem reload`  | Reloads the plugin configuration in-place.      | `eem.admin`     |

**Default permission**: `eem.admin` is granted to server operators (`op`) by default.

---

## How It Works

### Enchanting Tables
When a player enchants an item, EEM intercepts the enchantments before they are applied. If an enchantment rolls higher than your configured limit, it is silently **clamped** to that level. If the limit is `0`, the enchantment is removed entirely.

### Anvils
When a player combines items or books in an anvil, EEM checks the resulting item's enchantments. Over-limit enchantments are clamped down, and level-`0` enchantments are stripped — even from Enchanted Books.

### Potion Effects
EEM hooks into the `EntityPotionEffectEvent` to block any disabled potion effect from being added or changed on any entity, regardless of source (potions, beacons, commands, etc.).

---

## Compatibility

| Platform  | Minimum Version |
|-----------|-----------------|
| Paper     | 1.18.1+         |
| Spigot    | 1.18.1+         |
| Java      | 17+             |

---

## Building from Source

```bash
git clone https://github.com/Ariqq123/EEM.git
cd EEM
mvn clean package
```

The compiled `.jar` will be in `target/eem-1.0.0.jar`.

---

## License

This project is licensed under the [MIT License](LICENSE).

---

## Author

Made with ❤️ by [azreyzaako](https://github.com/Ariqq123)
