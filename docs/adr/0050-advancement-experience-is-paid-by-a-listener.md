# ADR 0050: Advancement experience is paid by a listener, and one criterion carries the simple milestones

- **Status:** Accepted
- **Date:** 2026-10-31

## Context

[Issue #160](https://github.com/grabartley/minecraft-more-doors/issues/160) adds the advancement tab. Goals give 50 experience and challenges give 100, and both amounts are settings that can be 0. An advancement's JSON can state a reward, but that number is fixed in a data file and cannot read a setting.

Fabric API has no event for an advancement being earned.

The tab also needs many custom triggers. A later feature must be able to add its own without touching what is already there.

## Decision

**A mixin on `PlayerAdvancementTracker.grantCriterion` pays the experience.** It injects at the call to `AdvancementRewards.apply`, which runs once, at the moment an advancement completes. `AdvancementExperience` then reads the frame and the live `advancements` settings. It pays only for advancements in the `more-doors` namespace, so another mod's goal is left alone. The JSON files state no rewards.

**Anything with no details goes through one criterion.** `more-doors:milestone` takes a `DoorMilestone` name. A later feature adds one enum value and one JSON file. Only events with something to compare get their own criterion: `door_placed` for size, `door_opened` for motion, `lock_action` for what was done, and `lock_picked` for metal.

**Each event fires at the one place that already decides it.** `LockFeedback.give` hands every lock outcome to `LockAdvancements`, so a timer pick and a minigame pick count the same with no extra code. `DoorStructureToggle.announce` is the single point every door motion passes through when it opens, including silent doors. It tells `DoorOpenings`, whose listener fires the criterion, before the silent check.

## Consequences

Experience follows the settings at the moment an advancement is earned. Changing a setting does not pay or claw back anything for advancements already earned.

`/advancement grant` also pays, the same way a vanilla JSON reward would.

Accepted drawback: a mixin on a vanilla method has to be rechecked on every Minecraft update. The injection is required, so a target that moves fails at startup rather than silently paying nothing.

Accepted drawback: Door Hoarder lists every style in its JSON, because vanilla's `inventory_changed` needs one criterion per step. A new door has to be added there too. `AdvancementTreeGameTest` fails if one is missed.

Crossing a drawbridge is read from `onEntityCollision` rather than `onSteppedOn`. The deck is 3/16 of a block thick, and vanilla looks 0.2 below the feet for `onSteppedOn`, so that call lands on the block under the deck.
