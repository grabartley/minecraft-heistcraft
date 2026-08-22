# ADR 0008: A door style is one entry in one list

- **Status:** Accepted
- **Date:** 2026-08-22

## Context

This mod's whole premise is that there will be a lot of doors. Styles, glass and part-glazed variants, metal tiers, decorative doors, and later sliding doors on top of all of them.

The usual Fabric shape for that is a `ModBlocks` class holding a static field per block, a `ModItems` class holding a static field per item, a creative tab that lists them by hand, and a client initialiser that assigns a render layer per block. Adding one style means four edits in four files, and forgetting any one of them fails quietly: the door works but never appears in the creative tab, or it appears but renders its glass as solid.

At three doors that is an annoyance. At forty it is a guarantee that some door somewhere is missing from something.

## Decision

A door style is a `DoorDefinition`: a name, a block set type, a supplier of block settings, an interaction pipeline, and a transparency. Styles are declared as entries in `ModDoors.DEFINITIONS` and nowhere else.

`DoorRegistrar` turns each definition into a `BaseDoorBlock` and a `BaseDoorItem` registered under one identifier, and everything downstream reads the resulting `ModDoors.doors()` list rather than a hand-written list of its own. The creative tab lists it. The client assigns render layers from it. Later features that need every door walk it too.

Registration goes through a `DoorRegistrations` port rather than calling `Registry.register` directly, so the wiring is unit tested against a recording double while the real registries stay frozen. That the real registration works is proven by a gametest instead, because frozen registries are the only place that claim means anything.

Settings are a `Supplier` rather than an instance. `AbstractBlock.Settings` is mutated by the block that receives it, so sharing one instance between two doors is a subtle corruption rather than an error.

Identifiers are constrained at construction: lower case, and ending in `_door`. Recipes follow vanilla, six of the style's material filling the left two columns of a crafting grid to yield three doors, shipped as `data/more-doors/recipe/<name>.json`. Both rules exist so a player can guess `more-doors:glass_door` and its recipe without reading documentation.

## Consequences

Adding a style is one entry in one list. Anything that must happen for every door is written once, against the list, and a new style gets it for free rather than by remembering.

The interaction pipeline being part of the definition means a style that behaves differently, a metal door left to its redstone, or a door that is always lockable, is declared where the style is declared rather than in a separate table keyed by block.

Accepted drawbacks: a definition cannot express a style that needs something the record has no field for, so features like sliding doors will have to widen the record or carry a definition of their own, and widening it touches every style. Transparency also sits in the main source set as a plain enum despite only mattering to the client, which is the price of keeping the client free of any style knowledge of its own.

The mod currently ships no styles, so the list is empty and the creative tab falls back to a vanilla oak door for its icon. The registration path is real and tested; the styles arrive with the styles epic.
