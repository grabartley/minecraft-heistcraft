# ADR 0060: A village shop is always in the pool, and the generator decides

- **Status:** Accepted, amended by [ADR 0123](0123-settings-are-declared-once-on-the-shared-config-module.md), whose shared config module loads the config before the server starts
- **Date:** 2026-10-31

## Context

[Issue #163](https://github.com/grabartley/minecraft-heistcraft/issues/163) adds a locksmith's shop to new villages, at most one per village, without overriding vanilla's pool JSON. Fabric has no structure pool helper in this version.

Two things needed checking against the 1.21.1 source:

- Weights cannot limit a count. `StructurePool` repeats an element by its weight in one flat list, and `StructurePoolGenerator.generatePiece` walks a shuffled copy of that list for every jigsaw. Nothing counts what was placed. A test with the limit removed found two shops in the third plains seed it tried.
- The config is per world, and `ServerConfigSync` loads it in `SERVER_STARTING`. Dynamic registries are built before that, so pools can be changed in the same event. Adding the shop only when the option is on would tie the result to listener order, and would make `/heistcraft locksmith locksmithShopsEnabled` need a restart.

## Decision

**Shops always join the pools at `SERVER_STARTING`, whatever the settings.** `LocksmithShops` appends one element to each of the five `village/<biome>/houses` pools, through `StructurePoolAccessor`. It adds to what is there, so other mods' elements and any datapack changes stay. Registries are rebuilt for each server, so this happens once per server. Pool order against config loading no longer matters.

**The generator asks each time.** `LocksmithShopLimitMixin` filters the list `generatePiece` walks. A shop is left out if `locksmithEnabled` or `locksmithShopsEnabled` is off, or if `children`, the pieces this village has placed so far, already holds one. The settings are read at generation time, as world loot reads its settings at roll time ([ADR 0051](0051-world-loot-reads-its-settings-at-roll-time.md)), so a change applies to the next chunk generated with no restart. `children` is local to one village, so villages generating at once on different threads share nothing.

**A shop is known by its template id.** `SinglePoolElementAccessor` reads the id, so no new element type or codec is needed.

**Weight 4 in a pool of about 80.** A vanilla job building has a weight of 2. The shop can only appear once, so it gets twice that, and a good share of villages get one.

**Each template joins like a vanilla house.** It has a `building_entrance` jigsaw at the door, set the way that biome's houses set theirs, and a `bottom` jigsaw that brings a villager from that biome's pool. Plains and taiga use the mossy processor their houses use. The zombie village pools are left alone.

**Templates are checked with a script, out of the game.** The script is not shipped. It reads a `.nbt` file, resolves each block's vanilla model, and writes a `.bbmodel` to render.

## Consequences

Structure generation goes through one more mixin, on a package-private class, targeted by name. A change to `generatePiece` in a later Minecraft version will fail at start, not silently.

The filter costs a walk of `children` for each jigsaw of each village. Villages are small, and it stops at the first match.

Accepted drawback: chunks already generated keep what they have. Turning shops off does not remove a shop, and turning them on does not add one, as PRD 5.16 says.

Accepted drawback: the shop is always in the pool's weights, so with shops off the filter removes it from the list and vanilla's houses take its share. A village with shops off is not byte for byte what it would be without the mod.
