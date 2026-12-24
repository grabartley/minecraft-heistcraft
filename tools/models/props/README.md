# Heist Props

These are the Blockbench projects for the heist props. [ADR 0099](../../../docs/adr/0099-heist-props-are-plain-models-in-parts.md) says why they are plain models in parts.

Each project exports to one JSON file under `src/main/resources/assets/heistcraft/models/`. To change one:

1. Copy the project into the bbmodel MCP workspace, `~/blockbench`. The MCP refuses files outside it.
2. Edit the copy, then export it with `bbmodel_export_java_block`, version `1.9.0`.
3. In the JSON, write vanilla textures with the `minecraft:` prefix.
4. In the project, blank each texture's `path`, because it holds a path on your own computer. The images are stored inside the project.
5. Copy both files back.

`HeistPropAssetsTest` checks that every project matches its JSON, and that the JSON fits what the game allows. It finds the projects by listing this folder.

All numbers below are in model units, 16 to a block. North is the front of every model. A position is where the model's 8, 8, 8 goes. Block models without a position sit in their block as they are.

## Blocks

These export to `models/block/`. A project ending in `_item` exports to `models/item/`, without the ending.

| Block | Models | Notes |
|---|---|---|
| Gunsmith's Bench | `gunsmith_bench` | The blockstate turns it |
| Contract board | `contract_board` | Hangs on the wall to its south |
| Plan Board | `plan_board`, `plan_board_planned` | The second has a Blueprint pinned up |
| Gun Rack | `gun_rack` | Eight upright slots, centred on x 1.875 and then every 1.75 |
| Planning Table | `planning_table` | |
| Safe House Bed | `safe_house_bed_head`, `safe_house_bed_foot` | The head block is north of the foot block |
| Museum relic case | `relic_case_bottom`, `relic_case_top`, `relic_case_top_open` | The top needs the cutout render layer for its glass. The relic lies on the gold plate, at y 1.9 of the top block. In `relic_case_top_open` the door is ajar and the empty plate has sunk to y 1.5 |
| Combination safe | `combination_safe`, `combination_safe_door`, `combination_safe_dial`, `combination_safe_handle` | See below |
| Portcullis winch | `portcullis_winch`, `portcullis_winch_crank`, `portcullis_winch_item` | See below |
| Prize chest | `prize_chest`, `prize_chest_lid`, `prize_chest_lid_open`, `prize_chest_ring`, `prize_chest_light` | See below |
| Ledger Eye | `ledger_eye`, `ledger_eye_yoke`, `ledger_eye_head`, `ledger_eye_head_off` | The bracket hangs on the wall to its south. The yoke and the head sweep together about the y axis through 8, 8, 8, up to 45 degrees each way. Only the head tilts, about the x axis through the same point, up to 30 degrees each way |

### Portcullis Winch

The board hangs on the wall to its south. `portcullis_winch` stands still. `portcullis_winch_crank` is the axle, the drum with its chain, the ratchet wheel and the crank. It sits in the same space as the board and spins about the x axis through 8, 8, 8. A positive turn in Blockbench winds the chain in and raises the gate.

Its motion clips are in `animation/door/`, with their projects in `tools/models/doors/`.

| Clip | Motion |
|---|---|
| `portcullis_winch_turn` | One full turn in 1 second, repeated while the winch is worked |
| `portcullis_winch_held` | The load drags the drum back 6 degrees. Play it forwards, then backwards, while a wire kit jams the winch |
| `portcullis_winch_drop` | Two turns the other way in 0.8 seconds, as the gate falls |

The player's part is in `animations/winch.animation.json`: `turn` for working the crank and `jam` for the wire kit, both loops, each with a first person copy.

### Combination Safe

The body is hollow. The door sits in the same space as the body and turns about x 14.4, z 1.5. It swings out to the north, which is a negative turn about the y axis. The dial and the handle are full size models, so that their detail fits the grid, and are drawn smaller on the door. Both spin about their z axis and move with the door.

| Part | Position | Scale |
|---|---|---|
| `combination_safe_dial` | 8.4, 9.8, 1.25 | 0.55 |
| `combination_safe_handle` | 6.2, 5.9, 1.05 | 0.28 |

