# ADR 0092: Guns are shared library data, made in batches at the bench

- **Status:** Superseded in its bench tabs and recipe shapes by [ADR 0104](0104-the-gunsmiths-bench-is-one-shapeless-grid.md)
- **Date:** 2026-12-18

## Context

The Gunsmith's Bench ([issue #289](https://github.com/grabartley/minecraft-heistcraft/issues/289)) is the first part of section 5.9 to ship. It makes the parts, guns, speedloader and ammo, and it gives the Modify tab its slots. Guns are shared with Nightborn, so how a gun is stored and fired cannot belong to this mod alone. The Load table in the PRD also mixes two kinds of recipe. Some make a fixed batch, such as 12 pistol rounds. Others convert "as many as went in, up to 24".

## Decision

**Every gun is a `GunItem` from the shared guns library.** Each gun's stats, feed, ammo, capacity and mod slots are a JSON file the library reads. HeistCraft uses only the library's public API: Modify fits and removes mods through `FittedMods`, and `GunInfo` tells the bench which mod slots a gun has. HeistCraft owns only the bench, its recipes and its items. A gun holds its own rounds, up to its library capacity plus one in the chamber, so there are no magazine items.

**Bench recipes are one `heistcraft:gunsmithing` type with two shapes.** An assemble recipe is shapeless and needs every slot to match exactly one part, so one grid can match several recipes, and the screen lists them all as a stonecutter does. A load recipe names its casing, powder, bullet and modifier slots, each with a count. It either makes a fixed batch, or with `converts` it turns as many bullet-slot rounds as are present into the result, up to the result count.

**Armour-piercing rounds and breaching shells are fixed batches.** The PRD gives a plain count for them, 12 and 4, not "as many as went in". They take 12 rifle rounds or 4 shells.

**A taken result that does not fit the inventory drops at the player's feet**, as vanilla crafting does, so a shift-click never loses a batch.

**A recipe whose ingredient matches no item is hidden from EMI and JEI.** Silver rounds need `c:nuggets/silver`, and with no mod supplying silver that tag is empty. The recipes still load, so they work as soon as a silver mod is added.

## Consequences

- Nightborn and HeistCraft read guns the same way, and a fix to firing or reloading in the library reaches both.
- `CountedIngredient` is the same record as Volley's `FletchingIngredient`, and both refuse a count outside 1 to 64. It stays in HeistCraft in this change. Moving it means a shared runtime module for it, a library release and moving Volley's recipes onto it, which is work in two other repos. Because the two match, that move is a straight swap.
- No shipped Assemble grid matches two recipes yet. The tranquilliser pistol and the bench-made mods that share inputs come with later issues, so the picker is proven by its unit tests and a gametest that it lists the one match and refuses any other pick.
- Guns fire and aim through the shared library. Ammo effects, the mods themselves, the suppressor rebuild and the reload key are not built here. The info pages say only what works today.
- The parts sold by the fence and dropped by vaults have item ids now, but they reach players only once the fence and loot tables add them.
- The bench model and the screen textures are placeholders until the art issues land. Guns, parts and ammo are 3D models, as [ADR 0094](0094-wielded-items-are-3d-models-of-vanilla-textures-and-arms-tiles.md) records.
