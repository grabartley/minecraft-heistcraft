# ADR 0044: A heavy door is one leaf drawn turning about its hinge

- **Status:** Accepted
- **Date:** 2026-10-01

## Context

[Issue #132](https://github.com/grabartley/minecraft-heistcraft/issues/132) adds the vault door, which takes two seconds to swing (VAULT-1 to VAULT-4). [Issue #133](https://github.com/grabartley/minecraft-heistcraft/issues/133) adds the drawbridge, which lowers outward into a bridge and back (BRIDGE-1 to BRIDGE-8, SAFE-8). Both turn about a hinge over time, which goes against [ADR 0017](0017-a-multi-block-door-is-one-record-with-a-controller.md), [ADR 0018](0018-a-leaf-is-one-door-and-it-swings-by-moving.md), and [ADR 0021](0021-a-saloon-door-is-a-short-leaf-that-swings-both-ways-and-comes-back.md), where a swing is an instant move between two arrangements of blocks.

The questions are how the turning leaf is drawn, what it feels like to walk into while it turns, and how a drawbridge lies in water and leaves someone standing on it.

## Decision

**One block entity draws the whole leaf turning.** As with the sliding doors, the cells render nothing and the controller's block entity draws every cell's closed model, turned about the hinge by the progress of a motion record. The motion record, its syncing, and its saving are the sliding doors' own, pulled out into a shared base class. The hinge and the turning direction are worked out from the cell's own closed and open shapes: the hinge runs through the middle of where the two overlap, along the side both share whole, and the turn is the quarter turn that carries one onto the other. So the same code turns the vault door about an upright hinge and the drawbridge about a level one. The controller sits on a cell that never moves: the vault door's hinge cell, and the drawbridge's bottom corner cell.

**While the leaf turns, it is felt where it started and where it is going.** Turning places the blocks for both arrangements at once. Cells that are in both, the vault door's hinge column and the drawbridge's bottom row, carry a `moving` flag and are felt as both shapes. When the leaf arrives, the arrangement it left is taken away. Clicking again part way turns it back from where it is, and the blocks are already in place for that.

**It does not start while anyone is in its way.** Before it moves, the door looks for players, mobs, and other solid entities in the space it sweeps: the doorway and the square in front of it, for each leaf of a vault door, and the doorway plus the deck and the space above it for a lowering drawbridge. A drawbridge rising only checks its doorway, because BRIDGE-5 wants anything standing on the deck left where it is to fall. The door says why when it refuses.

**The drawbridge lies in its bottom row, starting in the doorway.** Its bottom row stays in the doorway as the first stretch of deck, and each row above lands one block further out, toward the side the placer stood on, so the deck is as long as the door is tall. The panel stands against the far face of the doorway, so turning about its foot lands every row flat on a whole cell. It lowers only over air or water. A deck cell in still water is waterlogged, and when the deck goes, or the door is broken, that cell is set back to its water rather than to air, so the source stays. It never replaces a block, so grass in the way stops it. Rising, it needs every doorway cell empty, so water or a block left in the doorway keeps it lowered.

**Both are held by their locks in their own way.** A locked vault door does not open, like any door. A locked drawbridge does not move in either direction (BRIDGE-7). Villagers never open either door, and neither is in the tag villagers use. A villager stands beside a door to open it, which is inside the space these doors sweep, so they would refuse to move and the villager would stall.

**Work happens only while moving.** The door schedules one tick at a time while it moves and stops when it settles (PERF-8). An open vault door then rechecks its redstone every four ticks like any open door.

## Consequences

The drawbacks accepted:

- **The space a leaf sweeps is checked as a box.** The corners of the square are outside the leaf's real path, so someone standing in a corner also stops it.
- **Between its two ends the leaf is not felt.** Someone who walks into the swept space after the leaf has started sees it pass through them. They cannot be trapped, because it is only ever solid at its two ends.
- **Each style pays for one flag in its block states.** The vault door has 1,536 states and the drawbridge, which also carries waterlogging, 3,072, the same as the pet door.
- **A lowered drawbridge's lock is drawn turned with the deck,** so it ends up lying flat on the bridge.
- **The unit test JVM was given 1 GB.** Adding these doors pushed the unit tests past the default 512 MB. A heap histogram showed several full sets of every door style alive at once across the test run, which is older than this change. [Issue #140](https://github.com/grabartley/minecraft-heistcraft/issues/140) tracks freeing it and going back to the default heap. [ADR 0045](0045-unit-tests-let-go-of-the-blocks-and-items-they-build.md) found the cause, and the unit test JVM is back at the default heap.
