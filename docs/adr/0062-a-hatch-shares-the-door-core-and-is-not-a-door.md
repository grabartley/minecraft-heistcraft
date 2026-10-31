# ADR 0062: A hatch shares the door core and is not a door

- **Status:** Accepted
- **Date:** 2026-10-31

## Context

[Issue #169](https://github.com/grabartley/minecraft-more-doors/issues/169) adds a door for a horizontal opening. One item fills a rectangle of floor, up to five by five, and acts as one block (HATCH-2 to HATCH-8). `FrameDetector` only searches a vertical plane, and vanilla's `DoorBlock` is two blocks tall with a hinge and half that a hatch has no use for, so `HatchBlock` is not a `DoorBlock`. The rest of the door core still has to work: the structure record, the attachment store, the dismantler, redstone, locks, and knocking. A later style takes two seconds to move, so the motion time has to belong to the style.

## Decision

**A hatch is a `DoorStructure` with `DoorMotion.HATCH`.** The record, its codec, the store, and the one-record-per-door rule from [ADR 0017](0017-a-multi-block-door-is-one-record-with-a-controller.md) all apply unchanged. For a hatch, columns run across the leaf away from the hinge, along `facing`, and rows run along the hinge. So the leaf logic of doors, first leaf, second leaf, hinge columns, local index, is the same code. Only `posAt` and `openPosAt` differ. A sibling record would have meant a second store and a second dismantler for no gain.

**`StructureBlock` is the seam.** The structure code used to ask for a `BaseDoorBlock`. It now asks for a `StructureBlock`, which says what a cell looks like and what a structure drops. `BaseDoorBlock` and `HatchBlock` both implement it. `Properties.OPEN` and `Properties.POWERED` are the same objects as `DoorBlock.OPEN` and `DoorBlock.POWERED`, so the toggle code reads either.

**The rectangle search is shared, not the detector.** `RectangleSearch` is the column-height scan pulled out of `FrameDetector`, with no change to what a door gets. A door has one baseline, the floor. `HatchDetector` runs the same scan once for every row the click could sit in, and takes the biggest result, then the most central one.

**An opening is a hole in a floor.** A cell can hold a hatch if it is open and the cell above it is open. The clicked level has to have floor within reach: a solid block with open space above it. So flat ground is refused, and so is a level next to a wall. A hole with something solid above it is a ceiling, and is refused. A hole in a one block thick floor can be reached from below and is still a floor, whichever side the click came from. The hatch sits at the clicked level, because the requirement names the clicked cell. Clicking a shaft wall lower down gives a hatch lower down, as a trapdoor would.

**A hole wider than the limit gets the largest hatch centred on the click,** as doors do under SIZE-9. Its far edges have nothing beside them. A hatch needs no support from its neighbours, so that is safe.

**Splitting follows the longer side.** An even longer side splits, and the leaves hinge at its two ends, across the shorter side. Otherwise one leaf hinges along the longer side, so it stands as low as it can. A square leaf hinges on the side away from the placer, so it rises away from them.

**The leaf turns about the top of its hinge edge and stands above the floor.** The shut leaf is the top three pixels of its cells, so it is flush with the floor and can be walked on. Turning about that top edge lands each cell one block higher than its distance from the hinge, in the column above the hinge row. The hole is left clear.

**The hinge row stays in the floor as a rail.** ADR 0044 needs the controller on a cell that never moves, and a leaf that lifts out of the floor leaves no such cell. So the hinge row's floor cells stay when the hatch is open, drawn and felt as a thin rail on the edge of the hole. The controller is one of them. `HatchPart` records which cells these are, so only the true controller gets a block entity, even on a two leaf hatch.

**Every hatch is drawn by its block entity,** as in ADR 0044, with its own `HatchBlockEntity` and `HatchRenderer`. The motion record, syncing, and saving are the `MovingDoorBlockEntity` ones. `AnimatedLeafToggle` turns any `AnimatedLeafDoor`, and `swingTicks` now belongs to the block, set from `HatchDefinition`. A vault door still returns the old forty ticks.

**A hatch never closes onto anyone.** Before closing it looks for players, mobs, and other solid entities in the closed cells, and refuses if it finds one (HATCH-7). The closed cells are placed when the leaf starts down, so nothing can step in afterwards, and someone standing on the rim or the leaf is clear of them. A hatch worked only by redstone that was refused keeps trying every four ticks once the power is gone, because no player can close it by hand.

**The four styles differ in data, and one class.** `HatchDefinition` holds the block set, motion time, transparency, and built-in lock of a style. Only `vault_hatch` needs its own class, `VaultHatchBlock`, which also refuses to start with anyone in the space a leaf sweeps, and turns the vault door's wheel, collar, and bolt models on the leaf with the same timing. It has a `built_in_lock` slot, so everything [ADR 0054](0054-a-built-in-lock-is-a-lock-that-travels-with-its-door.md) says holds.

**A handle sits at the true centre of the free edge, so it is a part, not a cell.** The rows of a hatch tile, so a handle in a cell would repeat. As with the vault wheel, `HatchRenderer` draws it on top of the leaf and it turns with the leaf.

**A fitted lock is drawn on the leaf by `HatchLockPose` and turns with it.** It uses the laid-flat pose of [ADR 0053](0053-a-trapdoor-takes-a-lock-the-way-a-door-does.md), near the free edge of the first leaf, at the middle.

**A hatch plays its own sounds.** A leaf that opens plays its block set's door sound at the start, and a leaf that closes plays it as it lands, both a little low. The vault hatch uses the vault door's turning and seating sounds. No new sound event is needed.

## Consequences

A saved door is unchanged: the new motion only appears on hatches, and a door's record reads as before.

A one cell structure can now exist, which a door never was. `DoorStructureDismantler` used to look for its item among the cells still standing, and found none, so it now falls back to the cell that was just removed.

The drawbacks accepted:

- **A hatch does not keep water.** A cell of water in the hole is replaced, as a door replaces it. Opening the hatch does not bring the source back.
- **A hatch drawn by a block entity shares ADR 0044's costs.** It is drawn up to the normal block entity distance. Vanilla only cracks a block entity's own cell, so a client mixin hands the hatch's block entity the deepest progress of any of its cells. Mining one cell cracks the whole hatch.
- **Mid swing the leaf is not felt.** Opening, the closed cells stay solid until the leaf arrives, so someone standing on it drops when it lands, not when it starts.
- **A ladder under a hinge rail stops at the rail.** Climbing out works from the other sides of the hole.
- **A hole in a floor can be placed from below,** which a player might call a ceiling. It still opens upward, into the room above.
