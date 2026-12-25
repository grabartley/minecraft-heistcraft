# Vault Heists Design

This is the design behind [PRD sections 5.1 and 5.3](../prd.md), and the pick tuning behind section 5.2. The structure images are cutaway blockouts that show layout and scale, not final builds. The requirements are in the PRD, and they win if the two disagree.

## The pitch

Illagers bank the loot from their raids. Six rare structures hide their treasury behind real vault doors. You pick the lock. If you get caught, the bells start, the shutters drop, and the building tries to kill you.

On by default, with a setting to turn it off. Only new chunks. The locks, picks and vault doors a vault uses are the same ones a player crafts and uses.

- Six structures: one for each metal, plus a bank with three tiers.
- Two ways in: quietly with a pick, or loudly with a drill.
- No pickaxe shortcuts: shells cannot be broken.

![Cutaway of the bank with three vault levels underground](https://github.com/grabartley/minecraft-heistcraft/blob/images/concept-art/design/bank.png?raw=true)

## Heat and alarms

### One heist, six beats

Each structure keeps one shared heat value, 0 to 100. You read it from bells, the klaxon, lamps, music, footsteps and the heat panel.

**1 Find** Buy a survey map from a master locksmith or a Fence, or stumble on one

**2 Case** Watch patrols, find the bell pulls, read the ledger for the layout

**3 Prepare** Cut bell pulls, silence lamps, drop guards quietly, plan the exit

**4 Crack** Pick the vault door, or drill it and defend the drill

**5 Loot** Your share is yours alone. Greed adds heat: each extra box is noisy

**6 Get out** Taking the top prize in front of an NPC trips the alarm. Now run, then sell your stolen emeralds to a Fence

0 to 24

**Quiet** Guards walk set routes. Heat cools slowly. Ambient music only.

25 to 59

**Stirring** Guards walk to the last noise, or run to it when it was a gunshot. A Bellringer starts toward a bell pull. Lamps glow amber. Stop him and it cools.

60 to 89

**Alarm** Bells ring. The klaxon starts and the lamps turn red. Shutters fall on the side routes. Squads pour out of barracks doors. Heat no longer cools.

90 to 100

**Failsafe** A 30 second warning, then the building's own trap runs: water, lava, sculk, falling floors. Both wait while nobody is there.

**Noticing** Only the Counting Order watches its vaults. Villagers and iron golems never notice a player there, whatever the player does, and add no heat. A gunshot still makes them hide or turn to look, as described under Gunshots. A guard does not react the instant he sees something. Each one builds its own awareness of each player, from 0 to 100, while it can see that player doing something that draws notice. Sight reaches 16 blocks, 12 for a guard outdoors at night, 8 while the player sneaks, less with the Low Profile skill, and 3 while they are invisible, within 80° left or right and 60° up or down of where the watcher's head faces. Glass, iron bars and the mod's glass, barred and portcullis doors let sight through, and smoke blocks it. Close up and in good light a watcher is alerted in half a second, at the edge of its sight in three seconds, and twice as slowly off to the side or in the dark. The `noticeSpeed` setting scales this. When nothing has drawn its notice for two seconds, awareness falls 10 a second, unless the watcher is alerted, which holds for ten seconds. A marker over the watcher's head and a wedge on a ring around the crosshair, pointing at the watcher, show how close it is. Hitting a watcher alerts it at once, and so does firing a gun or throwing an explosive inside a vault's ward where it can see you. Hurting a villager or an iron golem alerts no guard and is never a crime. Golems get angry and prices change just as they do without the mod. At Alarm a guard is alerted the moment he sees an intruder. A sleeping watcher forgets everything, and a blinded one forgets who it had not yet been alerted to.

**Known faces** A guard fills his awareness twice as fast for a player at wanted level 1 or more. A heist mask or an intact disguise stops that. A disguise the vault has seen through does not. The small things that give a disguise away are never doubled. At level 2 and 3, each squad that answers an alarm the player raised has one more Turnkey, masked or not. The player who raised it is the one whose act took the heat to Alarm. When a guard rings the bell, it is the last player whose act added heat. When a guard finds another guard's body or blood, or a guard who was put to sleep wakes, it is the player who hurt that guard, or the last player who added heat if nobody knows who that was. A player's blood is put down to whoever drew it, or to the player who bled if no other player did. If nobody added any, there is no extra Turnkey. Villagers trade with a wanted player at their usual prices.

**What adds heat** Crimes a guard is alerted to: trespassing in a vault room or barracks without a disguise, picking a lock, pickpocketing, fighting, firing a gun, throwing an explosive, a snapped pick, giving up on a lock, and every box looted past your first. A single act, like a shot or a looted box, adds heat once, when the first watcher is alerted to it. A crime that goes on, like trespassing, picking a lock or picking a pocket, adds heat once for each watcher each time it is alerted. Being seen on its own adds nothing, and a kill no other guard sees is free until a guard finds the body. Tripwires, sculk, sprinting on stone, ringing a bell and unsuppressed shots that something hears add heat with no witness. So does a kicked in door, which adds 10, though no skill kicks doors yet. Being seen throwing an explosive adds 15, and the blast then goes to Alarm on its own.

**At Alarm** From Alarm up, only a tripwire and seen looting add heat. Nothing else does, so running or shooting the way out never starts the failsafe by itself. With `heatGain` turned up, one act below Alarm can add a lot, so any other source stops one short of Failsafe. The Auditor still starts the Black Treasury's failsafe as part of his fight.

**Staff rooms** A player is in a vault room or barracks when their feet are in the space its own walls, floor, ceiling and doors close off. Standing in the doorway is not inside, and neither is standing in the corridor against the wall. The vault room is the space behind each sealed door. A window sill counts as the window, not the room. A store room or office that happens to hold a deposit box is not one.

**Gunshots** Each gun has a distance it is heard at, set in its data and measured in a straight line in every direction from where it was fired. An unsuppressed shot gets an answer from every Counting Order member inside that distance, in a vault or out of one, and from nobody past it. Turnkeys run to where it came from at 1.3 times their walk, and stop at the edge of their own vault. A Bellringer runs for his pull. A Bailiff turns toward it and readies himself for ten seconds. A Clerk runs to the far side of the nearest solid block within 8 blocks and crouches there for ten seconds, or crouches where he stands if there is none. A guard who is asleep or knocked out hears nothing. At Alarm a Turnkey still runs to a shot he heard before he goes back to hunting the nearest player, and a Bailiff turns to it only if he has nobody to walk after. A shot also pulls a Turnkey off a search, which a plain noise does not. A Turnkey who cannot get to where a shot came from gives up once he stops getting nearer, and forgets it after 30 seconds either way.

A heard shot raises the vault to at least Stirring, wherever it was fired from. If it was fired inside that vault it then adds its own heat: 10 from a pistol, revolver or submachine gun, at most once a second for each shooter, and 15 from anything heavier. A breaching shell is heard at 80 blocks whatever gun fires it, and goes straight to Alarm if it is, wherever it was fired from. So does any explosion, heard or not. A wind charge is a gust, not an explosion, so it does not. A shot nothing hears adds nothing, and from Alarm up no shot adds any heat. The Deep Reserve has no guards, so its sculk sensors do the hearing, by the same distances and for the same heat. A heard shot also makes the sculk grow, at most once a second for each shooter with the lighter guns, as with heat.

A gun with no muzzle flash, such as one with a flash hider, is hard to place. A Counting Order member more than 16 blocks away who does not see the shooter does nothing about the shot. The vault still hears it, and it still adds its heat.

Nothing reacts to the sound of a suppressed shot, however close. Gadget guns and darts count as suppressed. A guard who sees the shot, is hit by it, or finds a body or blood still reacts as usual.

Subsonic rounds halve the distance a gun is heard at. With either suppressor, players hear them at 4 blocks from any gun. A tracer draws its path for two seconds, and a guard who sees any of that path is alerted to whoever fired it.

Outside the vaults, villagers in range run for cover as they do when a bell warns of a raid: home if there is a bed within 32 blocks, or away from the shot if not. A villager who is hurt or meets a monster while hiding flees instead. Passive animals bolt as when hurt, though a pet told to sit stays put. Squid swim away from the shot, and a hanging bat takes off. Iron golems turn to face the shot. Hostile mobs with no target walk over to look, and slimes and magma cubes hop over. They give up once they stop getting nearer, and forget the shot after two minutes. Hostile mobs that cannot walk over, such as shulkers, ghasts and phantoms, take no notice. Neither do animals and mobs that only fight back when provoked, such as wolves, bees, dolphins and endermen. A shot by a player in creative or spectator draws nobody.

**Rain** Rain covers noise. A noise made where rain is falling and the sky can be seen is heard only 75% as far. For a gunshot that goes for everything that listens: guards, villagers, animals, monsters, sculk sensors and other players. A pistol heard at 48 blocks carries 36. Guards hear explosions and noisemakers 75% as far too, and so do players for noisemakers and for the burst of a flashbang, smoke or sleep gas grenade. The boom of TNT and other blasts that break blocks is Minecraft's own sound, and players hear it as far as ever. A roof that hides the sky from whoever makes the noise takes the cover away, whatever the weather is where it is heard. Glass does not hide the sky. Snow makes no difference, and neither does a storm over a desert. Doorbells, knocking, alarms and the sounds of tools carry as far as ever.

**Bodies and blood** A guard killed in a vault leaves a body until the vault re-arms. A guard who is knocked out or asleep lies as a body until he wakes, and waking raises heat to Stirring. A guard who sees a body adds 20 heat for a dead one and 10 for one who is out, once per body. Blood less than a minute old raises heat to Stirring when a guard sees it within 8 blocks. Sneak and use picks a body up, and the same again puts it down where the player is looking. A carrier moves at 60% speed unless they have the Dead Weight skill, cannot sprint or ride, and has nothing in hand to use or drop. Leaving the dimension, dying or logging out drops the body. A body closed in on four of its six sides, or under two blocks of water, is hidden and never found. A carried body can be seen.

**Pickpocketing** Sneak behind or beside a Turnkey, a Bellringer or a Clerk, within 1.5 blocks, and hold use for two seconds to take one thing from him, or less with the Light Fingers skill. With a gun in hand, hold the interact key instead. A fibre wire, manacles, a sticky bomb or a throwing knife in either hand keeps its own use, so put it away first. A ring round the crosshair fills as you go. Letting go, standing up, moving out of reach or being noticed by him ends it, and nothing is taken. Behind or beside means outside the 160 degrees he sees in front of him, and it only matters as you start. A guard who is asleep or knocked out is robbed the same way standing up, because sneaking and using him picks him up. A Bailiff and the Auditor cannot be robbed.

Half the Turnkeys start a run with a staff key, and the first player to rob one of those gets it. A player at the third rank of Light Fingers finds one on any Turnkey nobody has taken a key from yet. It opens every staff door in that vault until the vault re-arms, and it cannot be copied. Staff doors come with a later update, so for now the key has no door to open. Everyone else rolls `gameplay/pickpocket` once: 1 to 3 stolen emeralds 60% of the time, 4 to 8 gold nuggets 25%, a lockpick 10% and a gold lock 5%. Each player can rob each guard once a run. What a guard carries is settled by the run, so leaving and trying again changes nothing. A hand in a pocket is a crime from the moment it goes in, and any guard who sees it adds 15 heat.

**What buys it back** Waiting in the dark. Cutting bell pulls before they ring. Killing the Bellringer mid-run. Going down a tier in a multi-tier bank does not reset heat.

**Klaxon** A recording of a real WWII US Navy submarine dive alarm, which does not read as a raid horn, played from the lamps so it has direction, in a sound category players do not usually mute. It runs for as long as the band holds.

**Siren light** Vanilla block light is white, stored per block and slow to change, so the siren is three cheap layers that work together:

1. **Rotating beams.** A block entity renderer on the lamp draws a spinning reflector and two opposite cone beams, additive and full bright. A raycast stops each beam at a wall, where a soft red patch sweeps across it.
2. **Red room pulse.** While a player is inside an alarmed site, the block light colours in the lightmap tint red on a smooth pulse, so every torch lit surface reacts. One client class drives the strength. The lightmap is redrawn without the tint once the world is finished, because the hand and the interface read the same texture.
3. **Block light pulse.** The lamp's own light level beats on the server's 2 second pulse, and changes state only on that beat, so there is no lighting storm.

The server sends each client the band for the site it is in, on entry and on change. All other timing comes from world time, so lamps turn together on every client.

**Heat panel** A small tooltip style panel in the top left shows the player what the game is thinking. A feather, spyglass, bell or TNT stands for the band, next to a line such as "Someone heard that...". A bar shows the heat, with the band limits marked. Below it, the quiet run line says whether a quiet run is still possible, needs heat to fall first, or is banked. At Alarm or above it says the lockers are open instead. Once a quiet run can no longer happen, the line goes away and the panel gets shorter. Each rise pops up a line under the panel with its cause, such as "+10 Butterfingers! A pick slipped", and gives the panel a small jolt. It only shows inside a vault, and players can turn it off. While a player is disguised, a suspicion panel sits below it, and turns into "Cover blown" once guards see through it. In a crew, a second small panel below that lists each crewmate as fine, downed or out, and the rise lines appear under that.

**Going down** A player who would die inside a ward while a crewmate is standing in it goes down instead. They lie on the floor and crawl, slow enough that they cannot save themselves, with only a one-handed gun in hand. A panel in the middle of the screen counts down the time they have and shows who is reviving them. A crewmate who looks at them sees which key to hold, and both see the same bar fill. Guards do not let up, so getting a friend back means clearing the room or covering them first. If the last one standing falls or leaves, everyone who is down dies. The Last One Standing skill saves a player from going down once a run. ADR 0107 has the reasons.

### Three ways in

A heist can go three ways, and a crew can switch between them as it goes.

**Ghost.** Nobody sees you. Heat stays low because no crime has a witness.

**Con.** Wear the Counting Order uniform. Inside a Counting Order structure, guards take you for staff: a staff only area is not trespassing, and guards on edge at Stirring or Alarm leave you alone. A guard who sees you grows aware of you: 5 a second within 4 blocks, 10 while sprinting, 15 holding a weapon from `heistcraft:draws_suspicion` that is not a concealed gun, 10 carrying an item from `heistcraft:loot_bags`, and 8 in a staff only area. These add up, and `suspicionGain` scales them. Con skills lower them. The suspicion panel shows the highest awareness any of that vault's guards has of you, and it falls once they lose sight of you. When a guard is alerted to you, from tells or from any crime he sees, your cover is blown: heat jumps to Alarm, and the uniform stops disguising you at that vault until it re-arms. With the Nothing To See skill, the first time in each run only raises heat to Stirring. A blown cover is kept per player and per vault on the server, so it survives a restart. Halving it with forged papers comes with the Forger's prep work.

**Loud.** Raise the alarm on purpose and fight through. Squads pour out of the barracks, and the barracks footlockers open at Alarm. They hold loot a quiet run cannot get.

**Fairness rules** Every failsafe is telegraphed. Always one exit route stays open. Never a sealed room with no way out. Floods drain and rooms reset, so nothing permanent happens to the world. A reset walks the structure one chunk a tick, carries on after a restart, and holds back the re-arm until it is done.

## The six structures

### Six structures, climbing with the lock

Loot tracks picking difficulty. The sweet spot narrows from 21 degrees to 5, so the prize grows with it. Netherite still cannot be picked, so its vault needs a key you earn.

| Structure | Lock | Where | Rarity, chunks | Threat | Failsafe | Top prize |
|---|---|---|---|---|---|---|
| **Waystation Strongroom** | Gold, 21° | Roadsides in plains, taiga, meadow | 66 / 22 | 3 guards | Bell only, teaches heat | Iron, gold, emeralds, lock sets |
| **Tidewatch Customs House** | Copper, 13° | Coasts and beaches | 84 / 27 | Patrols, drowned | Sluices flood the vault | Trident parts, tridents, gold |
| **The Old Mint** | Iron, 7° | Inside mountains | 96 / 30 | Foundry crews, heavies | Lava pours from the crucibles | Diamonds, enchanted books |
| **The Bank** | Gold, iron, diamond | Plains, desert, savanna | 120 / 36 | Full garrison | Shaft cage, then cistern | All three tiers in one run |
| **The Deep Reserve** | Diamond, 5° | Deep dark level | 120 / 36 | Sculk, then a warden | Moat lava rises | Netherite scrap, a Seal |
| **The Black Treasury** | Netherite, no pick | Nether lava seas | 108 / 36 | The Auditor boss | Floors drop into lava | Its own uniques |

Rarity is the random spread, spacing over separation. For scale, read from the Minecraft 1.21.1 data: ancient cities 24 / 8, trial chambers 34 / 12, woodland mansions 80 / 20. So the rarest vaults sit half again as far apart as mansions, and the biome limits thin them out further.

A vault keeps clear of towns and Nether fortresses. The `avoids` list on a structure names vanilla structure sets and a chunk range. A vault whose start falls within that range of a possible start in one of those sets does not generate, so a village or outpost cannot grow through it. This check uses possible starts, not built ones, so it also thins out the vaults a little.

![Waystation thumbnail](https://github.com/grabartley/minecraft-heistcraft/blob/images/concept-art/design/waystation.png?raw=true)

![Customs house thumbnail](https://github.com/grabartley/minecraft-heistcraft/blob/images/concept-art/design/customs.png?raw=true)

![Mint thumbnail](https://github.com/grabartley/minecraft-heistcraft/blob/images/concept-art/design/mint.png?raw=true)

![Bank thumbnail](https://github.com/grabartley/minecraft-heistcraft/blob/images/concept-art/design/bank.png?raw=true)

![Deep reserve thumbnail](https://github.com/grabartley/minecraft-heistcraft/blob/images/concept-art/design/reserve.png?raw=true)

![Black treasury thumbnail](https://github.com/grabartley/minecraft-heistcraft/blob/images/concept-art/design/treasury.png?raw=true)

## Gold: Waystation Strongroom

![Cutaway of a cabin, its cellar and a gold-doored strongroom](https://github.com/grabartley/minecraft-heistcraft/blob/images/concept-art/design/waystation.png?raw=true)

### Waystation Strongroom

A working toll post on a quiet road. Small enough to finish in ten minutes, and built to teach the whole loop with no risk of losing your gear. A clerk's counter, key rack, toll box, guard bunks, a meal left out, a duty board and a strapped cellar hatch, with each biome keeping its own palette.

1. **Cabin.** Two guards play dice. Walk past or take them out.
2. **Cellar.** A ledger on the table marks the patrol and hints the bell.
3. **Gold vault door.** The lock with the widest sweet spot in the game.
4. **Vault hall.** A hall at the foot of the cellar stair, with a door at its far end and one in its side. One of them leads to the strongroom, and the other to a store room, guard room or assay office. Which is which changes each time the Waystation re-arms.
5. **Strongroom.** The top prize box and the bonus box, plus box spots the roll may keep. The whole vault holds two to six deposit boxes, counting any in the other room. Reinforced shell on every side.
6. **Yard bell.** A Bellringer runs for the bell pull. When the roll builds the guard room, it brings its own bell, bell pull and Bellringer post. Reach a pull and two more guards come. The bell is the only failsafe.

The clerk works behind a counter in the corner of the cabin, with the toll box, key rack and duty board in reach. Past it the guards left a meal on the table, two bunks fill the back room, and iron straps from the cellar hatch lean against the wall.

**Why it matters:** players meet heat here first, and find they can stop an alarm by reaching the Bellringer. Every later structure builds on this one lesson.

## Copper: Tidewatch Customs House

![Cutaway of a coastal customs hall with a copper vault under the sea bed](https://github.com/grabartley/minecraft-heistcraft/blob/images/concept-art/design/customs.png?raw=true)

### Tidewatch Customs House

A damp government office by the sea, a green-roofed hall and pier where smuggled goods get taxed. An inspection hall, a seized goods cage, tagged crates, tide charts, ropes and nets, a drying rack, salt stains and a harbour master's desk. The vault sits under the sea bed, and that is the trap.

1. **Pier and hall.** Patrols watch the water. You can come by boat, climb the ladder at the end of the pier and take the hall's sea door, or walk in the front.
2. **Stairwell.** The only dry route down, and a choke point on the way out.
3. **Copper vault door.** Picked in a low tunnel with guards above you.
4. **The vault.** Crates of seized cargo. Rare tridents sit behind the last row.
5. **Sluices.** Three copper grates in the roof.

A barred counter splits the hall into the public side, with its rug, bench and tide tables, and the inspection floor, stained with salt by the sea door. The west wing holds the net store, with its drying rack, and the harbour master's office. The east wing holds the bonded store and the seized goods cage, full of tagged crates.

**Failsafe, the tide:** a warning, then the sluices open and water rises one layer every few seconds. The way out floods too. Respiration, Aqua Affinity and a Turtle Shell become real heist gear. Water stays inside the vault's ward and drains when the room resets.

## Gold to diamond: The Bank

![Cutaway of a quartz bank with three vault levels and a cistern below ground](https://github.com/grabartley/minecraft-heistcraft/blob/images/concept-art/design/bank.png?raw=true)

### The Bank

The one players will talk about. A quartz hall with gold trim, standing alone on a plain like it owns the place. Marble public rooms, teller windows with queue rails, then a clear change of material into a cramped back of house: a manager's office, a records room and a staff kitchen. Three vaults stack below it, so you choose how deep your nerve goes.

1. **Colonnade.** Three ways in: grand front steps to a framed double door, the roof hatch, or the coal cellar. The roof hatch can be used from outside before an alarm, and its closet is a closed room whose shutter shuts the route from inside at alarm. The coal ramp comes up in a low delivery yard, with a cart, spilled coal and a loading chute, in the Bank's palette and tied to it by a wall or worn path, so it reads as a sneaky way in with no text.
2. **Banking hall.** Teller cages, clerks, bell pulls under the high bells, and a Bailiff. The clerks run for help first.
Queue rails lead to each teller window. Behind the counter the marble stops: a low wooden back of house holds the staff kitchen, where the guards have their barracks and footlockers, and a stair climbs to the counting room, the manager's office with its window over the hall, and the records room. The office and the records room each hold a lore book.
3. **Lift shaft.** A chain lift and service stairs. The only link to every level.
4. **Level one, gold.** Rows of deposit boxes. Fast money, and it is easy to stop here.
5. **Level two, iron.** Strongroom. Heat carried from level one follows you down.
6. **Level three, diamond.** The bullion vault, with a huge door and the best prize.
7. **Cistern.** The failsafe tank for level three.

**Failsafe in two stages:** at alarm, a shaft cage drops, so you must fight back up the service stairs. At full heat, the cistern opens onto level three and rises toward level two.

**The greed test:** you can leave rich after level one. Each level deeper makes the trip back longer, and the only way out is up. That is what makes a good heist story to tell a friend.

## Iron: The Old Mint

![Cutaway of a mountain holding a foundry, a lava reservoir and an iron vault](https://github.com/grabartley/minecraft-heistcraft/blob/images/concept-art/design/mint.png?raw=true)

### The Old Mint

A foundry bored into a mountain that stopped mid shift. Crucibles, moulds, stamped coin trays, soot, ore carts, an assay bench, and a foreman's office looking over the floor. Noise and heat everywhere, which helps you hide and also hides what is coming.

The foundry floor holds fired crucibles, a casting table, mould benches, an assay bench, a coal store and an ore line with carts that runs from the adit to the ore bins. A catwalk ties the pillars together, and a stair climbs from the floor to the foreman's office, whose windows look over the hall. The crew room still has a meal on the table.

1. **Adit.** A mine road in. Or find the ventilation shaft near the summit.
2. **Foundry floor.** Blast furnaces and a work crew. Furnace noise masks your footsteps.
3. **Crucible run.** A lava channel above the hall that you can see from the start. It is a promise.
4. **Iron vault door.** Seven degrees of sweet spot. This is where picks begin to break.
5. **The vault.** Coin presses, ingots, diamonds and books.
6. **Reservoir.** Molten metal held in the roof.

**Failsafe, the pour:** a warning, then the reservoir empties through the roof gratings. The lava fills from the far end first, so you always have a head start. Fire Resistance turns it from a death sentence into a clock. Items in lava still burn, so grab and go.

## Diamond: The Deep Reserve

![Cutaway of a sculk gallery leading to a diamond vault above a lava moat](https://github.com/grabartley/minecraft-heistcraft/blob/images/concept-art/design/reserve.png?raw=true)

### The Deep Reserve

No guards at all. An abandoned deep archive, cold and silent: sealed record stacks, a lost survey camp, old lanterns and signs of a hasty evacuation. The illagers sealed this vault and let sculk grow over the approach, so the corridor is the alarm.

1. **Lift shaft.** A long way down. There is no quick way back.
2. **Listening gallery.** Sensors in the floor. Wool, sneaking and thrown snowballs are your tools.
3. **Catalysts.** Each noise, a gunshot included, grows the sculk toward you, so a careless run narrows the safe path.
4. **Diamond vault door.** Five degrees. The hardest pick in the game, in silence.
5. **The vault.** Stacks of everything, plus one Seal, needed for the Black Treasury.
6. **Moat.** Lava held under the floor.

The gallery walls carry the record stacks, and the staff left in a hurry: open crates and lanterns still lie on the floor. A side room is either a chained records store or a lost survey camp, and sculk is coming through the floor of both.

**Failsafe, the wake:** heat here is noise. The pick scrape counts, so a careless pick is heard. At alarm, shriekers call a warden into the gallery between you and the lift. At full heat, the moat rises through the vault floor. The sculk door from the base mod is silent, which makes a fun cross-feature trick in the side rooms. Sensors only count noise a player caused, directly or with something they threw, so an empty Reserve stays quiet. A gunshot reaches them from as far away as it would reach a guard.

## Netherite: The Black Treasury

![Cutaway of a blackstone citadel hung on chains over a lava sea](https://github.com/grabartley/minecraft-heistcraft/blob/images/concept-art/design/treasury.png?raw=true)

### The Black Treasury

A citadel hanging on chains over a lava sea, the seat of the Order, where it sends what it cannot bear to lose. Audit halls, chains of office, tribute racks and a throne of ledgers, in heavy basalt and gold at a scale that makes a player feel small. Netherite still cannot be picked, so the only way in is a key you assemble.

The gatehouse holds a garrison room, an audit hall with clerks' desks and chains of office hung from the roof, and a tribute hall of racks before the door. The Audit ends in a throne of ledgers with the best box in the arch under its seat, and the side walkways carry more tribute racks.

1. **Ash bridge.** One long approach in full view, with ghasts drawn in by noise.
2. **Gatehouse.** Blackstone halls with the elite garrison.
3. **Netherite door.** Needs a Sovereign Key, forged from three Seals won in three Deep Reserves.
4. **The Audit.** Boss room. The Auditor reads your stolen goods and scales the fight to what you carry.
5. **Dropping floors.** Sections fall away into lava as the fight goes on.
6. **The chains.** The fight's last phase cuts them one by one.

**The payoff:** a long arc from one gold lock to this door, and the uniques inside exist nowhere else. It fits your existing rule that netherite can never be picked. The rule becomes the hook that makes this the last door.

## Enemies, tools and rewards

### The Counting Order

An illager guild. It gives raids a reason, and the mobs build on what players already know.

**Turnkey.** Patrolling melee guard. Walks routes on the floor of his guard post, and checks doors you left open. Route markers stay on that floor, because a walk down to the vault is too long for him to path. A patrol march with keys swinging on the belt. Keys scatter as he drops.

**Bellringer.** Unarmed and fast. Sprints for the nearest uncut bell pull at Stirring. Stop this one and the alarm stops. A nervous walk, then a panicked sprint, and both hands haul the rope.

**Clerk.** Bank only. Hides from a player he sees or has noticed, and stays frightened for five seconds after, so you can come up behind him. He calls out when he sees a crime. A hurried shuffle with papers clutched. Drops them and dives to hide, then peeks and trembles.

**Bailiff.** Armoured heavy with a tower shield, and the slow, unstoppable threat of the Bank. Once he is alerted to you, or at Alarm, he walks after you, always a few steps behind, and his awareness does not fade while he chases. He has a long follow range, keeps your last known position, and turns slowly, so getting behind his shield takes work. Only armour-piercing rounds go through it. A shield bash with a wind up can be dodged. Long planted strides with the shield swaying, and each step is a plate clank you hear through walls. He falls like a wall.

**The Auditor.** Black Treasury boss. Reads what you stole and scales to it. A stately walk, ability wind ups with clear tells, and a reaction at each phase change.

Squads scale with players nearby, as trial spawners do, and come from barracks doors you can spot while casing. A squad has two Turnkeys, one more for each extra player, up to nine, scaled by `enemyScale`. If the alarm was raised by a player at wanted level 2 or more, it has one more on top.

**Shift changes.** At in-game dawn (time 0) and dusk (time 13000), half the guard posts in a vault stand empty for 30 seconds. The guards take 10 seconds to walk off, stay away for 10 and take 10 to walk back. They go to the nearest barracks at least 8 blocks away, or to a stop on the Turnkeys' round if there is none, or for a stroll if there is nowhere else, and stand looking about until it is time to go back. The posts are split in half once a run. The smaller half goes first when the number is odd, and the next change empties the other half. The Auditor never leaves his post. A Bailiff with nobody to chase stops to turn, then walks. Guards never get into a minecart or a boat, so one standing in the way cannot carry them off, and they walk straight over rails. A Turnkey goes back to where he left his round, and everyone else to their post.

A guard who is alerted, searching, chasing someone, ringing a bell or has a noise to check skips the change. One who is interrupted while away deals with it, then walks back. Nothing changes at Alarm or above, and guards already away head back when the alarm goes up. A vault with nobody within 32 blocks at dawn or dusk itself has no shift change, however soon someone turns up, and neither does one no player has been inside this run, because it has no guards yet. A door a guard is walking through does not count as one left open, but one he only stands beside does. Sleeping through the night starts the dawn change on waking.

Animations are vanilla keyframes, `Animation` definitions played from `AnimationState` as the warden's are, with no GeckoLib. The server sends state changes through entity status or tracked data, and sounds and particles are keyed to the animation. Each member also idles in character: checking keys, writing in a ledger, grounding a shield. Each has clips for being knocked out, sleeping and being carried over a shoulder, and a death clip that ends lying down, since the body stays.

### Heist kit

A master locksmith sells the honest starter kit: a stethoscope and Waystation maps. A Fence sells the rest, so the villagers and the heist feed each other.

**Survey map.** Points to the nearest vault of one structure type, or the nearest village with a hideout.

**Stethoscope.** A short click tells you if you are nearer the sweet spot. Skill still decides it.

**Rope cutters.** Cut a bell pull so that bell stays silent for the run.

**Thermal drill.** The loud route. Mount it on a door, then defend it for three minutes, or less if whoever placed it has Drill Hand. Always sets off the alarm. Refuses netherite.

**Heist gear.** The Fence sells the rest of the kit by level. Level 1: a heist mask, a crowbar and noisemakers. Level 2: a wax tablet. Level 3: breaching charges, caltrops and a wire kit. With `fenceEnabled` off the master locksmith sells all of it.

- **Noisemaker.** Thrown, it rings for three seconds where it lands. Every guard within 16 blocks walks over to check it, then goes back to its post. It works at any heat and adds none.
- **Heist mask.** Dyeable, crafted from leather. Worn, it hides your name tag from everyone but your crew.
- **Crowbar.** A heavy weapon that pries open anything in `crowbar_pries/*`: it opens a sewer grate that can open, such as a trapdoor, and breaks a supply crate or any other grate as a player would.
- **Glass cutter.** Held against a glass block or pane for 2 seconds, it takes the glass out whole and gives it to the player. Letting go or looking away starts the cut again. It works on any block in `c:glass_blocks` or `c:glass_panes`, and never on reinforced shell, doors or hatches. No guard and no sculk hears it, and it adds no heat. Being inside through the hole it leaves is still trespassing. It lasts 32 cuts. It is crafted for now, and the Fence does not sell it yet. See [ADR 0116](../adr/0116-the-server-times-a-glass-cut.md).
- **Grappling hook.** Used while looking at a block edge up to 24 blocks away, it pulls the player on top of it in under a second. The edge needs two clear blocks above it, and any block will do, a vault's walls and roof included. A ring round the crosshair shows an edge in reach. With no edge in reach it only clanks, and spends no use and no cooldown. Sneaking lets go, and the fall after a pull never hurts. A loot bag slows the pull by the same share as it slows walking, and a player who is carrying a body, netted or choked cannot fire it. If that happens during a pull, the pull stops. It has a 2 second cooldown and 64 uses, and a pull that something blocks gives both back. It is crafted for now, and the Fence does not sell it yet. See [ADR 0117](../adr/0117-the-grappling-hook-rides-on-the-shared-grapple.md).
- **Breaching charge.** Placed on a wall in `weak_walls`, it blows an opening and raises heat straight to Alarm. It refuses any other wall.
- **Caltrops.** Thrown, they lie on the ground and slow any mob or player who walks over them.
- **Ammo.** Each kind of round changes the shot it is fired in, on every gun it fits. The damage, the guns and the recipe of each are in the [PRD](../prd.md). See [ADR 0125](../adr/0125-ammo-is-data-and-the-breaching-shell-acts-on-the-block-it-hits.md).
	- **Rubber rounds.** They knock a guard out for two minutes instead of killing him, and never take a player below 1 health.
	- **Breaching shell.** Fired at a wooden or iron door from within 4 blocks, it breaks a lock fitted to it and swings the door open, if the door has room to swing. A lock built into the door is undone and stays. It does nothing to a door the shooter could not break, such as one in another mod's land claim. A sealed vault door shrugs it off.
- **Gun oil.** Hold use with the oil in the main hand and a gun in the other for 3 seconds to clear all the gun's wear, so it cannot jam until it is dirty again. A bottle cleans 16 times. Anything in `c:tools/gun_cleaning` does the same.
- **Weapon mods.** Drop a mod on a gun in the inventory to fit it. It shows on the gun, and a mod already in that slot is handed back. A gun alone in the Gunsmith's Bench lists its mods, and picking one takes it off with its wear. Every mod, the guns it fits and what it changes is in the [PRD](../prd.md). Some are made at the bench. The Fence will sell the rest, but does not yet. See [ADR 0120](../adr/0120-a-fitted-mod-is-a-part-placed-by-data.md).
	- **Laser sight.** A guard who sees the beam is alerted to whoever holds the gun. The beam is off while the holder sprints.
	- **Flashlight.** The gun's interact key switches it on and off when there is nothing to use. It blinds a guard within 8 blocks for a second at a time.
	- **Folding stock and short barrel.** Holding the gun is no tell for a disguised player until it is fired or aimed. After that it counts until it is put away. The mods that do this are in `heistcraft:conceals_gun`.
	- **Suppressors.** A suppressor lasts 150 shots and a heavy one 300. Then it turns into a worn suppressor, which does nothing. Rebuild it at the bench with 2 iron ingots. A heavy one comes back as an ordinary suppressor.
- **Counting order uniform.** The Con disguise, worn in the chest slot. It is not sold: a Turnkey or a Clerk sometimes drops one.
- **Wax tablet.** Held in the other hand while you pick a pocket, it keeps you from taking anything, and the guard can still be robbed later. The hold is three seconds instead of two, and picking the tablet up or putting it away part way ends it. Taking an impression of his key comes with prep jobs.
- **Wire kit.** An item only for now. The system that uses it comes with the Engineer.
- **Chest rig, saddlebags.** Not built yet. Nightborn has a bundle-style store and Horses Unbridled plans horse saddlebags, so these wait until that code is shared.

The tags under `heistcraft:` that these read ship empty until the side entries they belong to are built. A data pack can fill them sooner.

**Blueprint.** Crafted from a map, a feather and an ink sac, or bought from a level 1 Fence for 2 emeralds. It binds to the first vault whose ward its holder enters while holding it. Facing a room's middle from within 12 blocks for 2 seconds cases it: the room goes on the map with its doors and box locks and their metals (a trapdoor only when it carries a lock), its boxes, guard posts, bell pulls and tripwires. Using it opens the map, drawn in light blue lines on blue paper, one floor at a time. With a Blueprint in the other hand, watching a guard through a spyglass for a second marks him: he is outlined through walls for the whole crew for `markSeconds`, and his route goes on that Blueprint's map. When the vault re-arms the Blueprint is out of date until it is used again, which clears it. See [ADR 0090](../adr/0090-a-blueprint-carries-its-own-plan.md).

**Plan Board.** Crafted from paper, sticks and a map. Using a Blueprint with at least one cased room on it pins the Blueprint and opens the plan screen, and starts a crew for a player who has none. Using the board again opens the screen, and sneaking and using it with both hands empty takes the Blueprint back. The board belongs to the crew that pinned the Blueprint. The leader picks the approach, the way in, the way out, a role for each member and the gear to bring, then commits. Everyone else in the crew can read the plan but not change it. The main door is always offered, and a side way once the room it opens into is cased. A plan cannot be committed while a crew member is at the vault, or for a retired vault, and a Con plan cannot be committed once a member's cover is blown there. A new plan gives up the plan bonus on what the crew has already taken, and the screen warns the leader first.

**Heist clock.** Each player has a clock for the run. It starts for them and their whole crew when one of them first opens or breaks a lock, opens a vault door, case or box, mounts a drill or gets one through a door, or attacks a Counting Order member. Looking around, casing and letting yourself out through the vault door do not start it. It counts game time, keeps going when they leave and come back, pauses while they are disconnected, and stops at their getaway, the first visit they leave alive once they have taken the top prize. An alarm or a blown cover only counts while it runs. The first clock to start in a run also sets the day the structure re-arms. See [ADR 0108](../adr/0108-the-heist-clock-judges-the-run.md).

**Heist result.** The run keeps what each player did since the structure last armed: the boxes and prize they took, the uniques they found, the stolen emeralds they took, their downs and deaths, whether they wore a uniform in disguise, whether their cover was blown, and whether they were loud. Loud means heat was at Alarm or above while they were inside, or they fired an unsuppressed gun there. A visit before the clock starts does not count toward the approach, but its downs and deaths do count. For a player with no crewmate in the ward, a totem of undying used there counts as a down.

A getaway turns that into one result for that player:

| Result | When |
|---|---|
| Got Away | Any getaway |
| Cleaned Out | The player took all the loot |
| Not A Scratch | Nobody in the crew was downed or killed |
| The Perfect Job | Both of the above |

The lowest row that fits is the result. All the loot is every ordinary deposit box and the prize chest, over all of the player's visits. The bonus box, footlockers, the crew box, safes and pickpocketed items do not count. The crew is the player's crew now and anyone they were crewed with in the ward this run. Someone who was inside for less than a minute counts too, though they earn no share. Being seen, raising the alarm and killing guards never lower a result. The approach is Loud if the player was loud, otherwise Con if they wore a uniform, otherwise Ghost.

The result also holds the clock time, the uniques, the emeralds taken and each bonus with its amount. `VaultEvents.GOT_AWAY` fires with it once on the server, and it is sent to that player only. A bonus is added through `VaultEvents.BONUSES`. It is a percentage of the emeralds the player took, getaway payout included and other bonuses left out. Each is rounded to the nearest emerald and paid as stolen emeralds with the payout. The emerald count then starts again at zero, so a second getaway in the same run never pays for the same emeralds twice. See [ADR 0110](../adr/0110-a-getaway-makes-one-result.md).

**Logging out.** A player who logs out inside keeps their place for `disconnectHoldMinutes`. If that runs out, or the structure re-arms first, their visit is over with no getaway. They come back just outside the main door with everything they carried.

**Plan bonus.** Each crew member's plan is judged at their own getaway. They earn `planBonus` percent of the emeralds they took since the plan was committed, as one of the bonuses above. The plan was followed when every current crew member has been in, everyone who has been in came by the planned way and, for Ghost, heat never reached Alarm while a crew member's heist clock ran, or, for Con, no member's cover was blown while it ran. Loud asks only for the way in. A member has been in once they walk on indoors past a way in, reach the vault room or take loot. Waiting outside does not count. If someone has not been in yet, the player leaving gets no bonus and is told who. Only the visit in which the clock started, and those after it, count. Visits before that are scouting. A player who left the crew part way is still judged on the way they came in. A player came in by the last way they passed before reaching the vault room or taking loot, so looking in at the door first does no harm. The way out is there to agree on and is not judged. See [ADR 0101](../adr/0101-a-plan-is-judged-from-visits.md).

A pick is quiet and takes skill. A drill is loud and takes a strong team. A player with no good pick is never locked out, just pushed to a louder way in.

### Picks

Difficulty comes from the lock, the tools, and the Soft Touch skill. The tiers and penalties are in PRD section 5.2. These numbers are tuned against a simulated player, `SimulatedPicker`, and a playtest has the last word. A full strain bar breaks the pick, and the bar shrinks with the durability the pick has left.

| Lock | Sweet spot | Hint reach | Ticks to break | Locksmith sweet spot | Locksmith ticks to break |
|---|---|---|---|---|---|
| Gold | 21 | 40 | 24 | 25 | 32 |
| Copper | 13 | 28 | 18 | 15 | 24 |
| Iron | 7 | 7 | 15 | 9 | 20 |
| Diamond | 5 | 6 | 14 | 7 | 19 |

A Locksmith's sweet spot is the odd width nearest to 20% wider, and always at least one step wider, so a pick one tier under a lock still gains. A pick far under a lock has no sweet spot, and a Locksmith does not change that.

A simulated player over the puzzle maths must hit these before a playtest confirms them. It sweeps in strides of one and a half times the hint window, lets go 4 to 8 ticks after the lock stops, and reads the hint with a 30 percent error.

| Lock | Pick | Typical result |
|---|---|---|
| Gold | Lockpick | Opens within one pick, usually with wear left |
| Iron | Lockpick | About one pick in three |
| Diamond | Lockpick | Under one try in twenty, and the pick snaps |
| Iron | Steel Pick | Usually opens within one pick |
| Diamond | Steel Pick | About one pick in three |
| Diamond | Master Pick | Usually opens within one pick, with real risk |

A survey map searches the structure grid over several ticks, with its layout checks on worker threads and a small time budget each tick, so it never stalls the server. The map is spent only when the chart is handed over. The drill keeps its seconds, and the share of the time it needs, in its block entity, so breaking it off loses the progress, and it is used up when it breaks through. A guard is any player in survival or adventure within 8 blocks, or 12 for a Muscle in their planned vault wearing three pieces of iron armour or better, and every guard present at the end earns Loud And Proud.

A run, for Bank Job, lasts from entering a structure until leaving it or until it re-arms. Levels looted are kept per player in a saved ledger beside the sites. Swim For It and The Floor Is Lava are checked when a player leaves after the failsafe has begun. A death inside ends the visit on the spot, so it is never taken for an escape.

### Rewards

Each player gets their own share once per run, so friends never fight over a box. The bigger the crew, the smaller each share: `crewShareScale` sets it, and a crew of four takes twice what one player takes. Leaving the crew mid run does not raise your share. A structure that re-arms starts a new run, and every player can rob it again (PRD SHARE-7).

**Gold.** Iron, gold, emeralds, lock sets.

**Copper.** The above, with tridents and rarer trades.

**Iron.** Diamonds, enchanted books, trim templates.

**Diamond.** Netherite scrap, top books, a Seal.

**Uniques.** Each vault has items found only in its own prize chest. A prize always pays the vault's ordinary prize in full, and can hold one unique on top.

| Vault | Chance | Uniques |
|---|---|---|
| Waystation | 20% | Toll Keeper's Cap (common) |
| Customs House | 20% | Harbour Master's Coat (common) |
| Mint | 20% | Gilding Kit (rare) |
| Bank | 25% | Banker's Waistcoat (common) |
| Deep Reserve | 30% | Reserve Mask (common) |
| Black Treasury | 50% | Skeleton Key (common), Whisper Pick (uncommon), Vault Crown (rare) |

A common unique has 60 shares of the finds, an uncommon one 30 and a rare one 10. A unique that is not in the game yet, or that a setting rules out, gives its share to the vault's others. Until the rest of the eighteen are built, a vault with one unique always gives that one.

Each prize a player takes with no unique adds 5 points to their chance in that kind of vault. Finding one sets it back to the start. The extra chance is saved with the player and kept through death.

- The Toll Keeper's Cap has the armour of a leather cap. The Harbour Master's Coat and the Banker's Waistcoat have the armour of a leather tunic. All three can be dyed.
- The Reserve Mask works as a heist mask, and cannot be dyed.
- The Gilding Kit plates any gun in gold. Drop it on a gun to fit it, and take it off in the Gunsmith's Bench. It changes no stat and takes no mod slot.
- The Whisper Pick makes no sound. The Vault Crown is a wearable trophy. The Skeleton Key has one use and opens one sealed vault door below netherite.

See [ADR 0112](../adr/0112-uniques-belong-to-the-vault-and-the-prize-to-the-player.md).

Quiet runs pay more. Take the top prize with heat under Stirring, on a run where heat has not reached Alarm since your heist clock started, and a bonus box opens. It pays the vault's bonus pool on top of its usual loot. A loud run gets the same pool from the first footlocker a player opens at Alarm, so each player gets it once a run either way. Any top prize can roll a rare Deed, which lets you keep that vault.

### Reward art and sound

The pictures and sounds for the reward moments (PRD REWARD-3, REWARD-4, REWARD-6, UNIQUE-4 to UNIQUE-6) are one set. The prize chest, its rings and its clips are described in [Heist Props](heist-props.md).

**Banner.** The pictures are in `textures/gui/reward/`. Each is a strip of square frames, one above the other, shown at 10 frames a second. Their middles all go on one point.

| Strip | Frame | Frames | What it shows |
|---|---|---|---|
| `emblem_ghost`, `emblem_con`, `emblem_loud` | 48 | 16 | The emblem draws itself in: out of smoke, under a wax stamp, or struck in sparks |
| `emblem_*_gold` | 48 | 12 | The same emblem fills with gold. The last frame is held |
| `ring` | 64 | 16 | A bright ring closes round the emblem. The last frame is held |
| `sparks` | 64 | 20, loops | Gold sparks fall from the emblem |

The result's name goes on the `reward/banner` sprite, 22 high, which stretches to fit it and overlaps the lower edge of the emblem. The banner is then 78 pixels high at most, inside the top third of the smallest screen the game scales to, 240 high.

**Tunes.** There is one for each approach and result, `reward.<approach>.<result>`. All twelve are at -16 LUFS, measured with the EBU R128 meter in ffmpeg. Every tune reaches its first held chord at 2 seconds. In The Perfect Job the full ending chord comes at 4.5 seconds. Start each part of the banner at these times. The emblem is then whole on the held chord, Loud's three flashes fall on the drum hits at 0.5, 1 and 1.5 seconds, and Con's stamp presses down on the beat at 1.5:

| Part | Got Away | Cleaned Out | Not A Scratch | The Perfect Job |
|---|---|---|---|---|
| Emblem | 0.4 | 0.4 | 0.4 | 0.4 |
| Gold fill | | 2.1 | | 2.3 |
| Ring | | | 2.1 | 3.4 |
| Sparks | | | | 4.5 |
| End | 3 | 4 | 4 | 6 |

A unique found in the run adds one second (REWARD-3). The tune does not get longer: its last chord has faded by then, and the banner holds its last frames for that second with the unique's picture beside the emblem.

**Other moments.**

| Moment | Picture | Sound |
|---|---|---|
| The vault door opens | `particle/vault_dust_0` to `vault_dust_7`, a puff that fades | `block.vault_door.boom`, 2 seconds |
| A prize waits in its chest | The rings | `block.prize_chest.hum`, a 4 second loop, or `block.prize_chest.chime`, a 3 second loop of two turns |
| The prize chest opens | The opening clips | `block.prize_chest.open` or `block.prize_chest.open_unique`, as long as their clips |
| The loot screen | `reward/loot_frame` round each item, with `loot_rays` or `loot_rays_unique` turning behind it | |
| The total counts up | `coin`, 6 frames of a turning coin, on the `reward/tally` sprite | `reward.coin_count`, 2 seconds, then `reward.coin_total` |
| The first find of a unique | `reward/notice` unrolls between two `reward/notice_roll` ends. It is up for 5 seconds and rolls back up in the last one, after the sound ends | `reward.first_find`, 4 seconds |

The sizes, in pixels: `coin` 16 a frame, `loot_frame` 64 by 64, `loot_rays` and `loot_rays_unique` 96 by 96, `notice` 48 by 34, `notice_roll` 10 by 40, `tally` 48 by 24, `vault_dust` 8 by 8 and `banner` 22 high. `banner`, `loot_frame`, `notice` and `tally` stretch without bending their corners.

### Skills

Robbing teaches the robber. Each player is paid skill experience as they get away: 200 for a Waystation, 300 for a Customs House, 400 for the Mint, 600 for the Bank, 700 for a Deep Reserve and 900 for a Black Treasury. A player who opened a deposit box, even without taking anything, and then died or left without the top prize gets a quarter. Guards' footlockers and crew boxes do not count. If they come back in the same run and succeed, they are paid the rest.

The first skill point costs 200 experience and each one after costs 1% more. Points are spent on three trees of ten skills, Ghost, Con and Loud, and each tree takes 30 points to fill. One Waystation pays the first point, about 14 average heists fill one tree, and about 56 fill all three.

The passive skills of all three trees work. Using a power says it is not ready.

| Ghost skill | What it does at each rank |
|---|---|
| Light Feet | Sprinting on a loud floor in a vault adds 25%, 50% then 75% less heat. Falls hurt from 1, 2 then 3 blocks further, anywhere |
| Low Profile | A guard sees the player sneaking from 7, 6 then 5 blocks instead of 8. A shorter range from anything else still counts |
| Soft Touch | Strain on a pick builds 10%, 20% then 30% slower. With the picking game off, picking takes that much less time |
| Quick Crouch | Sneaking moves at 45% then 60% of walking speed instead of 30%. Swift Sneak adds to it, up to walking speed |
| Dead Weight | A body is carried at 80% of walking speed instead of 60%. At the second rank it is full walking speed, and a guard dropped with a cosh or a fibre wire while the player sneaks falls straight into their arms with no sound |
| Long Night | A creature the player knocks out or puts to sleep, by hand, dart or gas, stays down 50% longer. Ghost powers come back 20% sooner |

Only a Turnkey, a Clerk or a Bellringer who is not in a bounty party can be caught.

| Con skill | What it does at each rank |
|---|---|
| Straight Face | Every tell fills a guard's awareness 15%, 30% then 45% slower |
| Easy Stride | Sprinting in disguise is a tell of 5 a second instead of 10. At the second rank it is no tell. It still makes noise |
| Light Fingers | Picking a pocket takes 1.6, 1.2 then 0.8 seconds instead of 2, and holding a wax tablet to one 2.5, 2 then 1.5 seconds instead of 3. At the third rank any Turnkey has a staff key to take, unless someone already took it |
| Belongs Here | Standing in a staff only area in disguise is a tell of 4 a second instead of 8. At the second rank it is no tell |
| Nothing To See | The first time the player's cover is blown in a run, heat rises to Stirring instead of Alarm, unless it is higher already. Every later time in that run raises the alarm. Con powers come back 20% sooner |

| Loud skill | What it does at each rank |
|---|---|
| Grit | The player takes 10%, 20% then 30% less damage from anything Resistance helps against |
| Fast Hands | Reloads take 10%, 20% then 30% less time, and recoil is cut by the same |
| Heavy Lifter | Loot bags slow the player by 5% and 15% instead of 10% and 25%, then by nothing and 10%. At the second rank they can sprint with any weight |
| Drill Hand | A thermal drill the player places takes 10%, 20% then 30% less time |
| First Through The Door | For 5 seconds after the player forces a locked door or blows open a weak wall, their guns do 25% more damage, and aiming and firing out of a sprint take half as long. A lockpick, a drill, a Skeleton Key, an explosive and a breaching shell all count. The door's own key, a Sovereign Key and breaking the door by hand do not |
| Last One Standing | Once a run, a blow that would down or kill the player leaves them on 4 health, and nothing hurts them for 2 seconds. It comes before a totem of undying and does not count as going down. The void, `/kill` and other players still kill. Loud powers come back 20% sooner |

A skill that changes damage works only inside a vault's ward, or while a bounty party hunts the player, and never changes damage between players. First Through The Door and Last One Standing work only inside a ward. Fast Hands works anywhere, but only on HeistCraft's guns.

Cuts to the same number multiply together and never take away more than 80%, so Soft Touch and a Locksmith's steady hand cannot make a pick unbreakable. Something that sets a number to nothing, like soft boots or the second rank of Easy Stride, is not held to that. [ADR 0121](../adr/0121-passive-skills-are-read-where-their-rule-lives.md) records how the skills reach the rules they change.

K opens the skill screen, a blueprint pinned to a workbench. It has a band for each tree, and a chalk line to each skill from the ones it needs, faint until the skill is learned. Hovering a skill shows what it does, with the numbers for the rank the player has and the next one. Those numbers are the `values` of each rank in the skill's data file, and the text for each is `skill_value.heistcraft.<name>` in the language files. A skill's effect must read the same values, so the screen can never say something else.

The five power keys are R, G, V, B and N. A new power goes in the first empty slot from the second on, then in the first. The player drags powers on, off and between slots. The bar shows only once a power is learned. It sits right of the hotbar. While the ammo count is there, or the wanted bells of a left-handed player, it sits just above them. In a window too narrow for that it is a column at the right edge. While a gun that is not full is in hand, a key shared with reload only reloads.

The screen, the bar and the keys are the shared library's. HeistCraft gives them their look and place in `SkillBlueprint`. With another mod that has skills on the same library, one key opens one screen with a tab for each mod, and full stop turns the bar's page.

The trees are data in `data/heistcraft/gb_skills`. The full tables are in PRD section 5.12, and [ADR 0111](../adr/0111-skills-are-paid-by-the-run.md) records how the pay works.

### The Fence

Vault tiers set the pace of raiding: each tier takes about two raids of the tier below, and prices come from measured payouts per vault. The levels are in PRD section 5.3.

A hideout is a jigsaw piece added to the vanilla village house pools when the server starts, one house per village style, carrying its own stairs and room. A village places at most one, and only when `vaultsEnabled` and `fenceEnabled` are on and it rolls `hideoutChance`. A pool slot normally requires a house to fit inside its street's box, so a hideout is checked only on the rows above its jigsaw, because it reaches eight rows below.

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

Reinforced Shell only ever comes from world generation. It has no item, no recipe and no drop, so players cannot build unbreakable bases with it. That keeps HeistCraft out of the protection mod space the PRD rules out. Vanilla's own vault block has hardness 50, so we go further here on purpose.

## Building the structures

Every structure, variant and biome is built to one bar: each place reads as real, distinct and lived in, and has one room a player will remember.

| Rule | How it applies |
|---|---|
| Depth over flat walls | Set panels back or forward by one block, and use pillars, beams and recesses |
| Three part palette | One main block, one accent and one detail block per room, from the structure's palette |
| Layered detail | Trapdoors, buttons, fence posts, slabs, stairs and item frames are furniture parts, not loose decoration |
| Layered light | A main source with lower, warmer ones, and dark corners for sneaking |
| Proportion | Ceilings of at least three blocks, with big rooms broken up by pillars |
| Floors tell a story | Wear paths, patterned tiles at the entrance, rugs that define a space |
| Slight asymmetry | A chair pushed back, one crate out of line |
| Story in objects | Ledgers open, a meal half eaten, a coat by the door |
| Weathering | Age comes from processors and placed details, and fits each place's history |

Doors in templates are this mod's own: a clean two or four wide double door with a real frame, with a seed block if a multi-block door needs one.

Each place holds one to three lore books in the voice of the Order's staff, which link the places and may hint at routes or weak points.

Custom decorative blocks fill in where vanilla parts cannot reach the bar: ledger stacks, coin trays, a teller's grille, a key rack, a duty board, filing drawers, a crucible and mould set, a brass scale, sealed archive boxes, tagged crates, wall shelves with brackets, chains of office and wall sconces. They are modelled in Blockbench with no GeckoLib, reused across places, and given a sensible hitbox and sounds.

### The structure audit

A template check runs in the unit suite, and a person finishes the job.

**Template check.** Runs over all shipped templates in CI, and a failure names the template, position and rule. It works out where a player can stand, with two blocks of headroom, a real step height and a one block jump, and walks that from every entrance.

- **Reach.** Every room, door, ladder, stair, box, sealed door, shutter, bell pull, lamp, marker and guard post can be reached, by a mob's size for a fixture a mob uses.
- **Stairs.** One rise per run, with headroom, leading somewhere.
- **Doors.** A door joins two spaces, a pair has no cell between its leaves, and none opens into a wall.
- **Barriers.** With shutters and cages shut, what they guard cannot be reached by the route they guard. A fence, wall or bar stands on something and sits on a drop, a pen, a window or a counter.
- **Ways in.** No walk from outside reaches a deposit box or locker without passing within sight of a way in marker, so the plan always knows which way a player came. Every side way can be reached from outside, or from the roof for a hatch, before passing another way.
- **Floating.** Nothing floats, and a block out from a wall has support.
- **Enclosure.** A hidden shell block never shows above ground without a building around it.

An exception is an explicit tag in the structure data with a reason, never a silent skip.

The walk moves a box of the body's real size against real collision shapes, in quarter blocks. A player is 0.6 wide and 1.8 tall, and a mob uses its own size. A body climbs a step of 0.6 blocks without a jump, and a jump adds up to one block, or 1.25 when testing a barrier. It falls at most three blocks, and only a player climbs ladders. Multi-piece structures join by their jigsaws before they are walked. A door that can only be reached by jumping is a fault of its own, even if a route exists.

The way out HEIST-19 keeps is the one route allowed round a shut barrier. The walk does not count a route through the ground kept clear around a `way_out` or `entrance` marker, or a route that leaves the structure's pieces.

Any fault fails the build. A spot where a rule is wrong is excused with `exempt` in the structure generator, and an exemption that no longer excuses anything fails the build too, as `tools/structures/README.md` explains.

**Walkthrough.** A real client, on foot, with no teleports inside a site. Enter by every way in, visit every room, leave by every way out, and photograph each room. The report lists each room with a pass or fail.

## Deposit boxes

A deposit box has no inventory of its own. It keeps one list of items for each player, in its block entity, so hoppers, minecarts and droppers find nothing to reach. Opening a box shows a normal container screen over that player's list. Slots only give items out.

**When a box rolls.** A box rolls the first time a player opens it, and the list is saved, so it shows the same items on every open and survives a restart. Looking is free. Heat, the share, and the top prize alarm all happen when the first item leaves the box.

**When the prize rolls.** The prize is rolled apart from the rest of the prize chest. It rolls for the player who opens the lock, at that moment, and for each other player when they first come within 16 blocks of the unlocked chest. The roll is saved in the chest. It joins the player's share when they first open the chest, so a crewmate still has to earn that share.

**Which table a box rolls.** Each box rolls `heistcraft:chests/vault_<metal>`. The table sets how many times it rolls, unless the vault's type gives its own `box_rolls`, as the Deep Reserve does with 8 to 11. In a structure with one metal, that is the metal. In the Bank, a box takes the metal of the sealed door on its own level: the door with the smallest height difference, and then the nearest across the floor. If no door has been adopted yet, it falls back to the structure's softest metal, so it never overpays. The top box also holds the player's prize: a roll of `heistcraft:gameplay/vault_prize/<vault>`, and perhaps a unique from the `uniques` in the vault's type. The bonus box also rolls the vault's bonus pool, `heistcraft:gameplay/vault_bonus/<vault>`, and so does the first footlocker a player opens at Alarm. The run remembers who has had it, so nobody gets it twice before the re-arm. A box's roll mixes in the site, the run, the box and the player, so each player and each run gets a fresh roll.

**What the tables can see.** A box passes its position, the opening player, and their luck, as a chest does, and also the player's crew share as `heistcraft:crew_share`. `vaultLootScale` lives in this mod's `heistcraft:vault_rolls` number provider, so it changes the rolls of this mod's pools and leaves pools other mods add alone. It never goes below one roll. The crew share acts on the same provider, after that scale, and a fractional roll becomes the chance of one more, so a small share can skip a pool. The `heistcraft:crew_share` number provider scales any number the same way, and the getaway tables use it. A vault's `box_rolls` reach the box tables through the `heistcraft:box_rolls` provider, which falls back to the number written in the table. Seals and Deeds are table entries too, behind the `heistcraft:seal_due` and `heistcraft:deed_roll` conditions, so a data pack can move them.

**Box locks.** The prize chest and the bonus box always take the vault's own hardest metal. About a third of ordinary boxes take one of its metals. Netherite drops to diamond, so a box can always be picked.

**The getaway.** Leaving alive with the top prize taken rolls `heistcraft:gameplay/vault_getaway/<vault>` once. Each vault has its own table, with its stolen emeralds and how many extra rolls it gives. The extra rolls all come from `heistcraft:gameplay/vault_getaway_extra`. The `heistcraft:getaway_rolls` provider adds one more roll for The Perfect Job, before the crew share is taken. A player who dies with the prize is still owed the payout, and gets it at the end of the first later visit they leave alive. A re-arm ends that chance.

**What a run pays.** A test robs every vault 20,000 times for a lone player and holds the average emeralds and total value to within 5% of the PRD table, so changing a loot table means checking the whole vault. Emeralds are always stolen ones and never blocks, and what the guards drop is marked stolen too.

**Footlockers.** Each barracks holds two Barracks Footlockers, a deposit box kind of its own. One stays shut until the site reaches Alarm, then rolls `heistcraft:gameplay/vault_locker` for each player, cut by crew size like any other box: modest coin, arrows, food and the odd uniform. A crewmate must spend a minute inside before one opens, as with a deposit box. Taking from one counts as a box taken. Shutters close some barracks at Alarm, so those keep their footlockers in the hall outside the door, where the way out stays open. Footlockers are their own fixture, so they never count toward a vault's deposit boxes.

**Crew boxes.** Every vault holds one crew box, a kind and a fixture of its own. It stands between two keyholes, 6 blocks apart and one block higher. Two different players must turn them within 20 ticks of each other, or a turned keyhole springs back. One player can pick either keyhole instead, as a diamond lock that takes two picks in a row. The first opening rolls `heistcraft:gameplay/vault_crew` at full share for the players who opened the lock and their crews, if they are in the ward. Anyone else finds nothing in it. With locks or lockpicking off, the box is simply open. A crew box in a data pack's room needs its two keyholes at those spots, and the structure audit checks that each can be reached.

**When a vault re-arms.** Every deposit box, footlocker and crew box is emptied and rolls its lock again, and the keyholes turn back. What a player left behind in a box they had started on goes to their rescue box. See [ADR 0105](../adr/0105-shares-and-re-arms-belong-to-the-run.md).

## Loot bags

A loot bag holds up to 100 weight. Weights are a data pack registry, `heistcraft:loot_weight`, where each file lists `items`, an id or a tag, and a `weight` from 1 to 100. The heaviest listing wins. An item with no listing weighs 64 divided by its stack size, from 1 to 8. Items in the tag `heistcraft:top_prizes` weigh 25, and so will museum relics, whose tag `heistcraft:relics` is empty until they exist. The tag `heistcraft:uniques` lists the uniques a heist result names, and each weighs 1.

Anything that weighs 10 or more is heavy. In a vault that is still active, clicking it in a box or walking over it puts it straight into a carried bag with room, and it stays where it is without one. Emptying a bag there keeps heavy loot in. Outside a vault nothing is restricted, so a gold farm is not affected. While you carry a loot bag, heavy items show their weight.

A bag over 50 weight slows you by 10%. Over 80 it slows you by 25% and stops you sprinting. The Heavy Lifter skill eases both. Bags add up. Use throws the bag up to 8 blocks: a crewmate catches it by touching it, it falls off walls, and it lies on the ground for 5 minutes. A harpoon gun reels it in. Stolen emeralds in a bag still count as stolen. See [ADR 0106](../adr/0106-heavy-loot-is-a-rule-of-the-vault.md).

**Too much loot.** A screen holds 54 stacks. If a table returns more, the rest wait, and move into the screen as slots free up. Nothing is capped or dropped.

**Retiring.** A box a player has taken from may still hold items. Those move to a rescue box for that player. Boxes nobody has taken from are lost, as the Deed warns. The walk over a retired structure does one chunk a tick, loads chunks with a ticket rather than blocking the server, and carries on after a restart.

## Generation

Each structure is a normal data pack: `worldgen/structure`, `structure_set`, `template_pool`, `processor_list` and `tags/worldgen/biome/has_structure` under `data/heistcraft`, with templates in `structure/vault`. A data pack can change or replace any of it. Each vault's own facts, its lock metals, survey prices, Seals, skill experience, failsafe and advancements, are one file in `heistcraft/vault_type`, so a new vault is data only. See ADR 0086. Biome groups are separate structures in one set, as villages are, so the Waystation has plains, taiga and meadow builds. `#heistcraft:waystation` and the like name the whole set for `/locate`. Each pool holds two variants.

**Rolled interiors.** Some pieces are room sockets: a pool at `vault_rooms/<vault>/<socket>` whose rooms share one doorway, one size and the same outside face. The structure is first assembled as usual, then each socket's room is rolled from a seed made of the world seed, the site and its run count, so one run always builds the same blocks and a re-arm builds a new layout. Each socket group holds the vault room in exactly one place, which also sets the way its door faces. Boxes are kept within two of the vault type's `deposit_boxes`, never fewer than two, and six in ten guard posts are filled, rounded up. Each patrol keeps one of its routes. A `heistcraft:rolled_spots` processor turns the spots the roll dropped to air, so the template stays whole for data packs. The top box's prize comes from `heistcraft:gameplay/vault_prize/<vault>`, rolled once a run from the run's seed and the box's place, so every share in a run sees the same prize and each top box in the Bank pays its own.

When a site is due to re-arm, the restore walk first puts the site back as usual. Then it waits until no player is nearby, meaning inside the site or within 32 blocks of it (ROLL-12), and checks again every 30 seconds, even across a restart. Once nobody is nearby, one tick starts the new run, rolls again when `interiorRerollEnabled` is on, rebuilds every socket room, and re-arms the guards, bells and doors, so a site is never left half built and the new run never goes live on the old rooms. If a data pack has removed a room pool, the rooms stay as they are, both when the structure first generates and at a re-arm. Items a known player dropped there go to their rescue box, and any other item, such as one a mob threw, moves to the entrance. Anything stashed in a barrel or chest there moves to the entrance for anyone. Items left at the entrance never despawn. If a rebuilt room's chunk has not loaded its items yet, each item gets the same treatment as soon as it loads. The re-arm sends every guard away, as it always has, and the new posts get their guards when the next crew arrives. A site retired before its re-arm comes round stays retired. Its wards, sealed doors, door locks and room names follow the new layout. See ADR 0095.

A template marks what a site needs with fixtures. A vault room's piece is named `vault_room` or `vault_room_<variant>`, and its bounding box is the ward. A sealed door seed spans clockwise from its facing, so the door still fits when the jigsaw rotates the piece. When any chunk of a site loads, the site's other chunks are loaded a few at a time, so guards are posted before anyone gets there. A chunk is only scanned once the chunks around it are loaded, because a door at its edge reaches into them. A post found after the garrison arrived gets its guard then.

A structure can reach chunks older than it, and those get none of its pieces. If a vault room does, the site retires itself as a Deed would, with no owner and no key, because a ward over ground with no shell would break the seal.

A structure can list `openings`: a piece that must end somewhere open, and what it must find there. The Customs House asks for water under its pier at sea level, and the Mint asks for air at its adit mouth. `VaultStructure` tries up to eight layouts from the structure's own random, so the result is fixed by the seed, and refuses the start if none fits. A start with fewer vault rooms than its `wards` field is refused the same way. A structure can also list a `footing`: the block it must find at a set height. The Customs House uses no terrain adaptation, because a beard would raise the sea bed under its pier, so it stands on its own stone quay and uses a footing to refuse a site with no sea bed near the quay. The Treasury's two bridges run far enough to reach rock on the sides they point at, but nothing forces rock to be there. A structure can also list `shuns`: biomes that must not lie within a reach of its centre. The Treasury shuns the Nether forests, so no huge fungus grows up against its walls. World features never write into a placed vault (ADR 0091).

A structure picks its ground before it places a block. Its `siting` moves it so its entrance meets the ground, plans steps down from its other doors, and refuses a site where a vault room lacks its `cover` of ground, a window faces rock, or the ground is under water or too steep. The Black Treasury's body must stand over open lava, and only its landings touch the shore. A basin piece fills the rock between, out to a noise-shaped edge, with lava at sea level. Nothing changes the ground after placing, so one seed always builds the same blocks. `/locate` skips any structure the settings have turned off, so a search for one returns at once. `avoids` keeps it clear of fortresses, outposts and villages. It cannot name strongholds, because their ring placement is never worked out for the check, so no vault lists them. See ADR 0078.

**Staff rooms.** When a site is adopted, the space of each vault room and barracks is worked out from its template and saved with the site, so nothing is measured again as the game runs. The fill starts at each barracks marker and just inside each sealed door, and stops at full faces, doors, hatches, gates, fences, walls, panes and shutters. A hatch, gate, fence, wall or pane that only touches that one room, such as a trapdoor used as a shelf, is then added to it. A room that leaks out of its piece is left out, and the log names the spot. So a barracks in a data pack needs a ceiling and a way to shut every opening. A re-arm works out the rolled rooms again, and a site saved before this existed is filled in the first time a player comes. See ADR 0114.

Every vault room piece has a one block jacket of ordinary blocks round its shell. The ward is the piece's box less that jacket, so a cave never opens straight onto Reinforced Shell. The Treasury's rooms also carry side skins, a keel and a roof as separate pieces, so a data pack can replace the look without touching the ward.

## Build plan and decisions

### Build order

**Slice 1: Waystation.** Shell, ward, sealed door, heat, one guard and one bell, per-player loot, the world option. If this is not fun, stop and fix it here.

**Slice 2: The Bank.** Full enemy set, multi-tier heat, shaft cage, cistern, heist kit.

**Slice 3: Customs and Mint.** Flood and lava failsafes.

**Slice 4: Reserve and Treasury.** Noise as heat, the Auditor, Seals, uniques.

Models and animation are made in Blockbench, reviewed by render outside the game first. Each slice ends with a real playtest in-game. Renders here are blockouts to show layout, not final builds.

**World options:** vaultsEnabled is on by default, per world, and affects new chunks only. Turning it off later leaves generated vaults in place. Deeds and lava item loss are on by default.

### Decided

**1. Faction.** Illagers, the Counting Order.

**2. Thermal drill.** Yes, the loud route.

**3. Skeleton Key.** Sealed vault doors only. Player locks stay safe.

**4. Loot.** Each player's share once per run. Defences re-arm 7 in-game days after the first heist clock of the run starts, which begins a new run. Nothing done later moves that day.

**5. Keep a vault.** Yes. A rare Deed retires a structure and turns its shell into ordinary blocks. Servers can turn Deeds off.

**6. Lava.** Burns dropped gear by default. A setting sends it to a box at the entrance instead.

**7. Rarity.** Rarer: spreads of 66 to 120 chunks.

**8. Stolen money.** Honest villagers refuse stolen emeralds, and a Fence launders them at a poor rate, so raiding is its own economy.

**9. Picks.** Any pick can try any lock, so the choice stays with the player, but an under-rated pick goes badly.
