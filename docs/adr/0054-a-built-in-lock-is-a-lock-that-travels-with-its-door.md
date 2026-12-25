# ADR 0054: A built-in lock is a lock that travels with its door

- **Status:** Accepted, amended by [ADR 0123](0123-settings-are-declared-once-on-the-shared-config-module.md), whose shared config module reads and offers the metal choices
- **Date:** 2026-10-31

## Context

[Issue #166](https://github.com/grabartley/minecraft-heistcraft/issues/166) gives vault and netherite doors a lock of their own. A door item must stay stackable until it is placed, and a broken door must keep its keys working. The `vault_hatch` that shares the rule does not exist yet.

## Decision

**A built-in lock is an ordinary `DoorLock`.** It sits in the same store and passes through the same gate, so keys, keyrings, picking, and redstone need no new code. What differs is when the lock arrives, and what breaking the door does.

**A `DoorDefinition` names a `BuiltInLockSlot`, and the slot names the setting.** `BuiltInLocks.slotOf` looks the block up by id in `ModDoors.DEFINITIONS`, so it holds no state of its own, and the client can ask too. A hatch joins by naming `VAULT_HATCH`, whose setting already exists.

**The id arrives at placement.** Nothing is stamped on an item until a door has been standing. `BuiltInLockPlacing.plan` is the pure decision, and `BaseDoorItem` applies it once the structure stands. The stack in hand is never touched, so the doors left in it stay stackable.

**A broken door carries its lock on the item.** It takes the `lock_id` component and a new `built_in_metal` component. Drops already happen before a door is removed, in `DoorStructureDismantler` and `BaseDoorBlock.onBreak`, so `BuiltInLocks.keptOnDrop` reads the lock while it is still in the store. It reads by the structure's origin, because a cell can lose its link before the drop is made. `LockBreakListener` drops no padlock for these doors, and to know that it now receives the removed block state.

**`dropLockOnBreak` follows the padlock rule.** `LockRemoval` decides for both. With it off, a locked door comes back with no id, and an unlocked door keeps its id. The issue says "off destroys the id", and LOCK-18 limits destroying to a locked door. The PRD wins, and BUILTIN-8 now says so.

**Whether a door counts as built-in is worked out, not stored.** It is true when the block has a slot and `builtInLocksEnabled` is on. So a padlock left on a vault door from before this change becomes its built-in lock, as BUILTIN-9 asks, and needs no migration. Switching the setting off makes every such lock an ordinary fitted one: drawn, and dropped as a padlock.

**An item with an id keeps its lock with the setting off.** The PRD says doors then place with no lock, but that would silently kill keys a player holds. It applies to new doors only, in line with LOCK-12.

**Metal settings use a new `ChoiceOption`.** It holds its choices as text, so it knows nothing of metals. The command takes one word and suggests the choices, and refuses anything else through the same `propose` as the screen. The screen shows a cycling button.

## Consequences

A saved world needs no migration: `DoorLock` did not change, and a config with no `builtInLocks` section reads as the defaults.

`LockApplication` and `LockUseDecision` take a `LockFitting` instead of a yes or no, because there are now two ways to refuse a padlock with two different messages.

Removing a built-in door in a way that gives no door back loses the id, along with the door. That covers creative mode, the wrong tool, and a command replacing the block. A fitted padlock on a door used to come back from the wrong tool. The keys go dead rather than the lock turning up on its own.

Accepted drawback: a door item with an id does not stack with one with another id, or with a new door. This is the point of the id.

Accepted drawback: two doors can share an id if a creative player places one id item twice. A key opens both, which does no harm.
