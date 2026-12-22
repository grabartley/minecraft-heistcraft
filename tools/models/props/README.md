# Heist Props

These are the Blockbench projects for the heist props. [ADR 0099](../../../docs/adr/0099-heist-props-are-plain-models-in-parts.md) says why they are plain models in parts.

Each project exports to one JSON file under `src/main/resources/assets/heistcraft/models/`. Edit the project with the bbmodel MCP, then export it with `bbmodel_export_java_block`, version `1.9.0`. Write vanilla textures with the `minecraft:` prefix. `HeistPropModelsTest` checks the result.

All numbers below are in model units, 16 to a block. North is the front of every model. A position is where the model's 8, 8, 8 goes.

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
| Museum relic case | `relic_case_bottom`, `relic_case_top`, `relic_case_top_open` | The top needs the cutout render layer for its glass. The relic lies on the gold plate, at y 1.9 of the top block |
| Combination safe | `combination_safe`, `combination_safe_door`, `combination_safe_dial`, `combination_safe_handle` | See below |
| Ledger Eye | `ledger_eye`, `ledger_eye_head`, `ledger_eye_head_off` | The bracket hangs on the wall to its south. The head turns about 8, 8, 8 |

### Combination Safe

The body is hollow. The door sits in the same space as the body and turns about x 14.4, z 1.5. The dial and the handle are full size models, so that their detail fits the grid, and are drawn smaller on the door. Both spin about their z axis and move with the door.

| Part | Position | Scale |
|---|---|---|
| `combination_safe_dial` | 8.4, 9.8, 1.25 | 0.55 |
| `combination_safe_handle` | 6.2, 5.9, 1.05 | 0.28 |

The dial has 40 marks, one for each number from 0 to 39, so one number is 9 degrees.

## Entity Parts

These export to `models/entity/`. The renderer loads them as extra models.

### Tax Wagon

The ground is y 0. Wheels spin about their x axis.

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
