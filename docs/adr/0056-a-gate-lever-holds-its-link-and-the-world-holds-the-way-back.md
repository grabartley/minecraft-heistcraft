# ADR 0056: A Gate Lever holds its link, and the world holds the way back

- **Status:** Accepted
- **Date:** 2026-10-31

## Context

[Issue #187](https://github.com/grabartley/minecraft-more-doors/issues/187) stops padlocks fitting a portcullis and adds a lever that raises and lowers it with no wire. A lever must always show the real state of its gate, however the gate moved, and the issue says not to poll.

That needs two directions. A pull goes from lever to gate. A gate that moves must find every lever that points at it. A lever can be in another chunk from its gate, or not loaded at all.

## Decision

**The lever's block entity holds the link.** It stores the origin of the portcullis. The same dimension is enforced when placing, so a position is enough.

**`GateLeverLinks` holds the way back.** It is a per-world saved state from a gate's origin to its levers. It does not live on the portcullis block entity, because that would change the saved form of every sliding door, and it would be lost if a gate was replaced under its levers. The block entity is the truth about what a lever links to. A lever removes itself from `GateLeverLinks` when it is removed.

**A gate tells its levers when it heads somewhere.** `DoorStructureToggle.announce` is already the one place every motion passes through, including a gate that turns back from someone standing under it. It calls a new `onHeading` on the door, and the portcullis passes that to `GateLeverStates.follow`. A lever shows where the gate is heading, not how far along it is.

**A lever that missed a move catches up when it loads.** A gate can move while a lever's chunk is unloaded, or a lever can load before its gate. `GateLeverCatchUp` listens for either block entity loading and queues a settle for the next tick, because the event fires in the middle of loading a chunk.

**The handle moves on the client only.** The block model is the base, and `GateLeverRenderer` draws the handle. `GateLeverBlockEntity` notes the world time when it sees `raised` change, and `GateLeverSwing` turns the time since then into an angle. Nothing extra is synced.

**A pull takes the normal path.** It calls `DoorStructureToggle.setOpen`, so the opening gate refuses a locked portcullis, and SLIDE-11 applies when it closes. It leaves `POWERED` alone, so `DoorStructureRedstone` sees no change until the signal next changes. That is GATE-9.

**The second pull of a tick is ignored.** Without this, two players pulling together would raise and lower the gate at once, which would look like nothing happened. The gate's motion records the tick it started.

**A linked item must be placed, and an unlinked one cannot be.** A lever cannot be linked once placed, so an unlinked lever would be a dead block. Linking sets the component on the whole stack, so one stack can make every lever for a gate.

**A portcullis gets its own fitting and its own message.** `LockFitting.WORKED_BY_A_LEVER` sits beside `NOT_LOCKABLE`. The saloon door's message explains why a saloon door refuses.

## Consequences

A portcullis that already has a lock keeps it, along with keys and picking, until it is broken and the lock drops. A lever will not raise it while it is locked.

A lever in an unloaded chunk shows the wrong state for as long as nobody can see it.

`GateLeverLinks` can hold a stale lever if another mod removes the block without the usual block update. `follow` skips anything that is not a lever, so that costs one failed lookup.

Accepted drawback: the link and the way back are two records of one fact. Only `GateLeverStates` writes them, and each is rebuilt from nothing else, so a damaged saved state loses followers until a lever is placed again. A pull still works, because it reads the block entity.

Accepted drawback: the handle's swing starts from one end of its travel. A pull that reverses a lever mid swing jumps. A swing lasts six ticks.
