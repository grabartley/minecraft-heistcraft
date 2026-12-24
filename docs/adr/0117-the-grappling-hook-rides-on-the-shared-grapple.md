# ADR 0117: The grappling hook rides on the shared grapple

- **Status:** Accepted
- **Date:** 2026-12-24

## Context

[Issue #328](https://github.com/grabartley/minecraft-heistcraft/issues/328) adds the grappling hook, KIT-5 in the PRD. [ADR 0088](0088-heist-gear-ships-before-the-systems-it-feeds.md) held it back so that this mod would not write a second copy of Volley's pull. The shared `grapple` module now finds the ledge, moves the player, draws the rope and spares the fall.

## Decision

**HeistCraft only decides when a pull starts and what it costs.** The item asks the module for the ledge the player looks at. The server starts the pull and plays the sounds and clips. No pull, rope or fall code is in this mod.

**The use is spent at launch and given back if the pull fails.** A pull that something blocks, or that runs out of time, gives the use back and ends the cooldown. This can happen to a player on a slow connection, and they should not pay for it. Every other ending keeps the use, letting go included. Paying first means that dropping the hook in mid-air does not make the shot free. A hook that is dropped or moved in the inventory may not get its use back. The last use leaves a spent hook in the hand, which breaks when the pull is over instead of in mid-air. A spent hook that was dropped or kept through a log out breaks when it is next used, and does not fire.

**What holds a player still also stops the hook.** A player who is downed, netted, choked by a fibre wire or carrying a body cannot fire. If one of these happens during a pull, the pull stops there and the use stays spent.

**A loot bag slows the pull by the share it slows walking.** The top speed and the acceleration are both cut by 10% or 25%. The numbers come from the bag's own rules, so a change there changes both.

**Range belongs to the item, not to the rules of the pull.** The Boarding Hook, a vault unique, reaches 32 blocks. It can be the same item class with another number.

**The hook is heard as far as it reaches.** The reel and the catch carry a little past the range, so the player who fires always hears the hook land.

**The client works out the mark on its own.** The module gives the same ledge on both sides, so the ring round the crosshair needs no message. It is checked once a tick, and only while a hook is held and ready.

**The hook leaves the launcher while the rope is out.** A second item model without the hook is shown while the riding clip plays, so every player nearby sees it.

## Consequences

- With an unloaded bag, 24 blocks takes about 0.7 seconds. With a full one it takes longer than the second the PRD gives an unburdened player.
- A player on a slow connection starts moving a moment after the shot is heard, and the pull takes longer. At a ping of 150 ms, 24 blocks takes 23 ticks, which is just over a second.
- Volley's grapple arrow still runs its own pull, which this mod cannot see. Two players can use one each at the same time. A player who fires the hook while the arrow is still pulling them lands on the ledge, but the arrow can then drag them off it, without fall damage. [grabartley/minecraft-volley#259](https://github.com/grabartley/minecraft-volley/issues/259) moves the arrow to the shared grapple, where a new pull replaces the old one.
- The clips are placeholders until [#368](https://github.com/grabartley/minecraft-heistcraft/issues/368) replaces them.
