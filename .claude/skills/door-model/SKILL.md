---
name: door-model
description: Model a door style or block in HeistCraft as real 3D geometry. Use when adding a door style, or improving how any door looks. Every door and hatch but a few is a recipe composed whole for each leaf size. The vault door, the vault hatch and the saloon, bookshelf and camouflage doors ship as finished cell models. Every size is judged out of game before any in-game QA.
---

# Door Model

There are two ways a door gets its models.

- **A recipe.** A swinging door, a panel door (sliding, parting, rising or lowering) or a hatch is a JSON recipe in `tools/door-model/recipes`, and `composeDoor` builds a whole leaf for every size from one by two to five by five. A door wider or taller than five, which a server can allow, grows the five by five leaf one cell at a time at seams the composer picks. A seam is clean when every cube it cuts is longer than half a cell and none is turned. A point part, such as a handle, crest, glint, porthole, spot or cluster, is judged whole with every point part it touches, and no seam passes through one. A run of short pieces, such as bars, bar caps, teeth, studs or creep steps, is never split, so a grown cell never leaves a gap in it. A part that runs across the leaf, such as a slab, frame, rail or band, stretches. A leaf with no clean seam repeats the cell nearest the middle that tiles: it holds no point part, and what is cut at its foot matches what is cut at its head. Bars and band studs on the leaf a door grows from are spaced to divide a cell evenly, so that cell always tiles. A leaf with no clean seam and no cell that tiles fails to compose. [ADR 0085](../../../docs/adr/0085-a-door-leaf-is-composed-whole-from-a-recipe.md) has the reasoning. A style with a file there is composed. Read **Recipes** below.
- **Finished cell models.** The vault door, the vault hatch and the saloon, bookshelf and camouflage doors ship as one block model per cell, for every row, column, hinge and state, under `models/block`. Those files are the only source: no tool writes them, and their look is approved. [ADR 0047](../../../docs/adr/0047-a-door-is-modelled-in-blockbench-and-sliced-into-cells.md) has the history. Change one only to fix a fault: import the file with `bbmodel_import_java_block`, edit it in the bbmodel MCP, export it back with `bbmodel_export_java_block`, and check it with `previewDoor`. A new door is always a recipe.

Never change the vault door. It is finished, and it never gets a recipe.

**Materials** and **Quality Bar** apply to both.

The tools are Gradle tasks in the `:tools:door-model` module. [tools/door-model/README.md](../../../tools/door-model/README.md) lists every task with its parameters, defaults and output. Run `./gradlew :tools:door-model:setupDoorArt` once, so previews can read vanilla textures.

## Recipes

