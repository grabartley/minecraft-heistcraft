# ADR 0117: The grappling hook rides on the shared grapple

- **Status:** Accepted
- **Date:** 2026-12-24

## Context

[Issue #328](https://github.com/grabartley/minecraft-heistcraft/issues/328) adds the grappling hook, KIT-5 in the PRD. [ADR 0088](0088-heist-gear-ships-before-the-systems-it-feeds.md) held it back so that this mod would not write a second copy of Volley's pull. The shared `grapple` module now finds the ledge, moves the player, draws the rope and spares the fall.

## Decision

**HeistCraft only decides when a pull starts and what it costs.** The item asks the module for the ledge the player looks at. The server starts the pull and plays the sounds and clips. No pull, rope or fall code is in this mod.

**The use is spent when the pull ends.** A pull that something blocks, or that runs out of time, costs nothing and ends the cooldown. This can happen to a player on a slow connection, and they should not pay for it. Every other ending costs one use, letting go included. The hook also stays in the hand until its last pull is over, instead of breaking in mid-air.

**A loot bag slows the pull by the share it slows walking.** The top speed and the acceleration are both cut by 10% or 25%. The numbers come from the bag's own rules, so a change there changes both.

**Range belongs to the item, not to the rules of the pull.** The Boarding Hook, a vault unique, reaches 32 blocks. It can be the same item class with another number.

**The client works out the mark on its own.** The module gives the same ledge on both sides, so the ring round the crosshair needs no message. It is checked once a tick, and only while a hook is held and ready.

**The hook leaves the launcher while the rope is out.** A second item model without the hook is shown while the riding clip plays, so every player nearby sees it.

## Consequences

- With an unloaded bag, 24 blocks takes about 0.7 seconds. With a full one it takes longer than the second the PRD gives an unburdened player.
- A player on a slow connection starts moving a moment after the shot is heard.
- The clips are placeholders until [#368](https://github.com/grabartley/minecraft-heistcraft/issues/368) replaces them.
