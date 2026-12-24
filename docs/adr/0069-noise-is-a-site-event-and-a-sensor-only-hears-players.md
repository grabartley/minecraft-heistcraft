# ADR 0069: Noise is a site event and a sensor only hears players

- **Status:** Accepted
- **Date:** 2026-11-01

## Context

Guards walk to the last noise at stirring. Heat comes from many places: slips, tripwires, footsteps, sensors, the drill. Each of those could have called the guards directly, which would tie the heat code to the enemy package.

The Deep Reserve also makes noise a mechanic through vanilla sculk sensors, and a sensor hears everything: guards, drowned, falling items, fluid. Counting all of it let a quiet Reserve heat itself and grow its own creep.

## Decision

**`VaultEvents.NOISE` is the one way to say something was heard at a site.** `VaultHeat` fires it when heat comes from a place, the drill fires it for itself, and so does a gunshot a site heard ([ADR 0115](0115-gunfire-is-heard-by-what-is-in-range.md)). It says where the noise was, when, and whether it was a gunshot. `VaultNoise` listens and keeps the last noise per site, per dimension, in memory. It is forgotten after 30 seconds, and it is lost on a restart, which is fine because guards simply go back to their routes. A rise with no noise behind it, reaching stirring with no noise on record, makes the nearest player the noise.

**A sensor counts only what a player caused.** The sensor reports the entity that made the sound. If that entity has an owner, as a projectile, a dropped item or lit TNT does, the owner counts. A passenger counts for what they ride, such as a mob or a minecart. Creative and spectator players do not count.

**A thrown snowball still counts**, because the design names it as a tool. It adds heat where it lands, so it trades a little heat for drawing the creep away from you.

## Consequences

Noise with no entity behind it never counts, and that includes a player who opens a door with redstone from out of range.

Lock scrapes are real vanilla game events and reach sensors, but `LockFeedback` only emits them inside a site, so picking near a sensor elsewhere cannot summon a warden in a world with vaults off.
