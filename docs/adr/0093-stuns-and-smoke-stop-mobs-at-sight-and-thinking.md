# ADR 0093: Stuns and smoke stop mobs at sight and thinking

- **Status:** Accepted
- **Date:** 2026-12-18

## Context

The flashbang, the smoke grenade and the sleep gas grenade ([issue #293](https://github.com/grabartley/minecraft-heistcraft/issues/293)) have to work on every mob, vanilla and modded, not only on HeistCraft's guards. A flashed mob sees nothing for 4 seconds, a gassed mob sleeps for 60 seconds, and no one sees through smoke. Mobs pick targets in many ways: goal selectors, brains, sensors and their own code. Patching each of them would miss any mob we have not read.

## Decision

**Sight is cut at `LivingEntity.canSee`.** On the server, a mob that is blind or asleep sees nothing, and no mob sees through smoke. Every vanilla targeting path asks `canSee`, so one hook covers them all. Guards and the spyglass and blueprint checks use the same `Sight` rules.

**A sleeping mob does not think.** `MobEntity.tickNewAi` is cancelled while a mob sleeps, and the mob is held still. A blind mob still thinks and moves, but it cannot see.

**A stunned mob takes no target.** `setTarget` refuses a target while a mob sees nothing, and a stun drops the mob's current target and its brain's attack target.

**Bosses are never put to sleep.** The `heistcraft:bosses` entity tag, which includes `c:bosses`, exempts them. A flash still blinds them.

**Stuns are stored as entity attachments** holding the tick they end, so they survive a save.

## Consequences

- Any mob from any mod is stunned and blinded without extra code, and a mod that gets its target without `canSee` is the only gap.
- A mod that reads `canSee` for something other than targeting sees the same blindness. That matches what a blind mob should do.
- Nightborn has its own hold system and Volley and Nightborn have their own clouds. Moving stuns, holds and clouds onto shared modules is tracked in [issue #353](https://github.com/grabartley/minecraft-heistcraft/issues/353).
