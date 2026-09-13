# ADR 0021: A saloon door is a short leaf that swings both ways and comes back

- **Status:** Accepted
- **Date:** 2026-09-13

## Context

[Issue #19](https://github.com/grabartley/minecraft-more-doors/issues/19) agreed the first-release style list, and [ADR 0008](0008-one-registration-site-per-door-style.md) made a style one entry in one list. Every style shipped so far honours that: each is a retexture of the vanilla door model set, placed and swung by the same multi-block machinery.

The saloon door is the one style on the list that is not. [Issue #87](https://github.com/grabartley/minecraft-more-doors/issues/87) states the difference plainly: a short leaf that leaves a gap above and below rather than filling its block, swinging both ways depending on which side the player is on, and returning to a resting state. [Issue #23](https://github.com/grabartley/minecraft-more-doors/issues/23) is explicit that a style implying special behaviour must behave that way rather than be a retexture pretending.

Three of its open design questions had to be answered before any code could be written, and one of them turned out to have a geometric answer nobody expected.

## The geometry problem, which is the interesting part

A both-ways swing sounds like two open states. In a static block model it very nearly is not one.

A Minecraft door leaf is sixteen pixels wide and three thick, occupying one block cell. Vanilla's open state rotates it ninety degrees about the hinge, at which point the leaf lies along the hinge side of its cell, spanning the cell's full depth. Rotate it ninety degrees the other way and it lands in exactly the same cell footprint, because a sixteen-long leaf in a sixteen-deep block fills that depth whichever way it turned. Two swing directions, one indistinguishable result. A blockstate property recording which way it went would select two identical models and the mod would be lying in its own state.

The fix is to stop at forty-five degrees rather than ninety. A leaf caught at forty-five degrees occupies a diagonal region, and the two directions are clear mirror images of each other. Block model elements support a single-axis rotation of exactly `-45`, `-22.5`, `0`, `22.5` or `45` degrees, so the swing is expressible without a block entity, without an animation library, and without a custom renderer.

It is also the better picture. A saloon door held at forty-five degrees is the image everyone has of one, where a saloon door flat against the wall is just a short door that happens to be open.

## Decision

**`saloon_door` is a `SaloonDoorBlock`, a vanilla-shaped door with a short leaf, a three-valued swing, and a scheduled return to rest.**

| Question | Answer |
|---|---|
| Does the leaf return to rest on a timer, or stay where it was left? | On a timer. `RETURN_TO_REST_TICKS` is two seconds, scheduled on the lower half when the leaf swings |
| Does both-ways swinging need a new blockstate property? | Yes. `SaloonSwing` is `resting`, `forward` or `back`, and the model bakes the forty-five degree rotation per direction |
| How does it interact with multi-block sizing? | It does not. A saloon door is one leaf, one block wide and two high |

**The leaf is short.** It spans five pixels above the floor to five below the lintel, twenty-two pixels of leaf in a thirty-two pixel doorway. The outline and collision shapes are the vanilla door shapes intersected with that band, so the gaps are real: you can see through them and an arrow goes through them.

**The leaf is centred in the jamb**, at pixels 6.5 to 9.5 of the cell depth, rather than sitting against one face as every other door here does. A door that swings both ways cannot have a front.

**The swing direction is taken from where the pusher is standing**, not from the block face they hit and not from a fixed choice at placement. `SaloonSwing.awayFrom` projects the pusher's position onto the door's facing axis and returns the direction that moves the leaf away from them. A pusher exactly in the door's plane, and redstone, which has no position at all, get `forward`.

**`OPEN` stays in sync with the swing.** Vanilla pathfinding, `canOpenByHand`, and the mob-interactable-doors behaviour all read `OPEN`, and a saloon door that read as closed to a villager while standing visibly open would be the kind of divergence nobody debugs quickly.

## Why it opts out of multi-block sizing

This is the decision most at odds with the rest of the mod. [ADR 0002](0002-doors-detect-their-opening.md) made "the door fills the doorway" the mod's whole premise, and this style refuses.

It refuses because the premise does not apply to it. A saloon door is *defined* by not filling its opening: the gaps above and below are the style. Stretching one to fill a five-by-five doorway produces a short leaf floating in a large hole, which is neither a saloon door nor a door. The multi-block machinery would have had to grow a two-way swing through [ADR 0018](0018-a-leaf-is-one-door-and-it-swings-by-moving.md)'s relocation model, doubling the reserved swing footprint for every saloon door, for an outcome that reads worse than the one-block version.

Two saloon doors placed side by side give the iconic pair for free, because vanilla's `getPlacementState` already mirrors the hinge of a door placed next to another. That is the same way vanilla produces double doors, so it is a mechanic players already know rather than one this mod invented.

## What this cost elsewhere

`DoorDefinition` gained a `DoorKind`, and `DoorRegistrar` switches on it to build either a `BaseDoorBlock` with a `BaseDoorItem` or a `SaloonDoorBlock` with a plain `TallBlockItem`. `RegisteredDoor` widened from `BaseDoorBlock` and `BaseDoorItem` to `DoorBlock` and `BlockItem` so both kinds fit, and `DoorRegistrations` widened with it.

The resource gate from [ADR 0015](0015-one-gate-holds-every-texture-to-its-source.md) had to learn the same distinction. `DoorStyleResources` now takes the kind alongside the style and requires forty-eight blockstate variants and twelve models for a saloon door where a multi-block style needs a hundred and ninety-two and forty-eight. Completeness is still derived from `ModDoors.DEFINITIONS` rather than maintained beside it, which was the point of that record.

**ADR 0008 still holds.** A style is still one entry in one list. The entry now says which kind of door it is, which is a property of the style rather than a second registration site.

## Consequences

The drawbacks accepted:

- **A saloon door cannot fill a wide doorway, and the mod does not explain why at the point of refusal.** It simply places as a one-block door. A player who expected the mod's usual behaviour gets no message.
- **The leaf's collision box disagrees with the drawn leaf, at rest as well as swung.** Collision is the vanilla door shape banded vertically, which is axis-aligned and sits hard against a block face; the drawn leaf is diagonal when swung and centred in the jamb when at rest. A player can stand in a corner the model says is empty, and the resting leaf's collision is offset from where it is drawn by the same distance it was centred. Approximating either with a voxel shape is possible and was not worth the shape arithmetic for three pixels of thickness.
- **`forward` and `back` resolve to the same collision shape**, because vanilla keys its door shapes off `OPEN` alone. That is the same indistinguishability this record rejected for the model, accepted here because a collision box is felt rather than seen and the two shapes differ by three pixels.
- **The swing has no animation.** It cuts from resting to forty-five degrees in one tick. A real swing needs a block entity and a renderer, which is a larger change than this style justifies on its own, and would reintroduce the animation-library dependency [ADR 0020](0020-the-mod-declares-only-the-dependencies-it-uses.md) just removed.
- **The rotation sign is a convention, not a proof.** `forward` is a positive rotation for a left hinge and a negative one for a right hinge. That was derived rather than measured, and it is verified by looking at the door in the client rather than by any test, because no test here can see which way a model points.
- **Redstone gets `forward` arbitrarily.** A powered saloon door always swings the same way. There is no position to derive a direction from, and picking one is better than refusing to open.
- **The rest deadline is a persistent attachment for a two second timer.** `World.scheduleBlockTick` deduplicates by block and position, so a second push while a tick is queued is silently dropped and the leaf would slam shut on the first push's deadline. The deadline therefore lives in the position-keyed store from [ADR 0001](0001-position-keyed-attachment-store.md) and the scheduled tick re-arms until it passes. That writes a long to the world save for something that does not need to survive a restart, which is the price of not inventing a second timing mechanism.
