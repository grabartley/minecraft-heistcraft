# Door model tools

This Gradle module composes a swinging door's leaves from its recipe, turns any other door's or hatch's Blockbench project into the block models the mod ships, and builds preview `.bbmodel` files from those shipped models so they can be rendered and reviewed. It also draws `door_hardware.png`. The `door-model` skill in `.claude/skills/door-model/` describes how a door is modelled. This file covers the tools.

The module is plain Java with no Minecraft dependency. It is not part of the mod jar. You only need the JDK the mod already uses.

## How the tasks work

Every task is in the `heistcraft tools` group, so `./gradlew tasks --group "heistcraft tools"` lists them with a one line description.

- Parameters are Gradle properties: `-Pstyle=barn_door`. A flag is on when given with no value (`-PnoPanel`) or `=true`. Any other parameter given with no value fails.
- A missing or bad parameter fails the task with a message that names it and shows an example, such as `Missing -Pstyle. For example: -Pstyle=barn_door`.
- Relative paths are read from the repo root, so the tasks work from any folder.
- `-Passets` defaults to the repo's `src/main/resources/assets/heistcraft`. Point it at a copy to try a change without touching what ships.
- Blockbench projects and previews live outside the repo, in the art folder `~/blockbench/heistcraft`. A door's project is `~/blockbench/heistcraft/<style>/<style>.bbmodel` unless `-Pproject` says otherwise. A preview is written to `~/blockbench/heistcraft/previews/<name>.bbmodel` unless `-Pout` says otherwise.
- A missing project, assets folder or other input fails with a message naming the file. A preview fails with a message telling you to run `setupDoorArt` when the vanilla folder is missing.
- When a task finishes it prints one line saying what it wrote.

## Setup

### setupDoorArt

```bash
./gradlew :tools:door-model:setupDoorArt
```

No parameters. Unpacks the vanilla block textures and block models from the Minecraft client jar that Loom keeps in the Gradle cache into `~/blockbench/heistcraft/vanilla`. Previews read vanilla textures and models from there. Run it once, and again after a Minecraft version bump. If the jar is not in the cache yet it fails and tells you to run `./gradlew genSources` (or any build of the mod) first.

### doorMaterials

```bash
./gradlew :tools:door-model:doorMaterials
```

| Parameter | Default | Meaning |
|---|---|---|
| `out` | `~/blockbench/heistcraft/door_materials.json` | Where to write the file |

Writes the material tables the slicer uses, as JSON, so scripts that write cubes into a project can read them instead of keeping their own copy:

| Key | What it holds |
|---|---|
| `panels` | Style to the vanilla texture its panel and particle use. A style not listed uses its own `heistcraft:block/<style>_<segment>_<column>` texture |
| `turned` | Styles whose planks run upright |
| `bordered` | Vanilla textures with a border round their edge, which the slicer draws from their middle |
| `dyes` | The 16 dye names in vanilla order |
| `glint` | The two material names a glass glint is drawn with: `long` and `short` |

## Composing

### composeDoor

```bash
./gradlew :tools:door-model:composeDoor -Pstyle=keep_door
```

| Parameter | Default | Meaning |
|---|---|---|
| `style` | required | The door style, such as `keep_door` |
| `assets` | the repo's assets | Assets folder to write into |
| `recipe` | `tools/door-model/recipes/<style>.json` | The recipe to compose |

Composes a whole leaf for every size from one by two to five by five. A recipe with `"flat": true` is a hatch: its leaf lies down and comes in every size from one by one, with one hinge. A hatch also gets its rail, `<assets>/models/block/<style>_hinge.json`, riveted with the `studs` material when the recipe has `"rail": {"studs": ...}`, and its item model, `<assets>/models/item/<style>.json`, which shows the one by one leaf. A recipe with `"hinged": false`, such as a panel door, gets one leaf per size, listed as the left hinge, and the index says `"hinged": false`. It cuts each leaf at its cell seams, pulls proud parts in off the outer edges, and writes the pieces to `<assets>/models/block/leaf/<style>/`, deleting that style's old pieces first. A piece is named by a hash of what it holds, so cells that match share one file. `<assets>/door_leaves/<style>.json` lists the pieces of each leaf size for each hinge, bottom row first and hinge column first. The game and `previewDoor` both read that index. A recipe with a `flap` list also gets, for each leaf size and hinge, a flap cut of the bottom cell in every column, listed under `flap` in the index. The game draws it on the cell the pet flap sits in. A recipe with `dyes` also gets a child of every piece for each of the 16 dyes, in `leaf/<style>/<dye>/`, with the `from` texture swapped for the `to` texture, `<dye>` filled in. The index lists the dyes, and the game draws the child for the dye of the door. It prints `<style>: wrote <n> leaf pieces`.

