# ADR 0094: Wielded items are 3D models of vanilla textures and arms tiles

- **Status:** Accepted
- **Date:** 2026-12-19

## Context

Guns, gun parts, ammo and heist kit shipped as flat 16x16 sprites ([ADR 0088](0088-heist-gear-ships-before-the-systems-it-feeds.md), [ADR 0092](0092-guns-are-shared-library-data-made-in-batches-at-the-bench.md)). A flat sprite held in hand is a thin extruded cut-out, and next to the 3D explosives and fitted locks it looked unfinished. Anything a player holds, throws or loads should read as a real object in hand, in a frame, on the ground and in the inventory ([issue #357](https://github.com/grabartley/minecraft-heistcraft/issues/357)).

## Decision

**Every wielded item is a plain item model with `elements`.** No GeckoLib renderer, no `builtin/entity`. Vanilla draws it in every view, so the item needs no code.

**Vanilla materials draw vanilla textures**, as [ADR 0063](0063-vanilla-materials-draw-vanilla-textures.md) requires: wood, metal blocks, copper, bone, blackstone, slime, honeycomb and redstone are named by their `minecraft:block/...` id. Materials vanilla lacks, such as gunmetal, brass, rubber and paint, are small shared tiles under `textures/item/arms/`, and every tile is used by some model.

**Each model is authored in Blockbench** through the bbmodel MCP. The projects live in the art folder outside this repository, one per item, plus the four fitted lock templates. The projects hold geometry and textures only. The poses live in each item model's `display` block.

**Poses come from the item's size.** Guns are held pointing forward and scaled to their real length. Other kit shares one pose set scaled to its model, with a yaw or size change only where the readable side would otherwise face away. Left-hand poses are left out, so vanilla mirrors the right hand.

**The held lock and the fitted lock are one design.** The fitted templates under `models/block/mechanism/` are the held lock plus a hasp, moved along z onto the leaf. `LockItemsTest` fails if the two drift apart.

**Flat is the exception and has to be named.** `VanillaMaterialTexturesTest` lists the items that stay flat by design: paper, seals, the doorbell, worn clothes and the door items. Any other item with a flat model fails the build.

## Consequences

- Resource packs reach every vanilla material on these models.
- A new gun or piece of kit needs a Blockbench model and a pose before it can ship. The test catches a flat placeholder.
- Nightborn draws its two guns in hand through its own GeckoLib renderer, `HeldGeoItemRenderer` with `GunModel`, so they can play clips, and keeps a flat sprite in the inventory. This change writes no renderer: HeistCraft's guns are plain vanilla item models in every view, including the inventory.
- Gun clips (draw, fire, reload, aim) need a rig, which plain item models cannot play. They are ART-2, in [issue #278](https://github.com/grabartley/minecraft-heistcraft/issues/278). When they land, HeistCraft's guns are drawn through Nightborn's held drawing moved into the shared guns library, both `HeldGeoItemRenderer` and the `HeldItemModels` swap to an in-hand model, not a second copy, and the Blockbench models here become the rig's geometry. Fitted mods need no rig, see [ADR 0120](0120-a-fitted-mod-is-a-part-placed-by-data.md).
- No other mod ships material tiles for held items, so the arms tiles copy nothing.
