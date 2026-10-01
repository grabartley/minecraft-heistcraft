# ADR 0043: A parting door is cut at the sides of its doorway

- **Status:** Accepted
- **Date:** 2026-10-01

## Context

[Issue #130](https://github.com/grabartley/minecraft-more-doors/issues/130) adds the curtain and [issue #131](https://github.com/grabartley/minecraft-more-doors/issues/131) the automatic door. Both part from the middle (SLIDE-9), divide at the centre line at every width, including one block and odd widths (SPLIT-9), and the automatic door opens for players who walk up to it (AUTO-1 to AUTO-8). The curtain is also a dyed door (STYLE-12 to STYLE-14).

[ADR 0034](0034-a-sliding-door-is-drawn-by-one-block-entity-and-felt-in-quarters.md) and [ADR 0035](0035-a-rising-door-is-cut-off-at-the-top-of-its-doorway.md) already give us one block entity that draws a moving panel and collision kept in quarters in the block state. Four questions are new:

- Where do the halves go?
- How is the middle cell of an odd door felt, when it is half one panel and half the other?
- How does a dyed door with a moving panel keep its colour?
- How does the automatic door notice players without costing every door a tick?

## Decision

**Each half is cut off at its side of the doorway.** The motion is `part`. Each half is a panel half the doorway wide, and it slides toward its own side. Where it passes the side of the doorway it is cut off, the same way a rising panel is cut at the top, so a parting door needs no wall. Each half stops a quarter block short, leaving a band at each side to click. While the door is open those bands have no collision, so a one block doorway is still wide enough to walk through. As soon as the door starts to close, the bands are felt again. Cutting now works along any axis, not only up, and a door may keep a fixed head: the curtain's rod and the automatic door's header stay where they are and are never dyed.

**The middle cell is found from the door, not stored in it.** In an odd door the middle cell is covered from both edges at once. The first version marked it with a `middle` block state property. That doubled the states of each parting style, which is about 21 MB per style on every client and server, the cost [ADR 0037](0037-a-dyed-door-keeps-its-colour-in-a-block-entity.md) turned down. Instead, a one block door's only cell is always the middle, and in a wider door the middle is the inner cell with as many door cells on each side. That is only looked up for a cell that is part way covered, and parting doors are marked as having shapes that depend on their neighbours, so the game does not cache a wrong shape. Each half's pocket side is the cell's hinge, as for the shoji door.

**The curtain keeps its colour in its block entities.** The controller cell holds the sliding panel's block entity, which now also holds a dye, and every other cell holds the dyed door entity from ADR 0037. Both answer to one `DyedCell` interface, so painting, dropping, and picking the block work for either. The drapes are one greyscale texture tinted by the dye as they are drawn, so the curtain needs no model per colour. The dyeing recipe already accepts any dyed door item.

**The automatic door looks for players on its own clock.** Its controller block entity ticks, but only does work once every ten ticks, at a step that depends on where the door is, so a row of doors is spread out. A block entity only ticks while a player is close enough for the area to run, which is the cost PERF-7 allows. It looks in a box as wide and tall as the doorway, reaching the detection distance out from each face, for players who are alive and not spectating. It opens when it finds one, and closes once none has been seen for a second, unless redstone is holding it open. Redstone turning off does not close it while a player is near. The lock gate already refuses to open a locked door, so walking up to a locked one does nothing and makes no sound, and the lock layer still rattles on a right click. With automatic opening or sliding turned off, a hand opens it instead.

**The two new options sit in the sliding section.** `automaticOpeningEnabled` and `automaticDetectionDistance`, from 1 to 8 blocks, are part of the sliding door config, because SLIDE-8 ties automatic opening to sliding being on.

## Consequences

The drawbacks accepted:

- **A middle cell part way open looks at its neighbours to find its shape.** That is up to a few block lookups, only for that one cell and only while it moves. Parting doors give up the game's cached shapes for the same reason.
- **The open bands are not felt.** A player can stand with part of their body inside a band of an open door. That is the same trade the rising doors make.
- **Unlocking an automatic door with a player beside it opens it at the next check,** up to half a second later, rather than in the same tick.
- **The automatic door's controller ticks every tick to count to ten.** The work is skipped on nine ticks in ten, and none of it happens far from players.
- **A wide automatic door repeats its header's sensor on every column,** because textures are chosen by column.
