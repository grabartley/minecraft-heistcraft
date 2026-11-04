# ADR 0080: A swinging door is drawn turning, and its collision moves at once

- **Status:** Accepted
- **Date:** 2026-11-04

## Context

Only the vault door, the drawbridge, hatches and the panel doors were animated. They are drawn by a block entity every frame and carry their motion on the server. Every other door swapped block states and snapped open. Those doors make up most of the mod and appear in large numbers, often next to dyed and camouflage doors that need the world's own block models to draw.

## Decision

A swinging door keeps its server logic. When it opens or closes, its cells move and its collision changes in the same tick, as before. The server then sends the players tracking the door one packet saying which cells moved, the hinge each leaf turns on, the angles it turns between and how many ticks it takes. The saloon door sends the same packet.

The client hides those cells from the world's block models through a model wrapper that checks the cell's position. It draws each cell turning on its hinge from the shut pose, with the world's lighting, tint and camouflage look at the cell's real position. When the swing ends it shows the real cells again and keeps drawing the last pose for two more ticks, so the redrawn chunk is ready before the drawn leaf goes.

The time a leaf takes comes from one formula in `DoorTravelTime`: a few ticks, plus three per block of leaf width and one per block of height. A double door's leaves each use their own width. The drawbridge uses three times that. The vault door keeps its configured time.

## Consequences

A door at rest still costs nothing to draw, and no door gains a block entity. Dyed and camouflage doors turn with their own look.

The collision does not follow the leaf. A player can step through a door that is still drawn part way open, and a closing door blocks the doorway before it is drawn shut. The swings are short enough that this reads as a quick door rather than a ghost.

A player who comes into range during a swing sees the door at rest, and a client that misses the packet sees the door snap as before. The pet door's flap still snaps between its poses.
