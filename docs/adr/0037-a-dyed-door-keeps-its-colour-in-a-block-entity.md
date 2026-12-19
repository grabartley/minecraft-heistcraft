# ADR 0037: A dyed door keeps its colour in a block entity

- **Status:** Accepted
- **Date:** 2026-10-01
- **Amended by [ADR 0043](0043-a-parting-door-is-cut-at-the-sides-of-its-doorway.md):** the curtain keeps its colour in the same entities, tinted rather than drawn from a model per colour.
- **Amended by [ADR 0085](0085-a-door-leaf-is-composed-whole-from-a-recipe.md):** the stained glass door is composed from a recipe. Its leaf index lists a set of pieces for each colour, and the leaf renderer draws the whole leaf in the dye its controller cell holds. The other cells still keep their dye for drops and pick block. The model loading plugin and its per-pose colour models described below are gone. The colour no longer goes through Fabric render data, and the curtain never used it either, since its renderer tints each cell from the block entity. So no dyed door depends on the Fabric renderer API any more.

## Context

[Issue #125](https://github.com/grabartley/minecraft-heistcraft/issues/125) adds the stained glass door, the first dyed door. STYLE-12 to STYLE-14 say the colour is one of sixteen dyes or none, it travels from the item to the placed door and back, and every part of a large door shows it. The issue also says each colour draws the vanilla stained glass texture by reference, so a resource pack's glass applies.

The obvious place for the colour is a block state property. Every other per-cell fact in this mod lives there: segment, column, hinge, open. Vanilla has no texture tint that turns clear glass into red stained glass, so the colour has to pick a different model, and a state property is the standard way to pick a model.

That was built first and measured. A door style already has 768 block states: vanilla's door properties give 64, and segment and column multiply that by 12. Seventeen colours multiply it again to 13,056. A heap probe in a unit test put the cost at about 1.3 MB for a plain door style and 36 MB for the dyed one, on every client and every server. The unit test JVM ran out of memory at its 512 MB default the moment the dyed style was registered a few times. The curtain is the next dyed door and would add another 36 MB.

## Decision

**A dyed door's block states carry no colour. Each cell has a small block entity that holds its dye, and the client picks the model for that dye at render time.**

- `DyedDoorBlock` keeps the plain door's 768 states and provides `DyedDoorBlockEntity` for every cell. The entity saves the dye by name, sends it to clients with the chunk and on change, and hands it to the renderer as Fabric render data.
- Placing a dyed door paints every cell with the item's `BASE_COLOR` component, through a new `applyItem` hook that the door item calls once the structure is placed. Breaking it reads the colour back onto the dropped item, and picking the block does the same.
- Opening and closing moves cells to new positions, which creates fresh block entities there. The hinge column never moves, so its cells keep their entities. After every arrangement, `onCellsArranged` repaints the whole door from the origin cell, which is on the hinge column.
- On the client, `DyedDoorModels` is a model loading plugin. The blockstate file names the undyed model for each pose, as any door does. The plugin loads the sixteen coloured versions of every pose, bakes each with the variant's own rotation, and wraps them in `DyedDoorBakedModel`, which asks the render data for the dye and draws that colour's model.
- Dyeing is a special crafting recipe, `heistcraft:door_dyeing`, that takes exactly one dyed door item and one dye and returns one door with the new colour. Any door item that is a `DyedDoorItem` qualifies, so the curtain needs no second recipe.
- The item sprite is a frame layer and a greyscale glass layer, and the glass layer is tinted with the dye colour. That keeps the item to two textures instead of seventeen.

## Consequences

A dyed style costs the same memory as any other style. The curtain can reuse the block, the entity, the recipe, and the model plugin, and only needs its own models.

The drawbacks accepted:

- **Every cell of a dyed door is a block entity.** A 5 by 5 door is 25 of them. They never tick, and they only exist while the door does.
- **The colour is not in the block state, so anything that reads only block states cannot see it.** A structure block or a mod that copies states copies an undyed door. The colour lives in the entity's data, the same way a banner's patterns do.
- **Breaking particles are always clear glass.** A baked model's particle sprite is chosen without render data in this Fabric version, so a red door breaks with clear glass particles.
- **The client depends on the Fabric renderer API.** A renderer mod that does not implement `FabricBakedModel` would draw every dyed door undyed. Indigo, Fabric's own renderer, implements it.