The dial has 40 marks, one for each number from 0 to 39, so one number is 9 degrees.

### Prize Chest

The chest is drawn in five metals. `prize_chest`, `prize_chest_lid` and `prize_chest_lid_open` hold the shape, and a child model for each metal, such as `prize_chest_gold`, fills in the textures. Every model sits in the same space as the chest, so none of them needs moving into place. The deposit box blockstate draws the top prize box with the gold models. The other metals are ready for the block that knows its vault's metal.

| Model | Drawn | Notes |
|---|---|---|
| `prize_chest_ring`, `prize_chest_ring_unique` | While the lock is open and the chest is not | A ring of radius 12.5 about 8, 6, 8. White for an ordinary prize, purple for a unique |
| `prize_chest_light` | While a unique's chest opens | Purple light spilling out of the chest, scaled about 8, 7, 8 |

Draw both at full brightness, on a translucent layer. The rings reach 4.8 past the block on each side. Most prize chests stand against a wall, so the back of the rings is hidden inside it.

The clips are in `animation/prize_chest.animation.json`. Their project is `tools/models/prize_chest_clips.bbmodel`, which holds the whole chest as one rig. It sits outside this folder because it exports clips and not a model.

The clips use the Bedrock format, which mirrors some signs. For the true motion, flip the sign of a rotation about x or y and of a position along x, and leave the rest as they are. So the lid's -90 about x in the file is a turn of +90 that lifts its front edge. `MotionClip`, which plays the door clips, reads one bone on one channel. These clips move up to four bones, so whatever draws the chest has to read each bone by name.

The `lid`, `light` and `item` bones are children of `chest`, whose pivot is 8, 0, 8. The clip file does not record that. Apply the chest's motion to all three first, then their own, or they stay behind when the chest hops and rocks.

| Clip | Length | Motion |
|---|---|---|
| `open` | 1.5 seconds | The lid turns 90 degrees about its hinge at 8, 8, 14.5 and the chest gives a small hop |
| `open_unique` | 3 seconds | The lid jumps at 0.1, 0.45, 0.8 and 1.1 seconds, with each rattle in the sound, and is thrown open at 1.45. The chest rocks a little with each jump. The light grows with it. The `item` bone, which starts at 8, 5, 8 inside the chest, rises 13.5 and turns once |
| `ring` | 4 seconds, loops | One turn of the ring |
| `ring_unique` | 1.5 seconds, loops | Two rings, tilted 24 degrees each way about the z axis, each turning once in opposite directions |

When a clip ends, swap `prize_chest_lid` for `prize_chest_lid_open`. The lid is in the same place in both.

## Entity Parts

These export to `models/entity/`. The renderer loads them as extra models.

### Tax Wagon

The ground is y 0. Wheels spin about their x axis. Draw the whole wagon at 1.25 times its size, positions included, so that it stands well beside vanilla horses. Each horse then stands 16.25 to the side of the pole, with its middle 59 in front of the wagon's. There the trace ends on the pole meet the rings at the back of the harness.

| Part | Position | Turns |
|---|---|---|
| `tax_wagon` | 8, 8, 8 | |
| `tax_wagon_wheel_front`, one each side | -5 and 21, 7, -7 | Radius 7 |
| `tax_wagon_wheel_back`, one each side | -5 and 21, 10, 21.6 | Radius 10 |
| `tax_wagon_pole` | 8, 8, -38 | Steers about its back end, x 8, z 32 in its own model |

### Horse Harness

`horse_harness` fits the body of the vanilla horse: x 3 to 13, y 11 to 21, z -4 to 18, with the feet at y 0. `horse_bridle` fits the head and turns with it, about 8, 20, -4. `horse_bridle_plume` goes on the crown of the bridle at 8, 39.6, -2.3 and turns with the head too. Vanilla draws a grown horse at 1.1 times its size, so draw these at 1.1 as well.

### Rail Carts

The top of the rail is y 0. `rail_cart_wheelset` is one axle with two wheels of radius 3, and it spins about its x axis.

| Cart | Axle positions |
|---|---|
| `bullion_cart` | 8, 3, -1.8 and 8, 3, 17.8 |
| `guard_cart` | 8, 3, 2 and 8, 3, 14 |
