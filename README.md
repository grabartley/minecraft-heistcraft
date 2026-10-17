# More Doors

A Fabric mod for Minecraft 1.21.1.

Expands the door types available in Minecraft with new sizes, styles, and interactions.

## Features

[`docs/prd.md`](docs/prd.md) is the full statement of what the mod does and deliberately does not do.

Shipped so far: doors placed from one item that fill whatever doorway they are put into, the door styles below, a bookshelf door that hides in a bookshelf wall, a stained glass door in every dye colour, a Dutch door whose top half opens on its own, a pet door with a flap for tamed pets, a shoji door that slides into the wall, a portcullis and a roller shutter that rise into the top of the doorway, a curtain and an automatic door that part from the middle, a vault door that swings open slowly, a drawbridge that lowers into a bridge, locks and keys that go on almost any door in the game including vanilla ones, keyrings and key copying, lockpicking that scales with the lock's metal as either an interactive pin-and-tension minigame or a timer, a picking animation every nearby player can see, knocking on any door, a doorbell, and an operator command tree covering every option shipped so far. The default bounds are 1 to 5 blocks wide and 2 to 5 high, and a server operator can change them without a restart.

Still to come: the rest of the new styles and motions the PRD lists.

## Dependencies

Install [Fabric API](https://modrinth.com/mod/fabric-api). That is the only mod this one cannot run without, and it is needed on the client and on the server.

| Mod | Required | Needed on | Why |
|---|---|---|---|
| [Fabric API](https://modrinth.com/mod/fabric-api) | Yes | Client and server | Commands, networking, the creative tab, and the render layers the glass doors need |
| [Mod Menu](https://modrinth.com/mod/modmenu) | No | Client | Lists the mod and opens its settings screen |
| [JEI](https://modrinth.com/mod/jei) | No | Client | Shows this mod's recipes, including dyeing a door and copying a key, and an info entry for every door, lock, and key, the keyring, the lockpick, and the doorbell |
| [EMI](https://modrinth.com/mod/emi) | No | Client | Shows this mod's recipes, including dyeing a door and copying a key, and an info entry for every door, lock, and key, the keyring, the lockpick, and the doorbell |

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

Thirty-four styles, none of them a door vanilla already ships. Every one of them is crafted like a vanilla door, appears in the **More Doors** creative tab, and works with everything else the mod adds.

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
| Shoji Door | 4 cherry planks with 2 paper through the middle | Yes | Axe |
| Portcullis | 4 iron bars with 2 dark oak planks through the middle | No, redstone only | Pickaxe, stone or better |
| Roller Shutter | 4 iron ingots with 2 chains through the middle | Yes, but villagers never raise it | Pickaxe, stone or better |
| Tuff Brick Door | 4 tuff bricks with 2 copper ingots through the middle | Yes | Pickaxe, stone or better |
| Sandstone Door | 6 chiseled sandstone | Yes | Pickaxe, stone or better |
| Prismarine Door | 5 prismarine with a sea lantern in the middle | Yes | Pickaxe, stone or better |
| Purpur Door | 5 purpur blocks with an end rod in the middle | Yes | Pickaxe, stone or better |
| Gilded Blackstone Door | 5 polished blackstone bricks with a gold ingot in the middle | Yes | Pickaxe, stone or better |
| Keep Door | 4 dark oak planks with 2 iron ingots through the middle | Yes | Axe |
| Porthole Door | 5 spruce planks with a copper ingot in the middle | Yes | Axe |
| Mushroom Door | 5 red mushroom blocks with a mushroom stem in the middle | Yes | Axe |
| Bone Door | 6 bone blocks | Yes | Pickaxe, stone or better |
| Wrought Iron Door | 4 iron bars with 2 gold nuggets through the middle | No, redstone only | Pickaxe, stone or better |
| Ice Door | 6 packed ice | Yes | Pickaxe |
| Amethyst Door | 4 amethyst shards with 2 calcite through the middle | Yes | Pickaxe, stone or better |
| Sculk Door | 4 sculk with 2 polished deepslate through the middle | Yes | Pickaxe, stone or better |
| Bookshelf Door | 6 bookshelves | Yes | Axe |
| Stained Glass Door | 4 glass panes with 2 iron nuggets through the middle, then any dye to colour it | Yes | Pickaxe |
| Dutch Door | 2 oak trapdoors over 4 oak planks | Yes | Axe |
| Pet Door | 4 oak planks over 2 leather | Yes | Axe |
| Curtain | 2 gold nuggets over 4 white wool, then any dye to colour it | Yes | Axe |
| Automatic Door | 5 glass with a sculk sensor in the middle | No, it opens itself for players | Pickaxe |
| Vault Door | 5 iron ingots with an iron block in the middle | Yes, but villagers never open it | Pickaxe, stone or better |
| Drawbridge | 4 spruce planks with 2 chains up one side | Yes, but villagers never lower it | Axe |

Gold, netherite, barred, and wrought iron doors and the portcullis are left to their redstone, matching vanilla's iron door. The automatic door opens itself for players and nobody else. Everything else opens by hand, and every hand-openable style except the roller shutter, the vault door, and the drawbridge is a door villagers will open along a path. The windowed, barn, screen, shoji, keep, porthole, mushroom, bookshelf, Dutch, pet, and drawbridge doors and the curtain are wooden or wool, so they burn and they smelt as furnace fuel like any other wooden door.

Each style sounds like what it is made of. It steps, breaks, and is placed with its material's own sounds, and it opens and closes with the nearest vanilla door sound: the tuff brick door swings like a copper door, the bone door clacks like a bamboo door, the mushroom door creaks like a crimson door, since crimson is a fungus too, and the stone styles thud like an iron door.

A few styles have a rule of their own:

- **Amethyst Door.** It chimes as it opens and as it closes, and it knocks with a bright amethyst ring.
- **Sculk Door.** It opens and closes without a sound and without a vibration, by hand or by redstone, so a sculk sensor, a shrieker, or a warden never notices it. Knocking on it is still heard, as a muffled knock, and a locked one still rattles.
- **Ice Door.** It is see-through like the glass door, and it never melts, whatever the light or the biome.
- **Wrought Iron Door.** The gaps in its ironwork are open, so you can see through it.
- **Bookshelf Door.** Shut, it fills its whole block, so it sits flush in a wall of bookshelves and looks like one bookshelf per block, at any size. Open, it is as thin as any door. It draws the bookshelf your resource pack uses, so it changes with the pack.
- **Stained Glass Door.** It is crafted clear and takes a colour when you craft it with one dye. Craft it again with another dye to change the colour; each dyeing uses the one dye and gives back the one door. The colour stays with the door when you place it, break it, and place it again, and every part of a big door shows the same colour. It draws the glass and stained glass your resource pack uses.
- **Dutch Door.** It is cut across the middle. Use the top half to open just the top, and use it again to close it. Use the bottom half to open the whole door, and use either half to close it. The top half is the upper half of the door, rounded down, so a three high door opens its top block and a four high door its top two. Redstone and villagers always open the whole door, and a lock locks both halves.
- **Pet Door.** It has one flap at its foot, in the middle column, or just left of the middle as you placed it on an even width. While the door is shut and unlocked, a tamed cat, dog, parrot, or other tamed pet no bigger than a block walks through the flap, and finds its way through it when following you. Players, hostile mobs, and wild animals meet a shut door. A locked pet door keeps pets in too. The flap swings and rustles as a pet goes through. Opened by hand, it is an ordinary open door.

A bigger door is drawn the way a real one would be. The frame runs round the whole door, and the material, bands, and courses carry on across it. The handle or knocker appears once, on the edge away from the hinges. A motif, such as the porthole, the sandstone carving, or the bone clasp, repeats once per column, evenly spaced across the door's width, in the row where it sits on a single door. The prismarine window and the purpur end rod run as one tall strip down each column, and the ice door's cracks repeat in every block.

Copper is deliberately absent: Minecraft 1.21 already ships copper doors with their oxidation states, and this mod does not duplicate vanilla.

The saloon door is the one style that is not a retexture. Its leaf is short, leaving a gap over the floor and under the lintel that you can see and shoot through, and it swings whichever way takes it away from whoever pushed it rather than always the same way. It does not stay open: it comes back to rest about two seconds later, because a saloon door that stays open is just a short door. It is also the one style that does not fill its doorway, since not filling the doorway is the style. Place two side by side for the pair, the same way vanilla makes a double door. [`docs/adr/0021`](docs/adr/0021-a-saloon-door-is-a-short-leaf-that-swings-both-ways-and-comes-back.md) covers the design, including why the leaf stops at forty-five degrees.

### Sliding Doors

The shoji door slides instead of swinging. It fills its doorway like any other style, but it is always one panel, at any width, and it never splits. When it opens, the panel slides sideways into the wall beside the doorway. It stops a quarter of a block short, so its edge stays in the doorway for you to click to shut it again.

- **It needs wall to slide into.** Beside the doorway there has to be solid wall as wide as the doorway and as tall, made of full solid blocks rather than glass, fences, or slabs, so a three wide door needs three blocks of wall on one side. The door slides toward the side of the doorway you clicked if that side has room, and otherwise toward the other side. If neither side has room, it will not place, and it tells you why.
- **It moves visibly.** The panel takes half a second to slide one block by default. Two players watching the same door see the same slide, and a player who arrives while it is moving sees it part way across rather than frozen at one end.
- **You can walk through only what it has left.** While it moves, the door blocks the part of the doorway the panel is in, rounded up to the next quarter block. Opening can never trap anybody.
- **It never closes on anyone.** If a player, mob, or other solid entity is in the way while it closes, it stops and slides back open without hurting or pushing them. Click it again once the way is clear. A redstone door shuts the next time its signal goes off.
- **Clicking it mid-slide turns it round** from wherever the panel is, however fast you click.
- It works with redstone, villagers, locks, and knocking like any other door. A lock rides along on the panel.
- **Turning sliding doors off** with `slidingDoorsEnabled false` stops new ones being placed, with a message saying so. Doors already standing keep working, so nobody is shut in or out, but they open and shut at once instead of sliding. Turning it back on brings the slide back.

[`docs/adr/0034`](docs/adr/0034-a-sliding-door-is-drawn-by-one-block-entity-and-felt-in-quarters.md) covers the design.

### Rising Doors

The portcullis and the roller shutter rise instead of swinging. They fill the doorway like any other style, always as one panel, at any width, and they never split. They follow every sliding door rule above except the wall: the panel goes up into the top of the doorway, not into the wall beside it, so a rising door needs nothing around the doorway but its frame.

- **Open, it is out of the way.** The panel is stowed as a thin band at the top of the doorway. You can aim at the band to close the door, but it has no collision, so the doorway's full height can be walked through. The portcullis leaves the tips of its bars showing. The roller shutter's slats roll up under its housing, which stays where it is.
- **It never comes down on anyone.** Closing onto a player, mob, or other solid entity, it stops and goes back up without hurting them. Click it again once the way is clear. A redstone portcullis comes down the next time its signal goes off.
- **The portcullis is a grid.** Shut, it blocks anyone walking into it, but you can see through it and shoot arrows and other projectiles through it.
- **Each one sounds like what it is.** The portcullis clanks its chains as it winches up, catches with a clunk at the top, and slams down onto the floor with a ringing iron crash. The roller shutter rattles its slats as it rolls, snaps up into its housing, and shuts with a hollow sheet-metal bang. Every sound has a subtitle.
- **Villagers never raise either one.**
- **A lock sits in the middle of the panel's bottom edge.** It rides up with the panel and stays in view in the band when the door is open. On the roller shutter it ends up on the housing.
- The same `slidingDoorsEnabled` and `slideTicksPerBlock` options cover rising doors.

[`docs/adr/0035`](docs/adr/0035-a-rising-door-is-cut-off-at-the-top-of-its-doorway.md) covers the design.

### Parting Doors

The curtain and the automatic door part from the middle. They fill the doorway like any other style and never split into two doors, but each one is two halves that slide apart from the centre line of the doorway, at every width, including one block wide and odd widths. They follow every sliding door rule above except the wall: each half stops at its side of the doorway, so a parting door needs nothing around the doorway but its frame.

- **Open, it is out of the way.** Each half leaves a thin band at its side of the doorway. You can aim at a band to close the door, but it has no collision, so the whole doorway can be walked through, even one block wide.
- **The curtain hangs from a rod** that stays put while the drapes part beneath it. It is crafted white and takes a colour from one dye, like the stained glass door, and keeps it when you break it and place it again. Every part of a big curtain shows the one colour.
- **The automatic door opens itself.** It opens when a player comes within three blocks of either face, and closes a second after the last player leaves. Mobs, villagers, items, and spectators do not open it. Right-clicking it does nothing unless it is locked, when it rattles. A locked one stays shut for everyone, keyholders included, until it is unlocked, and then it opens for whoever is near. Redstone holds it open. Its sensor and header stay put above the parting glass. It looks for players twice a second, and only while a player is close enough for the area to be running.
- **Neither one ever closes on anyone.** Closing onto a player, mob, or other solid entity, it stops and parts again. An automatic door tries again once nobody has been near for a second.
- The same `slidingDoorsEnabled` and `slideTicksPerBlock` options cover parting doors. With sliding doors or automatic opening turned off, an automatic door does not open on approach and opens by hand instead.

[`docs/adr/0043`](docs/adr/0043-a-parting-door-is-cut-at-the-sides-of-its-doorway.md) covers the design.

### The Vault Door And The Drawbridge

These two take their time. Each takes two seconds to open or close, and is drawn moving the whole way. Using it again part way turns it back from wherever it is. Every player watching sees the same movement.

- **The vault door swings** like any door, as one leaf or a pair, and fills its doorway at any size. It is heavy steel, and it lands shut with a clunk.
- **The drawbridge lowers.** It is hinged at the foot of the doorway and lowers outward toward the side you placed it from, until it lies flat as a bridge you can walk across, as wide as the door and as long as the door is tall. It never splits.
- **The drawbridge only lowers over air or water.** If anything else is where the deck would lie, even grass, it stays up and tells you why. It never replaces or breaks a block, so it will not rise while anything, water included, is in the doorway. A deck lowered into still water holds the water, and the water is still there when it rises.
- **Neither one moves onto anyone.** If a player, mob, or other solid entity is in the way, it does not start to move and tells you why. While moving, it is solid where it started and where it is going.
- **Raising the drawbridge never carries anyone.** Anything standing on the deck stays where it is, and falls if there is nothing under it.
- **Breaking any part,** the lowered deck included, removes the whole door and gives back one item and at most one lock.
- **A lock rides along.** A locked vault door stays shut. A locked drawbridge stays as it is, lowered or raised, until it is unlocked. Villagers never open either one, since a door that will not move while they stand beside it would only stall them.

[`docs/adr/0044`](docs/adr/0044-a-heavy-door-is-one-leaf-drawn-turning-about-its-hinge.md) covers the design.

## Locks And Keys

A lock and its key share an id, and that id is the whole access model. There is no ownership and no permissions: any key whose id matches a lock operates that lock, and nothing else does.

Locks come in five metals, softest to hardest: gold, copper, iron, diamond, netherite. The metal decides how long the lock takes to pick, and netherite cannot be picked at all. On a key the metal is purely cosmetic, so a gold copy of an iron key opens exactly the same lock.

| Item | Recipe |
|---|---|
| Gold, Copper, Iron, Diamond Lock | 6 of that metal in a padlock shape |
| Netherite Lock | An iron lock, a netherite ingot, and a netherite upgrade smithing template, at a smithing table |
| Key | Comes with the lock it was crafted alongside |
| Key copy | Any cut key plus one bar of any lock metal |
| Keyring | 4 iron nuggets in a ring |
| Lockpick | An iron nugget and a stick, shapeless |

Every lock leaving a bench is minted with an id of its own, on the server, so no two locks can be confused. Crafting one by hand also hands the player a matching key in the same metal; a lock pulled out of an automated crafter is minted but comes with no key, since there is nobody standing there to hand one to. A netherite lock is upgraded from an iron one rather than crafted from scratch, so it keeps the id it already had and the keys already cut for it keep working, and it cuts no new key.

Key copying is deliberately unrestricted. Anyone holding a key can copy it, which is how physical keys work, and it means lending a key is a real decision. The copy takes the style of the metal used, keeps the id, and the original key is handed back rather than consumed.

A key grants access from anywhere in the player's inventory, held or not, and a key on a keyring grants access exactly as a loose one does. Keys inside shulker boxes, ender chests, or any other container do not, which is what keeps the check cheap enough to run on every interaction. A keyring cannot go inside a keyring, so the search never looks more than one level deep. Destroying a keyring drops the keys it held rather than voiding them.

### Fitting A Lock

Use a lock on a door and it goes on that door. Almost **any** door: an oak door with a lock on it is still a plain `minecraft:oak_door`, with no block entity and no extra block state, because the lock is held alongside the world rather than inside the block. Modded doors from other mods work the same way, and so do this mod's own doors.

The saloon door is the one exception, and it refuses a lock outright with a message saying why. A saloon door swings whichever way it is pushed and comes back to rest on its own, so there is no shut position for a lock to hold and no latch for it to hang on.

A door carries one lock however many blocks it occupies. Fitting a lock to any part of a five-wide door locks the whole door, and a door that already carries one refuses a second and tells you so. The lock survives a restart and a chunk reload.

A fitted lock is visible on the closed door, so you can tell a locked door from an ordinary one before trying it. It hangs where a padlock would: on the leaf's opening edge, away from the hinge, at handle height. A wide leaf carries it out at the edge that swings, a double door carries it where the two leaves meet, and a taller door does not carry it any higher, because a handle sits where a hand reaches whatever the door is.

A freshly fitted lock starts **unlocked**. Fitting is not locking.

### The Interaction Table

This is the least guessable part of the mod, so it is worth reading once.

| Input | Condition | What happens |
|---|---|---|
| Use | Door is unlocked | The door opens normally |
| Use | Door is locked | It rattles and refuses, **even when you are holding its key** |
| Sneak + use | You have the matching key, loose or on a ring | Toggles locked and unlocked, with a sound either way |
| Sneak + use | Door is locked, no matching key | It rattles and tells you the door is locked |
| Sneak + use | Door is locked, no key, holding a lockpick | A pick attempt starts |
| Sneak + use | Door is locked, netherite, holding a lockpick | Refused at once. No pick turns netherite |
| Sneak + use | Door is unlocked, no matching key | Nothing. An unlocked door is left entirely alone |

Holding the key never opens a door on its own. You unlock, then you open, and they are two deliberate actions. That is not an oversight: a door that unlocks itself for whoever is carrying the key has no locked state worth having, and you could never leave your own front door unlocked for someone else. The rattle you get while holding the key is the lock telling you it is there. [`docs/adr/0005`](docs/adr/0005-unlocking-and-opening-are-separate.md) covers the reasoning.

Lock state is separate from door state, so a door can be locked while it stands open. Locking an open door leaves it open, since locking only stops a door opening. Redstone can still **shut** it, but a player has to unlock it before shutting it by hand.

**Redstone does not open a locked door either**, and neither do villagers. A door that is already open stays open when you lock it: locking only stops a door opening, so a signal arriving at a locked door leaves it exactly as it was. Unlock a door while its signal is still on and it opens straight away, without the redstone needing to be cycled. Gold, netherite, and barred doors are redstone-only, so a lock on one of those makes it inert until it is unlocked by hand. That is the same rule applied consistently rather than a special case.

### Getting A Lock Back

There is no removal tool. **Breaking the door gives the lock back**, as an item, with its id intact, so every key already cut for it still works once it goes on another door.

Locks were never protection against destruction, since anybody could already break a vanilla door, so making destruction the removal path takes nothing away and it is the only way back into a netherite lock whose key has been lost. Breaking any part of a wide door returns exactly one lock, not one per block. An explosion, a piston, or another block replacing the door all give the lock back the same way. Breaking a door in creative drops nothing, matching vanilla.

A server that wants lock removal to cost something sets `dropLockOnBreak` to `false`. Then breaking a door that was **locked** destroys its lock, while a door left unlocked still gives it back.

### Lockpicking

A lockpick gets you through a door whose key you do not have. Sneak and use a locked door while holding a pick and the attempt starts. What happens next depends on `minigameEnabled`, which is on by default.

**The minigame.** A pin-and-tension screen opens, and it is worked like a real pin tumbler lock. The pins sit in a row. Point at one to put the pick under it, set the tension with the scroll wheel, and drag up to lift the pin.

Only one pin binds at a time, the next in an order the lock keeps hidden. Every other pin is springy: it lifts freely and sets nothing. Each pin also wants its own tension, and on iron and diamond it is rarely the same from one pin to the next. Too little and even the binding pin feels springy. Too much and it seizes and will not lift. Get both right and the pin binds, and as you lift it toward its shear line it shivers and its scrape rises in pitch. Reach the line and it sets with a click. Lift past it and it oversets and jams, and the only way out is to drop the tension to zero, which drops every pin you had set. The screen names what the pin under the pick is doing, so the lock reads as springy, binding, seized, set, or overset.

Forcing a seized or jammed pin strains the pick: it bends, the strain bar fills, and it creaks. Ease off and the strain drains quickly. Keep forcing for a full second and the pick slips and wears. Probing springy and binding pins costs nothing. The keyboard works too: A and D or the arrow keys move between pins, W and S lift one step at a time, and R and F set the tension.

The lock's metal decides how many pins there are, how wide each pin's tension sweet spot is, and how wide the window past its shear line is before it oversets. Netherite never opens the screen at all.

| Metal | Pins | Tension sweet spot | Set window | Wear per slip |
|---|---|---|---|---|
| Gold | 3 | 3 of 7 levels | 4 | 1 |
| Copper | 4 | 3 of 7 levels | 3 | 1 |
| Iron | 5 | 2 of 7 levels | 2 | 2 |
| Diamond | 6 | 2 of 7 levels | 1 | 3 |
| Netherite | Never | Never | Never | Its key, or breaking the door |

The screen draws the lock and sends the pin under the pick, the tension, and the lift. It is told nothing else. The server generates the pins, their binding order, and their sweet spots when the attempt starts, keeps them, judges every control the moment it arrives, and is the only thing that ever sets a pin, so a client that never worked the lock cannot report that it did. [`docs/adr/0028`](docs/adr/0028-a-lock-is-a-row-of-pins-that-bind-in-turn.md) covers the rules and the trade-offs.

**The timer.** With `minigameEnabled false` picking falls back to the timed hold: stand still, keep the pick in hand, and the lock turns on its own. Progress is shown on the action bar while it runs. How long that takes is set by the lock's metal, and the defaults get slower as the metal gets harder.

| Metal | Default | Picks in |
|---|---|---|
| Gold | 40 ticks | 2 seconds |
| Copper | 60 ticks | 3 seconds |
| Iron | 100 ticks | 5 seconds |
| Diamond | 160 ticks | 8 seconds |
| Netherite | Never | Its key, or breaking the door |

Netherite fails immediately with a message rather than running a timer that could never finish, so a player is never left holding a pick against a lock that was never going to turn.

A successful pick leaves the lock on the door and simply sets it unlocked, exactly as its key would. It is not consumed, the lock is not consumed, and nothing is destroyed. Anyone can lock the door again afterwards with its key.

An attempt ends the moment any of these happen, and only the first three cost the player anything.

| How it ends | Does it wear the pick |
|---|---|
| The player walks more than two blocks from where they started | Yes, four points |
| The pick leaves their main hand | Yes, four points |
| They close the minigame screen | Yes, four points |
| The door is broken out from under them | No |
| Somebody else unlocks the door first, or a different lock lands on it | No |
| Lockpicking or the lock system is switched off mid-attempt | No |
| The player disconnects | No, and nothing is left behind on the server |
| The player changes dimension | No, and the attempt ends silently in the world it started in |

A pick wears rather than snapping out of nowhere. It carries 24 points of condition, shown on the item like any tool's durability and again on the picking screen, and every failure takes a bite out of it: a slip from forcing a pin in the minigame costs the wear its metal charges, and abandoning an attempt, timed or on the screen, costs four. At zero the pick snaps, with the sound it always had. A pick that turned its lock loses nothing, nothing outside the player's control ever costs them condition, and a creative player never wears one down at all. [`docs/adr/0024`](docs/adr/0024-abandoning-an-attempt-is-the-failure-that-breaks-a-pick.md) covers why abandonment is the failure a timer never had.

Either way the lock scrapes as it is worked so anyone nearby can hear it, and a pick that snaps says so with a sound of its own.

**Picking is visible.** A player working a lock plays a picking animation, hands at the lock and head down, that every other player who can see them sees too. The server decides who is picking and tells every connected client, so a modified client cannot pick invisibly: the one thing it controls is whether it draws the pose on its own screen, which is no help to a burglar. The animation runs for the whole attempt and stops however the attempt ends, so nobody is left frozen mid-pick.

The whole attempt is resolved on the server. The client sends nothing but the interaction that starts it and, in the minigame, the pin under the pick, the tension, and the lift, so a client cannot declare a lock picked.

`lockpickingEnabled false` switches picking off entirely: a pick does nothing at a locked door, and any attempt already running ends without costing the player a pick. Locks and keys carry on working as before.

### Turning The System Off

`locksEnabled false` stops new locks being fitted and stops existing ones being enforced, so every door opens as it normally would. Locks already fitted are **kept, not cleared**: turning the system back on restores every one of them exactly as it was, locked doors still locked. A server switching to a claim mod loses nothing by trying this.

## Knocking And Doorbells

Hit a door with an empty hand and it knocks. Everyone within 16 blocks hears it by default, on both sides of the door, so knocking works as a way to get someone's attention. It works on every door: vanilla doors, this mod's doors, wide doors from any cell, and locked doors, which is where it matters most.

A tap knocks and does nothing else. Holding the hit breaks the door at the normal speed, with one knock at the start, so knocking never gets in the way of breaking your own door. Right-click and sneak right-click are untouched: opening, locking, unlocking, and picking work exactly as before. A player can knock about five times a second at most, however fast they click.

Knocking only happens with an empty hand and in survival. A tool in hand means you are breaking the door. In creative a hit breaks the door at once, and adventure players may not hit blocks at all, so neither can knock. The server checks reach and game mode itself, so a modified client cannot knock from across the map. [`docs/adr/0031`](docs/adr/0031-a-knock-is-the-first-hit-of-an-empty-hand.md) covers why the hit was chosen.

The knock sounds like the door. Wooden doors knock like wood, metal doors like metal, glass and ice doors like glass, and stone doors like stone. The amethyst door rings, and the sculk door gives a muffled knock. Each material has three takes, so repeated knocking does not sound like a loop.

A knock is a vibration, like any other sound a player makes on a block, so a sculk sensor nearby picks it up.

A **doorbell** is a small copper plate with a button. Craft one from a copper ingot and a stone button, and place it on any wall, floor, or ceiling, the same as a button. Pressing it plays a two-note chime that everyone within 24 blocks hears by default. A rung doorbell stays pressed until it can ring again, 2 seconds by default, so it cannot be spammed. Unlike a button it gives no redstone signal, so ringing the bell can never open a door, including the one right beside it. [`docs/adr/0033`](docs/adr/0033-a-doorbell-gives-no-redstone-signal.md) covers why.

If an operator turns doorbells off, placed doorbells stay where they are and still press, but make no chime, and the player who pressed one is told why.


Configuration belongs to the world, not to the client. It is stored as JSON at `<world>/more-doors/server-config.json`, and the server is the only thing that writes it: changes are sent to every connected player as they happen, so a graphical screen shows what the server is actually running rather than what a local file says.

Every option a shipped feature exposes is reachable from the command line, so a headless server over SSH needs no client mod and no file editing.

| Command | Default | Valid range |
|---|---|---|
| `/moredoors status` | | Readable by anybody, operator or not |
| `/moredoors size minDoorHeight <n>` | 2 | 2 or above, and not above `maxDoorHeight` |
| `/moredoors size maxDoorHeight <n>` | 5 | 2 or above, and not below `minDoorHeight` |
| `/moredoors size minDoorWidth <n>` | 1 | 1 or above, and not above `maxDoorWidth` |
| `/moredoors size maxDoorWidth <n>` | 5 | 1 or above, and not below `minDoorWidth` |
| `/moredoors size splitWideDoorsIntoDoubleDoors <true\|false>` | `true` | |
| `/moredoors sliding slidingDoorsEnabled <true\|false>` | `true` | `false` stops new sliding, rising, and parting doors being placed, and placed ones open and shut at once |
| `/moredoors sliding slideTicksPerBlock <ticks>` | 10 | 4 to 40. Ticks the panel takes to move one block |
| `/moredoors sliding automaticOpeningEnabled <true\|false>` | `true` | `false` makes automatic doors open by hand instead of on approach |
| `/moredoors sliding automaticDetectionDistance <blocks>` | 3 | 1 to 8. How far in front of either face a player opens an automatic door |
| `/moredoors locks keyringCapacity <n>` | 12 | 1 to 64 |
| `/moredoors locks locksEnabled <true\|false>` | `true` | |
| `/moredoors locks lockpickingEnabled <true\|false>` | `true` | `false` makes a lockpick do nothing at a locked door |
| `/moredoors locks dropLockOnBreak <true\|false>` | `true` | `false` destroys a locked door's lock instead |
| `/moredoors locks pickDuration gold <ticks>` | 40 | 1 or above, and not above `copper` |
| `/moredoors locks pickDuration copper <ticks>` | 60 | Not below `gold`, not above `iron` |
| `/moredoors locks pickDuration iron <ticks>` | 100 | Not below `copper`, not above `diamond` |
| `/moredoors locks pickDuration diamond <ticks>` | 160 | Not below `iron` |
| `/moredoors locks minigameEnabled <true\|false>` | `true` | `false` falls back to the timed hold |
| `/moredoors knocking knockingEnabled <true\|false>` | `true` | `false` makes a hit on a door silent |
| `/moredoors knocking knockRadius <blocks>` | 16 | 1 to 64 |
| `/moredoors knocking knockVolume <percent>` | 100 | 1 to 100 |
| `/moredoors knocking doorbellsEnabled <true\|false>` | `true` | `false` silences every doorbell, placed ones included |
| `/moredoors knocking doorbellRadius <blocks>` | 24 | 1 to 64 |
| `/moredoors knocking doorbellVolume <percent>` | 80 | 1 to 100 |
| `/moredoors knocking doorbellCooldown <ticks>` | 40 | 0 to 1200. A rung doorbell stays pressed this long, or one second, whichever is longer |

Every command that changes a value needs operator permission level 2. `/moredoors status` does not, because reading what a server is running is not a privileged act.

Radius and volume are separate. The radius is how far away a player can hear the sound at all, and the volume is how loud it is right beside the door. The sound fades evenly from one to the other.

There is no ceiling above the floors of two high and one wide. A maximum is whatever an operator asks for, and detection cost scales with it, so the number they pick is the number the mod has to search to.

A change takes effect immediately and survives a restart. It applies to the next door placed: a door already standing keeps the size it was built at, so lowering the maximum never reshapes or breaks somebody's existing gate.

Invalid input is refused rather than quietly adjusted. Setting a minimum above its maximum is rejected with the rule it broke, and so is a pick duration that would make a harder metal quicker to pick than a softer one, and nothing is written. A hand-edited file is treated the other way round, because nobody is waiting on an answer: out-of-range values are clamped on load, logged, and written back, so a typo can never stop a server booting. [`docs/adr/0012`](docs/adr/0012-door-size-bounds-are-always-enforced.md) covers why the two paths differ.

### Settings Screen

With [Mod Menu](https://modrinth.com/mod/modmenu) installed, the mod's entry opens a settings screen. It lists the same options as the command tree, in the same sections: **Door Sizes**, **Sliding Doors**, **Locks**, and **Knocking and Doorbells** for the world, then **Client Settings** for this computer only. On/off options are toggles, keyring capacity, the slide time, the automatic door distance, and the knocking numbers are sliders, and the open-ended numbers are typed.

- **Server options** show what the server is running. Saving sends the changed options to the server, which checks them against the same rules as the commands and then tells every connected player. Nothing is changed locally.
- **Operators only.** Editing needs operator permission level 2, the same as the commands, including in a single player world without cheats. Anybody else sees the values greyed out with a note saying why. Outside a world the server sections are hidden.
- **Refused values** are held where you typed them, the option turns red, the reason shows above the buttons, and Done stays disabled until it is fixed. Options are checked together, so raising both height bounds past the old maximum works in either order.
- **Client Settings** has one option: the settings hint. The first time you join a world with Mod Menu installed, a chat message points you at this screen. Turning the option back on shows it again on your next join.

## Development

Gradle + Fabric Loom toolchain with Spotless formatting, Checkstyle, JaCoCo coverage, Fabric GameTest, and CI/CD via GitHub Actions, sharing the workflow of [minecraft-dogs-unleashed](https://github.com/grabartley/minecraft-dogs-unleashed).

- `./gradlew check` runs formatting, unit tests, side-safety verification, the no-comments gate, and a check that the built jar bundles no Mod Menu, JEI, or EMI code
- `./gradlew runClient` launches the dev client
- `./gradlew runGametest` runs the in-game test suite
- `./gradlew runClient -Precipe_viewers=true` adds JEI and EMI to the dev client; they are left out by default so their overlays stay out of screenshots

Sounds are the OGG files under [`src/main/resources/assets/more-doors/sounds/`](src/main/resources/assets/more-doors/sounds/). The lock, unlock, and rattle sounds come from [Door Lock Sounds](https://opengameart.org/content/door-lock-sounds) by Cough-E, and the pick scrape and pick snap are cut from [Lockpicking Sound](https://opengameart.org/content/lockpicking-sound) by Tegurd. Both are released under CC0. The knocks and the doorbell chime were synthesised for this mod. The muffled knock is the wood knock filtered down, and the amethyst knock is the glass knock with a synthesised ring over it. The portcullis and roller shutter sounds layer recordings from Kenney's [Impact Sounds](https://kenney.nl/assets/impact-sounds) and [RPG Audio](https://kenney.nl/assets/rpg-audio), both CC0, over a low thump and chain tail synthesised for this mod. Everything is shipped as mono at 44.1 kHz and levelled to sit alongside vanilla's door sounds. Every sound the mod plays goes through one server-side player that decides who hears it; [`docs/adr/0032`](docs/adr/0032-every-sound-goes-through-one-player-that-decides-who-hears-it.md) covers why.

Textures are the PNGs under [`src/main/resources/assets/more-doors/textures/`](src/main/resources/assets/more-doors/textures/), with no second representation of any image in the repository. The unit suite still fails when a declared door style is missing a texture it ships. [`docs/adr/0022`](docs/adr/0022-a-texture-is-a-png-and-nothing-else.md) covers why an earlier text-source scheme was dropped.

## Documentation

- [`docs/prd.md`](docs/prd.md) states what the mod is: its use cases, permissions, and non-goals
- [`docs/standards.md`](docs/standards.md) covers the engineering standards shared across these mods
- [`docs/adr/`](docs/adr/) records the architecture decisions behind this mod and the reasoning for each
