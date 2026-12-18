# ADR 0085: A door leaf is composed whole from a recipe

- **Status:** Accepted
- **Date:** 2026-12-03
- **Supersedes:** [ADR 0047](0047-a-door-is-modelled-in-blockbench-and-sliced-into-cells.md) and [ADR 0064](0064-a-bordered-vanilla-tile-is-drawn-from-its-middle.md), for every style that has a recipe

## Context

A door was drawn from a three by three kit of cell models. The middle cell repeats to fill any size, so a five by five door was the middle cell 9 times with one small handle. Doors looked right at one by two and two by two and like a flat slab above that. ADR 0064 took the grid out of the tiles, but it could not put a design into the space the grid left.

A kit cannot fix this. A real door changes with its size: a taller door has more rails, a wider door has more panels, and a big door has bigger hardware. A cell does not know how big its door is.

[ADR 0081](0081-every-door-plays-a-blockbench-clip.md) moved every swinging door to a block entity, so the chunk no longer draws door cells from the blockstate. A door no longer has to be made of per-cell blockstate models.

## Decision

**A style is a recipe, and a tool composes a leaf for each size from it.** A recipe is a JSON file in `tools/door-model/recipes`. It holds a layout (stiles, top and bottom rail, rails and mullions between) and a list of parts: slab, frame, rails, bays, bands, bars, handle, crest, glint, porthole, creep, spots and cluster. A frame may carry a ring of studs down its middle. A slab may fill only some rows of bays, so one leaf can hold glass over boards. A part may cut a hole through the leaf, as a porthole does: the composer carves every hole out of the slab once all parts are laid out. Every number in it may be a table by the leaf's width, height, the smaller or larger of the two, or its scale, so panel count, rail positions and hardware size change with the leaf. `composeDoor` lays the parts out for each leaf from one by two to five by five. The composer holds no style names: a new style is a new recipe. `front` moves the whole leaf across its cell, so a panel door sits in the middle of its wall. A material marked `*` takes the door's dye as a tint. A recipe with `"hinged": false` writes one set of pieces, for a door that has no hinge. A recipe with `"flat": true` is a hatch: the composer lays the leaf down after building it, writes sizes from one by one, and writes one set of pieces, since the second leaf of a double hatch is the first turned half round. `HatchRenderer` draws these pieces. A flat recipe also writes the rail the hatch leaves in the floor, riveted if its `rail` names `studs`, and its item, the one by one leaf.

**The leaf is written as pieces, one per cell, and an index.** A block model element cannot be wider than three blocks, so a whole leaf cannot be one model file. The composed leaf is cut at each cell seam, as the slicer always did, and each cell is written to `models/block/leaf/<style>/`. A piece is named by a hash of what it holds, so the many cells that match share one file. `door_leaves/<style>.json` lists the pieces of every leaf size for each hinge.

**The game draws the pieces the index names.** The client reads every index when models load. The swinging door renderer asks for the piece of each cell by style, leaf size, cell and hinge, turns it to the door's facing, and shades each face by where it then points. The sliding door renderer does the same for a sliding, parting or rising panel: it turns the piece along the door's wall, turns the cell's cut into the piece's own frame, and tints the dyed faces with the door's dye. A door bigger than the index covers grows from the largest leaf. For that leaf the composer picks growth seams in each panel: cell seams that no handle, crest, glint, porthole or other point part crosses and that cut no short or turned cube. It writes a piece for every extra row or column grown at each seam, and the index lists them under `grow`. The game spreads the extra rows and columns over the panels in turn, then over the seams of each panel, so a tall Dutch door keeps its split where the game splits it and still has one handle. Where no seam is clean, as with bars or spots spread evenly over the leaf, the cell with the fewest point parts repeats instead. A composed style's blockstate draws nothing but the particle the block breaks into, and the style has no cell models.

**What ADR 0047 and ADR 0064 decided about materials still holds.** Vanilla materials draw vanilla textures by reference ([ADR 0063](0063-vanilla-materials-draw-vanilla-textures.md)), a bordered tile is still drawn from its middle in 8 pixel quads, metal hardware still reads the shared sheet, and a glass pane still gets one glint. The composer writes its pieces through the same model writer as the slicer, so these come for free.

**Collision, outlines, placement, locks and clips do not change.** Only what is drawn changes.

**The keep door, gold door and glass door were the first three recipes.** Every swinging door, panel door and hatch followed. The vault hatch and the saloon, bookshelf and camouflage doors stay sliced, because each is a shape of its own rather than a leaf. The vault door is finished and is never given one.

## Consequences

A door looks designed at every size it can be built, and a new style is a data file that can be judged on a contact sheet in seconds.

The drawbacks accepted:

- **A swinging door is no longer modelled by hand in Blockbench.** Its look is limited to what the parts can say. A style that needs a new shape needs a new part in the composer first. Moving parts and every other model are still made in Blockbench.
- **More model files.** One file per cell would be 420 per style. Sharing by hash brings the keep door to 380, the gold door to 264 and the glass door to 159. A style with more detail in it shares less.
- **Two ways to draw a door.** The vault door, the vault hatch and the saloon, bookshelf and camouflage doors keep their sliced cells. A door wider or taller than five, which a server can allow in its settings, grows from the largest leaf at its growth seams. A style whose bars or spots cross every seam repeats a whole cell instead, so their spacing can jump where it repeats.
- **A piece is lit from its own cell.** The old path lit a face on a cell's edge from the block beside it. The new path does not, so a leaf's edge is never black against a wall, and it also never picks up the light of the block beside it.
- **Leaves do not know about each other.** Both leaves of a double door are the same leaf mirrored, so the two meeting stiles read as one wide stile.
