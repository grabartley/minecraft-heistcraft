# ADR 0102: Silent weapons are silenced at the entity

- **Status:** Accepted
- **Date:** 2026-12-23
- **Superseded in part by [ADR 0118](0118-only-the-counting-order-minds-a-robbery.md):** villagers and golems are no longer watchers, so they answer from the list of sightings like any other creature.

## Context

[Issue #294](https://github.com/grabartley/minecraft-heistcraft/issues/294) asks for a fibre wire, a throwing knife, a tranquilliser pistol and a cosh. Nothing may hear them work: not a guard, not a player nearby, and not a sculk sensor. They also need to know whether a target is unaware, for every living mob and not only for our own guards.

Vanilla has a silent flag on entities. It is saved with the mob, so a server that stops during a struggle would leave that mob silent for good. It also does not stop vibrations.

## Decision

**A hush is kept in memory and read where an entity makes its noise.** `Hush` holds the entities that are quiet right now. Mixins on `Entity` stop their sounds, their game events and their vibrations. It is lifted when the struggle or the hit ends, and cleared when the server stops. Whatever a silent hit makes a target drop is hushed too, so loot and a knife that falls to the floor land unheard.

**A sleep dart is a round of the shared guns module.** The tranquilliser pistol is an ordinary gun data file that does no damage. The dart is handled through the module's hit event and Fabric's damage event, so aiming, spread, range, PvP and shields are the ones every other gun has. Its data turns off the module's near-miss and impact sounds.

**Watchers answer from the awareness module, everyone else from a list of sightings.** Guards, villagers and golems already track who they have noticed. For any other creature, `Unaware` looks ten times a second for who can see a player that carries one of these weapons, and remembers it for 5 seconds. A target that gets out of the wire, watcher or not, counts as having seen its attacker. Players who carry none are never looked for.

**Being held still is an attribute modifier on players.** Vanilla syncs it to the client, so the client stops its own movement and does not fight the server.

**Protection mods answer first.** The cosh and the wire listen to Fabric's attack and use events in a phase after the default one, so a claim or safe zone mod can refuse before either does anything.

## Consequences

- A mob that another mod makes play sounds straight through the world, and not through the entity, can still be heard while it is wired.
- A player who takes a weapon out of a chest has no sightings yet. The first check still tests whether the target can see them at that moment.
- A thrown knife is judged from where it was thrown, so a target that turns round while it is in the air is still judged by its facing when it lands.
- Sightings are forgotten when the server stops, like the hush.
