# More Doors

A Fabric mod for Minecraft 1.21.1.

Expands the door types available in Minecraft with new sizes, styles, and interactions.

## Features

[`docs/prd.md`](docs/prd.md) is the full statement of what the mod does and deliberately does not do.

Shipped so far: doors placed from one item that fill whatever doorway they are put into, and the door styles below. The default bounds are 1 to 5 blocks wide and 2 to 5 high, and a server operator can raise them.

Still to come: sliding doors, locks and keys, and knocking on doors and doorbells.

## Sizing

A door item is one item whatever size the door ends up. Place it into a doorway and it fills the doorway: the mod reads the opening around the clicked position and builds a door to match, from a vanilla-sized one block by two up to whatever the server allows.

| Opening | What you get |
|---|---|
| Within range | A door filling it exactly |
| Wider or taller than the maximum | A maximum-size door, centred on where you clicked |
| Too small to walk through | Refused, with a message saying why, and the item is not consumed |
| Obstructed partway | Refused, leaving no partial door behind |

A door of even width splits into a double door, because a single leaf sweeps as many blocks into the room as it is wide, and halving it halves the sweep. An odd width stays one leaf across the whole opening. Sneak while placing to force a single leaf at any width.

Whatever it ends up as, a leaf is one door. It carries a single frame around the whole thing rather than a frame per block, and it swings as one rigid panel, so a three wide leaf needs three blocks of clear floor in front of it. That space is checked when the door is placed and again each time it opens, and the door says so rather than forcing its way through. Closing is the exception: the doorway belongs to the door, so a block built there while the door stood open is broken and returned to the ground when it shuts. Grass, snow and water are simply overwritten, as they would be by any placement.

However many blocks a door occupies, it behaves as one door. Using any part opens all of it, breaking any part removes all of it and returns exactly one item, and a redstone signal reaching any part opens the whole thing. The minimum and maximum width, the minimum and maximum height, and whether wide doors split at all are configurable per world.

## Doors

Nine styles, none of them a door vanilla already ships. Every one of them is crafted like a vanilla door, appears in the **More Doors** creative tab, and works with everything else the mod adds.

| Door | Recipe | Opens by hand | Mined with |
|---|---|---|---|
| Glass Door | 6 glass | Yes | Axe |
| Windowed Door | 2 glass over 4 oak planks | Yes | Axe |
| Gold Door | 6 gold ingots | No, redstone only | Pickaxe, iron or better |
| Netherite Door | An iron door, a netherite ingot, and a netherite upgrade smithing template, at a smithing table | No, redstone only | Pickaxe, diamond or better |
| Deepslate Door | 6 polished deepslate | Yes | Pickaxe, stone or better |
| Quartz Door | 6 quartz blocks | Yes | Pickaxe, stone or better |
| Barn Door | 4 spruce planks with 2 sticks braced through the middle | Yes | Axe |
| Screen Door | 4 oak planks with 2 string through the middle | Yes | Axe |
| Barred Door | 6 iron bars | No, redstone only | Pickaxe, stone or better |

Gold, netherite, and barred doors are left to their redstone, matching vanilla's iron door. Everything else opens by hand, and every hand-openable style is a door villagers will open along a path. The windowed, barn, and screen doors are wooden, so they burn and they smelt as furnace fuel like any other wooden door.

Copper is deliberately absent: Minecraft 1.21 already ships copper doors with their oxidation states, and this mod does not duplicate vanilla. Saloon doors are wanted and tracked separately, because they need a model and a both-ways swing rather than a retexture.

## Development

Gradle + Fabric Loom toolchain with Spotless formatting, Checkstyle, JaCoCo coverage, Fabric GameTest, and CI/CD via GitHub Actions, sharing the workflow of [minecraft-dogs-unleashed](https://github.com/grabartley/minecraft-dogs-unleashed).

- `./gradlew check` runs formatting, unit tests, side-safety verification, and the no-comments gate
- `./gradlew runClient` launches the dev client
- `./gradlew runGametest` runs the in-game test suite
- `./gradlew runClient -Precipe_viewers=true` adds JEI and EMI to the dev client; they are left out by default so their overlays stay out of screenshots

Textures are authored as palette-mapped text under [`art/`](art/) and generated into PNGs, so an image change reviews as a diff rather than an opaque binary. [`docs/adr/0014`](docs/adr/0014-textures-are-authored-as-palette-mapped-text.md) covers the format and why.

## Documentation

- [`docs/prd.md`](docs/prd.md) states what the mod is: its use cases, permissions, and non-goals
- [`docs/standards.md`](docs/standards.md) covers the engineering standards shared across these mods
- [`docs/adr/`](docs/adr/) records the architecture decisions behind this mod and the reasoning for each