A recipe that cannot be composed fails with the recipe's path and what is wrong, such as a part it does not know or a rail that does not fit a leaf. The `door-model` skill lists what a recipe may hold.

## Slicing

### sliceDoor

```bash
./gradlew :tools:door-model:sliceDoor -Pstyle=netherite_door -Pframed
```

Slices one door project into its cell block models under `<assets>/models/block`, then runs the edge pull-in (`doorEdges`) over every door cell model.

| Parameter | Default | Meaning |
|---|---|---|
| `style` | required | The door style, such as `netherite_door` |
| `assets` | the repo's assets | Assets folder to write into |
| `project` | `~/blockbench/heistcraft/<style>/<style>.bbmodel` | The Blockbench project to slice |
| `profile` | `swing` | `swing` for a door whose leaf runs along z, `panel` for a sliding, parting or rising door whose leaf runs along x |
| `noPanel` | off | Swing doors only: leave out the textured panel, for a door made of bars |
| `framed` | off | Swing doors only: the panel keeps only its two broad faces, because a frame drawn right through the leaf owns its edges |
| `cull` | off | Drop every face another cube covers. Clear doors need this, because they would show the hidden faces |
| `head` | `0` | Panel doors only: the fraction of a block at the top that stays put when the door opens. A top row cube below the cut line loses its down face |

A swing door writes four files per cell: `<style>_<segment>_<column>_left.json`, `_right.json` (the mirror), and `_left_open.json` and `_right_open.json`, which point at the other hinge's closed model. A panel door writes one `<style>_<segment>_<column>.json` per cell. It prints `<style>: wrote <n> models; edge pull-in changed <m> models`.

Some doors need more than these options. Their slicing lives in a family class in the `families` package, and `sliceDoor` picks it from the style. For these styles `sliceDoor` takes only `style`, `assets` and `project`, and fails if any other option is given at all, even as `=false`.

| Style | What its family does |
|---|---|
| `dutch_door` | Seven bands of the project, one per row and split state, stacked 64 apart. Writes `dutch_door_<row>_<split>_<column>_*` |
| `pet_door` | The door from the lower 56 pixels, and the flap cells from the band at 64. The flap pieces come from `~/blockbench/heistcraft/pet_door/source/flap_cut_source.json`. Also writes `mechanism/pet_flap.json` |
| `bookshelf_door` | Open leaves only. The closed door is the vanilla bookshelf |
| `saloon_door` | Two short bands, moved to the middle of the block, on `minecraft:block/block` |
| `stained_glass_door` | Culled lead models with no glass of their own, and a child per dye that names its glass. Deletes its old models first and adds the `column` property to its blockstate |
| `camouflage_door` | One leaf cube that culls every face but the room side. The closed door is plain stone |
| `shoji_door`, `curtain_door`, `automatic_door`, `portcullis_door`, `roller_shutter_door`, `drawbridge_door` | The panel profile, with each door's own head: 1/16 for the curtain, 3/16 for the automatic door, 1/4 for the roller shutter, none for the rest |

Examples:

```bash
./gradlew :tools:door-model:sliceDoor -Pstyle=barred_door -PnoPanel
```

```bash
./gradlew :tools:door-model:sliceDoor -Pstyle=sandstone_door -Pframed -Pcull
```

```bash
./gradlew :tools:door-model:sliceDoor -Pstyle=dutch_door
```

### doorEdges

```bash
./gradlew :tools:door-model:doorEdges
```

| Parameter | Default | Meaning |
|---|---|---|
| `assets` | the repo's assets | Assets folder to work on |

Pulls frame ends in off the outer edges of every door cell model, so they do not go black in a wall or z-fight with it when the door stands open. Only models whose edges move are rewritten, so it is safe to run twice. `sliceDoor` runs it for you. It prints `edge pull-in changed <n> models`.

