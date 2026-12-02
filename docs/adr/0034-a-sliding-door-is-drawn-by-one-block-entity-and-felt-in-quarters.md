# ADR 0034: A sliding door is drawn by one block entity and felt in quarters

- **Status:** Accepted
- **Date:** 2026-09-30

## Context

[Epic #6](https://github.com/grabartley/minecraft-heistcraft/issues/6) asks for a door that slides rather than swings, and the PRD names the shoji door as the first one. Every other door in the mod opens by swapping blockstates, which is instant. A sliding door built that way would jump into the wall, which reads as broken, so this is the first door in the mod that has to move over several ticks.

Moving over several ticks raises four questions the swinging doors never had to answer:

- How is a panel drawn part way between two cells, across a doorway up to five blocks wide?
- What does the door feel like to walk into while it is moving, on the server and on a client predicting its own movement?
- Where does the moving state live so that two players, and a player who joins mid-slide, see the same thing?
- What stops the door closing on somebody?

[ADR 0020](0020-the-mod-declares-only-the-dependencies-it-uses.md) removed GeckoLib and said it would come back with the feature that needed it. The epic assumed this was that feature.

## Decision

**The panel slides into the wall beside the doorway.** It is a pocket door. The opening stays the door's own cells, so nothing outside the doorway is reserved or written, and there is nothing in front of the wall to build into. The panel stops a quarter block short of fully open, so its edge stays in the doorway to click. The door needs solid wall beside the doorway as wide and tall as the doorway, and it refuses to place with `no_wall_to_slide_into` when neither side has it. Solid means a block the game counts as a solid full block, so glass, fences, and slabs do not count, since the panel would show through them. It prefers the side the player clicked. A fitted lock sits on the panel's two faces, in the middle of that quarter block, so it stays in view and clear of the wall when the door is open.

**No animation library.** A slide is a straight translation of the door's ordinary block models. One block entity, on the door's origin cell only, draws every cell's baked model moved sideways by the panel's offset. The blocks themselves render nothing. Parts of the panel inside the wall are hidden by the wall. The panel is centred in the jamb, so none of its faces lie on a block face, which would flicker. GeckoLib stays out, because a rig and a keyframe file would add a hard dependency to express one number.

**The server owns one motion record per door.** The block entity holds a copy of the door's structure and a `SlideMotion`: where the panel started, which way it is heading, the world tick it started, and how many ticks a full slide takes. Progress at any moment is worked out from the world clock, so the record only changes when the door is clicked. The record syncs with the block entity's update packet and with chunk data, so two clients draw the same slide and a joining client picks it up part way through. Clicking mid-slide starts a new record from wherever the panel is, which is why rapid clicks cannot leave the drawing and the door disagreeing.

The structure record in the attachment store stays the authority, as [ADR 0017](0017-a-multi-block-door-is-one-record-with-a-controller.md) set out. Everything that decides what the door does resolves the door from there. The block entity's copy exists only so the client can draw, because the attachment store never reaches the client. The copy is written once when the door is placed and never changes, since a door's shape never changes. A block entity whose copy names a different origin than its own position, for example after `/clone`, draws nothing rather than a second panel.

**Collision is in the blockstate, in quarter blocks.** Each cell carries `cover`, from 0 to 4 quarters of the cell the panel is in, on the pocket side. While the door moves, the server schedules one tick on the origin each game tick and writes any cover that changed. Because it is ordinary blockstate, clients get it through normal block updates and predict their own movement against the right shape without new packets. Cover is rounded up and taken from wherever the panel is at this tick or the next, whichever covers more, so collision stays ahead of the drawn panel between server ticks.

**The door checks before it closes on anyone.** Before a cell's cover goes up, the server looks for living or solid entities inside the new shape. If there is one, the door turns round and slides back open. It never pushes, damages, or traps. Opening only ever lowers cover, so opening can never trap anyone. Sliding back open skips the lock check on purpose: a door that was locked while it was closing still slides back rather than close on somebody, because not trapping anyone matters more than the lock.

**Slide speed is ticks per block, from 4 to 40.** Below 4 the panel moves more than a quarter block per tick, so collision would skip steps. Above 40 a five wide door takes ten seconds. Turning sliding doors off refuses new placements, and doors already standing snap open and shut instead of sliding, so turning it off never shuts anyone in or out.

## Consequences

The drawbacks accepted:

- **The panel is drawn by a block entity even when idle.** One block entity per door, not per cell, drawing up to twenty five models a frame. It never ticks. The alternative, chunk models while idle and the block entity only while moving, flickers at each hand over.
- **A cell rebuilds its chunk section when its cover changes.** A moving door writes cover to one column of cells every couple of ticks. That is the same order of work as a piston, and only while it moves.
- **Collision can lead the drawn panel by up to a quarter block, plus one tick of travel while closing.** Staying ahead keeps collision from trailing the panel, at the cost of the panel's edge feeling slightly ahead of where it looks.
- **The client's clock is not the server's.** The client draws using its own copy of the world time, which the server corrects every second. A lagging client can draw the panel a tick or two away from its collision.
- **A door built without its structure, by `/setblock` or `/clone`, is invisible and does not open.** Only the item builds the structure and the block entity's record.
- **A missing pocket block shows the panel.** The wall is checked at placement. If a player mines into the pocket afterwards, the panel shows through the hole when open. Refusing to open would jam the door for a cosmetic reason.
- **The pull handle is drawn on both ends of the leaf.** The textures are chosen by column rather than by which way the door slides, so the finger pull sits at both outer edges.
