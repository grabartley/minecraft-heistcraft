# ADR 0118: Only the Counting Order minds a robbery

- **Status:** Accepted
- **Date:** 2026-12-24

## Context

[Issue #423](https://github.com/grabartley/minecraft-heistcraft/issues/423) stops villagers and iron golems from caring who robs the Order. Until now they watched vaults, added heat, raised their prices and hunted wanted players ([ADR 0096](0096-per-watcher-awareness-replaces-instant-sight.md), [ADR 0097](0097-wanted-levels-are-a-record-per-player-fed-by-witnesses.md)). In return a wanted player is noticed twice as fast by the Order from level 1, and from level 2 brings one more Turnkey with each squad. Thefts from a village are planned, and there villagers and golems will be the ones who watch.

## Decision

**Whoever runs a scan says who is watching.** `Onlookers` has two groups, the Order and a village. The vault scan always asks for the Order. A village theft will call the same scan with the other group. A setting on each villager, or a check for a nearby vault, would have left the rule spread over every place that asks who can see a player.

**The rest of the mod learns about a wanted face through a lookup.** `KnownFaces` in the awareness package answers whether a player is known or notorious, and the wanted package fills it in when it registers. Awareness and vaults still do not import wanted, as ADR 0097 set out. With wanted levels off, every player is a stranger.

**Only the Order knows a face, and only in plain sight.** The doubling applies to what a guard notices about an undisguised player. It does not touch the tells of a disguise, because an intact disguise hides who the player is.

**Heat remembers who caused it.** Every change to heat names a player or nobody. The vault keeps the last player whose act raised it, until the heat is gone or the vault re-arms. A bell rung by a Bellringer is then still put down to the thief who made it happen. A guard's body or blood, or a guard who wakes, is put down to the player who hurt that guard, and to the last player who raised the heat only when nobody knows who that was. A player's blood is put down to whoever drew it, or to the player who bled if no other player did. The name is saved, so an alarm that runs across a restart keeps it. It is a player id, so it still counts if that player has logged off. A charge, a drill, anything thrown and a sleeping guard each carry the id of the player behind them for the same reason.

**The level is read when a squad answers.** A player who reaches level 2 during an alarm meets the bigger squads from then on.

**The extra Turnkey comes after `enemyScale`.** The PRD says one more for each squad, so a low scale must not round it away and a high one must not turn it into three.

**A mask does not stop the extra Turnkey.** The PRD gives the mask as an exception for being noticed and not for squads.

**Only a Fence ends an open trade.** A new wanted level used to close any trade screen, because every villager's prices moved with it. Now only a Fence prices anything by wanted level, so only his closes.

**A golem still turns to face a gunshot.** That is hearing, not taking sides, as [ADR 0115](0115-gunfire-is-heard-by-what-is-in-range.md) says. It shared a mixin with the grudge, so it now has its own.

## Consequences

- A robber no longer has to worry about a village beside a vault, which makes those vaults easier.
- Hurting a villager in front of a guard costs nothing with the Order. The village answers for itself, as in vanilla.
- In a crew, one notorious player makes every squad bigger if theirs was the last act to raise the heat, even when a crewmate did most of the damage.
- A mask hides the player from a doubled notice but not from the bigger squad, which players may find odd.
- The village group is used by thefts from a village's chests, as [ADR 0119](0119-a-village-holds-its-own-grudge.md) sets out.
- A vault saved before this change has no name against its heat, so an alarm already running then brings no extra Turnkey.
