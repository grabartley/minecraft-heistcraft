# ADR 0058: A failed pick is an event, and the alarm only listens

- **Status:** Accepted
- **Date:** 2026-10-31

## Context

[Issue #165](https://github.com/grabartley/minecraft-more-doors/issues/165) lets a lock ring when a pick fails on it. Picking had no hook for failure. `LockFeedback.give` sees most outcomes, but it also handles rattles and refusals that have nothing to do with picking, and a slip that keeps the pick does not go through it at all.

An alarm reaches doorbells and keyhole switches. Neither has any record of where it is.

## Decision

**`LockTamperEvents` is a Fabric event fired where a failure is decided.** `PuzzleResolution.slipped`, `PuzzleResolution.gaveUp`, and `PickAttempts.giveUp` each fire it once. Picking knows nothing about alarms, and later features can listen too.

**Only a pick the player lost or abandoned counts.** A `TAKEN_AWAY` ending fires nothing, because the lock being unlocked or a setting changing is not the burglar failing.

**`AlarmListener` does the rest, and is a separate class.** `AlarmDecision` is the pure yes or no, and the cooldown is keyed by the lock's position in its dimension.

**`alarmed` is a field on `DoorLock` with a default.** The codec reads it as optional, so a save from before this change loads as not alarmed. The item carries a `more-doors:alarmed` component. Fitting reads it, and `asItem` writes it back, so a removed lock stays alarmed.

**The alarm finds what it reaches in loaded chunks only, and keeps no index.** `AlarmReach` walks the block entities of the loaded chunks inside the radius for switches, and asks each chunk section whether it holds a doorbell before looking at a single block. An index would need keeping in step with every chunk load, block change, and binding, to save work that happens at most once per lock every 10 seconds. A switch in an unloaded chunk cannot give a signal anyway.

**The crafting recipe is a special recipe.** The result depends on the lock that goes in. Viewers show one worked example per metal, as [ADR 0046](0046-recipe-viewers-show-special-crafting-as-worked-examples.md) does for dyeing.

**The detail is flush with the lock's side.** It is one copper square, 0.03 of a model unit proud, on one side only. A copper lock uses exposed copper, so the detail still shows. A render shows it is plain from the side and nearly nothing head on.

## Consequences

Security Theatre goes to any player in range carrying the key, whoever set the alarm off.

A slip does not end a minigame attempt, so a player who keeps forcing a lock can set off a new alarm every time the cooldown ends.

Accepted drawback: alarm reach costs a walk over up to 169 chunks at the largest radius. It runs only when an alarm rings.

Accepted drawback: a doorbell rung by an alarm plays its chime but does not visibly press.
