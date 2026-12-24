# ADR 0097: Wanted levels are a record per player, fed by witnesses

- **Status:** Accepted
- **Date:** 2026-12-22
- **Superseded in part by [ADR 0118](0118-only-the-counting-order-minds-a-robbery.md):** villagers charge a wanted player the normal price, golems do not hunt anyone, and hurting either is not a crime. The markup and the golem grudge are gone, and a new level closes an open trade only with a Fence.

## Context

[Issue #303](https://github.com/grabartley/minecraft-heistcraft/issues/303) asks for WANTED-1 to WANTED-10 from the PRD: a level from 0 to 3 that follows a player out of the vault, what earns it, what it does, how it is lost, and the bounty parties at level 3. The witnesses already exist ([ADR 0096](0096-per-watcher-awareness-replaces-instant-sight.md)): each one's awareness of a player ends in a crime being seen, which until now only added heat to a vault. Our other mods have nothing like it. Nightborn's village suspicion belongs to a village and not a player, and its price rules are different, so neither was shared. Its Inquisitors do look for open ground at a distance from a player, just as a bounty party does, so that search now lives in the shared `chunks` module.

## Decision

**The world save holds one record per player.** `WantedRecords` keeps the level, when and where it was last raised, and the look the witnesses remember, so a level survives a restart, a relog and a death. The rules are plain functions on that record and are unit tested without a world. `WantedLevels` is the only way in for the rest of the mod. The awareness, vault, stun and fence packages do not import it: they publish events, or are handed a level or a rule, so turning wanted levels off leaves them as they were.

**Awareness reports a crime, and wanted decides what it costs.** `CrimeSeen` fires when a watcher sees a crime. It carries whether the player was masked at the time of the act, so taking the mask off afterwards gives nothing away. A player who is masked by the time a witness catches on is not identified either, since WANTED-2 says a masked player never is. Each act counts once, however many people saw it. Every new sighting restarts the wait before the level falls, but only a raise moves the place it is measured from, as WANTED-3 says. A weapon used on a villager or iron golem outside a vault is now a crime too, and is only looked at while wanted levels are on. A blast that hurts a villager or golem now alerts everyone who sees the thrower, as a bullet already did. This replaces the line in ADR 0096 that said it alerts only the one it hurt, because a witness across the street would otherwise never learn of it in time. Being hurt by a player's thorns is not a crime, since the player did nothing. A snowball or an egg does no damage, so it is not a weapon. Someone who burns or falls to their death within 5 seconds of a player's blow was killed by that player, the same time vanilla allows for kill credit.

**A running failsafe marks every unmasked player in the ward,** seen or not. That includes someone who walks in while it runs. It is the one way to earn a level without a witness, because the table in the PRD lists it on its own. The failsafe marks only those inside the vault's ward boxes, where the trap runs. A seen crime counts anywhere on the site, the same area it adds heat in, because vault doors and guards also stand just outside those boxes.

**The wait is counted in world days.** Sleeping through a night and time spent offline both count. It runs twice as fast more than 1000 blocks away, with Nether distances scaled by 8, or while resting in a bed in the `heistcraft:safe_house_beds` block tag. That tag is empty until Safe Houses exist.

**A change of clothes is judged against the look the witnesses remember.** Two changed armour pieces with no witness in sight lower the level once for each level. Which levels have been used up is only forgotten at level 0, so a player cannot swap the same two pieces back and forth. Dying sets the remembered look to what the player respawns in, so losing armour to a death is not a disguise.

**The Fence sells a notice.** It is one more line in his trades, bought once a visit, for 8, 16 or 32 stolen emeralds, and `fencePriceScale` scales it like his other prices. It is not gear, so it teaches him nothing.

**The markup is worked out last.** It adds half of whatever the villager would otherwise ask, after discounts and after other mods. The mixin runs at priority 1100 so that Nightborn's night markup is already in the price. A price never goes past a full stack, because one trade slot holds no more. When a level changes, any villager trade the player has open is closed, so nobody buys at the old price. Buying the notice itself is the exception.

**A bounty party starts on open ground.** The shared `SurfaceRing` and `SurfaceSpots` pick a place 64 to 96 blocks away under open sky. This mod adds that the guards must fit, start within 3 blocks of each other in height, keep 48 blocks from the player's respawn point, and be where the server moves mobs. When no place fits, the search runs again the next second.

**A bounty party is ordinary Counting Order guards with orders.** A Bailiff and 3 Turnkeys carry the party's id and its target, and use the same fighting, awareness and lines as in a vault. The first party comes one full interval after the player reaches level 3, counting only time online, so nobody is ambushed the second they walk out. The party always knows where its target is, so hiding behind a wall does not shake it off. Getting 160 blocks away does. Its members only go for their target, and for anyone who hits them. When a party gives up its members vanish, and any left over from an unloaded area are removed when they load.

**The bells sit on the off-hand side of the hotbar.** The guns library draws its ammo count on the other side. They move up when the off-hand slot is showing.

## Consequences

- Hitting a villager or golem in the open now has a cost it never had, in any village.
- An unmasked player inside a ward while a failsafe runs goes to level 3 even if no one ever saw them. That is harsh on a clean thief whose crew trips it.
- Counting offline time means a player can wait out a level by not playing on a server that keeps running.
- An iron golem a player built turns on them too at level 2. Vanilla never lets that happen, but the PRD makes no exception.
- Bounty guards follow their target from further away than vault guards do, so a player at level 3 costs the server four more path-finding mobs while a party is out.
- A low simulation distance leaves fewer places at 64 to 96 blocks where mobs move, so a party can come later than it is due.
- Safe Houses only have to add their bed to the tag to get the faster fall.
