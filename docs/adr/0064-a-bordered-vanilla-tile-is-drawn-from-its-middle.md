# ADR 0064: A bordered vanilla tile is drawn from its middle

- **Status:** Accepted
- **Date:** 2026-10-31
- **Superseded by [ADR 0085](0085-a-door-leaf-is-composed-whole-from-a-recipe.md):** a style with a recipe gets its design from the composer, so the rules below about what may sit in a repeating cell no longer apply to it. The quad split of a bordered tile and the glint still hold for every door.

## Context

[ADR 0063](0063-vanilla-materials-draw-vanilla-textures.md) made every vanilla material draw its vanilla texture, one whole tile per cell. Gold, iron, netherite, diamond, glass, stained glass, copper, polished stone, quartz side, cut sandstone, and sea lantern all have a border drawn round the tile. So a 5x5 door showed 25 squares. ADR 0063 accepted that. The player who has to build with these doors did not, and said using vanilla textures must not mean a door looks tiled.

Painting a borderless copy would break ADR 0063, since a resource pack would no longer reach the door. Stretching the middle of the tile over the whole cell changes the pixel size beside the blocks around it. Mirroring the middle gives a kaleidoscope.

## Decision

**Each 16 by 16 face of a bordered tile is four 8 by 8 quads, all reading uv 4 to 12 of the same vanilla file.** Neighbouring quads are turned 180 degrees, in a checkerboard. The edge of one quad then meets the same edge of its neighbour, so no seam shows and the pixels stay at scale. The face still names the vanilla `minecraft:` texture, so a resource pack reaches it.

**The tool does this, not the author.** `BORDERED` in `DoorMaterials` lists the textures. `BlockModels.model` in `tools/door-model` cuts any cube drawn from one on an 8 pixel grid, for every composed leaf. The cell models kept from the old slicer, for the vault door, the vault hatch and the saloon, bookshelf and camouflage doors, already ship cut this way. A cube is cut only along a side longer than 8, and works out its uv from where it sits, so the right hinge model is checked the same way as the left instead of being mirrored from it.

**The turn is written as a reversed uv rectangle.** A reversed rectangle on both axes is a 180 degree turn. It needs no `rotation` key, and `ClippedModel` already handles it, because it interpolates baked vertices.

**The list is measured, not guessed.** A tile joins it when the step across its wrap is several times the step inside it and the middle of the tile holds no motif. Tiles with their own pattern, such as bricks, planks, stone, purpur, and cut copper, tile as the vanilla block does.

**A motif in a field is the same fault as a border, and a repeat in geometry is too.** So:

- The prismarine door's field is plain prismarine. The arches in prismarine bricks made a pattern at every size.
- The gold door's crest and the wrought iron door's scroll sit in `last` and `only`, once per leaf.
- The windowed door has one long light. Only a one wide door has a cross in it.
- Barn, netherite, keep, and Dutch doors lost the band in every middle row.
- The glass hatch lost its lattice, and the iron hatch's tread marks became two raised bars.
- The stained glass door gained a `column` in its blockstate, so its lead runs round the door rather than round every cell. That takes its models from 204 to 816.

**Glass shows a glint so a shut door reads as shut.** The middle of vanilla glass is empty, so the split alone made a pane look like a hole. Each leaf or hatch gets one group of glint quads in a corner cell, never in `inner` or `middle`, so it appears once at any size. The quads read the glint pixels of the same vanilla file, uv 2 to 5 and uv 12 to 14, at their true pixel size. They sit just proud of the pane on both sides and draw only their two large faces. A stained glass door uses its own colour's file, because the pixels are in the same place. The right hinge model mirrors the group, so a double door shows a matched pair.

**A frame on both faces is one cube through the leaf.** The split multiplies cubes, and this keeps every cell inside the limit of 30. `LeafIndexTest` checks that limit on every shipped leaf up to nine by nine, and `VanillaMaterialTexturesTest` checks the window and the checkerboard on the shipped models.

## Consequences

Large doors read as one surface, and the pack still reaches them.

The drawbacks accepted:

- **A pack's border is never seen on a door.** A pack that puts its detail at the edge of a tile loses that detail here. A pack with a motif in the middle of the tile will show a repeat of it.
- **The rest of a clear pane is empty.** Only the glint and the frame show that glass is there. A pack that moves its glint will show part of its tile, or nothing, in those quads.
- **Fields cost four cubes per cell, not one.** Through frames and the removed repeats paid for that: door and hatch models hold about 4 percent fewer cubes in total than before.
- **The stained glass door has four times the model files.** They are one line each, and the shared geometry stays in the lead parents.
- **The list is a copy.** `BORDERED` lives in the tool and in the test, because the test must not read the tool's source.
