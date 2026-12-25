---
name: moving-part
description: Add a part or animation that moves with a door or player in HeistCraft, such as a wheel, a bolt, a chain, or a pose. Use when something must move on its own, sit at a door's true centre, or be animated. Authors in the bbmodel MCP and checks poses out of game.
---

# Moving Part

The mod has no animation library, and [ADR 0020](../../../docs/adr/0020-the-mod-declares-only-the-dependencies-it-uses.md) keeps it that way. Motion is plain block models drawn by a block entity, driven by the door's existing `SlideMotion`. So motion is the same for every client, and it needs no new sync.

## A Part On A Door

1. Model it in the bbmodel MCP as a `java_block` project, centred on 8,8,8, with its axis along z.
2. Export it to `models/block/mechanism/<name>.json`. `bbmodel_export_java_block` only writes inside its workspace, so export beside the project and copy the JSON in. Drop `credit` and element names.
3. Add its id to `MechanismModels`, which also tests that the file ships.
4. Draw it from the door's renderer, under the leaf's transform, as `VaultPartsRenderer` does.
5. Put the timing in a small pure class with no game types, as `VaultMechanism` does, and unit test it.

Timing rules:

- Take the plain progress from `motion().progressAt(tick)`. Ease it only where it is drawn, with `LeafEasing`.
- Use one curve for both directions. A curve that depends on direction jumps when a door reverses mid swing.
- A part may share the motion. The vault's wheel and bolts use the first quarter, then the leaf swings.
- Size a part from the leaf, so it still reads at 5x5.

A part stretched between two points, like a chain, is a span with tiled quads. See `ChainSpan` and `DrawbridgeChainRenderer`.

## A Pose On The Player

The player's pose is a keyframe file on four vanilla bones, per [ADR 0025](../../../docs/adr/0025-the-picking-pose-is-keyframe-data-on-the-vanilla-model.md).

1. Author it in the bbmodel MCP on a simple rig with head, body, and two arms: `add_animation`, then `set_keyframe`.
2. Render a frame with `bbmodel_render`, passing `clip` and `time`, from the `left` and `front` views.
3. Convert it to `assets/heistcraft/animation/<name>.json`. Blockbench rotation maps to the game as pitch = -x, yaw = -y, roll = z.
4. Run `clientTest`. It refuses a loop that does not close.

## A Vault Enemy

Enemies play vanilla `Animation` clips, with no library. To give an enemy clips:

1. Rebuild its rig in the bbmodel MCP from its model class: x is `-javaX`, y is `24 - javaY`, and z stays. Put the six limbs under a `whole` group with its origin at the feet.
2. Author clips named after `EnemyClip`: `idle`, `idle_one`, `idle_two`, `walk`, `run`, `windup`, `action`, `react`, `hit`, `knocked_out`, `sleeping`, `carried`, `death`. Leave out what the enemy never does. End `death`, `knocked_out` and `sleeping` lying down and centred on the feet, as the body stays there. Keep `death` to 1 second, as outside a vault the game removes the body then.
3. Run `bbmodel_validate_animations`, review poses, then `bbmodel_export_bedrock_animation` to `assets/heistcraft/animation/enemy/<enemy>.animation.json`. Keep the project in `~/blockbench/heistcraft/models`. Never commit a `.bbmodel`.
4. Extend `ClipEnemyModel`. Build the parts on `wholeBody(modelData)`, take 24 off each top level pivot's y, and pass the limb distance of one stride cycle, which keeps the feet from sliding.
5. Wind ups use `setWindingUp`, and swings use `handSwinging`, so melee enemies need no overrides: use `WindUpMeleeGoal`, with the `windup` clip as long as its wind up. Override `cuesWindUp`, `cuesAction`, `cuesReact` and `cuesRun` for anything else, from tracked data, an entity status or a vanilla synced field.

## Checking It

Render the pose or the part with `bbmodel_render` while shaping it. Things that need a door around them, such as which way a part faces, are checked once with `scripted-qa` at the end. Stage one door at each size, and shoot it at rest, part way, and open.
