# ADR 0065: Vault rarity is read by the placement as chunks generate

- **Status:** Accepted, amended by [ADR 0123](0123-settings-are-declared-once-on-the-shared-config-module.md), whose shared config module loads the config before the server starts
- **Date:** 2026-11-01

## Context

[Issue #176](https://github.com/grabartley/minecraft-heistcraft/issues/176) asks for `vaultRarity` and a rarity per structure to scale spacing and separation, per world, with no restart. Vanilla reads a `structure_set` once, when data loads, so a plain `random_spread` placement is fixed at the numbers in its file. Vaults must also stay data driven: a data pack can move, replace or remove any of them.

The config is per world, so the question is also when it can be read. `ServerConfigSync` installs it on `SERVER_STARTING`. Fabric fires that event just before `MinecraftServer.setupServer()`, and spawn chunks generate inside `setupServer()`, so the config is always in place before the first chunk.

## Decision

**A small custom placement type, `heistcraft:vault`, extends vanilla's random spread.** Its JSON has the same fields as `random_spread` plus `vault`, the name of the structure type. The numbers in the file are the base spacing and separation, at 100%.

**It reads the config each time it is asked.** `getSpacing`, `getSeparation` and `getStartChunk` apply `vaultRarity` and the structure's own rarity through `VaultSpread`. `/locate` and the survey map go through the same three methods, so they always agree with generation.

**The toggle lives in the structure, not the placement.** `VaultStructure` returns no start when `VaultType.generates` is false.

We rejected rewriting the placement in the registry at server start, which would need a mixin into registry loading, and shipping several structure sets, which could not reach the full 25 to 400% range.

## Consequences

For one seed and one config, layout is fixed. Changing rarity moves every future start, and only new chunks can use them, so a vault found before the change stays where it is, but `/locate` no longer reports it if the new grid has no start there.

Vanilla's `StructureLocator` caches "cannot generate here" per chunk until the server restarts. A `/locate` or survey run while vaults are off can stay negative for those chunks after turning vaults on, until a restart. Generation itself is not affected.

A jigsaw generator drops pieces that do not fit and carries on, so a structure near the bottom of the world could lose its vault and still count as a start. A jigsaw also cannot see the terrain, so a pier could point inland and an adit could end in rock. `VaultStructure` therefore lays out its pieces early, tries up to eight layouts from the structure's own random, and refuses a start with fewer ward pieces than its `wards` field or with an `openings` entry that finds the wrong block. This costs a little time in `/locate`, so the biome is checked first. It also thins the structures that use it: across 8 seeds and 800 grid regions each, about 6% of Customs House attempts and about 2% of Mint regions gave a start, so a Mint is rarer than its spacing alone suggests.

The Deep Reserve starts at the surface and its gallery sits 100 blocks down, which only reaches the deep dark's level on low ground. Natural deep dark sits under mountains, and a 100 block shaft from a mountain top does not reach it. So its biome tag lists ordinary land biomes as well as `deep_dark`, sampled through `biome_offset` at the gallery's depth. The sculk is part of the build, so it does not need a natural deep dark. With `deep_dark` alone, the nearest Reserve on seed 2468 was 45,000 blocks away.

The Black Treasury's biome tag says Nether, which cannot tell a lava sea from solid rock, so its `footing` field checks for lava at sea level under its corners. About one region in eight passes.

The test server turns generation of structures off, so gametests cannot prove natural generation. They prove placement, toggles, spread, pieces and adoption. Natural generation and `/locate` were checked by hand on a dedicated server.
