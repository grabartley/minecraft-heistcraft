# Vault Heists Design

This is the design behind [PRD section 5.24](../prd.md). The structure images are cutaway blockouts that show layout and scale, not final builds. The requirements are in the PRD, and they win if the two disagree.

## The pitch

Illagers bank the loot from their raids. Six rare structures hide their treasury behind real vault doors. You pick the lock. If you slip, the bells start, the shutters drop, and the building tries to kill you.

Off by default. Only new chunks. Your existing locks, picks and vault doors become the whole game loop, so it feels like what the mod was always building toward.

- Six structures: one for each metal, plus a bank with three tiers.
- Two ways in: quietly with a pick, or loudly with a drill.
- No pickaxe shortcuts: shells cannot be broken.

![Cutaway of the bank with three vault levels underground](https://github.com/grabartley/minecraft-more-doors/blob/images/concept-art/design/bank.png?raw=true)

## Heat and alarms

### One heist, six beats

Each structure keeps one shared heat value, 0 to 100. There is no HUD bar. You read it from bells, lamps, music and footsteps.

**1 Find** Buy a survey map from a master locksmith, or stumble on one

**2 Case** Watch patrols, find the bell ropes, read the ledger for the layout

**3 Prepare** Cut ropes, silence lamps, drop guards quietly, plan the exit

**4 Crack** Pick the vault door, or drill it and defend the drill

**5 Loot** Your share is yours alone. Greed adds heat: each extra box is noisy

**6 Get out** Taking the top prize always trips the alarm. Now run

0 to 24

**Quiet** Guards walk set routes. Heat cools slowly. Ambient music only.

25 to 59

**Stirring** Guards walk to the last noise. A Bellringer starts toward a bell. Lamps glow amber. Stop him and it cools.

60 to 89

**Alarm** Bells ring. Shutters fall on the side routes. Squads pour out of barracks doors. Heat no longer cools.

90 to 100

**Failsafe** A 30 second klaxon, then the building's own trap runs: water, lava, sculk, falling floors. Both wait while nobody is there.

**What adds heat** Lock slips, which harder locks punish more. A snapped pick is a big jump. Being seen. Tripwires. Sprinting on stone. Ringing a bell. Every box looted past your first.

**What buys it back** Waiting in the dark. Cutting bell ropes before they ring. Killing the Bellringer mid-run. Going down a tier in a multi-tier bank does not reset heat.

**Fairness rules** Every failsafe is telegraphed. Always one exit route stays open. Never a sealed room with no way out. Floods drain and rooms reset, so nothing permanent happens to the world. A reset walks the structure one chunk a tick, carries on after a restart, and holds back the re-arm until it is done.

## The six structures

### Six structures, climbing with the lock

Loot tracks picking difficulty. The sweet spot narrows from 29 degrees to 3, so the prize grows with it. Netherite still cannot be picked, so its vault needs a key you earn.

| Structure | Lock | Where | Rarity, chunks | Threat | Failsafe | Top prize |
|---|---|---|---|---|---|---|
| **Waystation Strongroom** | Gold, 29° | Roadsides in plains, taiga, meadow | 66 / 22 | 3 guards | Bell only, teaches heat | Iron, gold, emeralds, lock sets |
| **Tidewatch Customs House** | Copper, 19° | Coasts and beaches | 84 / 27 | Patrols, drowned | Sluices flood the vault | Trident parts, tridents, gold |
| **The Old Mint** | Iron, 7° | Inside mountains | 96 / 30 | Foundry crews, heavies | Lava pours from the crucibles | Diamonds, enchanted books |
| **The Bank** | Gold, iron, diamond | Plains, desert, savanna | 120 / 36 | Full garrison | Shaft cage, then cistern | All three tiers in one run |
| **The Deep Reserve** | Diamond, 3° | Deep dark level | 120 / 36 | Sculk, then a warden | Moat lava rises | Netherite scrap, a Seal |
| **The Black Treasury** | Netherite, no pick | Nether lava seas | 108 / 36 | The Auditor boss | Floors drop into lava | Unique relics |

Rarity is the random spread, spacing over separation. For scale, read from the Minecraft 1.21.1 data: ancient cities 24 / 8, trial chambers 34 / 12, woodland mansions 80 / 20. So the rarest vaults sit half again as far apart as mansions, and the biome limits thin them out further.

![Waystation thumbnail](https://github.com/grabartley/minecraft-more-doors/blob/images/concept-art/design/waystation.png?raw=true)

![Customs house thumbnail](https://github.com/grabartley/minecraft-more-doors/blob/images/concept-art/design/customs.png?raw=true)

![Mint thumbnail](https://github.com/grabartley/minecraft-more-doors/blob/images/concept-art/design/mint.png?raw=true)

![Bank thumbnail](https://github.com/grabartley/minecraft-more-doors/blob/images/concept-art/design/bank.png?raw=true)

![Deep reserve thumbnail](https://github.com/grabartley/minecraft-more-doors/blob/images/concept-art/design/reserve.png?raw=true)

![Black treasury thumbnail](https://github.com/grabartley/minecraft-more-doors/blob/images/concept-art/design/treasury.png?raw=true)

## Gold: Waystation Strongroom

![Cutaway of a cabin, its cellar and a gold-doored strongroom](https://github.com/grabartley/minecraft-more-doors/blob/images/concept-art/design/waystation.png?raw=true)

### Waystation Strongroom

A toll cabin on a road nobody uses. Small enough to finish in ten minutes, and built to teach the whole loop with no risk of losing your gear.

1. **Cabin.** Two guards play dice. Walk past or take them out.
2. **Cellar.** A ledger on the table marks the patrol and hints the bell.
3. **Gold vault door.** The lock with the widest sweet spot in the game.
4. **Strongroom.** Three deposit boxes. Reinforced shell on every side.
5. **Yard bell.** One Bellringer. Reach it and two more guards come. That is the only failsafe.

**Why it matters:** players meet heat here first, and find they can stop an alarm by reaching the Bellringer. Every later structure builds on this one lesson.

## Copper: Tidewatch Customs House

![Cutaway of a coastal customs hall with a copper vault under the sea bed](https://github.com/grabartley/minecraft-more-doors/blob/images/concept-art/design/customs.png?raw=true)

### Tidewatch Customs House

A green-roofed hall and pier where smuggled goods get taxed. The vault sits under the sea bed, and that is the trap.

1. **Pier and hall.** Patrols watch the water. You can come by boat to the hall's sea door, or walk in the front.
2. **Stairwell.** The only dry route down, and a choke point on the way out.
3. **Copper vault door.** Picked in a low tunnel with guards above you.
4. **The vault.** Crates of seized cargo. Rare tridents sit behind the last row.
5. **Sluices.** Three copper grates in the roof.

**Failsafe, the tide:** a klaxon, then the sluices open and water rises one layer every few seconds. The way out floods too. Respiration, Aqua Affinity and a Turtle Shell become real heist gear. Water stays inside the vault's ward and drains when the room resets.

## Gold to diamond: The Bank

![Cutaway of a quartz bank with three vault levels and a cistern below ground](https://github.com/grabartley/minecraft-more-doors/blob/images/concept-art/design/bank.png?raw=true)

### The Bank

The one players will talk about. A quartz hall with gold trim, standing alone on a plain like it owns the place. Three vaults stack below it, so you choose how deep your nerve goes.

1. **Colonnade.** Three ways in: the front, the roof hatch, or the coal cellar.
2. **Banking hall.** Teller cages, clerks and a Bailiff. The clerks run for the bells first.
3. **Lift shaft.** A chain lift and service stairs. The only link to every level.
4. **Level one, gold.** Rows of deposit boxes. Fast money, and it is easy to stop here.
5. **Level two, iron.** Strongroom. Heat carried from level one follows you down.
6. **Level three, diamond.** The bullion vault, with a huge door and the best prize.
7. **Cistern.** The failsafe tank for level three.

**Failsafe in two stages:** at alarm, a shaft cage drops, so you must fight back up the service stairs. At full heat, the cistern opens onto level three and rises toward level two.

**The greed test:** you can leave rich after level one. Each level deeper makes the trip back longer, and the only way out is up. That is what makes a good heist story to tell a friend.

## Iron: The Old Mint

![Cutaway of a mountain holding a foundry, a lava reservoir and an iron vault](https://github.com/grabartley/minecraft-more-doors/blob/images/concept-art/design/mint.png?raw=true)

### The Old Mint

A foundry bored into a mountain, still running. Noise and heat everywhere, which helps you hide and also hides what is coming.

1. **Adit.** A mine road in. Or find the ventilation shaft near the summit.
2. **Foundry floor.** Blast furnaces and a work crew. Furnace noise masks your footsteps.
3. **Crucible run.** A lava channel above the hall that you can see from the start. It is a promise.
4. **Iron vault door.** Seven degrees of sweet spot. This is where slips begin to happen.
5. **The vault.** Coin presses, ingots, diamonds and books.
6. **Reservoir.** Molten metal held in the roof.

**Failsafe, the pour:** the klaxon sounds, then the reservoir empties through the roof gratings. The lava fills from the far end first, so you always have a head start. Fire Resistance turns it from a death sentence into a clock. Items in lava still burn, so grab and go.

## Diamond: The Deep Reserve

![Cutaway of a sculk gallery leading to a diamond vault above a lava moat](https://github.com/grabartley/minecraft-more-doors/blob/images/concept-art/design/reserve.png?raw=true)

### The Deep Reserve

No guards at all. The illagers sealed this vault and let sculk grow over the approach, so the corridor is the alarm.

1. **Lift shaft.** A long way down. There is no quick way back.
2. **Listening gallery.** Sensors in the floor. Wool, sneaking and thrown snowballs are your tools.
3. **Catalysts.** Each noise grows the sculk toward you, so a careless run narrows the safe path.
4. **Diamond vault door.** Three degrees. The hardest pick in the game, in silence.
5. **The vault.** Stacks of everything, plus one Seal, needed for the Black Treasury.
6. **Moat.** Lava held under the floor.

**Failsafe, the wake:** heat here is noise. The pick scrape counts, so a slip is heard. At alarm, shriekers call a warden into the gallery between you and the lift. At full heat, the moat rises through the vault floor. The sculk door from the base mod is silent, which makes a fun cross-feature trick in the side rooms. Sensors only count noise a player caused, directly or with something they threw, so an empty Reserve stays quiet.

## Netherite: The Black Treasury

![Cutaway of a blackstone citadel hung on chains over a lava sea](https://github.com/grabartley/minecraft-more-doors/blob/images/concept-art/design/treasury.png?raw=true)

### The Black Treasury

A citadel hanging on chains over a lava sea, where the Order sends what it cannot bear to lose. Netherite still cannot be picked, so the only way in is a key you assemble.

1. **Ash bridge.** One long approach in full view, with ghasts drawn in by noise.
2. **Gatehouse.** Blackstone halls with the elite garrison.
3. **Netherite door.** Needs a Sovereign Key, forged from three Seals won in three Deep Reserves.
4. **The Audit.** Boss room. The Auditor reads your stolen goods and scales the fight to what you carry.
5. **Dropping floors.** Sections fall away into lava as the fight goes on.
6. **The chains.** The fight's last phase cuts them one by one.

**The payoff:** a long arc from one gold lock to this door, and the relics inside exist nowhere else. It fits your existing rule that netherite can never be picked. The rule becomes the hook that makes this the last door.

## Enemies, tools and rewards

### The Counting Order

An illager guild. It gives raids a reason, and the mobs build on what players already know.

**Turnkey.** Patrolling melee guard. Walks routes, and checks doors you left open.

**Bellringer.** Unarmed and fast. Sprints for the nearest bell at Stirring. Stop this one and the alarm stops.

**Clerk.** Bank only. Hides, then calls for help if you ignore them.

**Bailiff.** Armoured heavy with a tower shield. Comes out at Alarm and blocks corridors.

**The Auditor.** Black Treasury boss. Reads what you stole and scales to it.

Squads scale with players nearby, as trial spawners do, and come from barracks doors you can spot while casing.

### Heist kit

Sold by the master locksmith, so the villager and the heist feed each other.

**Survey map.** Points to the nearest vault of one structure type.

**Stethoscope.** A short click tells you if you are nearer the sweet spot. Skill still decides it.

**Rope cutters.** Cut a bell rope so that bell stays silent for the run.

**Thermal drill.** The loud route. Mount it on a door, then defend it for three minutes. Always sets off the alarm. Refuses netherite.

A pick is quiet and takes skill. A drill is loud and takes a strong team. Both work, so groups plan around the players they have.

A survey map searches the structure grid over several ticks, with its layout checks on worker threads and a small time budget each tick, so it never stalls the server. The map is spent only when the chart is handed over. The drill keeps its seconds in its block entity, so breaking it off loses the progress, and it is used up when it breaks through. A guard is any player in survival or adventure within 8 blocks, and every guard present at the end earns Loud And Proud.

A run, for Bank Job, lasts from entering a structure until leaving it or until it re-arms. Levels looted are kept per player in a saved ledger beside the sites. Swim For It and The Floor Is Lava are checked when a player leaves after the failsafe has begun, and the ledger's record of a death in the structure rules them out, because a respawn looks like leaving.

### Rewards

Each player gets their own share once, as with the vanilla vault block, so friends never fight over a box.

**Gold.** Iron, gold, emeralds, lock sets.

**Copper.** The above, with tridents and rarer trades.

**Iron.** Diamonds, enchanted books, trim templates.

**Diamond.** Netherite scrap, top books, a Seal.

**Netherite relics.** Whisper Pick, which makes no sound. The Vault Crown, a wearable trophy. The Skeleton Key, one use, opens one sealed vault door below netherite.

Clean runs pay more. Finish with heat under Stirring and a bonus box opens. Any top prize can roll a rare Deed, which lets you keep that vault.

## No shortcuts

### No shortcuts

Every vault room sits in a six-sided Reinforced Shell, and the door is sealed to its structure. Shell blocks cannot be mined, moved, blown up or obtained. A ward zone covers the same space.

| How a player tries it | What stops it | How it works |
|---|---|---|
| Pickaxe on the door or wall | Shell and sealed door cannot be broken | Hardness −1, same as bedrock |
| Tunnelling around | Shell covers all six sides, floor and roof too | You can reach it. You just stop there |
| TNT, creepers, beds, respawn anchors | Blast resistance as high as bedrock | Set in block settings |
| Wither, ender dragon | Immune block tags | wither_immune, dragon_immune |
| Pistons, sticky pistons | Cannot be pushed or pulled | Piston behaviour set to block |
| Endermen, fire, water, lava | Not holdable, not flammable, solid | Left out of the tags |
| Ender pearls | Pearls hit solid blocks, and the sealed door is solid | Normal block collision, tested with a gametest |
| Chorus fruit | No teleport into the ward from outside | The random teleport is the one real hole, so the ward blocks it |
| Hoppers, minecarts, droppers | A box's items are private to its viewer | Rolled from normal loot tables, so other mods' items still appear |
| Logging out mid-heist | Heat stays. You return where you left | State is saved with the structure |
| Creative and spectator players | Allowed on purpose | Same as bedrock. Needed for testing and repairs. A locked door opens for them and stays locked for everyone else |

Reinforced Shell only ever comes from world generation. It has no item, no recipe and no drop, so players cannot build unbreakable bases with it. That keeps More Doors out of the protection mod space the PRD rules out. Vanilla's own vault block has hardness 50, so we go further here on purpose.

## Deposit boxes

A deposit box has no inventory of its own. It keeps one list of items for each player, in its block entity, so hoppers, minecarts and droppers find nothing to reach. Opening a box shows a normal container screen over that player's list. Slots only give items out.

**When a box rolls.** A box rolls the first time a player opens it, and the list is saved, so it shows the same items on every open and survives a restart. Looking is free. Heat, the share, and the top prize alarm all happen when the first item leaves the box.

**Which table a box rolls.** Each box rolls `more-doors:chests/vault_<metal>`. In a structure with one metal, that is the metal. In the Bank, a box takes the metal of the sealed door on its own level: the door with the smallest height difference, and then the nearest across the floor. If no door has been adopted yet, it falls back to the structure's softest metal, so it never overpays.

**What the tables can see.** A box passes its position, the opening player, and their luck, as a chest does. Pools that only top prize or bonus boxes pay check the box's `kind` with a normal `location_check`. `vaultLootScale` lives in this mod's `more-doors:vault_rolls` number provider, so it changes the rolls of this mod's pools and leaves pools other mods add alone. It never goes below one roll. Seals and Deeds are table entries too, behind the `more-doors:seal_due` and `more-doors:deed_roll` conditions, so a data pack can move them.

**Too much loot.** A screen holds 54 stacks. If a table returns more, the rest wait, and move into the screen as slots free up. Nothing is capped or dropped.

**Retiring.** A box a player has taken from may still hold items. Those move to a rescue box for that player. Boxes nobody has taken from are lost, as the Deed warns. The walk over a retired structure does one chunk a tick, loads chunks with a ticket rather than blocking the server, and carries on after a restart.

## Generation

Each structure is a normal data pack: `worldgen/structure`, `structure_set`, `template_pool`, `processor_list` and `tags/worldgen/biome/has_structure` under `data/more-doors`, with templates in `structure/vault`. A data pack can change or replace any of it. Biome groups are separate structures in one set, as villages are, so the Waystation has plains, taiga and meadow builds. `#more-doors:waystation` and the like name the whole set for `/locate`. Each pool holds two variants.

A template marks what a site needs with fixtures. A vault room's piece path contains `/vault_room`, and its bounding box is the ward. A sealed door seed spans clockwise from its facing, so the door still fits when the jigsaw rotates the piece. When any chunk of a site loads, the site's other chunks are loaded a few at a time, so guards are posted before anyone gets there. A chunk is only scanned once the chunks around it are loaded, because a door at its edge reaches into them. A post found after the garrison arrived gets its guard then.

A structure can reach chunks older than it, and those get none of its pieces. If a vault room does, the site retires itself as a Deed would, with no owner and no key, because a ward over ground with no shell would break the seal.

A structure can list `openings`: a piece that must end somewhere open, and what it must find there. The Customs House asks for water under its pier at sea level, and the Mint asks for air at its adit mouth. `VaultStructure` tries up to eight layouts from the structure's own random, so the result is fixed by the seed, and refuses the start if none fits. A start with fewer vault rooms than its `wards` field is refused the same way. A structure can also list a `footing`: the block it must find at a set height. The Customs House uses no terrain adaptation, because a beard would raise the sea bed under its pier, so it stands on its own stone quay and uses a footing to refuse a site with no sea bed near the quay. The Treasury's two bridges run far enough to reach rock on the sides they point at, but nothing forces rock to be there.

Every vault room piece has a one block jacket of ordinary blocks round its shell. The ward is the piece's box less that jacket, so a cave never opens straight onto Reinforced Shell. The Treasury's rooms also carry side skins, a keel and a roof as separate pieces, so a data pack can replace the look without touching the ward.

## Build plan and decisions

### Build order

**Slice 1: Waystation.** Shell, ward, sealed door, heat, one guard and one bell, per-player loot, the world option. If this is not fun, stop and fix it here.

**Slice 2: The Bank.** Full enemy set, multi-tier heat, shaft cage, cistern, heist kit.

**Slice 3: Customs and Mint.** Flood and lava failsafes.

**Slice 4: Reserve and Treasury.** Noise as heat, the Auditor, Seals, relics.

Models and animation use the bbmodel MCP, reviewed by render outside the game first. Each slice ends with a real playtest in-game. Renders here are blockouts to show layout, not final builds.

**World options:** vaultsEnabled is off by default, per world, and affects new chunks only. Turning it off later leaves generated vaults in place. Deeds and lava item loss are on by default.

### Decided

**1. Faction.** Illagers, the Counting Order.

**2. Thermal drill.** Yes, the loud route.

**3. Skeleton Key.** Sealed vault doors only. Player locks stay safe.

**4. Loot.** Each player's share once. Defences re-arm after 7 in-game days.

**5. Keep a vault.** Yes. A rare Deed retires a structure and turns its shell into ordinary blocks. Servers can turn Deeds off.

**6. Lava.** Burns dropped gear by default. A setting sends it to a box at the entrance instead.

**7. Rarity.** Rarer: spreads of 66 to 120 chunks.
