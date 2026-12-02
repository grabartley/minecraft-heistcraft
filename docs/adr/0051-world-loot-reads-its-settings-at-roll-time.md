# ADR 0051: World loot reads its settings when a chest rolls

- **Status:** Accepted
- **Date:** 2026-10-31

## Context

[Issue #161](https://github.com/grabartley/minecraft-heistcraft/issues/161) adds locks, keyrings, and lockpicks to vanilla chests. All four loot settings must take effect on the next chest rolled, with no restart and no `/reload`. Loot tables are built when data loads, so anything fixed at that point would be stale until the next reload.

Other mods add to the same chests, so a table must never be replaced.

## Decision

**Each listed chest table gets one extra pool, added through `LootTableEvents.MODIFY`.** The pool rolls once, so a chest gains at most one item from this mod.

**Two custom loot conditions read the config as the chest rolls.** `world_loot_chance` sits on the pool. It holds the chest's base chance and multiplies it by `worldLootWeight`, and it fails outright when `worldLootEnabled` is off. `world_loot_kind` sits on each item and checks `lockLootEnabled` or `pickLootEnabled`. The keyring counts as a lock.

**A switched-off item leaves an empty entry of the same weight behind it.** Each item is a vanilla `alternatives` entry: the item, or an empty entry of equal weight. Without this, turning locks off would hand their share to lockpicks, and a setting meant to remove one item would make another more common.

Pools are added whatever the table's source, so a data pack that replaces a dungeon chest still gets them.

## Consequences

Settings apply to the next roll. Chests that have already rolled keep what they hold.

A pool's own random draw comes after every pool ahead of it, so a chest's vanilla contents are the same with this mod's loot on or off, for the same seed. `WorldLootGameTest` relies on that.

The chances live in `WorldLootChests`, not in a data file. A pack author can change the overall rate with `worldLootWeight` but cannot tune one chest from a data pack. That is accepted because the option surface covers what operators asked for, and loot tables stay editable for everything else.

A pack that wants a chest free of this mod's items must turn the setting off, because replacing the table does not remove the pool.
