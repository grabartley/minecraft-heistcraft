# ADR 0063: Vanilla materials draw vanilla textures

- **Status:** Accepted
- **Date:** 2026-10-31

## Context

[ADR 0040](0040-a-style-may-draw-vanilla-textures-by-reference.md) let a style draw a vanilla texture, and [ADR 0047](0047-a-door-is-modelled-in-blockbench-and-sliced-into-cells.md) used that for frames and small parts. The body of most doors was still twelve painted panel PNGs. Many of those were vanilla tiles that had been copied, darkened, or softened. So a resource pack reached a door's frame but not the door itself, and a stone door in a Faithful or a medieval pack showed the default look in its middle.

## Decision

**Any surface made of a vanilla material draws that material's vanilla texture by reference.** That is every door, hatch, and block, and every surface large enough to read as a body or a frame.

**A style names its materials in its recipe.** Each cell shows one whole tile, so seams line up at every size and a resource pack's tile still tiles. A `~` turns a tile a quarter round so planks run upright the way door boards do. A tile with a border is drawn as [ADR 0064](0064-a-bordered-vanilla-tile-is-drawn-from-its-middle.md) says.

**Painted detail became geometry.** The prismarine slit is a cube of sea lantern. The porthole is a hole in the panel with vanilla glass in it. The tread on the iron hatch is raised bars. The purpur rod is a window onto the vanilla end rod.

**A vanilla texture is never copied, tinted, or softened.** Where a tile alone was too plain or too loud, the door got a different vanilla block or a stronger frame. The bone door's field is polished deepslate so its ribs still read.

**The hardware sheet is for hardware.** Hinges, handles, studs, straps, and thin bands stay swatches. Frames and fields use the block. The `wood_dark` swatch is gone, because dark oak does that job.

**The mod ships a block texture only where vanilla has no equal:**

| Texture | Why it stays |
|---|---|
| `curtain_door_*` | Greyscale pleats tinted by dye. Vanilla wool does not carry the pleat shading |
| `shoji_door_paper` | Vanilla has no paper block |
| `screen_door_mesh` | Vanilla has no fine translucent mesh |
| `stained_glass_door_lead` | Vanilla has no lead |
| `pet_door_flap` | A small painted flap face |
| `automatic_door_sensor` | A painted sensor lens |
| `keyhole_switch_*` | The escutcheon and keyhole. The plate around them is the vanilla block |
| `counting_order_lacquer`, `counting_order_crest` | The Counting Order's navy paint and its crest. Vanilla has no such paint |
| `leather` | Harness, bridle and case leather. Vanilla has leather only as an item |
| `heist_papers` | Blueprints, contracts, maps, notes and brass plaques. Vanilla has no printed paper |
| `ledger_eye_iris` | The Ledger Eye's lit iris |
| `prize_ring_*`, `prize_light_unique` | The rings of light round a prize chest and the light that spills out of it. Vanilla has no such glow |
| `safe_dial` | A dial face with 40 marks |
| `door_hardware` | Hinge, handle, stud, and strap swatches, and metals vanilla lacks: brass, bronze, and dark iron |

Door item sprites stay ours. They are flat icons, as vanilla's own doors have, not surfaces of a block. Wielded items are 3D models that follow this rule, as [ADR 0094](0094-wielded-items-are-3d-models-of-vanilla-textures-and-arms-tiles.md) records.

`VanillaMaterialTexturesTest` reads the shipped models. Each listed style must draw its vanilla textures and ship no panel PNG, and the block texture folder must hold exactly the list above, so a new painted texture has to be argued for.

## Consequences

Resource packs reach the whole door, and about four hundred PNGs left the jar.

The drawbacks accepted:

- **Doors are busier.** A painted panel could be calmed down, and a vanilla tile cannot. [ADR 0064](0064-a-bordered-vanilla-tile-is-drawn-from-its-middle.md) replaced the first answer here, which was to accept a grid on any tile with a border.
- **A door's look depends on the pack.** A pack with a strong tile will change the door more than it used to. That is what a player installing a pack asks for.
- **Contrast has to come from two blocks.** Models have no ambient occlusion, so relief in one texture disappears when seen head on.
- **Some choices are by colour rather than by name.** The barn door is mangrove planks, because no other wood is red, and the shoji frame is stripped mangrove log, because stripped cherry was too pale to hold against the paper. Their recipes do not change.
- **A vanilla texture name is still unchecked by unit tests**, as [ADR 0040](0040-a-style-may-draw-vanilla-textures-by-reference.md) records. The names were checked against the 1.21.1 assets by hand.
