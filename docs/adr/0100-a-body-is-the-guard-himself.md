# ADR 0100: A body is the guard himself

- **Status:** Accepted
- **Date:** 2026-12-23

## Context

[Issue #285](https://github.com/grabartley/minecraft-heistcraft/issues/285) asks for bodies that guards can find and players can carry and hide. A guard can be dead, knocked out or asleep, and the last two get up again. Vanilla removes a dead mob after one second, and has no way for a player to carry a mob.

A separate body entity was the other choice. It would copy the guard's model, clips, equipment and wounds when he falls, and turn back into a guard when he wakes.

## Decision

**The body is the same entity.** A `CountingOrderEntity` holds a synced `BodyState`: up, asleep, knocked out or dead. A dead guard inside an active vault skips the vanilla removal and stays until the vault re-arms.

**A carried body is moved by the server to its carrier each tick, not ridden.** Riding would put a guard in the passenger list, where sneaking lets go of a mount and other mods look for pets and boats. The guard syncs the id of his carrier, and the client draws him on the shoulder from that.

**The carrying flag is the speed modifier.** Vanilla already syncs attribute modifiers to every client, so the carrying speed ([ADR 0121](0121-passive-skills-are-read-where-their-rule-lives.md)), the ban on sprinting and the empty hands all read one value, and there is no second flag to fall out of step.

**A carrier's items stay in the inventory.** The hands only read as empty, so nothing is dropped or moved, and nothing can be lost if the server stops.

**Bodies and blood are looked for by position, on the shared awareness module's scan beat.** No watcher builds awareness of them, as the requirements ask for an instant reaction.

## Consequences

- A guard who is hurt, named or missing an arm keeps all of that as a body and when he wakes.
- A body still counts as a mob to other mods, commands and entity limits until the vault re-arms.
- Blood is remembered in memory only, so it is forgotten when the server stops. It would last a minute at most.
- Only Counting Order members leave bodies. A villager or a golem killed in a vault does not.
