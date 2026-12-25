# ADR 0123: Settings are declared once on the shared config module

- **Status:** Accepted
- **Date:** 2026-12-25

## Context

[ADR 0019](0019-the-command-tree-is-composed-of-per-feature-sections.md), [ADR 0030](0030-options-are-typed-sections-and-an-edit-is-settled.md) and [ADR 0052](0052-a-config-section-is-one-line-in-each-table.md) built a settings system inside this mod: a file format, a command tree, a sync packet and a screen. Each new section needed a line in several lists. A missed line was not a compile error, and ADR 0052 accepted that. It happened: the `vaults` section was left out of the sync list, so players never received any vault setting and the screen showed them the defaults ([issue #458](https://github.com/grabartley/minecraft-heistcraft/issues/458)).

None of that code is about heists. The shared library's `config` module does the same job for every one of our mods, from one declaration of each setting ([issue #342](https://github.com/grabartley/minecraft-heistcraft/issues/342)).

## Decision

**Each setting is one `Setting` constant on the record that uses it.** It holds the key, default, bounds, unit and any rule over several settings. The record also declares its `ConfigSection`, and `HeistCraftConfig.SPEC` lists the sections. The module makes the file, the commands, the sync and the screen from that spec, so a setting cannot reach one of them and miss another.

**Game code still reads records.** `WorldConfig.current()` on the server and `SyncedConfig.current()` on the client turn the module's values into a `HeistCraftConfig`. `ConfigSource` builds it once for each set of values, so a read in a hot path costs one comparison. A plain record is also easy to build in a unit test.

**A rule over several settings is declared once, with its repair.** The rule refuses an edit, with a reason. The repair fixes a hand-edited file that breaks it, as [ADR 0012](0012-door-size-bounds-are-always-enforced.md) says: the module applies it on load, logs both values and saves the file. The records hold the values as they come and change nothing, so the file, the screen, `status` and the game always agree.

**File names, keys and command paths are fixed names.** Where a section's name in the file differs from its name in the commands, such as `multiBlock` and `size`, `jsonKey` says so. `UnversionedSettings` reads a file that has no schema version, where the crew shares are a list and the settings hint is stored the other way round.

**The screen shows the player's settings from the shared modules too.** Aiming, camera shake, awareness markers and the gore level each belong to the module that uses them. The screen passes those specs along, so a player finds everything in one place and two of our mods never disagree about a value.

## Consequences

- Adding a setting means one constant, one field on its record and its text in the language files. A unit test fails if any text is missing.
- The server still owns the values and clients still mirror them, as [ADR 0010](0010-the-server-owns-config-clients-mirror-it.md) decided. The module is the one service that reads, writes and announces them. It loads the file when a world's save is opened, before the server starts.
- The owner of a singleplayer world can edit on the screen with cheats off, as they can change the difficulty. Commands always need permission level 2.

Accepted drawback: how the screen and the commands look and behave is decided in the library. Changing them for this mod means changing them for every mod.

Accepted drawback: a record field and its `Setting` are still joined by hand in the record's `from` method. Reading the wrong setting of the same type would compile, so a unit test loads a file in which every value differs from its default and checks each field.
