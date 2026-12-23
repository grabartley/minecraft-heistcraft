# ADR 0104: The Gunsmith's Bench is one shapeless grid

- **Status:** Accepted
- **Date:** 2026-12-23
- **Supersedes:** the bench tabs and the recipe shapes in [ADR 0092](0092-guns-are-shared-library-data-made-in-batches-at-the-bench.md)

## Context

[ADR 0092](0092-guns-are-shared-library-data-made-in-batches-at-the-bench.md) gave the bench three tabs, Assemble, Load and Modify, and two shapes of recipe to go with them. The PRD now asks for one 3 by 3 grid (BENCH-1 to BENCH-7), with mods fitted in the inventory and taken off in that grid (MOD-1 and MOD-4). [Issue #364](https://github.com/grabartley/minecraft-heistcraft/issues/364) makes the change.

## Decision

**A bench recipe has one shape.** It lists its `ingredients`, one grid slot each, in any order, as a vanilla shapeless recipe does. The match is made by a vanilla shapeless recipe, so Fabric's custom ingredients, such as one that asks for components, work here too. Two iron nuggets means two slots with a nugget in each. This keeps a shift-click simple, since every batch takes one item from each slot.

**A recipe that works on finished rounds names them under `rounds`.** Without a `count`, as many rounds as are in the grid are converted, up to the result's count. With a `count`, the batch needs exactly that many. Rounds may be split over several slots.

```json
{
"type": "heistcraft:gunsmithing",
"ingredients": [{ "item": "minecraft:flint" }],
"rounds": { "ingredient": { "item": "heistcraft:pistol_round" } },
"result": { "id": "heistcraft:hollow_point_pistol_round", "count": 24 }
}
```

**The list beside the output shows only when there is a choice.** Matches are sorted by recipe id. The first starts picked, and a pick stays while the grid still matches it, so a shift-click keeps making the recipe the player chose. The server owns the pick. The list itself is `ChoiceList` from the shared `menus` module, since Volley's fletching station has the same one. The output slot is `ResultSlot` from that module, for the same reason.

**A gun alone in the grid lists its mods in the same place.** Clicking one takes it off straight away through `FittedMods`, the library's public API. Each mod is picked by its slot on the gun, not its place in the list, so a second click on a slow server cannot take off the wrong one. A gun with mods on it matches no recipe, whatever else is in the grid, so no recipe can use up its mods.

## Consequences

- A data pack written for the old shapes, with `tab`, `mode`, `casing`, `powder`, `bullet`, `modifier` or `converts`, must move to the new one. No release has shipped the old ones.
- Pistol and rifle rounds share the same four items, and so do the pocket pistol and the tranquilliser pistol. Each pair is listed together.
- A worn suppressor needs no code of its own. It is one recipe with the worn suppressor and two iron ingots, which ships with gun wear (AMMO-8) in [issue #291](https://github.com/grabartley/minecraft-heistcraft/issues/291).
- When a mod with a bigger magazine comes off, the library gives the spare rounds back first. In a full inventory the rounds and the mod drop at the player's feet.
