# ADR 0121: Passive skills are read where their rule lives

- **Status:** Accepted
- **Date:** 2026-12-25

## Context

[Issue #439](https://github.com/grabartley/minecraft-heistcraft/issues/439) gives the six passive skills of the Ghost tree their effects, and [issue #441](https://github.com/grabartley/minecraft-heistcraft/issues/441) the five of the Con tree. They reach into heat, sight, lockpicking, movement, bodies, stuns, suspicion and pockets, which are owned by packages that must not depend on each other. The skill screen writes its text from the `values` of each rank, so an effect has to use the same numbers.

The shared library can also put an attribute modifier on a player straight from a skill's data. That would cover the sneaking speed and the safe fall with no code.

## Decision

**The `passive` package turns a player's skills into numbers, and each rule asks it for its own.** `GhostPassives` and `ConPassives` answer with plain numbers, such as the share of strain left. The class that owns the rule makes one call and keeps the rule. `passive` depends on no other part of the mod, so any package can use it.

**The usual number stays with its rule.** A rule passes in what it would use without the skill and gets that back for a player who has not learned it.

**Sneaking speed and safe fall come from `values` too, not from library attributes.** An attribute modifier adds to a base, so its data would say 0.15 and 0.3 where the screen says 45% and 60% of walking speed. The same fact would be in the file twice. `GhostMovement` works the modifier out from the value each tick instead, and only touches the attribute when it changed. This also takes the effect away at once when skills are turned off.

**Less heat is spread over the seconds of a sprint.** A second of sprinting adds 1 heat, which cannot be cut by a quarter. The world clock decides which seconds count, so 75% less heat is one heat every four seconds.

**Cuts to one number multiply, and stop at 80%.** `Cuts` holds the rule. The picking game applies it after every other ease, so the limit holds whatever eased the lock first.

**Cuts to tells travel with the tells.** `NoticeRules` multiplies whatever cuts a disguised player brings, so forged papers only have to add theirs to the list. `suspicionGain` is a server setting and not a cut, so the limit does not count it.

**The run remembers that a cover was blown.** `CoverLedger` only says whether a cover is burned right now, not how many times it was blown before. The player's `HeistDeeds` can, because they last until the vault re-arms and are saved with it. Every blown cover is recorded, whether or not the player knows Nothing To See, so learning it part way through a run does not buy a second chance. The heist clock also notes a blown cover, but it judges the plan: it marks the whole crew, and only while a clock is running.

**A pocket hold keeps the length it started with.** The client draws its ring from the length the server sends at the start. Swapping a wax tablet in or out changes the length, so it ends the hold.

**A takedown asks whether anyone catches the body.** The cosh and the fibre wire live in `stealth`, which must not know about vault guards. They fire `TakedownEvents.DROPPED` and `BodyCatching` in the vault answers. A caught guard makes no thwack and no rustle of leather. His keys stay quiet too, because a carried guard plays the carried clip, which has no sounds, and not the clip of his fall. The wire finishes at the start of the world tick, so a client hears of the death and of the carrier together. At the end of the tick the death goes out first, and his keys clatter before the carrier is known.

**A stun is told who caused it.** The cosh, the dart and the gas cloud pass the attacker to `Stuns`, which asks for the length. A gas cloud only stores its thrower's id, so the thrower is looked up when a creature breathes it in.

## Consequences

- A skill whose number changes needs only its data file changed. A new passive needs a method in `passive` and a call in its rule.
- Every online player's attributes are checked each tick. This is a few lookups and writes nothing unless a skill changed.
- Working out a player's skills takes about a microsecond, too long to repeat for every guard near a sneaking player. The awareness scan reads the sneaking range once for each player.
- A short sprint can add no heat at all, or one heat straight away, depending on where it falls on the clock.
- Sleep gas thrown by a player who has since logged out lasts the usual time.
- A guard wired outside a vault leaves no body, so there is nothing to catch there.
