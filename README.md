# More Doors

A Fabric mod for Minecraft 1.21.1.

Expands the door types available in Minecraft with new sizes, styles, and interactions.

## Features

[`docs/prd.md`](docs/prd.md) is the full statement of what the mod does and deliberately does not do.

Shipped so far: doors placed from one item that fill whatever doorway they are put into, the door styles below, locks and keys with keyrings and key copying, and an operator command tree covering every option shipped so far. The default bounds are 1 to 5 blocks wide and 2 to 5 high, and a server operator can change them without a restart.

Still to come: applying a lock to a door and the interaction model around it, lockpicking, sliding doors, and knocking on doors and doorbells.

## Dependencies

Install [Fabric API](https://modrinth.com/mod/fabric-api). That is the only mod this one cannot run without, and it is needed on the client and on the server.

| Mod | Required | Needed on | Why |
|---|---|---|---|
| [Fabric API](https://modrinth.com/mod/fabric-api) | Yes | Client and server | Commands, networking, the creative tab, and the render layers the glass doors need |
| [Mod Menu](https://modrinth.com/mod/modmenu) | No | Client | Lists the mod with its details. The settings screen it will host is not built yet |
| [JEI](https://modrinth.com/mod/jei) | No | Client | Shows this mod's recipes, and an info entry per door |
| [EMI](https://modrinth.com/mod/emi) | No | Client | Shows this mod's recipes, and an info entry per door |

Everything below Fabric API is optional and the mod runs correctly with none of them installed. JEI and EMI do the same job, so there is no reason to install both. A dedicated server needs none of the three: they are client-side only, and a server running this mod is happy without them.

[`docs/adr/0020`](docs/adr/0020-the-mod-declares-only-the-dependencies-it-uses.md) covers why the list is this short.

## Sizing

A door item is one item whatever size the door ends up. Place it into a doorway and it fills the doorway: the mod reads the opening around the clicked position and builds a door to match, from a vanilla-sized one block by two up to whatever the server allows. The saloon door is the exception and is always one block wide by two high.

| Opening | What you get |
|---|---|
| Within range | A door filling it exactly |
| Wider or taller than the maximum | A maximum-size door, centred on where you clicked |
| Too small to walk through | Refused, with a message saying why, and the item is not consumed |
| Obstructed partway | Refused, leaving no partial door behind |

A door of even width splits into a double door, because a single leaf sweeps as many blocks into the room as it is wide, and halving it halves the sweep. An odd width stays one leaf across the whole opening. Sneak while placing to force a single leaf at any width.

Whatever it ends up as, a leaf is one door. It carries a single frame around the whole thing rather than a frame per block, and it swings as one rigid panel, so a three wide leaf needs three blocks of clear floor in front of it. That space is checked when the door is placed and again each time it opens, and the door says so rather than forcing its way through. Closing is the exception: the doorway belongs to the door, so a block built there while the door stood open is broken and returned to the ground when it shuts. Grass, snow and water are simply overwritten, as they would be by any placement.

However many blocks a door occupies, it behaves as one door. Using any part opens all of it, breaking any part removes all of it and returns exactly one item, and a redstone signal reaching any part opens the whole thing. The minimum and maximum width, the minimum and maximum height, and whether wide doors split at all are configurable per world, and changeable at runtime under [Configuration](#configuration).

## Doors

Ten styles, none of them a door vanilla already ships. Every one of them is crafted like a vanilla door, appears in the **More Doors** creative tab, and works with everything else the mod adds.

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
| Saloon Door | 4 spruce planks with 2 sticks up the hinge side | Yes, from either side | Axe |

Gold, netherite, and barred doors are left to their redstone, matching vanilla's iron door. Everything else opens by hand, and every hand-openable style is a door villagers will open along a path. The windowed, barn, and screen doors are wooden, so they burn and they smelt as furnace fuel like any other wooden door.

Copper is deliberately absent: Minecraft 1.21 already ships copper doors with their oxidation states, and this mod does not duplicate vanilla.

The saloon door is the one style that is not a retexture. Its leaf is short, leaving a gap over the floor and under the lintel that you can see and shoot through, and it swings whichever way takes it away from whoever pushed it rather than always the same way. It does not stay open: it comes back to rest about two seconds later, because a saloon door that stays open is just a short door. It is also the one style that does not fill its doorway, since not filling the doorway is the style. Place two side by side for the pair, the same way vanilla makes a double door. [`docs/adr/0021`](docs/adr/0021-a-saloon-door-is-a-short-leaf-that-swings-both-ways-and-comes-back.md) covers the design, including why the leaf stops at forty-five degrees.

## Locks And Keys

A lock and its key share an id, and that id is the whole access model. There is no ownership and no permissions: any key whose id matches a lock operates that lock, and nothing else does.

Locks come in five metals, softest to hardest: gold, copper, iron, diamond, netherite. The metal is what will decide how hard a lock is to pick once lockpicking lands. On a key the metal is purely cosmetic, so a gold copy of an iron key opens exactly the same lock.

| Item | Recipe |
|---|---|
| Gold, Copper, Iron, Diamond Lock | 6 of that metal in a padlock shape |
| Netherite Lock | An iron lock, a netherite ingot, and a netherite upgrade smithing template, at a smithing table |
| Key | Comes with the lock it was crafted alongside |
| Key copy | Any cut key plus one bar of any lock metal |
| Keyring | 4 iron nuggets in a ring |

Every lock leaving a bench is minted with an id of its own, on the server, so no two locks can be confused. Crafting one by hand also hands the player a matching key in the same metal; a lock pulled out of an automated crafter is minted but comes with no key, since there is nobody standing there to hand one to. A netherite lock is upgraded from an iron one rather than crafted from scratch, so it keeps the id it already had and the keys already cut for it keep working, and it cuts no new key.

Key copying is deliberately unrestricted. Anyone holding a key can copy it, which is how physical keys work, and it means lending a key is a real decision. The copy takes the style of the metal used, keeps the id, and the original key is handed back rather than consumed.

A key grants access from anywhere in the player's inventory, held or not, and a key on a keyring grants access exactly as a loose one does. Keys inside shulker boxes, ender chests, or any other container do not, which is what keeps the check cheap enough to run on every interaction. A keyring cannot go inside a keyring, so the search never looks more than one level deep. Destroying a keyring drops the keys it held rather than voiding them.

The lock item itself does nothing to a door yet. Applying a lock, the locked-door interaction model, and lockpicking are still to come.

## Configuration

Configuration belongs to the world, not to the client. It is stored as JSON at `<world>/more-doors/server-config.json`, and the server is the only thing that writes it: changes are sent to every connected player as they happen, so a graphical screen shows what the server is actually running rather than what a local file says.

Every option a shipped feature exposes is reachable from the command line, so a headless server over SSH needs no client mod and no file editing. The file also carries toggles for sliding doors, lockpicking, and knocking; those features are not built yet, and each brings its own command nodes and status lines when it lands.

| Command | Default | Valid range |
|---|---|---|
| `/moredoors status` | | Readable by anybody, operator or not |
| `/moredoors size minDoorHeight <n>` | 2 | 2 or above, and not above `maxDoorHeight` |
| `/moredoors size maxDoorHeight <n>` | 5 | 2 or above, and not below `minDoorHeight` |
| `/moredoors size minDoorWidth <n>` | 1 | 1 or above, and not above `maxDoorWidth` |
| `/moredoors size maxDoorWidth <n>` | 5 | 1 or above, and not below `minDoorWidth` |
| `/moredoors size splitWideDoorsIntoDoubleDoors <true\|false>` | `true` | |
| `/moredoors locks keyringCapacity <n>` | 12 | 1 to 64 |

Every command that changes a value needs operator permission level 2. `/moredoors status` does not, because reading what a server is running is not a privileged act.

There is no ceiling above the floors of two high and one wide. A maximum is whatever an operator asks for, and detection cost scales with it, so the number they pick is the number the mod has to search to.

A change takes effect immediately and survives a restart. It applies to the next door placed: a door already standing keeps the size it was built at, so lowering the maximum never reshapes or breaks somebody's existing gate.

Invalid input is refused rather than quietly adjusted. Setting a minimum above its maximum is rejected with the rule it broke, and nothing is written. A hand-edited file is treated the other way round, because nobody is waiting on an answer: out-of-range values are clamped on load, logged, and written back, so a typo can never stop a server booting. [`docs/adr/0012`](docs/adr/0012-door-size-bounds-are-always-enforced.md) covers why the two paths differ.

## Development

Gradle + Fabric Loom toolchain with Spotless formatting, Checkstyle, JaCoCo coverage, Fabric GameTest, and CI/CD via GitHub Actions, sharing the workflow of [minecraft-dogs-unleashed](https://github.com/grabartley/minecraft-dogs-unleashed).

- `./gradlew check` runs formatting, unit tests, side-safety verification, and the no-comments gate
- `./gradlew runClient` launches the dev client
- `./gradlew runGametest` runs the in-game test suite
- `./gradlew runClient -Precipe_viewers=true` adds JEI and EMI to the dev client; they are left out by default so their overlays stay out of screenshots

Textures are the PNGs under [`src/main/resources/assets/more-doors/textures/`](src/main/resources/assets/more-doors/textures/), with no second representation of any image in the repository. The unit suite still fails when a declared door style is missing a texture it ships. [`docs/adr/0022`](docs/adr/0022-a-texture-is-a-png-and-nothing-else.md) covers why an earlier text-source scheme was dropped.

## Documentation

- [`docs/prd.md`](docs/prd.md) states what the mod is: its use cases, permissions, and non-goals
- [`docs/standards.md`](docs/standards.md) covers the engineering standards shared across these mods
- [`docs/adr/`](docs/adr/) records the architecture decisions behind this mod and the reasoning for each
