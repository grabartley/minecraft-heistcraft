# Door model tools

This Gradle module composes each door and hatch from its recipe into whole leaf models and builds preview `.bbmodel` files from those shipped models so they can be rendered and reviewed. It also draws `door_hardware.png`. The `door-model` skill in `.claude/skills/door-model/` describes how a door is modelled. This file covers the tools.

The module is plain Java with no Minecraft dependency. It is not part of the mod jar. You only need the JDK the mod already uses.

## How the tasks work

Every task is in the `heistcraft tools` group, so `./gradlew tasks --group "heistcraft tools"` lists them with a one line description.

- Parameters are Gradle properties: `-Pstyle=barn_door`. A flag is on when given with no value (`-PnoSplit`) or `=true`. Any other parameter given with no value fails.
- A missing or bad parameter fails the task with a message that names it and shows an example, such as `Missing -Pstyle. For example: -Pstyle=barn_door`.
- Relative paths are read from the repo root, so the tasks work from any folder.
- `-Passets` defaults to the repo's `src/main/resources/assets/heistcraft`. Point it at a copy to try a change without touching what ships.
- Previews live outside the repo, in the art folder `~/blockbench/heistcraft`. A preview is written to `~/blockbench/heistcraft/previews/<name>.bbmodel` unless `-Pout` says otherwise.
- A missing recipe, assets folder or other input fails with a message naming the file. A preview fails with a message telling you to run `setupDoorArt` when the vanilla folder is missing.
- When a task finishes it prints one line saying what it wrote.

## Setup

### setupDoorArt

```bash
./gradlew :tools:door-model:setupDoorArt
```

No parameters. Unpacks the vanilla block textures and block models from the Minecraft client jar that Loom keeps in the Gradle cache into `~/blockbench/heistcraft/vanilla`. Previews read vanilla textures and models from there. Run it once, and again after a Minecraft version bump. If the jar is not in the cache yet it fails and tells you to run `./gradlew genSources` (or any build of the mod) first.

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

Composes a whole leaf for every size from one by two to five by five. A recipe with `"flat": true` is a hatch: its leaf lies down and comes in every size from one by one, with one hinge. A hatch also gets its rail, `<assets>/models/block/<style>_hinge.json`, riveted with the `studs` material when the recipe has `"rail": {"studs": ...}`, and its item model, `<assets>/models/item/<style>.json`, which shows the one by one leaf. A recipe with `"hinged": false`, such as a panel door, gets one leaf per size, listed as the left hinge, and the index says `"hinged": false`. It cuts each leaf at its cell seams, pulls proud parts in off the outer edges, and writes the pieces to `<assets>/models/block/leaf/<style>/`, deleting that style's old pieces first. A piece is named by a hash of what it holds, so cells that match share one file. `<assets>/door_leaves/<style>.json` lists the pieces of each leaf size for each hinge, bottom row first and hinge column first. The game and `previewDoor` both read that index. A recipe with a `flap` list also gets, for each leaf size and hinge, a flap cut of the bottom cell in every column, listed under `flap` in the index. The game draws it on the cell the pet flap sits in. The leaves at the largest height or width also get `grow` in the index, for a door bigger than five by five. `rows` and `columns` list the growth seams of each panel, the top panel first for rows. Each hinge maps `<column>,<row>` to a piece, where `g<n>` is an extra cell grown at seam `n` and a plain number is a cell of the leaf itself. A seam is chosen only where every cube it cuts is longer than half a cell and none is turned, no point part or group of touching point parts spans it, and no run of short pieces, such as bars or studs, sits on both sides of it. A leaf with no such seam repeats one cell instead: the cell nearest the middle that holds no point part and whose cuts at its foot match its cuts at its head. On that axis `g<n>` is a copy of cell `n - 1`. A leaf with neither fails to compose. The game and the composer place grown cells with the same code, in `src/leaf`, which the mod and this module both build. A recipe with `dyes` also gets a child of every piece for each of the 16 dyes, in `leaf/<style>/<dye>/`, with the `from` texture swapped for the `to` texture, `<dye>` filled in. The index lists the dyes, and the game draws the child for the dye of the door. It also writes `<assets>/models/block/<style>.json`, which holds only the particle the block breaks into, and the style's blockstate. A door's blockstate has one variant that points at that model, because the game draws the pieces itself. A hatch's points at that model when shut, and at its rail turned to face when open. It prints `<style>: wrote <n> leaf pieces`.

A recipe that cannot be composed fails with the recipe's path and what is wrong, such as a part it does not know or a rail that does not fit a leaf. The `door-model` skill lists what a recipe may hold.

## Drawing

### hardwareSheet

```bash
./gradlew :tools:door-model:hardwareSheet
```

| Parameter | Default | Meaning |
|---|---|---|
| `out` | the repo's `textures/block/door_hardware.png` | Where to write the sheet |

Draws the 64x64 sheet of metal swatches that `@iron.bevel` and the other swatch names read. The rough swatches use the same seeded random numbers every time, so the sheet always comes out the same. If the file already has exactly these pixels it is left alone and the task prints `unchanged`, so running it does not touch git.

## Previews

A preview is built from the shipped models, so it shows what the game draws. Render it with `bbmodel_render`.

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

## Layout

| Package | What is in it |
|---|---|
| `cli` | The command line entry point the tasks call, and argument checks |
| `compose` | Composing a leaf from a recipe: sizes, rules, the layout, each part, and writing the pieces and their index |
| `slice` | Cutting a composed leaf into cell models: cells, faces, materials, the quad split, mirroring |
| `hatch` | The blockstate and item display every hatch uses |
| `preview` | The preview stage, each kind of preview, and the panel door table |
| `materials` | Bordered tiles, dyes and glass |
| `hardware` | The hardware sheet and the seeded random numbers it uses |

Shared JSON reading, writing and copying lives in `tools/common`.
