# yggraKits

![Workflow](https://img.shields.io/github/actions/workflow/status/TavstalDev/yggraKits/release.yml?branch=stable&label=build&style=plastic-square)
![CodeFactor](https://www.codefactor.io/repository/github/TavstalDev/yggraKits/badge)
![Release](https://img.shields.io/github/v/release/TavstalDev/yggraKits?style=plastic-square)
![Downloads](https://img.shields.io/github/downloads/TavstalDev/yggraKits/total?style=plastic-square)
![Issues](https://img.shields.io/github/issues/TavstalDev/yggraKits?style=plastic-square)
![Code Size](https://img.shields.io/github/languages/code-size/TavstalDev/yggraKits)
![License](https://img.shields.io/github/license/TavstalDev/yggraKits)

yggraKits is a free and open-source Minecraft kit plugin for creating, managing, and distributing player kits.

## Features

- Create, edit, delete, and list kits in-game
- Kit GUI for browsing and claiming kits (`/kit gui`)
- Kit preview GUI (right-click a kit in the GUI)
- Per-kit settings: enabled state, price, cooldown, permission, one-time use, icon, and contents
- First-join kit support
- Economy support via Vault or PlayerPoints
- Database backends: SQLite, MySQL/MariaDB, and PostgreSQL
- Optional Redis cache support
- Configurable localization (default: `eng`)

## Requirements

- A compatible Bukkit/Spigot/Paper server (1.8+)
- [NBTAPI](https://www.spigotmc.org/resources/nbt-api.7939/) (required)
- An economy provider (optional, required for paid kits):
  - Vault + a Vault-compatible economy plugin, or
  - PlayerPoints

## Installation

1. Download the latest release from the [releases page](https://github.com/TavstalDev/yggraKits/releases/latest).
2. Place the downloaded `.jar` file into your server's `plugins` directory.
3. Make sure `NBTAPI` is installed.
4. (Optional) Install Vault/PlayerPoints if you want paid kits.
5. Restart the server to generate configuration and localization files.

## Configuration

Configuration files are generated in the plugin data folder (`plugins/YggraKits`).

- `config.yml` contains general, storage, and kit default settings.
- `lang/` contains localization files (for example `eng.yml`).

### Storage

The plugin supports:

- `sqlite` (default)
- `mysql` / `mariadb`
- `postgres` / `postgresql`

Redis caching can also be enabled in `config.yml`.

## Commands

Main command: `/kit` (aliases: `/ykit`, `/yggrakit`)

- `/kit help` - Shows command help
- `/kit version` - Shows plugin version
- `/kit reload` - Reloads plugin configuration and localizations
- `/kit list <page>` - Lists kits
- `/kit info <kit_name>` - Shows information about a kit
- `/kit <kit_name>` - Claims a kit
- `/kit gui` - Opens the kit GUI
- `/kit give <kit_name> <player>` - Gives a kit to a player
- `/kit create <kit_name> <icon_material> <cooldown> <price> <permission> <is_permission_required> <one_time>` - Creates a kit from your inventory contents
- `/kit delete <kit_name>` - Deletes a kit
- `/kit edit <kit_name>` - Updates a kit's contents from your inventory
- `/kit setname <kit_name> <new_name>` - Renames a kit
- `/kit seticon <kit_name> <item>` - Sets a kit icon
- `/kit setenabled <kit_name> <true|false>` - Enables or disables a kit
- `/kit setprice <kit_name> <price>` - Sets a kit price
- `/kit setcooldown <kit_name> <cooldown>` - Sets a kit cooldown (seconds)
- `/kit setpermission <kit_name> <permission> <is_permission_required>` - Sets kit permission settings
- `/kit setonetime <kit_name> <true|false>` - Sets whether a kit can only be claimed once

List command: `/kits` (aliases: `/ykits`, `/yggrakits`)

- `/kits` - Lists available kits in chat

## Permissions

- `yggrakits.commands.kit` - Access to `/kit`
- `yggrakits.commands.kits` - Access to `/kits`
- `yggrakits.commands.kit.help` - Use `/kit help`
- `yggrakits.commands.kit.version` - Use `/kit version`
- `yggrakits.commands.kit.reload` - Reload the plugin
- `yggrakits.commands.kit.list` - List kits
- `yggrakits.commands.kit.info` - View kit info
- `yggrakits.commands.kit.get` - Claim a kit
- `yggrakits.commands.kit.gui` - Open the kit GUI
- `yggrakits.commands.kit.give` - Give a kit to another player
- `yggrakits.commands.kit.create` - Create kits
- `yggrakits.commands.kit.delete` - Delete kits
- `yggrakits.commands.kit.edit` - Edit kit contents
- `yggrakits.commands.kit.setname` - Rename kits
- `yggrakits.commands.kit.seticon` - Change kit icons
- `yggrakits.commands.kit.setenabled` - Enable/disable kits
- `yggrakits.commands.kit.setprice` - Set kit prices
- `yggrakits.commands.kit.setcooldown` - Set kit cooldowns
- `yggrakits.commands.kit.setpermission` - Set kit permissions
- `yggrakits.commands.kit.setonetime` - Set one-time kit usage

Permission bundles (as defined in `plugin.yml`):

- `yggrakits.player` - Player-focused kit permissions
- `yggrakits.admin` - Administrative kit management permissions
- `yggrakits.*` - All yggraKits permissions

## Localization

yggraKits supports localization through YAML files in `plugins/YggraKits/lang/`.

- Set the default locale in `config.yml` (`general.locale`)
- Optionally use player locale (`general.use-player-locale`)

## Screenshots

![Preview](docs/images/img0.png)
![Preview](docs/images/img1.png)
![Preview](docs/images/img2.png)

## Development

1. Fork the repository.
2. Create a feature/bugfix branch.
3. Make and test your changes.
4. Open a pull request.

## License

This project is licensed under the GNU GPL license. See [LICENSE](LICENSE) for details.