### sliceHatch

```bash
./gradlew :tools:door-model:sliceHatch -Pstyle=vault_hatch -Pparticle=minecraft:block/iron_block
```

| Parameter | Default | Meaning |
|---|---|---|
| `style` | required | The hatch style |
| `particle` | required | The texture for the break particles |
| `assets` | the repo's assets | Assets folder to write into |
| `project` | `~/blockbench/heistcraft/<style>/<style>.bbmodel` | The Blockbench project to slice |
| `recipe` | `tools/door-model/recipes/<style>.json` | If a recipe is here, the style is composed and `sliceHatch` refuses it |

Writes the hatch's cell models, its rail, its item model and its blockstate. It prints `<style>: wrote <n> models`. A style with a recipe is composed with `composeDoor`, so `sliceHatch` refuses it. Only the vault hatch is sliced.

The project holds a flat leaf, y 13 to 16, with its hinge at x 0. Columns run along x and rows along z. The leaf is drawn four times so the slicer can find every cell: a three by three leaf at the origin for the first, inner and last cells, a one wide strip for the `only` column, a one long strip for the `only` row, and a one by one, each 64 pixels along from the last. Cubes named with `#rail` form the rail left in the floor when the hatch opens, drawn from x 96. Cubes named with `#item` are added to the item model, drawn from x 128. The item is the one by one cell plus those cubes.

### hardwareSheet

```bash
./gradlew :tools:door-model:hardwareSheet
```

| Parameter | Default | Meaning |
|---|---|---|
| `out` | the repo's `textures/block/door_hardware.png` | Where to write the sheet |

Draws the 64x64 sheet of metal swatches that `@iron.bevel` and the other swatch names read. The rough swatches use the same seeded random numbers every time, so the sheet always comes out the same. If the file already has exactly these pixels it is left alone and the task prints `unchanged`, so running it does not touch git.

## Previews

A preview is built from the shipped models, not from the project, so it also catches slicing faults. Render it with `bbmodel_render`.

### previewDoor

```bash
./gradlew :tools:door-model:previewDoor -Pstyle=barn_door -Psizes=1x2,3x3,5x5 -Pwall=block/stone_bricks
```

| Parameter | Default | Meaning |
|---|---|---|
| `style` | required | The door style |
| `assets` | the repo's assets | Assets folder to read |
| `sizes` | `1x2,2x3,3x3,4x4,5x5` | Door sizes, width by height, side by side |
| `open` | `false` | `true` to stand every leaf open, or `upper` to open only the upper leaf of a `dutch_door` |
| `noSplit` | off | Make an even width door one wide leaf instead of a double door |
| `wall` | none | A vanilla texture to set each door into, such as `block/sandstone` |
| `dyes` | none | `stained_glass_door` only: one dye per size, such as `red,blue,undyed` |
| `flap` | `shut` | `pet_door` only: the state of the flap, `shut`, or swung 45 degrees `forward` or `back` about its hinge |
| `mechanism` | off | `vault_door` only: add the collar and wheel at each leaf's centre |
| `perRow` | `0` | Start a new row above after this many sizes, so one render can hold every size. `0` keeps one row |
| `out` | `~/blockbench/heistcraft/previews/<style>.bbmodel` | Where to write the preview |

A style with a leaf index is staged from its whole leaf pieces, as the game draws it. It prints `<out> <n> cubes`.

### previewHatch

```bash
./gradlew :tools:door-model:previewHatch -Pstyle=oak_hatch -Psizes=5x5,4x4 -Pfloor=block/stone_bricks -Pdegrees=45
```

| Parameter | Default | Meaning |
|---|---|---|
| `style` | required | The hatch style |
| `assets` | the repo's assets | Assets folder to read |
| `sizes` | `1x1,2x2,3x3,4x4,5x5` | Hatch sizes, side by side |
| `degrees` | `0` | How far the leaves are swung open, from 0 to 90 |
| `noSplit` | off | Make an even width hatch one leaf |
| `floor` | `block/oak_planks` | The floor texture round the hatch |
| `wall` | `block/stone_bricks` | The texture of the shaft below |
| `ring` | `2` | How many blocks of floor round the hatch, 0 or more |
| `shaft` | `2` | How many blocks deep the shaft is, 0 or more |
| `underside` | off | Turn the whole scene over, to see the hatch from below |
| `out` | `~/blockbench/heistcraft/previews/<style>.bbmodel` | Where to write the preview |

