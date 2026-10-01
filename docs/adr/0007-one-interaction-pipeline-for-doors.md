# ADR 0007: Every door interaction resolves through one pipeline

- **Status:** Superseded in its list of pipeline callers, and its locking and knocking examples, by [ADR 0041](0041-a-lock-claims-the-click-before-any-door-sees-it.md)
- **Date:** 2026-08-22

## Context

Four separate features want the same right-click. Opening is the vanilla behaviour. Locking claims the click when a door is locked, and claims shift right-click always ([0005](0005-unlocking-and-opening-are-separate.md)). Knocking wants the click on a door the player cannot open. Multi-block doors need one click to operate every part.

The obvious way to build each of these is a mixin into `DoorBlock#onUse`. Handled that way, four features means four mixins into the same method, each unaware of the others, each having to guess whether an earlier one already claimed the click.

That is a bug factory. Mixin application order between a mod's own mixins is not something to rely on, the features ship in a different order to the one they run in, and the failure mode is silent: a knock that also opens the door, or a lock that rattles and then swings open anyway.

## Decision

There is one interaction path. `DoorInteractionPipeline` holds an ordered list of `DoorInteractionHandler`, and resolving an interaction walks that list and stops at the first handler returning anything other than `PASS`.

A feature is a handler added to the pipeline in the position its precedence demands. It is never a new mixin into `onUse`.

Only two things call the pipeline: `BaseDoorBlock#onUse` for the mod's own doors, and a single mixin on the vanilla door for everyone else's.

## Consequences

Precedence becomes a property that can be read off one list rather than reasoned about across four mixin classes. When knocking must beat opening on a door the player cannot open, that is where the handler sits in the list, and it is visible.

Handlers are ordinary objects with no Minecraft loading requirement in their routing, so the ordering itself is unit tested without a running game. The rule that a claimed interaction stops the chain is tested once, rather than being re-implemented and re-tested in every feature.

One mixin instead of four also means the mod's surface against vanilla stays small, which matters for compatibility with other mods touching doors.

Accepted drawbacks: the pipeline is one more indirection between a click and its effect, and a handler returning `SUCCESS` when it meant `PASS` silently starves every handler after it. The ordering is also fixed at construction rather than being open for other mods to extend, which is deliberate for now and is the thing most likely to need revisiting.
