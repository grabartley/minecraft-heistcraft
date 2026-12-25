# ADR 0081: Every door plays a Blockbench clip

- **Status:** Accepted
- **Date:** 2026-11-04
- **Amends:** [ADR 0018](0018-a-leaf-is-one-door-and-it-swings-by-moving.md), [ADR 0021](0021-a-saloon-door-is-a-short-leaf-that-swings-both-ways-and-comes-back.md), [ADR 0034](0034-a-sliding-door-is-drawn-by-one-block-entity-and-felt-in-quarters.md) and [ADR 0044](0044-a-heavy-door-is-one-leaf-drawn-turning-about-its-hinge.md)

## Context

Only the vault door, the drawbridge, hatches and sliding doors moved. Every other door swapped its block states in one tick. The doors that did move used easing curves written in Java, and sliding doors took their speed from a config option. Motion should be authored as animation, look right at every door size, and never let a player walk through a leaf that is still drawn part open.

## Decision

Every movement has one animation, authored in Blockbench and exported as a Bedrock clip named `open` to `assets/heistcraft/animation/door/<id>.animation.json`. The projects live in the art folder, outside this repository. A clip moves one bone on one channel. The game samples it with the same rules Blockbench uses, and reads it as a fraction of the way from shut to open. So one clip fits every size, and the open angle or distance still comes from the door's own geometry. Closing plays the clip backwards, so a door turned back part way carries on from where it is.

A clip's length is how long the smallest door takes. A bigger door takes longer, by the area of the part that moves to the power of 0.4: one leaf for a swinging door, so a double door uses half its width, and the whole panel for a sliding or rising door. The server reads the same clip, so its timing and the drawing never disagree. The sliding speed option is gone.

Every swinging door, the pet door, the Dutch door and the saloon now draw through a block entity at all times, as the vault door and drawbridge already did. The chunk never draws them, so nothing pops or doubles when a swing starts or ends. While a door moves it holds both its shut and open cells, so its doorway blocks movement until it has finished turning. The Dutch door's halves are two bands of rows with a motion each. The pet flap is a separate part model with its own clip, and turns on the door's leaf. A door or saloon placed before this change gets its block entity when its chunk loads.

The vault door and vault hatch keep their own curve and timing.

## Consequences

A door blocks its whole doorway for the few ticks it moves, instead of following the leaf's exact shape. Server owners lose the sliding speed option; an old config file that still has it loads and ignores it. Every new door or moving part needs a clip, and a missing clip fails loudly the first time that door moves.
