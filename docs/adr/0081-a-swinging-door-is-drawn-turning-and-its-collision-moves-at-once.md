# ADR 0081: A swinging door is drawn turning, and its collision moves at once

- **Status:** Accepted
- **Date:** 2026-11-04

## Context

Only the vault door, the drawbridge, hatches and the panel doors were animated. They are drawn by a block entity every frame and carry their motion on the server. Every other door swapped block states and snapped open. Those doors make up most of the mod and appear in large numbers, often next to dyed and camouflage doors that need the world's own block models to draw.

## Decision

A swinging door keeps its server logic. When it opens or closes, its cells move and its collision changes in the same tick, as before. The server then sends the players tracking the door one packet saying which cells moved, the hinge each leaf turns on, the angles it turns between and how many ticks it takes. The saloon door sends the same packet. The packet carries no start time: each client starts the swing when the packet arrives, so a slow connection delays a swing rather than cutting it short.

Every placed door model is wrapped, last of all the model wrappers, in one that draws nothing at a cell a packet says is turning. The packet alone decides what is hidden, so there is no second list of which doors swing. The client draws each turning cell from its shut pose with the world's lighting, tint and camouflage look at the cell's real position. When the swing ends it shows the real cells again and keeps drawing the last pose for two more ticks, so the redrawn chunk is usually ready before the drawn leaf goes. A swing that arrives for cells already turning carries on from the angle they had reached. Leaves that move other cells, such as the other half of a Dutch door, keep turning on their own.

The time a leaf takes comes from `DoorTravelTime`: two ticks, plus three per block of leaf width, plus one per block of height of the part that moves. A double door's leaves each use their own width. The drawbridge uses three times that. The vault door keeps its configured time, and hatches keep their own.

The saloon's leaf is a model rotated about a hinge in the middle of the block, and its open outline is the same whichever way it swings. So the saloon cannot take its hinge from its outlines as other doors do. It keeps its hinge point and angle in code, and a test checks them against the shipped models.

## Consequences

No door gains a block entity, and dyed and camouflage doors turn with their own look. A door at rest is drawn through the Fabric renderer rather than the vanilla path, with one set lookup per cell when its chunk is rebuilt.

The collision does not follow the leaf. A player can step through a door that is still drawn part way open, and a closing door blocks the doorway before it is drawn shut. The swings are short enough that this reads as a quick door.

The chunk is rebuilt off the main thread, so its timing is not exact. A swing can start with a frame of the door at rest under the drawn leaf, and at the end the drawn leaf and the rebuilt chunk can overlap for up to two ticks, or the leaf can pop if the rebuild takes longer.

A door broken part way through a swing is still drawn turning until the swing ends, about a second at most. A player who comes into range during a swing sees the door at rest, and a client that misses the packet sees the door snap as before. The pet door's flap still snaps between its poses.
