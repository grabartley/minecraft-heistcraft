# ADR 0018: A leaf is one door, and it swings by moving

- **Status:** Accepted
- **Date:** 2026-09-13
- **Supersedes:** the split table in [ADR 0003](0003-wide-doors-split-by-default.md), and the rendering half of [ADR 0016](0016-a-doors-vertical-extent-is-a-segment-not-a-half.md)
- **Amended by [ADR 0044](0044-a-heavy-door-is-one-leaf-drawn-turning-about-its-hinge.md):** the vault door and the drawbridge are drawn turning over two seconds, holding both arrangements of cells while they move.

## Context

A multi-block door built the obvious way is a grid of vanilla door blocks. Each one carries its own frame and each one rotates about its own hinge when opened. Standing in front of a five wide door, that is not a door: closed, it is a wall of panels with a stile between every column; open, it is five separate panels pivoting in place rather than one leaf swinging clear.

What a wide door should do is what a normal door does, scaled up. A six wide opening should read as two three wide doors, each with one frame around the whole leaf, and each should swing three blocks into the room the way a one wide door swings one.

The reflex is that this needs a block entity renderer, because a rigid leaf ends up occupying cells its blocks do not start in, and a block model cannot draw outside its own block. That reflex is wrong, and the cheaper answer is better.

## Decision

**A leaf carries one frame, using a `column` property alongside `segment`.** `segment` slices a door vertically into `bottom`, `middle` and `top`; `column` slices it horizontally into `only`, `first`, `inner` and `last`. A style therefore ships twelve block textures rather than three, and the stiles and rails land only on the leaf's outer edge. An interior block has no frame at all, so a three by four leaf reads as one door rather than twelve.

**A leaf swings by moving its blocks.** Opening does not leave the blocks where they are; it relocates them into the cells the leaf swings into, which is the hinge column plus as many cells in front as the leaf is wide. Vanilla's own open models already rotate the panel ninety degrees within its block, so a relocated block lands correctly oriented with no new model and no renderer. The leaf is rigid because every block of it moved together.

**The swing space is reserved at placement.** A structure owns the union of its closed cells and its swing cells. Placement requires all of them clear and the swing's bottom row supported, so a door refuses to place where it has nowhere to go rather than clipping through whatever is there. The arc is checked again every time the door opens, so one that has since been built into refuses to swing, with a message saying so, rather than deleting what is in the way.

**Closing is never refused.** The check is deliberately one-directional. The arc is not the door's while it is shut, so the door asks permission to swing into it; the doorway *is* the door's own footprint, so closing reclaims it and breaks whatever has been built there, returning it as drops. Making the check symmetric jams the door open forever the moment someone fills the doorway it vacated, and a jammed door also polls for redstone for the life of the world. It is not otherwise defended: a player can build into the arc while the door is shut, and the door will stay shut until they clear it again. A refused swing does not record itself as powered either, so redstone is not stranded and the door responds the next time anything notifies it. Reserving it against placement outright would need a claim the world can see, which the attachment store does not give a closed door.

**A leaf is split only when its width is even.** An odd width places one leaf across the whole opening. The alternatives for an odd width are an uneven pair, which reads as a mistake at a glance, and a central mullion post, which is a second block with its own model and its own rules. A single leaf is neither, and now that a leaf carries one frame it looks like a deliberate grand door rather than a door that could not divide.

## A moving door outruns the update queue

Since 1.21 neighbour updates are deferred through `ChainRestrictedNeighborUpdater` rather than applied inline. A door that relocates mid-queue therefore leaves updates behind that were computed for where it used to be, and vanilla's `DoorBlock.getStateForNeighborUpdate` answers one of them by deleting the block: a two-tall leaf placed and powered in the same tick vanished entirely, while the same leaf three tall survived because its middle segment was already protected.

The fix is not a better discriminator but the absence of one. Two were tried and both were wrong: "is this block in a vertical run" re-read the world and so could not answer a stale update, and "is this block part of a leaf, by segment or column" classified a one-wide leaf, and both halves of a split two-wide door, as vanilla shapes that then got eaten. Every door this mod places is relocated by the mod and removed by the dismantler, so vanilla's pair-the-halves rule has no business running on any of them.

`getStateForNeighborUpdate` therefore keeps the state in every case but one: a bottom half told about the block beneath it, which has actually lost its floor. That is the single vanilla rule worth honouring, because it is what makes a door fall when you mine the ground out from under it.

There is a second thing vanilla still gets to decide, and it is the one a future reader is most likely to break. When the block directly above or below is the same door and the other half, vanilla's answer is kept: its `open`, `powered`, `facing` and `hinge` are taken, and only `segment` and `column` are put back. That copy is the mechanism that carries a hand-placed two-tall door's upper half, because vanilla opens a door by writing the lower half alone. It is safe for a relocated leaf only because the leaf's own placement loop is the last writer in the update queue, so an `open` copied from before the move is overwritten before the tick ends. A write to a door cell that lands after `relocate` in the same drain would not be. The `canPlaceAt` override went with the discriminator; every branch of it returned what vanilla already returns.

## The consequence that is not obvious

**A moving door breaks the one assumption redstone makes.** A block is told about a redstone change only when it neighbours the change. A door that vacates a cell stops neighbouring anything next to that cell, so a lever beside a column the leaf has swung away from can open the door and then never close it: the removal notifies air.

Power is therefore read over the door's whole reserved footprint, so a lever anywhere around it holds it open whichever state it is in, and an open door schedules a block tick on its controller to re-read power until it closes. That is polling, and polling is the thing to avoid; it is here because the alternative is a door that can be opened by redstone and not closed by it, and because the cost is one block tick per open door rather than per door.

## Consequences

A wide door looks and behaves like a door. The texture work grew from three tiles per style to twelve, and the blockstate from 48 variants to 192. Neither is generated: the blockstates and models are committed JSON, and the textures are committed PNGs ([ADR 0022](0022-a-texture-is-a-png-and-nothing-else.md)).

The drawbacks accepted:

- **A wide door needs floor in front of it.** A three wide leaf will not place without three blocks of clear, supported floor to swing over. That is a real restriction in a cramped build, so both refusals name themselves: `no_room_to_swing` and `no_floor_to_swing_over`, alongside the detection refusals that already existed.
- **Opening writes blocks.** A five wide leaf rewrites ten cells per toggle rather than flipping a property on five. It is the same order of work a piston does, and it is the price of the leaf being rigid.
- **Redstone polls while open.** Four ticks, on the controller only, and only while the door is open. A closed door is still only reached by a signal next to a block it currently occupies, so a source beside the empty arc will not open it; the poll exists to close a door, not to open one.
- **`half` is now the third thing describing position**, after `segment` and `column`, and it exists only because vanilla code paths read it.
