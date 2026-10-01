# ADR 0041: A lock claims the click before any door sees it

- **Status:** Accepted
- **Date:** 2026-10-01
- **Supersedes:** the list of pipeline callers and the locking example in [ADR 0007](0007-one-interaction-pipeline-for-doors.md)

## Context

[ADR 0007](0007-one-interaction-pipeline-for-doors.md) said two things call `DoorInteractionPipeline`: `BaseDoorBlock#onUse` for the mod's own doors, and a single mixin on the vanilla door for every other door. It named locking as a feature that would join the pipeline as a handler.

Neither of those was built. The mixin on the vanilla door's `onUse` does not exist, and locking is not a handler. Locks are handled by `LockUse`, a Fabric `UseBlockCallback`.

Locks have to work on every door: vanilla doors, this mod's doors, and doors from other mods. Reaching all of them through the pipeline would need a mixin into `DoorBlock#onUse`, which only catches doors that do not override it. Several of this mod's own blocks override `onUse`, and other mods' doors can too. Locking is also a sneaking right-click with a key in hand ([ADR 0005](0005-unlocking-and-opening-are-separate.md)), and vanilla never calls a block's `onUse` when a sneaking player holds an item. A handler inside `onUse` would never see that click.

`UseBlockCallback` already runs at that point. Fabric fires it at the start of a player's block interaction, before the block's `onUse` and before the held item's `useOnBlock`, for every block, and a result other than `PASS` ends the interaction there.

## Decision

Lock interactions are claimed by `LockUse` through `UseBlockCallback`, ahead of any door's own handling. They are not a pipeline handler.

The order of a right-click on a door is:

1. `LockUse` runs first, on every door. It claims the click when the door has a lock or the player is fitting one: fitting a lock, locking, unlocking, starting a pick, or refusing a locked door. Otherwise it passes.
2. If the click was passed, the block's `onUse` runs. For this mod's doors that resolves the door's `DoorInteractionPipeline`, and the first handler that does not pass stops the chain. `BaseDoorBlock` and `SaloonDoorBlock` are the only callers.
3. A vanilla door, or another mod's door, opens through its own `onUse`. The pipeline is never involved.

Knocking is outside both. It is an attack, not a use, and is handled by `AttackBlockCallback` ([ADR 0031](0031-a-knock-is-the-first-hit-of-an-empty-hand.md)).

## Consequences

A lock works on any door without a mixin into any door class, and a locked door is refused before its own code runs, whoever wrote that code. The client follows the same order when it withholds its prediction at a locked door ([ADR 0029](0029-the-client-withholds-its-prediction-at-a-locked-door.md)).

The pipeline keeps the job it does well: ordering the behaviour of this mod's own doors, such as multi-block opening, Dutch door rows, and saloon swings.

Accepted drawbacks: there are now two places that decide what a right-click on a door does, and the lock one is not visible from the pipeline's handler list. This record is where the order between them is written down. Another mod that also registers a `UseBlockCallback` may run before or after `LockUse`, depending on registration order, which the pipeline would not have allowed.
