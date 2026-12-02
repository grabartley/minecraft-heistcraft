# ADR 0040: A style may draw vanilla textures by reference

- **Status:** Accepted
- **Date:** 2026-10-01
- **Extended by [ADR 0063](0063-vanilla-materials-draw-vanilla-textures.md):** drawing a vanilla texture by reference is now the rule for every vanilla material, not an option

## Context

[ADR 0022](0022-a-texture-is-a-png-and-nothing-else.md) kept the completeness half of the texture gate: `DoorStyleResources` named twelve block textures per style, one per segment and column, and failed the build if one was missing.

The bookshelf door ([issue #124](https://github.com/grabartley/minecraft-heistcraft/issues/124)) and the stained glass door ([issue #125](https://github.com/grabartley/minecraft-heistcraft/issues/125)) draw vanilla textures by reference, so a resource pack's bookshelf and glass apply to them (STYLE-15, COMPAT-10). They ship no block textures at all. The Dutch door needs more than twelve, because its split rail moves with the door's height, and the pet door needs extra textures for its flap.

## Decision

**The gate derives the textures a style must ship from the models the style ships.**

- `DoorStyleResources.textures` reads every block model and the item model the style requires, collects each texture they name in this mod's namespace, and adds the item sprite. A texture named in the `minecraft` namespace is vanilla's and is not this mod's to ship.
- The list of required models stays per kind and explicit, so a missing model still fails by name, and a model that names a texture that is missing now fails too.
- Two tests pin the reference rule itself: every bookshelf door model draws only `minecraft:block/bookshelf`, closed as the vanilla bookshelf model itself, and every stained glass model draws exactly the vanilla glass of its colour. Neither style ships a block texture.

## Consequences

The gate follows whatever a style actually draws, so a new kind with a different texture layout needs no change to the gate.

The drawbacks accepted:

- **A texture nobody references is no longer caught.** If a model stops naming a texture, the gate stops asking for it, and the unused PNG stays in the jar. That was never something the gate caught for textures outside the twelve-per-style pattern either.
- **A vanilla texture that does not exist is not caught.** The vanilla assets are not on the test classpath. A typo in a `minecraft:` texture name shows up as the missing texture checkerboard in the game, which scripted QA screenshots catch.
