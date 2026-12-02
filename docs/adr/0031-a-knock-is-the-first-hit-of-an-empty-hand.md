# ADR 0031: A knock is the first hit of an empty hand

- **Status:** Accepted
- **Date:** 2026-09-30

## Context

Knocking needs an input. Right-click already opens a door, and sneak right-click already locks, unlocks, and picks one ([ADR 0005](0005-unlocking-and-opening-are-separate.md)). A new key binding would work, but it would be a control a player has to discover, and it would need a new client-to-server packet.

The one input a door does nothing useful with is a hit. An empty-handed hit on a door starts breaking it, very slowly, and a tap that is released at once breaks nothing. [Issue #38](https://github.com/grabartley/minecraft-heistcraft/issues/38) asked for knocking on the first hit and breaking only on sustained holding.

## Decision

**A knock is the server seeing a player start to break a door with an empty main hand.** The mod listens to Fabric's `AttackBlockCallback`, which the server fires when the client sends the start-breaking action. Fabric fires that callback before vanilla checks reach or game mode, so the knock checks both itself: the player must be within reach of the block and allowed to break it, before the block is even read. Then, if the block is any `DoorBlock`, the hand is empty, the player is not in creative or spectator, and knocking is on, the door knocks. The callback always returns `PASS`, so breaking starts exactly as it would have. A tap knocks and is released before any damage lands. A held hit knocks once and then breaks the door at vanilla's normal speed.

**The knock sound follows the door's sound group.** Glass groups knock like glass, metal and copper groups like metal, stone and deepslate groups like stone, and everything else like wood. Reading the group rather than a list of door names means a vanilla door, a door from another mod, and a style added later all pick a sound without being listed. It also meant the glass door had to report glass in the first place: its block set type was oak, and a door's block set type overrides the sound group in its settings ([issue #105](https://github.com/grabartley/minecraft-heistcraft/issues/105)). The glass door now has its own `heistcraft:glass_door` block set type, with oak's open and close sounds and glass for everything else.

**A player knocks at most once every four ticks.** Clicking as fast as a mouse allows would otherwise fill the air with knocks. Five knocks a second is faster than anyone knocks on a real door.

## Consequences

Knocking needs no new control and no new packet from the client. It works on locked doors, because hitting a door never passes through the lock gate, and on every cell of a wide door, because each cell is a `DoorBlock`.

The drawbacks accepted:

- **Creative players cannot knock.** A creative hit breaks the door at once, so there is nothing left to knock on. Knocking there would mean refusing the break, which is the one thing [KNOCK-2](../prd.md) forbids.
- **Adventure players cannot knock.** An adventure player may not hit a block they cannot break. An honest client never sends the hit, and the server refuses one that does.
- **Holding a hit to break a door also knocks once.** The start of a break and a knock are the same event. A player breaking their own door makes one knock on the way.
- **A tool in hand never knocks.** A player with an axe out is breaking the door, not asking to be let in.