A recipe has a `particle` texture, a `layout`, and a list of `parts`. `front` moves the whole leaf across its cell, in pixels from the face a swinging door hangs on: a panel door sits at 6.5, in the middle of its wall, and a drawbridge at 13, so its 3 pixel body fills the slab it lowers about. `"flat": true` lays the leaf down as a hatch, as [Hatches](#hatches) describes. Without `front`, a standing leaf sits at 0 and a flat one at 13. A recipe that names `dyes`, as `{"from": "minecraft:block/glass", "to": "minecraft:block/<dye>_stained_glass"}`, is drawn in every dye: the composer writes a child of each piece per dye in `leaf/<style>/<dye>/` that swaps `from` for `to`, and the game picks the child by the dye of the door. `previewDoor -Pdyes` shows one dye per size. The composer has no style names in it, so a new look is a new recipe, and a shape the parts cannot say is a new part class in `compose/` with its own test.

Any number may be a table, so the design changes with the leaf: `{"by": "height", "values": [a, b, c, d, e]}` picks by the leaf's height in blocks. `by` is `width`, `height`, `min`, `max`, or `scale`. Scale is the height, capped at one more than the width, and suits hardware. A part with `"when"` set to a table of 0 and 1 is left out at some sizes.

| Layout key | Meaning |
|---|---|
| `stile`, `topRail`, `bottomRail` | Frame widths in pixels |
| `rails` | Rails between, with `thickness` and either `at` (centre heights, negative counts from the top) or `count` (spread evenly) |
| `mullions` | The same, across the leaf |

| Part | Draws | Keys |
|---|---|---|
| `slab` | The leaf's body | `material`. `depth` as `[front, back]`, 0 to 3 by default. `"within": "frame"` keeps it inside the frame, as glass needs. `rows` (`top`, `bottom`, `upper`, `lower` or `all`) fills only those rows of bays inside the frame, so one leaf can hold glass over boards. A slab and the frame are carved round any `porthole` or `flap` |
| `frame` | Stiles and top and bottom rails, right through the leaf | `material`, `proud`. `stileMaterial` lets grain run up the stiles. `studs` with `material`, `size`, `spacing`, `proud` sets a ring of studs down the middle of the frame |
| `rails` | The rails and mullions of the layout | `material`, `mullionMaterial`, `proud` |
| `bays` | A raised panel, a bead ring, or both, in each space the layout leaves | `material` for a panel, `proud`, `margin` from the bay's edge, `smallest` panel worth drawing. `bead` with `material`, `width`, `proud`. `rows` is `top`, `bottom`, `upper`, `lower` or `all` |
| `bands` | Straps across the leaf. With no `material` it is a row of studs | `at` (centre heights, negative from the top), `thickness`, `proud`, `side` (`hinge`, `handle` or `middle`; a band from the middle has no `tip`). `length` of 1 or less is a share of the leaf's width, more is pixels. `tip` adds a narrow end to a band thicker than 2 that stops short of the far edge. `studs` with `material`, `size`, `spacing`, `proud` |
| `handle` | A handle on both faces | `kind`, `material`, `plate`, `y` (centre height, `{"rail": n}` to sit on a rail of the layout, or `"middle"` to centre the whole handle on the leaf), `inset` from the handle edge, `base` (how proud the part under it stands). `size` is the ring's width for `ring` (2.5 is the small one), the length for `bar`, the side for `knob`, and the width for `lockbox`, a box right through the leaf with a keyhole and a pull on each face |
| `crest` | One turned square, in the middle column | `material`, `boss`, `size` (0 leaves it out), `proud`. `row` picks the row of bays, the middle one by default. `y` and `along` place it by hand |
| `glint` | The glass glint group, inside the frame's top corner | `corner` (`hinge` or `handle`), `longs`, `shorts`, `thick`, `inset`, and the pane's `depth` |
| `bars` | A run of evenly spaced bars in each bay, such as glazing bars | `material`, `thickness`, `count` or `spacing` (at least one bar must fit), `direction` (`up` or `across`), `rows`, `proud`, or `depth` as `[front, back]` to sit inside the leaf. `caps` with `material`, `size`, `proud` crowns each upright bar that reaches the top of the leaf with a turned square. `teeth` with `material`, `size`, `proud` hangs a turned square point under the foot of each upright bar in the bottom row, as on a portcullis |
| `porthole` | A round window in the middle of the leaf: a stepped rim right through it, a hole carved out of the slab, clear vanilla glass, and a glint centred on the glass. Glint strokes that would cross the rim are left out | `material` for the rim, `size` across, `rim` width, `y` (centre height, negative from the top), `proud`, `longs`, `shorts`. `bolts` with `material`, `count`, `size`, `proud` |
| `creep` | A ragged growth up from the foot, such as sculk | `material`, `height`, `proud`, and `edge`: a list of `[width, share]` steps, repeated along the leaf, each rising to that share of the height |
| `spots` | Round discs on both faces, such as the spots on a mushroom cap | `material`, `proud`, `smallest` radius (1 by default), and `at`: a list of `[along, up, across]`, where `along` and `up` are shares of the opening and `across` is a share above 0 and at most 1 of its smaller side. A disc is kept inside the opening. When two discs of one part would touch, every disc of that part shrinks until a pixel parts them. Stack parts with rising `proud` for rings, as the amethyst geode does |
| `cluster` | A few crystals fanning out from one base | `material`, `size`, `proud`, `at` as `[along, up]` shares of the opening, and `crystals`: a list of `[angle, share of the size, offset in widths]`. An angle is 0, 22.5 or 45 either way, a share is above 0 and at most 1, and an offset is at most one width either way. A leaning crystal turns about the middle of the base |
| `flap` | A pet flap opening at the foot of one column: a hole through the slab and frame, lined with two jambs and a lintel right through the leaf. List it under the recipe's `flap` key, not `parts`: the composer then writes a flap cut of the bottom cell for every column, and the game draws one on the cell `PetFlapColumn` picks | `material` for the lining, `border` width, `proud`. The opening is 6 by 7 pixels, the size of the flap in `mechanism/pet_flap` |

`proud` is how far a part stands out of each face, in pixels.

The loop:

1. Edit the recipe.
2. `./gradlew :tools:door-model:composeDoor -Pstyle=<style>`
3. Build the sheet of every size: `./gradlew :tools:door-model:previewDoor -Pstyle=<style> -Psizes=1x2,2x2,3x2,4x2,5x2,1x3,2x3,3x3,4x3,5x3,1x4,2x4,3x4,4x4,5x4,1x5,2x5,3x5,4x5,5x5 -PperRow=5 -Pwall=block/stone_bricks`
4. Render the preview with `bbmodel_render`, `front`, `orthographic`, lighting `outdoor`. Then again with `-Popen=true` from `three-quarter`, and the `back` view.
5. Repeat. Stop after three passes on one door and note what is unresolved.

`LeafComposerTest` checks every shipped recipe at every size: nothing leaves the leaf, and relief stays inside the limit.

A double door is the same leaf twice, mirrored. Design the leaf so two of them side by side read as a pair.

The Dutch door's split rail and the top of its shelf sit where `DutchRows` parts the halves, which `DutchRowsTest` checks for the rule and `DutchDoorPartsTest` checks against the recipe. The pet door's flap cut must clear the flap in `mechanism/pet_flap`, which ships as it is and no tool writes, on the column `PetFlapColumn` picks, which `PetFlapColumnTest` checks for every size, facing and split.

The composer cuts the whole leaf into its cells, and a cube crossing a seam is cut there with its cut faces dropped, so draw a strap as one long cube. Nothing is cut past the door's outer edge. Rotated cubes stay whole, in the cell holding their origin, and block models allow one axis at 22.5 or 45 degrees. Pieces of one world-aligned texture that meet face to face inside a cell are joined back into one cube.

Stay out of the game until the end. A render takes about a second. A game launch takes a minute. Only the last pass is in the game: motion, lighting, and how parts meet the wall need `scripted-qa`.

A panel door is one whole panel per size, with no hinge or double. The game turns it along its wall and cuts it as it slides, parts, rises or lowers, and a head piece of the top row stays put. Check the motion with `previewPanelDoor -Pstyle=<style> -Psizes=3x3 -Pprogress=0.5`, and again at 1. A drawbridge lowers about the slab its outline gives, so keep its body inside that slab. Give a panel recipe `"hinged": false`, since the game only draws its left pieces.

## Hatches

A hatch is a recipe like a door, with `"flat": true`. Its front defaults to 13, the top of the cell. The composer builds the leaf standing, then lays it down: its back face looks up, the leaf fills y 13 to 16, columns run along x from the hinge at x 0, and rows run along z. Layout and parts mean the same as on a door, so `height` in a table counts rows and a band from the `hinge` side is a hinge strap. A flat leaf comes in every size from 1x1 to 5x5. It has one hinge, since the second leaf of a double hatch is the first turned half round, so the composer writes only left pieces. Compose it with `composeDoor`, and put the handle in the recipe: the game draws nothing else on the leaf.

`composeDoor` also writes the rail the hatch leaves in the floor when it opens and the item, which is the one by one leaf. The rail is a plain dark iron strip along the hinge edge. `"rail": {"studs": "@iron.stud"}` rivets it twice in each cell with that material. The vault hatch ships as finished cell models, like the vault door.

- Preview: `./gradlew :tools:door-model:previewHatch -Pstyle=<style> -Psizes=5x5,4x4 -Pfloor=block/stone_bricks`. Add `-Pdegrees=45` or `-Pdegrees=90` for the swing and `-Punderside` to see it from below. Render it from the `top` view with `orthographic` on, and set it into the floor it would really be built in.

A closed hatch is walked on, so a 5x5 from above is the main view. The underside is seen as often.

## Materials

Name a cube and it needs no faces or UV.

| Name | Gives |
|---|---|
| `@iron.bevel#anything` | A swatch from `door_hardware.png`. Metals: iron, darkiron, gold, copper, brass, bronze, netherite. Kinds: bevel, flat, stud, rough |
| `@v:block/oak_planks#x` | A vanilla texture, world aligned |
| `@v:block/oak_planks~#x` | The same, turned a quarter, so planks run upright like door boards |
| `@m:block/curtain_door_cloth*#x` | Tinted by the door's dye in game. A `*` goes after any `~` |
| `@v:block/end_rod[0,0,2,15]#x` | One window of a vanilla sheet, for a texture that is not a tile |
| `@v:block/glass[2,2,5,5]^#x` | The same window on the two large faces only, kept out of the quad split |
| `@m:block/my_sheet#x` | A mod texture, world aligned |

For custom parts, give a cube ordinary faces and UV and name the project texture after its id, such as `heistcraft:block/foo`.

**Anything made of a vanilla material draws that material's vanilla texture**, so a resource pack reaches the whole door. That covers wood, brick, stone, sandstone, quartz, purpur, prismarine, tuff, deepslate, blackstone, bone, ice, glass, and iron, gold, netherite, and copper blocks. [ADR 0063](../../../docs/adr/0063-vanilla-materials-draw-vanilla-textures.md) has the reasoning, and [ADR 0064](../../../docs/adr/0064-a-bordered-vanilla-tile-is-drawn-from-its-middle.md) covers tiles with a border.

- A composed style names its materials in its recipe.
- A tile with its own pattern, such as bricks, planks, stone, and purpur, tiles as the vanilla block does. Each cell shows one whole tile, so seams line up at every size.
- A tile with a border drawn round its edge never shows that border on a door, because it would draw a grid at large sizes. `BORDERED` in `DoorMaterials` lists these: metal blocks, glass, stained glass, copper, polished stone, quartz side, cut sandstone, and sea lantern. `BlockModels.model` cuts every cube drawn from one on an 8 pixel grid. Each piece reads uv 4 to 12 of the same vanilla file, and neighbouring pieces are turned 180 degrees, so the edges that meet are the same row of pixels. It works for every style and needs nothing from the author beyond the material name. A piece no longer than 8 stays whole. Never mirror the pieces: mirroring gives a kaleidoscope.
- A new vanilla texture with a border goes in `BORDERED` here and in `VanillaMaterialTexturesTest`. Tile it at 5x5 next to the same tile in this mode before choosing. A pattern that sits in the middle of the tile, as in cut copper or emerald block, does not suit it. The middle of glass is empty, so a pane reads as clear and any frame must be geometry.
- A clear pane must not read as a hole. Give each leaf or hatch one glint group in a corner, with the `glint` part. A group is a few diagonal strokes of `GLINT_LONG` and `GLINT_SHORT` in `DoorMaterials`: long strokes 3 pixels square, stepped 3 along and 3 up, then short strokes 2 pixels square starting 5 along and stepped 2 along and 2 up. A thick group adds a second long stroke one pixel along from each. A full group is 4 long and 3 short strokes, thick. A name ending `^`, such as `@v:block/glass[2,2,5,5]^#x`, draws only the two large faces and is left out of the quad split. Keep the cube 0.05 proud of the pane on each side. Glass on a door is always the vanilla glass texture and always see-through, so nothing may sit behind a pane: a window in a slab is a real hole. Judge glass against a light backdrop, by rendering with `transparent` on in `bbmodel_render`, because the sky is what sits behind it in game.
- Never copy, tint, darken, or soften a vanilla tile into a PNG. If the tile is too loud or too plain, pick another vanilla block or add a frame in geometry.
- A swatch is for hardware only: handles, studs, straps, thin bands, and the vault door's hinges. A frame or a field in iron, gold, netherite, or copper uses the block. Brass, bronze, and dark iron have no vanilla block, so they stay swatches.
- A mod texture needs a reason: vanilla has no equal. The list lives in `VanillaMaterialTexturesTest`, and a new block texture fails that test until it is added with its reason in the ADR. Item sprites are not block surfaces and stay ours.

## Quality Bar

**People have to want this door in their build.** A door is a building block, not a showpiece. It sits in a wall beside vanilla blocks, usually at a big size, so calm beats clever. Always judge it set into a wall of the blocks it would really be built with, using `-Pwall`, in `outdoor` light, and ask whether you would place it.

- **Every door has a job.** [door-briefs.md](door-briefs.md) says the build each door belongs in and the one idea that sets it apart. Add a line there for a new door before modelling it.
- **One idea per door.** A strong frame and that one feature. Everything else stays quiet.
- **No two doors blur together.** Check with `./gradlew :tools:door-model:doorLineup`, which stands every door side by side.
- **The field stays calm.** A large door is mostly plain surface. Detail lives at the frame and the rails. Never fill every cell, because a repeat in every cell is wallpaper at 5x5.
- **No grid.** A 5x5 reads as one smooth door. If you can count the blocks in it, the tile or the geometry is wrong. Bordered tiles use the quad split above, and a tile with a motif, such as the arches in prismarine bricks, does not belong in a field.
- **One motif appears once.** A crest, a scroll, or a corner detail is a point part, drawn once on the leaf and never repeated when the door grows. A double door then shows a matched pair at its meeting edge. Bars, ribs, and pleats are the door's one idea and may repeat, as a run of even lines. Check 5x5 and 4x4 before calling it done.
- **Low contrast.** Relief stays close to the door's own material. Keep bright or saturated colour to small accents.
- **Match vanilla.** Use the palette of the blocks around it. A door should look like Mojang could have added it.
- **Big doors are not small doors repeated.** If a 5x5 reads as a grid of little squares, the cell design is wrong.

- **Every size looks designed.** Doors run from 1x2 to 5x5 and as double doors, and a server can allow bigger. Check 7x7 and 9x9 too, where the leaf has grown.
- **A frame runs unbroken** round the whole door, with stepped depth.
- **Nothing pokes into the wall.** A door sits in a doorway, so frames stay inside the door's edge.
- **No hinge barrels.** A hinge barrel stands off the door's edge and clips into the wall as the leaf turns. Only the vault door keeps its hinges. A flat strap hinge on the face, as on the barn and keep doors, is relief like any other and stays.
- **One handle per leaf,** near the handle edge, on both faces, so it stays at hand height at any size.
- **Both faces have relief.** The back is never flat.
- **Bold shapes.** Aim for 6 to 16 cubes per cell. The game draws every cube of a leaf every frame, so the cost is the whole leaf: 30 cubes per cell on average over a leaf is a hard limit at every size up to nine by nine, which `VanillaMaterialTexturesTest` checks. Relief stands at most 0.6 pixels proud of each face, so a closed door is about 4 pixels deep, close to a vanilla door's 3, and does not stand out of the wall. A handle may stand 0.75 pixels proud of what it sits on, so it still reads head on. Apart from handles, only the vault door and the Dutch door's shelf stand further out. A flat skin of a second block, such as a slit of sea lantern, stays at least 0.15 pixels thick so it does not flicker.
- **Identity is geometry.** A door's look comes from its shape and its choice of vanilla blocks, never from paint on a panel. A slit of light is a cube of sea lantern, a porthole is a real hole with glass in it, and a rib is a cube of bone.
- **Vanilla does the contrast.** Models have no ambient occlusion, so a relief in the panel's own texture vanishes head on. Give a frame or a band a second vanilla block, or a thin hardware edge. Check every vanilla door head on, not just three-quarter.
- **Collision and outlines do not change.** Keep every model file name.

A detail that must sit at the true centre of a leaf cannot live in a cell. It is a moving part, so use `moving-part`.

## Many Doors At Once

Group styles by look and give each group to an agent, one at a time if the session limits agents. Each brief names its styles, this skill, the files it may touch, and that it must not commit or run the mod's build. It may run the `:tools:door-model` tasks. Review the final renders on one sheet before starting the next group.
