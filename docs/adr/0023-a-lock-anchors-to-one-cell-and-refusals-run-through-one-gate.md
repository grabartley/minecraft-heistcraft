# ADR 0023: A lock anchors to one cell, and every refusal runs through one gate

- **Status:** Accepted
- **Date:** 2026-09-18

## Context

[ADR 0001](0001-position-keyed-attachment-store.md) put per-door state in a position-keyed store so that a vanilla door can carry behaviour without becoming a modded block. [ADR 0005](0005-unlocking-and-opening-are-separate.md) fixed the interaction model a locked door has to honour. [ADR 0009](0009-attachments-leave-with-their-door.md) made an attachment leave when its door leaves, and said the policy for what a removal *does* belongs to the attachment type rather than to the mechanism.

Fitting a real lock to a real door ([issue #47](https://github.com/grabartley/minecraft-more-doors/issues/47)) is where those three meet, and it raises two questions none of them answered: **which** of a door's cells holds the lock, and **who** gets told the door will not open.

## A lock anchors to one cell, and every part of a door resolves to it

A `DoorLock` record carries the lock's id, its metal, and whether it is latched. One door is one entry in the store, and `LockAnchor` is the only thing that decides which position that entry sits at: a multi-block door anchors to its structure origin, a plain door to its lower half.

Every consequence the issues asked for falls out of that rather than being arranged separately. Clicking any part of a wide door finds the same lock. Breaking any part gives back exactly one lock rather than one per block. The upper half of a vanilla door and its lower half are the same lock, because they are the same anchor.

**The anchor has to be a cell the door never vacates.** A multi-block leaf swings by moving its blocks ([ADR 0018](0018-a-leaf-is-one-door-and-it-swings-by-moving.md)), and cleanup fires on block replacement, so an anchor that empties mid-swing is an anchor whose lock the door throws away by opening. The hinge column's bottom cell is the one the leaf never leaves, and it is already the structure origin.

That was true of the geometry and not of the code: the swing cleared every closed-footprint cell and then re-placed the open footprint, so cells common to both looked briefly empty. `DoorStructureToggle` now leaves the shared cells alone and writes the new state straight over them, so a swing never reads as a removal. Every attachment type gains that, not just locks.

## Every refusal runs through one gate

A locked door is refused by `DoorOperationGates`, a list of `DoorOperationGate` in the `door` package that the lock system registers itself into at startup.

The alternative was to check the lock at each place a door can open, and there are more of those than there look to be: the hand, redstone through vanilla's `neighborUpdate`, villagers pathing through `setOpen`, and the multi-block toggle. Four checks is four chances for the next opener to be the one nobody guarded. One gate in front of `setOpen` and `neighborUpdate` covers the vanilla paths, and the multi-block toggle asks the same gate.

Vanilla's redstone path writes `POWERED` and `OPEN` in a single `setBlockState`, so the gate cannot simply cancel it: cancelling would strand `POWERED` out of step with the signal and leave the block state lying about the signal reaching it. The gate strips the `OPEN` half of that write and leaves `POWERED` to vanilla, and suppresses the open sound and the `BLOCK_OPEN` game event that would otherwise announce a door that did not open.

Because `POWERED` stays true under the refusal, a door unlocked while the signal is still standing has nothing left to react to: vanilla's update and the multi-block one both early-return when the recorded power already matches the signal. Unlatching therefore settles the door against the signal itself rather than waiting for the next edge, so unlocking under a live signal opens the door there and then instead of needing the redstone cycled again.

The gate refuses **opening** only, and the refusal is conditioned on the door being shut at that moment rather than on the write wanting `OPEN` to be true. A latched door that happens to stand open can still be shut, and is never slammed shut by a signal arriving at it, because trapping or forcing a door was not what locking it was meant to do.

Keeping the gate in the `door` package rather than the `lock` package means knocking and sliding doors can refuse an opening later without the door code learning what a lock is.

## Breaking the door is how a lock comes off

There is no removal tool and no unfitting interaction ([issue #55](https://github.com/grabartley/minecraft-more-doors/issues/55)). A lock comes back when its door is broken, with its id intact, so its old keys still work on the next door it goes on.

This is honest about what a lock ever protected. Any player could already break any vanilla door, so making destruction the removal path takes nothing away, and it is the escape hatch for a netherite lock whose key is gone: netherite is the tier lockpicking will not open.

There is one drop point, the attachment listener from [ADR 0009](0009-attachments-leave-with-their-door.md), and every route reaches it (a built-in lock leaves with its door instead, see [ADR 0054](0054-a-built-in-lock-is-a-lock-that-travels-with-its-door.md)): a player breaking the door, an explosion, a piston pushing into it, another block replacing it, and anything calling `setBlockState` directly. `PlayerBlockBreakEvents` is used only to record who is breaking, because the listener has no other way to know the breaker is in creative and should get nothing, the way vanilla gives nothing.

`dropLockOnBreak false` makes breaking a **latched** door destroy its lock, for a server that wants lock removal to cost something. A door left unlocked gives its lock back either way, because destroying it there punishes tidying up rather than forcing a door.

## Switching the system off keeps the locks

`locksEnabled false` stops locks being fitted and stops existing ones being enforced. It does **not** clear the store: re-enabling brings every lock back as it was, latched doors still latched.

Clearing would turn one mistyped command into an irreversible unlocking of every door on a server. A server moving to a claim mod wants its locks to stop getting in the way, not to lose them.

## Consequences

- A vanilla door gains no block entity, no block state, and no tick cost from being locked. The cost is one map lookup per door interaction.
- The client is told which doors carry locks so it can draw them: a snapshot on join and on changing dimension, and a delta whenever a lock is fitted, latched, lost, or carried elsewhere. Doors nobody has locked cost nothing to sync, and the drawable set is replaced wholesale rather than mutated, so the render thread never reads a half-applied packet.
- Relocation gained a listener hook of its own. An attachment that a piston carries is not a removal, and an attachment type that mirrors itself to clients has to hear about the move; without that hook the mirror would go stale silently. Vanilla pistons destroy doors rather than carrying them, so today no lock takes that path, but the hook is what stops the next mover from being the one nobody guarded.
- The lockpick row of ADR 0005's table is answered by [ADR 0024](0024-abandoning-an-attempt-is-the-failure-that-breaks-a-pick.md), which added the lockpick and timed picking on top of this gate. Sneaking at a locked door without a key still reports that there is no key; holding a pick starts an attempt instead, and the gate is what the pick is working against.
