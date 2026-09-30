# ADR 0035: A rising door is cut off at the top of its doorway

- **Status:** Accepted
- **Date:** 2026-09-30

## Context

[Issue #129](https://github.com/grabartley/minecraft-more-doors/issues/129) adds the portcullis and the roller shutter, the two doors whose motion is rise. The PRD says an open rising door is stowed as a thin band at the top of its opening, has no collision, and leaves the full height walkable (SLIDE-10). It says a portcullis can be seen and shot through when shut (SLIDE-12), and that neither door ever splits (SPLIT-10).

[ADR 0034](0034-a-sliding-door-is-drawn-by-one-block-entity-and-felt-in-quarters.md) built the shoji door: one block entity draws the panel moved by an offset, collision is cover in quarters in the blockstate, and the server checks for anyone in the way before cover goes up. The panel hides inside the wall beside the doorway, so the door refuses to place without solid wall there.

Three questions are new for a door that moves up:

- Where does the part of the panel above the doorway go?
- How does the stowed band stay visible without being felt?
- Where does the lock sit?

## Decision

**A rising door reuses the sliding machinery with the pocket pointing up.** The motion is `rise`. The panel is the door's height rather than its width, cells count their distance from the top rather than from a side, and the shape of a partly covered cell is the top part of it. Timing, syncing, the per-tick cover writes, and the check before closing on anyone are the shoji door's, unchanged.

**The drawn panel is cut off at the top of the doorway.** The block entity draws each cell's ordinary model moved up, and a cell that crosses the top of the doorway is drawn with its faces cut at that line. Cutting is done on the baked quads: a face crossing the line has its vertices moved to the line and its texture coordinates moved with them. So a rising door needs no wall above it, and it looks the same under glass, slabs, or open sky. The roller shutter also keeps a fixed head: the top quarter of its top row is drawn where it stands, as the housing, and the moving slats are cut off just below it. The portcullis has no head, so the tips of its bars are what shows when it is up.

**The stowed band is drawn but not felt.** The panel stops a quarter block short of the top, the same as the shoji door leaves its edge showing. Once it has fully risen, every cell's cover drops to zero, so the band has no collision and a player can stand under it. While it is moving, the band is felt like the rest of the panel, so collision never trails what is drawn.

**The portcullis lets projectiles through.** Its collision shape is empty for a projectile and solid for everything else, so arrows pass through the grid and players and mobs do not.

**The lock sits in the middle of the panel's bottom band.** That is the part of the panel still in view when the door is up, so the lock rides up with the panel and stays visible and clickable.

**Villagers never raise either door.** Neither is in the tag vanilla villagers use to decide which doors to open.

## Consequences

The drawbacks accepted:

- **A cut face has no cap.** Where the panel is cut, its top edge is open. The panel is three pixels thick and the cut sits at the top of the doorway, so this is only visible when looking up into the gap from very close.
- **The cut models are rebuilt every frame while the door is part way.** Cutting allocates new quads for the cells that cross the line. That is at most one row of a door, and only cells that cross the line are cut.
- **The band is not felt once the door is up.** A player standing in the doorway can have their head drawn inside the band by up to a twentieth of a block. That matches the rule that an open rising door leaves the full height walkable.
- **A door coming down stops at the first sign of anyone below it.** The top row is covered first, so an entity tall enough to reach the top of the doorway stops the door at once. That is the rule, not a side effect.
