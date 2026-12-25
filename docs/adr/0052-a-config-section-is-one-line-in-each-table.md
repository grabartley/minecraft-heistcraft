# ADR 0052: A config section is one line in each table

- **Status:** Superseded by [ADR 0123](0123-settings-are-declared-once-on-the-shared-config-module.md)
- **Date:** 2026-10-31

## Context

`SyncServerConfigPayload` wrote the whole config with one `PacketCodec.tuple`, and a tuple takes at most six fields. Advancements and loot filled it. The PRD still asks for switches, alarms, gate levers, a locksmith, camouflage, hatches, built-in locks, and vaults.

Nesting tuples would get past the limit, but every new section would have to pick a group and the groups would mean nothing. The same pressure was building in three other places:

- `ConfigSerializer` listed each section four times, and was heading for the 700 line limit.
- Each `with` method on `HeistCraftConfig` named every section, so a new section edited every one of them, and every test that built a config by position.
- Each section needed its own command class, even when all it did was list its options.

## Decision

**The wire format is a list of sections.** `ConfigWireSection` holds a section's codec, how to read it from a config, and how to put it back. Encoding writes each one in turn. Decoding starts from `HeistCraftConfig.DEFAULT` and applies each one. There is no limit on the number of sections, and the list order is the wire order.

**The file format is a list of sections too.** `ConfigJsonSection` does the same for JSON, and `ConfigSerializer` only walks the list. Each section's mapping is a constant in `ConfigJsonSections`, or in a class of its own if a section is big. A section still reads all its values at once, because a record like `MultiBlockConfig` reconciles its fields together in its constructor. Reading them one at a time would change the result.

**`HeistCraftConfig` stays a record, and its `with` methods go through one private `Edit`.** Everything outside the record, tests included, builds a config from `HeistCraftConfig.DEFAULT` with `with` methods. Nothing else calls the constructor, so a new section changes nothing that already exists.

**A section with nothing special needs no command class.** `OptionSectionCommands` builds the command branch from the section. Its status line is the translation `heistcraft.command.status.<section>`, given each option's value in option order. A section whose status needs more than that keeps its own class.

## Consequences

Adding a section means:

1. A settings record, and its field, default, and `with` method in `HeistCraftConfig`.
2. An options class, with one line in `ServerConfigOptions`.
3. One line in `ConfigSerializer` and a mapping in `ConfigJsonSections`.
4. One line in `SyncServerConfigPayload` and a codec for the record.
5. One line in `HeistCraftCommands`, and the status text, labels, and tooltips in the language file.

A saved config with no such section reads as that section's defaults, with no version number or migration.

A client and server on different versions read the wire differently. The mod already requires them to match.

Accepted drawback: forgetting the line in the wire list or the JSON list is not a compile error. The section would silently stay at its defaults on clients, or would not be saved. Each list has a parameterized round trip test, and a new section adds a case to it.

Accepted drawback: `Edit` is a mutable class inside an immutable record. It never leaves the record.
