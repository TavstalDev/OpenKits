# Changelog

All notable changes to this project will be documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.1.0/),
and this project adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

## [1.2.1] - 2026-12-15

### Added
- Restored the Hungarian locale (`hun.yml`).

### Changed
- Added inline configuration comments for all general, kit, storage, connection pool, and Redis settings.
- Updated the English locale branding to **yggraKits** and corrected command usage examples to use `/kit`.
- Bumped the English locale file version to 3.

### Fixed
- Corrected the kit preview config key from `kits.allow-previewing-` to `kits.allow-previewing`.

## [1.2.0] - 2026-12-15

### Added
- Economy service abstraction with Vault and PlayerPoints support.
- NBT accessor implementation backed by NBT-API.
- Kit and cooldown service layer.
- Typed configuration model classes for general, storage, kit, and Redis settings.
- Duration formatting utility (`TimeUtil`).

### Changed
- Renamed/rebranded the project from OpenKits to **yggraKits** and migrated the codebase to the yggraLib framework.
- Migrated commands, listeners, GUIs, tasks, and database handling to yggraLib APIs.
- Reworked the database layer to use yggraLib repositories with SQLite, MySQL/MariaDB, and PostgreSQL support.
- Restructured the English locale file and removed the Hungarian locale.
- Updated build/tooling (Gradle wrapper bump, workflow overhaul, Dependabot configuration).
- Expanded `.gitignore`.

### Documentation
- Updated README to reflect the current project name, commands, permissions, dependencies, and storage options.
- Added/updated Javadocs across plugin classes.

## [1.1.0] - 2025-10-28

### Added
- Player cache and periodic cache cleanup task.
- Plugin usage metrics.

### Changed
- Updated main command to `openkits` with new aliases.
- Refactored command handling and GUI/menu management.
- Improved kit/cooldown database caching and prepared statement handling.
- Bumped plugin version to 1.1.0.

### Fixed
- Improved localization formatting for help and list titles.

## [1.0.0] - 2025-03-14

### Added
- Initial release.
- Kit creation, editing, deletion, and in-game kit claiming.
- Kit GUI and kit preview GUI.
- Kit cooldowns, prices, permissions, one-time use, and first-join kit support.
- Vault economy integration.
- SQLite/MySQL database support and localization.

[1.2.1]: https://github.com/TavstalDev/yggraKits/compare/v1.2.0...v1.2.1
[1.2.0]: https://github.com/TavstalDev/yggraKits/compare/v1.1.0...v1.2.0
[1.1.0]: https://github.com/TavstalDev/yggraKits/compare/v1.0.0...v1.1.0
[1.0.0]: https://github.com/TavstalDev/yggraKits/releases/tag/v1.0.0
