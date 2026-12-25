# ADR 0099: Heist props are plain models in parts

- **Status:** Accepted
- **Date:** 2026-12-22

## Context

[Issue #280](https://github.com/grabartley/minecraft-heistcraft/issues/280) asks for the models of ART-4: the tax wagon and its harness, the bullion and guard carts, the Ledger Eye, the relic case, the boards, the hideout furniture, the combination safe and the Gunsmith's Bench. Some are blocks, some are drawn by an entity, and several have parts that move. The issues that use them come later, so the files have to say how they fit together.

GeckoLib was the other choice for the wagon and the carts. Its models draw one texture sheet, so every plank and iron plate would have to be copied onto it. [ADR 0063](0063-vanilla-materials-draw-vanilla-textures.md) does not allow that.

## Decision

**Every prop is a plain JSON model with `elements`, the wagon and carts included.** Blocks sit in `models/block/`. Parts drawn by an entity renderer sit in `models/entity/`, and the renderer loads them as extra baked models. Vanilla materials draw vanilla textures by name.

**A part that moves on its own is its own model.** That is each wheel, the wagon's pole, the safe's door, dial and handle, the Ledger Eye's yoke and head, and the bridle and its plume. Wheels, dial and handle are centred on 8, 8, 8, so code turns them about the middle of the block and then moves them into place.

**A change of state is a second model, not a moving part,** when nothing has to be seen between the two: the Plan Board with a plan, the empty relic case and the Ledger Eye switched off.

**North is the front of every model.** Blockstates and renderers turn it from there.

**The models are authored in Blockbench and the exported JSON is what this repository holds.** The projects live in the art folder, outside it. [Heist Props](../design/heist-props.md) lists every model, and gives the position, pivot and scale of each part that is not drawn exactly where its block stands.

## Consequences

- A resource pack that changes dark oak or iron changes the wagon and the safe too.
- A plain model cannot play a Blockbench clip by itself. Wheels, dial and pole only turn about one point, so the code can turn them. The prize chest needs real motion, so its clips are exported to `animation/prize_chest.animation.json`, one bone for each part that is its own model, and whatever draws the opening has to move each part by the bone's keys.
- A model has to stay between -16 and 32 on each axis, so the pole is a separate model placed in front of the wagon.
- The coach is about 300 cubes, far more than a door may use. It is drawn by an entity, few at a time, and not baked into a chunk.
- `HeistPropAssetsTest` checks each file's limits and texture slots. It cannot check that a vanilla texture name exists, as [ADR 0040](0040-a-style-may-draw-vanilla-textures-by-reference.md) records.
