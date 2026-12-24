# ADR 0116: The server times a glass cut

- **Status:** Accepted
- **Date:** 2026-12-24

## Context

[Issue #428](https://github.com/grabartley/minecraft-heistcraft/issues/428) adds a glass cutter, held against glass for 2 seconds to take it out whole. Letting go or looking away has to start the cut again, nothing may hear it, and everyone nearby should see the line grow round the glass. The museum case in [#310](https://github.com/grabartley/minecraft-heistcraft/issues/310) opens with the same tool in 8 seconds.

## Decision

**The server runs the cut and tells each client once.** The server checks every tick that the player is still aiming at the same block and that it can still be cut, and counts the ticks. The aim is taken from where the player looks now, not from the tick before. It sends one message when a cut starts, one when it ends, and one to a player who walks into view part way through. Clients count along by themselves in between to draw the line and the ring. A client that says it cut for 2 seconds is never believed, because it is never asked.

**The glass is broken the way a player breaks it, but not by breaking it.** Spawn protection, adventure mode and the event that protection mods listen to are all asked first, and the event that says a block was broken is sent after. The block itself is just removed. The game's own breaking plays a smash and shakes nearby sculk, and gives no glass back.

**Sculk is kept from hearing the tool being used.** The game sends a vibration when any player starts or stops using an item. That is dropped while the item is a glass cutter, in the mixin that already keeps thrown noisemakers quiet. Picking up the glass is hushed the same way as picking a pocket.

**A block can say how it is cut.** `CuttableGlass` is an interface with two methods: how many ticks the cut takes, and what happens at the end. The museum case will implement it, so its 8 seconds and its open door do not need a change to the tool. The same permission checks run before it opens. Any other block is cut in 2 seconds if it is in `c:glass_blocks` or `c:glass_panes`, so glass from other mods works, unless it is glass that cannot be mined.

**Doors and hatches are refused by what they are, not by a list.** A pack can put a glass door in the glass tag, and lifting out one block of a big door would leave a broken one. This is checked before `CuttableGlass`, and it covers every `StructureBlock`, so a block that is to be cut open, such as the museum case, must not be one.

## Consequences

- With a slow connection the line appears a moment after the button is pressed, because the client waits for the server.
- The player next to the glass, and anyone within 8 blocks, can hear a soft scratching. Guards cannot.
- A glass block from another mod is given back as its pick item, so one that keeps its own data inside comes back as a plain one.
