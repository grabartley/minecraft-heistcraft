# ADR 0041: A lock claims the click before any door sees it

- **Status:** Accepted
- **Date:** 2026-10-01
- **Supersedes:** the list of pipeline callers, and the locking and knocking examples, in [ADR 0007](0007-one-interaction-pipeline-for-doors.md)

## Context

[ADR 0007](0007-one-interaction-pipeline-for-doors.md) said two things call `DoorInteractionPipeline`: `BaseDoorBlock#onUse` for the mod's own doors, and a single mixin on the vanilla door for every other door. It named locking and knocking as features that would share the right-click through the pipeline.

None of that was built. No mixin on the vanilla door's `onUse` exists, locking is not a handler, and knocking is not a right-click. Locks are handled by `LockUse`, a Fabric `UseBlockCallback`.

Locks have to work on every `DoorBlock`: vanilla doors, this mod's doors, and other mods' doors that extend it. Reaching all of them through the pipeline would need a mixin into `DoorBlock#onUse`, which only catches doors that do not override it. `BaseDoorBlock` and `SaloonDoorBlock` override it, and other mods' doors can too.

Locking is also a sneaking right-click with a key in hand ([ADR 0005](0005-unlocking-and-opening-are-separate.md)), and vanilla never calls a block's `onUse` when a sneaking player holds an item. A handler inside `onUse` would never see that click.

`UseBlockCallback` already runs at the right point. Fabric fires it at the start of a player's block interaction, before the block's `onUse` and before the held item's `useOnBlock`, for every block, and a result other than `PASS` ends the interaction there.

## Decision

Lock interactions are claimed by `LockUse` through `UseBlockCallback`, ahead of any door's own handling. They are not a pipeline handler.

The order of a right-click on a door is:

1. `LockUse` runs first, on every `DoorBlock`. It claims the click only when the result is a lock action: fitting a lock, locking, unlocking, starting a pick, refusing a locked door, or telling the player they have no key, are already picking, or that locks are disabled. Anything else passes, so a door with an unlocked lock opens as normal. Saloon doors cannot take a lock.
2. If the click was passed, the block's `onUse` runs. For this mod's doors that resolves the door's `DoorInteractionPipeline`, and the first handler that does not pass stops the chain. `BaseDoorBlock` and `SaloonDoorBlock` are the only callers.
3. A vanilla door, or another mod's door, opens through its own `onUse`. The pipeline is never involved.
4. Other ways of opening a door, from the pipeline, redstone, a villager, or a pet, are checked against `DoorOperationGates`. `LockOpeningGate` there refuses to open a locked door. `DoorOpeningMixin` applies the gates to `DoorBlock#setOpen` and `neighborUpdate`, and the pipeline's own toggles and pet doors check the same gates.

Knocking is outside all of this. It is an attack, not a use, and is handled by `AttackBlockCallback` ([ADR 0031](0031-a-knock-is-the-first-hit-of-an-empty-hand.md)).

## Consequences

A lock is checked in two layers. The click claim decides what a player's right-click does. The opening gate keeps a locked door shut against everything else that opens doors. A vanilla door's own `onUse` is not gated, because step 1 has already refused a click on a locked door before it runs. The client follows the same click order when it withholds its prediction at a locked door ([ADR 0029](0029-the-client-withholds-its-prediction-at-a-locked-door.md)).

The pipeline keeps the job it does well: ordering the behaviour of this mod's own doors, such as multi-block opening, Dutch door rows, and saloon swings.

Accepted drawbacks: there are now two places that decide what a right-click on a door does, and the lock one is not visible from the pipeline's handler list. This record is where the order between them is written down. Another mod that also registers a `UseBlockCallback` may run before or after `LockUse`, depending on registration order, which the pipeline would not have allowed. A door that does not extend `DoorBlock` is not seen by `LockUse` or the gates at all. [ADR 0053](0053-a-trapdoor-takes-a-lock-the-way-a-door-does.md) adds `TrapdoorBlock` to what they see.