Render it from the `top` view with `orthographic` on. It prints `<out> <n> cubes`.

### previewSaloon

```bash
./gradlew :tools:door-model:previewSaloon -Pswing=forward
```

| Parameter | Default | Meaning |
|---|---|---|
| `swing` | `resting` | `resting`, `forward` or `back` |
| `assets` | the repo's assets | Assets folder to read |
| `out` | `~/blockbench/heistcraft/previews/saloon_door.bbmodel`, or `saloon_door_<swing>.bbmodel` for a swing | Where to write the preview |

Stands a pair of saloon doors, one leaf on each hinge, and a single leaf beside them, all in the chosen swing.

### previewPanelDoor

```bash
./gradlew :tools:door-model:previewPanelDoor -Pstyle=curtain_door -Pprogress=0.5 -Ptint=200,60,60
```

| Parameter | Default | Meaning |
|---|---|---|
| `style` | required | One of the panel doors: shoji, curtain, automatic, portcullis, roller shutter or drawbridge |
| `progress` | `0` | How far open, from 0 (shut) to 1 (fully open) |
| `sizes` | `1x2,3x3,5x5` | Door sizes, side by side |
| `wall` | the door's own wall | The wall texture. Each panel door has one it is usually built in |
| `tint` | none | Multiply the door's own textures by a colour, `red,green,blue`, since a preview does not apply a dye tint |
| `assets` | the repo's assets | Assets folder to read |
| `out` | `~/blockbench/heistcraft/previews/<style>_stage_<percent>.bbmodel` | Where to write the preview |

Draws the composed panel of each size, then cuts and moves each cell the way the game does at that progress: a shoji door slides, a curtain or automatic door parts, a portcullis or roller shutter rises, and a drawbridge lowers about the slab its outline gives.

### doorLineup

```bash
./gradlew :tools:door-model:doorLineup -Psize=2x3 -PperRow=8
```

| Parameter | Default | Meaning |
|---|---|---|
| `size` | `1x2` | One door size used for every door |
| `perRow` | `12` | Doors in each row |
| `styles` | every `*_door` blockstate | The doors to stand, in order. Each may carry a vanilla texture swap: `barn_door=mangrove_planks=spruce_planks` shows the barn door with spruce planks in place of mangrove |
| `wall` | none | A wall texture round each door |
| `assets` | the repo's assets | Assets folder to read |
| `out` | `~/blockbench/heistcraft/previews/lineup.bbmodel` | Where to write the preview |

Stands doors side by side, so you can check no two look alike, or compare a few choices for one door:

```bash
./gradlew :tools:door-model:doorLineup -Psize=2x3 -Pstyles=sandstone_door,sandstone_door=sandstone=red_sandstone -Pwall=block/stone_bricks
```

## Adding a door family

Most doors only need `sliceDoor` with the right options. A door that needs more, such as extra blockstate properties or a part cut from a source model, gets a class in `families/` that implements `DoorFamily` and is named in `DoorFamilies`. Build it from the shared pieces in `slice/`: `CellSlicer.cell` for one cell's cubes, `SwingPanel`, `Mirror.z`, `SwingSet` and `BlockModels`, and `Band` to slice one band of a stacked project. Give it a `<Class>Test` beside the others.

## Layout

| Package | What is in it |
|---|---|
| `cli` | The command line entry point the tasks call, and argument checks |
| `compose` | Composing a leaf from a recipe: sizes, rules, the layout, each part, and writing the pieces and their index |
| `slice` | Cutting a project into cell models: cells, faces, materials, the quad split, mirroring, culling |
| `families` | Door families with their own slicing, and the panel door table |
| `edges` | The edge pull-in |
| `hatch` | The hatch slicer |
| `preview` | The preview stage and each kind of preview |
| `materials` | Panel textures, turned and bordered tiles, and their JSON export |
| `hardware` | The hardware sheet and the seeded random numbers it uses |

Shared JSON reading, writing and copying lives in `tools/common`.
