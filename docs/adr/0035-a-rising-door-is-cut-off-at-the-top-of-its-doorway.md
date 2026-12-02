# ADR 0035: A rising door is cut off at the top of its doorway

- **Status:** Accepted
- **Date:** 2026-09-30

## Context

[Issue #129](https://github.com/grabartley/minecraft-heistcraft/issues/129) adds the portcullis and the roller shutter, the two doors whose motion is rise. The PRD says an open rising door is stowed as a thin band at the top of its opening, has no collision, and leaves the full height walkable (SLIDE-10). It says a portcullis can be seen and shot through when shut (SLIDE-12), and that neither door ever splits (SPLIT-10).

[ADR 0034](0034-a-sliding-door-is-drawn-by-one-block-entity-and-felt-in-quarters.md) built the shoji door: one block entity draws the panel moved by an offset, collision is cover in quarters in the blockstate, and the server checks for anyone in the way before cover goes up. The panel hides inside the wall beside the doorway, so the door refuses to place without solid wall there.

Three questions are new for a door that moves up:

- Where does the part of the panel above the doorway go?
- How does the stowed band stay visible without being felt?
- Where does the lock sit?

## Decision

**A rising door reuses the sliding machinery with the pocket pointing up.** The motion is `rise`. The panel is the door's height rather than its width, cells count their distance from the top rather than from a side, and the shape of a partly covered cell is the top part of it. Timing, syncing, the per-tick cover writes, and the check before closing on anyone are the shoji door's, unchanged.

**The drawn panel is cut off at the top of the doorway.** The block entity draws each cell's ordinary model moved up, and a cell that crosses the top of the doorway is drawn with its faces cut at that line. Cutting is done on the baked quads: a face crossing the line has its vertices moved to the line and its texture coordinates moved with them, and the model's own top or bottom face is moved to the cut to close it off. So a rising door needs no wall above it, and it looks the same under glass, slabs, or open sky. A cut model is kept and reused while its cut stays the same, so a door at rest cuts nothing new from frame to frame. The roller shutter also keeps a fixed head: the top quarter of its top row is drawn where it stands, as the housing, and the moving slats are cut off just below it. The portcullis has no head, so the tips of its bars are what shows when it is up.

**The stowed band can be aimed at but not walked into.** The panel stops a quarter block short of the top, the same as the shoji door leaves its edge showing, so the top row keeps a quarter of cover. That quarter is in the outline, so a player can aim at an open door to close it, pick its lock, or knock on it. Its collision is empty while the door is open, so the full height of the doorway is walkable. As soon as the door starts to close, the band is felt like the rest of the panel, so collision never trails what is drawn.

**The portcullis lets projectiles through.** Its collision shape is empty for a projectile and solid for everything else, so arrows pass through the grid and players and mobs do not. Vanilla also checks whether an arrow has stuck in a block by asking for the block's shape without saying who is asking. A mixin passes the arrow along for a portcullis only, so an arrow that ends a tick inside the grid flies on. Every other block is asked the vanilla way, because some, like powder snow, answer differently when they know who is asking.

**The lock sits in the middle of the panel's bottom edge.** It rides up with the panel and ends in the band at the top, so it stays visible and clickable. On the portcullis it sits among the tips of the bars. On the roller shutter the bottom rail rolls up under the housing, so the lock ends up on the front of the housing.

**A rising door is heard all the way up and down.** A door that takes two or three seconds to move sounds broken if it only clanks as it starts. Each style names three sounds: one repeated on a beat while the panel travels, one when it lands shut, and one when it stows open. The beat suits the door: the portcullis clanks its chains every eight ticks, and the roller shutter rattles every three. The sounds are worked out from the door's motion record and the world clock, like its collision. So rapid clicks and a door that turns back for someone in the way still sound right, and a door snapping because sliding is turned off makes no travel sounds. Travel and stowing are heard from the top of the doorway and landing from the floor. The first travel beat plays the moment the door starts, so a door with its own sounds skips the plain open and close sound of its block set, which would otherwise play on top of it with a caption that does not fit. A door snapping because sliding is turned off goes straight to its landing or stowing sound. Both styles ship their own audio rather than reusing vanilla's, so the mod redistributes nothing of the game's and a resource pack can replace any of it. Each sound layers CC0 recordings of real metal from Kenney's sound packs, pitched and mixed for the door, over a synthesized low thump and chain tail where the recordings lack weight.

**Villagers never raise either door.** Neither is in the tag vanilla villagers use to decide which doors to open.

## Consequences

The drawbacks accepted:

- **A cut is closed off with the model's own end face.** The cap reuses the texture of the panel's top or bottom face rather than showing what is really inside the cut. At three pixels thick, that reads as the edge of the panel.
- **A moving door cuts new models every frame.** While the panel moves, the cut line moves, so each frame cuts fresh quads for the cells crossing it. The cache of cut models is bounded, so a moving door cannot grow it without limit.
- **The band is not felt once the door is up.** A player standing in the doorway can have their head drawn inside the band by up to a twentieth of a block. That matches the rule that an open rising door leaves the full height walkable.
- **The sounds are assembled, not recorded for these doors.** They are mixed from general metal recordings rather than a real portcullis or shutter. A resource pack or a later art pass can replace them without code changes.
- **A door that finishes moving while its chunk is unloaded lands silently.** The landing and stowing sounds fire on the tick the motion settles. If the chunk unloads part way, the door catches up after it reloads and finishes without that sound. Keeping a record of the last sound played would fix it, at the cost of more saved state for a rare case.
- **A sound can double in a rare tick.** If redstone flips a door that is already moving, during the same world tick its own scheduled tick runs, the door works out that tick twice and plays its start or end sound twice. It needs a door mid-move and a same-tick flip, so it is left alone rather than storing the last tick that sounded.
- **The portcullis needs a mixin for arrows.** The arrow's stuck-in-a-block check is vanilla code with no hook, so letting arrows through the grid reliably means changing that one call.
- **A door coming down stops at the first sign of anyone below it.** The top row is covered first, so an entity tall enough to reach the top of the doorway stops the door at once. That is the rule, not a side effect.
