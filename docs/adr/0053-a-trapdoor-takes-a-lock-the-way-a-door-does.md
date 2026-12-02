# ADR 0053: A trapdoor takes a lock the way a door does

- **Status:** Accepted
- **Date:** 2026-10-31

## Context

[Issue #168](https://github.com/grabartley/minecraft-heistcraft/issues/168) lets a lock fit any vanilla or modded trapdoor. `TrapdoorBlock` is not a `DoorBlock`, so `LockAnchor`, the attachment cleanup, and the opening gate could not see one.

A trapdoor differs from a door in four ways that matter here:

- It is one cell, so the anchor is the block itself and there is no upper half to guard.
- It has no `setOpen`. Its private `flip` is what the hand and wind charges call, and `neighborUpdate` writes the state for redstone.
- A piston moves it. A piston destroys a door.
- It lies flat, so the door's lock placement does not apply.

## Decision

**The same store, gate, and click claim cover trapdoors.** `AttachmentHolders` is the one place that says what can hold an attachment. `LockAnchor`, `LockableDoors`, the cleanup, and `ClientLockUse` read it. A lock on a trapdoor is the same `DoorLock` in the same store, keyed by the trapdoor's own position.

**`TrapdoorOpeningMixin` applies the gate.** It cancels `flip` when that would open a refused trapdoor, and it wraps `neighborUpdate` the way `DoorOpeningMixin` does for doors: the write keeps `POWERED` and drops `OPEN`, and the toggle sound does not play. A locked trapdoor stands open if it was open, and can be shut, as [ADR 0023](0023-a-lock-anchors-to-one-cell-and-refusals-run-through-one-gate.md) says of doors. Unlocking under a live signal opens it through `DoorPowerSettling`, which calls `flip` through the `TrapdoorFlip` invoker.

**`trapdoorLocksEnabled` off works like `locksEnabled` off, for trapdoors only.** `TrapdoorLocks.rulesFor` gives the lock settings with locks switched off when the block is a trapdoor and the setting is off. The click claim, the opening gate, and the renderer all ask it, so nothing checks the setting twice. Fitted locks stay in the store.

**A piston carries the lock.** `PistonMoveMixin` already moved attachments with the blocks a piston moved. That path had nothing to carry until now, because doors are destroyed.

**The fitted lock is drawn with the existing model, laid flat.** `TrapdoorLockPose` is pure geometry. Shut, the lock lies on the leaf near the free edge, with its shackle towards the hinge, on both faces. Open, it stands on the leaf like a door's lock, with its shackle up. No new model was needed: a render of the laid-flat model reads as a padlock lying on the leaf.

## Consequences

The issue asks that a locked trapdoor refuses villagers. Vanilla villagers never open trapdoors, so there is nothing to refuse. Another mod's mob that calls `flip` is refused by the gate. One that writes the block state directly is not, which is also true of doors.

An open lock changes which physical face it sits on. A vanilla open trapdoor does not model a real rotation about its hinge, so the open pose does not follow from the shut pose by turning it. A trapdoor has no swing animation, so the lock jumps with the leaf.

Accepted drawback: a mixin on `flip`, a private vanilla method, has to be rechecked on every Minecraft update. The injection and the invoker are required, so a moved target fails at startup.

Accepted drawback: another mod's trapdoor that overrides `onUse` or `neighborUpdate` without calling vanilla is not stopped by this mixin. `LockUse` still claims a click on a locked one.
