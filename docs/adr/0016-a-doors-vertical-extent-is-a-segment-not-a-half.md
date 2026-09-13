# ADR 0016: A door's vertical extent is a segment, not a half

- **Status:** Accepted
- **Date:** 2026-09-12
- **Extended by [ADR 0018](0018-a-leaf-is-one-door-and-it-swings-by-moving.md):** `segment` slices a door vertically and is still correct. A `column` property slices it horizontally, so the frame lands on the leaf's outer edge rather than on every block.

## Context

Vanilla models a door as two blocks. `DoorBlock` carries `half`, a `DoubleBlockHalf` with exactly two values, `lower` and `upper`, and the blockstate picks a bottom texture for one and a top texture for the other.

This mod's premise is doors up to five blocks tall. There is no third value to reach for, and the consequences are not cosmetic:

- **Rendering.** A five-tall door built from one `lower` and four `upper` blocks draws the top texture four times over, so the finished door carries four stacked top rails. That is the same defect as authoring each texture half independently, which [ADR 0015](0015-one-gate-holds-every-texture-to-its-source.md) records, except taller and more obvious.
- **Survival.** `DoorBlock.getStateForNeighborUpdate` turns an `upper` block to air unless the block below it is the same door with the other `half`. In a stack of `upper` blocks every one above the second destroys itself the moment anything updates it.
- **Placement.** `canPlaceAt` applies the same rule, so the structure cannot be placed in the first place.

## Decision

`BaseDoorBlock` adds a `segment` property with three values: `bottom`, `middle`, `top`. It is the property the blockstate keys on, and `half` is left to vanilla's own machinery.

A style therefore ships three block textures rather than two, authored as a single 16x48 leaf and sliced, with the middle slice written to tile against itself. The blockstate names `facing`, `hinge`, `open` and `segment` and says nothing about `half`, which Minecraft reads as "any value", so a door has 48 variants rather than 32 despite gaining a property.

`half` is still set the way vanilla expects, `lower` on the bottom row and `upper` on everything above, because vanilla code paths read it. Three overrides keep those paths from tearing a tall door down:

| Override | Why |
|---|---|
| `getStateForNeighborUpdate`, first | Returns the state unchanged when the block is part of a vertical run, so a stack of `upper` blocks survives |
| `getStateForNeighborUpdate`, on the way out | Restores `segment` after vanilla's own update, which returns *the neighbour's* state with `half` flipped and would otherwise hand a block its neighbour's segment |
| `canPlaceAt` | A `middle` or `top` block is supported by the door below it rather than by the floor. A `bottom` block always falls through to vanilla, so mining the floor out from under a tall door drops it exactly as it drops a vanilla one |

The second row is the one that cost a debugging round. Vanilla does not return "your state, adjusted"; it returns the neighbour's state with `half` corrected, so every property the neighbour carries is copied wholesale onto the block being updated. A two-tall door placed correctly came back with its bottom block claiming `segment=top`, which the texture gate cannot see because both textures are valid files and only the world shows it.

Whether a block is part of a vertical run is derived from block states alone, never from the structure record: `middle` always is, and `bottom` or `top` is when the block adjacent to it is the same door's `middle`. The client evaluates neighbour updates too, and it has no access to the server's structure store, so a rule that needed one would delete blocks client-side until the next resync.

## Consequences

A door of any supported height renders as one leaf with one top rail, one bottom rail, and as much middle as it needs.

The drawbacks accepted:

- **Three textures per style instead of two**, and the middle one has to tile against itself. Any motif with a vertical period that does not divide sixteen bands visibly, which constrains what a style can be. The barn door's brace became a repeating chevron rather than one diagonal for exactly this reason.
- **`half` and `segment` both describe vertical position** and can disagree. Nothing but this mod's own placement path sets `segment`, so a door placed by `/setblock` or a structure block gets the default and renders its bottom texture wherever it lands.
- **The blockstate no longer mentions `half`.** That is deliberate and legal, but it means a reader cannot tell from the blockstate file that the property exists.
- **Support has to be reasoned about twice, in two different overrides, and both have to agree.** A `bottom` block whose neighbour above is `middle` is part of a vertical run, but its support is still the floor. `canPlaceAt` therefore branches on the block's own segment rather than on whether it sits in a run. That is necessary and not sufficient: `getStateForNeighborUpdate` short-circuits every vertical update for a block in a run, and it is the only caller of `canPlaceAt` on that path, so the correct rule was unreachable until the short-circuit was narrowed to exclude a `bottom` block being told about the block beneath it. Get either half wrong and a tall door floats where a short one falls, which no texture gate and no unit test can see. A gametest mines the floor out from under a two-tall and a four-tall door for exactly this reason.
