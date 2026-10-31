# ADR 0039: A pet door lets pets through by collision, not by opening

- **Status:** Accepted
- **Date:** 2026-10-01
- **Superseded in part by [ADR 0049](0049-a-tamed-pet-is-any-owned-tameable.md):** a passing pet is no longer limited to `TameableEntity`.

## Context

[Issue #127](https://github.com/grabartley/minecraft-more-doors/issues/127) adds the pet door. A tamed pet walks through its flap while the door stays shut, and nothing else does (PET-2). Pets following their owner find the way through (PET-3). Deciding who passes must cost one tamed check on the colliding entity and never a search (PERF-9).

Two things stop a pet getting through a shut door in vanilla. Movement collides with the door's collision shape. Pathfinding marks a shut wooden door as `DOOR_WOOD_CLOSED`, which wolves and cats treat as blocked, so they never plan a route through it.

## Decision

**The flap cell's collision shape is empty for a tamed pet that fits, and pathfinding treats that cell as a walkable door for that pet. The door never opens.**

- The flap is the bottom cell of one column, chosen by `PetFlapColumn` from the width and the placer's facing. A `flap` block state property marks it and records whether the flap hangs shut or is swinging forward or back.
- `PetDoorBlock.getCollisionShape` returns an empty shape when the cell is the flap, the door is shut, and the shape is being asked for on behalf of an entity that passes. `PetPassage.passes` checks that the entity is a `TameableEntity` reporting itself tamed, that it is no wider and no taller than a block, and that the door's lock gate allows opening. Every other entity, and every caller with no entity, gets the closed door's shape.
- `PetDoorPathMixin` wraps the node type lookup inside `LandPathNodeMaker.getCollidingNodeTypes`, which is the step that knows which mob is planning. It changes `DOOR_WOOD_CLOSED` to `WALKABLE_DOOR` for the flap cell when that mob passes. The world's shared node type cache is left alone, because it is shared by every mob and cannot hold an answer that depends on the mob.
- When a passing pet overlaps the flap cell, the flap swings the way the pet is moving, plays a leather rustle, and schedules a tick. The tick lets the flap fall shut once no passing pet is left in the cell. The swing is a block state change, so every client sees it with no extra packets (PET-6).

## Consequences

Pets from other mods pass as soon as they extend `TameableEntity` and report themselves tamed (PET-5, COMPAT-11). A locked door stops them because the same gate that stops a player opening a locked door is asked.

The drawbacks accepted:

- **Only the server decides who passes.** A client asks the same question with its client world, where the lock gate has no answer, so it gets the solid shape. That is right for the client's own player, who never passes. Pets are moved by the server.
- **The flap settle check is a one block entity query.** It runs every ten ticks only while a flap is swinging and stops as soon as the flap falls shut. Deciding whether an entity passes stays a single check with no search.
- **The `flap` property multiplies the pet door's states by four,** to 3,072 states, about 5 MB. The swing has to be in the state for every client to draw it from plain JSON models.
- **Tamed animals that are not `TameableEntity`, such as horses, never pass.** None of them fit through a one block flap anyway.
