# ADR 0017: A multi-block door is one record addressed by a controller

- **Status:** Accepted
- **Date:** 2026-09-12
- **Amended by [ADR 0018](0018-a-leaf-is-one-door-and-it-swings-by-moving.md):** the structure now also reserves the cells its leaves swing into, and the split rule recorded below has changed.
- **Amended by [ADR 0034](0034-a-sliding-door-is-drawn-by-one-block-entity-and-felt-in-quarters.md):** a sliding door keeps a drawing copy of its record in a block entity, which reaches the client.
- **Amended by [ADR 0044](0044-a-heavy-door-is-one-leaf-drawn-turning-about-its-hinge.md):** the vault door and the drawbridge keep the same drawing copy in their block entity.

## Context

A door filling a five by five opening is twenty-five blocks that have to behave as one thing. Interacting with any of them opens all of them, breaking any of them removes all of them and drops one item, and powering any of them opens the whole door.

The obvious shape is a block entity per position holding the shared state. Twenty-five block entities per door, each ticking and each serialised, for a door that is not animated, is a cost paid on every door forever. [Issue #25](https://github.com/grabartley/minecraft-more-doors/issues/25) says so directly: state must not be duplicated per block, and a block entity on every position is not acceptable if something lighter works.

Something lighter already exists. [ADR 0001](0001-position-keyed-attachment-store.md) established a per-world, position-keyed attachment store precisely so behaviour can hang off a position without a block entity.

## Decision

A multi-block door is one `DoorStructure` record: an origin, a facing, a width, a height, and the width of its left leaf. Everything else is derived from those five numbers, including which positions it covers, which segment each row renders, which hinge each column carries, and which leaf a given position belongs to.

The record is stored once, under an attachment at the structure's origin, which is the controller. Every other position the door covers carries a member attachment naming that controller. Resolving a structure from any position is therefore at most two lookups, and the record exists in exactly one place, so there is nothing to keep in sync.

`DoorStructureLink` is the sealed type that expresses this: `Controller` carries the record, `Member` carries a position. One attachment type, one codec, one store.

**Splitting.** A door wider than one column splits into two leaves by default, per [ADR 0003](0003-wide-doors-split-by-default.md). [Issue #27](https://github.com/grabartley/minecraft-more-doors/issues/27) left a central mullion post as the alternative and asked for the decision to be recorded: the mullion is rejected because it is a second block with its own model and its own breaking behaviour, which is a feature rather than a tie-break. What replaced it is not the uneven split this record originally chose; see [ADR 0018](0018-a-leaf-is-one-door-and-it-swings-by-moving.md).

**Hinges.** Which `DoorHinge` value puts the hinge at a given end depends on the facing, because the blockstate rotates a single model rather than shipping four. `left` sits at the first column for doors facing east and north, and at the last column for south and west. That is derived in one place, and the test reads the rotation out of the shipped blockstate file and turns the model's own hinge edge by it, so the mapping is checked against what actually renders rather than against a second copy of itself.

## Consequences

A door of any size costs one record plus one small attachment per position, and no block entities. Adding a behaviour that needs the whole door needs no new storage, only a resolve.

The drawbacks accepted:

- **The record is server-only.** The client knows a block is part of a vertical run, because [ADR 0016](0016-a-doors-vertical-extent-is-a-segment-not-a-half.md) puts that in the blockstate, but it does not know the door's bounds. Anything the client must know has to reach it as blockstate or as a packet.
- **Two lookups, and the second can miss.** A member whose controller attachment is gone resolves to nothing. Removal goes through the whole structure at once so this should not happen, but the code treats a dangling member as "no structure" rather than trusting it.
- **Breaking has to guard against itself.** Dismantling removes blocks, and removing a block is what triggers dismantling. The cycle is cut by detaching the whole structure before any block is touched, so the second pass finds no record and stops; the dismantler also carries a re-entrancy flag as a belt-and-braces guard on a server-thread-only object.
- **The dismantler is the only thing that drops a door, so the block loot tables are empty, and it has to re-derive what the loot table used to decide.** Whether the breaking player's tool can harvest the block is one of those things: with the pools gone, `afterBreak` never runs, and a netherite door came out of a bare fist until the dismantler was told to ask. Leaving the vanilla loot table in place duplicates the item on every removal path that is not a player's own break: a piston, an explosion, or losing support all run `World.breakBlock`, which drops loot *before* the state change that triggers dismantling, so a two-tall door yielded two items. One drop authority is the only arrangement where the count is right for every path.

Two costs come with it. A door placed by `/setblock`, which has no structure record, drops only when a player breaks it by hand, and an explosion leaves it with nothing. And because the emptied pools took `survives_explosion` with them, a door blown up now always returns its item where vanilla would have rolled for it. Both are accepted: the first is reachable only by command, and the second errs towards giving the player their door back.
- **The split is decided at placement and stored.** Changing the splitting option later does not re-split doors already standing, which matches how the size bounds behave and is documented rather than left ambiguous.
