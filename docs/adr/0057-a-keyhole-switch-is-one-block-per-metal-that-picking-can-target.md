# ADR 0057: A keyhole switch is one block per metal that picking can target

- **Status:** Accepted
- **Date:** 2026-10-31

## Context

[Issue #164](https://github.com/grabartley/minecraft-more-doors/issues/164) adds a plate that gives a redstone signal for the right key. Picking was written around doors: an attempt holds a position, and `PuzzlePicking`, `PickAttempts`, and `PuzzleResolution` each read and wrote `DoorLocks` at it.

A key has to work from any inventory slot, and sneaking has to latch. Vanilla skips a block's `onUse` when a player sneaks with an item in hand.

## Decision

**One block per metal.** `gold_keyhole_switch` to `netherite_keyhole_switch`, the same way locks are named. A single block would need a metal stored on the item and read in recipes, models, and the creative tab, and every viewer would need teaching about it. Five blocks share one block entity type and two parent models.

**The id lives in the block entity, and the item carries it through the loot table.** The block entity reads and writes `lock_id` as a component, so vanilla copies it onto a placed block. The loot table uses `copy_components`, so a broken plate comes back bound. That is the same path a shulker box uses.

**`KeyholeUse` claims the click from `UseBlockCallback`.** That event comes before the sneak check, so a sneaking player with a key is heard. It answers on the client too, so a held block is not placed on the plate.

**Picking talks to `PickTargets`.** It is the one class that knows a target can be a door lock or a block entity that implements `PickTarget`, which is what the switch does. It answers three questions: what is here, is it still pickable, and what happens when it springs. A switch appears to the picking code as a locked `DoorLock` made on the spot from its id and metal, so `PuzzleAttempt`, tiers, wear, and both picking modes need no change. `LockAnchor` and `DoorLocks` do not change, and door behaviour is the same.

**The block reads `keyholesEnabled` when asked for power.** A switch with the setting off gives no signal, whatever state it is in.

**Turn The Key is credited by nearness in place and time.** A door opened by redstone has no opener, and a signal can pass through repeaters. `KeyholeCredits` notes who used a switch. A door that opens with no opener within 40 ticks and 32 blocks credits them. A `DoorOpenings` listener and the door mixin both report it.

## Consequences

The recipe is shapeless per metal. A lock with an id is accepted, and the id is lost, as SWITCH-1 says. Any key made for that lock stops being useful for it, but keeps working on the door it was fitted to.

Turning `keyholesEnabled` off does not send a block update. A latched switch stops powering a door the next time something around that door updates, not at the moment the setting changes.

Accepted drawback: Turn The Key can be earned by a redstone door that happens to open near a switch just after it is used. The credit is harmless, and the alternative was a trace through every redstone path.

Accepted drawback: a switch being picked has no minigame art of its own. The plate uses the same screen as a lock of its metal.
