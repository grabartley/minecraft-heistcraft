# ADR 0070: Counting Order models are plain exported entity models

- **Status:** Accepted
- **Date:** 2026-11-01

## Context

The Counting Order needed five mobs, each with its own silhouette, and walking, attack and alarm poses. The mod has no animation library for entities. Doors are drawn from Blockbench models sliced into cells ([ADR 0047](0047-a-door-is-modelled-in-blockbench-and-sliced-into-cells.md)), and the picking pose is keyframe data on the vanilla player model ([ADR 0025](0025-the-picking-pose-is-keyframe-data-on-the-vanilla-model.md)). Neither fits a mob with its own body.

## Decision

**Each enemy is a vanilla `EntityModel` in Blockbench's Java export format.** `TurnkeyModel` and the others hold the generated `getTexturedModelData` as it came out, with hand written poses after it. `CountingOrderModel` owns the parts every humanoid shares: it resets the pose each frame, then applies head, stride and arm swing from `GaitCurves`, and each subclass adds its own `pose`.

**One renderer draws all five.** `CountingOrderRenderers` registers a model layer and a renderer per type, so a new enemy is one model class and one entry there.

**Poses are plain code driven by synced entity state**, such as a Bellringer that is running. They are curves in `GaitCurves`, which is unit tested.

The alternative was an animation library such as GeckoLib. That is a new required dependency for five mobs that need a few continuous poses and no authored clips.

## Consequences

A model change means exporting again and pasting over the generated method, keeping the hand written part. The `.bbmodel` sources are not in this repository, so that export has to start from a copy kept elsewhere or from the Java.

There is no keyframe file for these poses, so changing one is a code change and not an edit in Blockbench.

The model classes run to around 150 lines each, nearly all generated.
