# Feature Designs

These are the designs behind [PRD sections 5.11, 5.14 to 5.19, 5.29, 5.31 and 5.35](../prd.md). The images are blockouts. The requirements are in the PRD, and they win if the two disagree.

## Settings and loot

### Everything is a setting

One section per feature: a `/heistcraft` branch, a headed screen group, a tooltip per setting and its lines in the status output. Each setting is declared once, on the shared `config` module.

| Section | Covers |
|---|---|
| advancements | Experience for goals and challenges |
| loot | On or off, weight, locks and picks separately |
| locksmith | Job, shops, key copying and its price |
| builtInLocks | On or off, each door's metal, starting state, vault door time |
| switches | On or off, pulse length, latch, picking |
| alarms | On or off, radius, volume, cooldown, doorbell reach |
| gateLevers | On or off, range |
| camouflage | Hidden lock, picking by hand, tinted blocks |
| hatches | Sizes, splitting, trapdoor locks |
| vaults | On by default. Each structure, rarity, heat, enemies, failsafes, loot, drill, Seals, Deeds |
| fence | On or off, hideout chance, prices, the stolen only rule |
| heists | Crew size, how fast suspicion rises, the bonus for following a plan |
| skills | On or off, how much experience robbing pays |
| guns | On or off, how hard HeistCraft's guns hit, how soon and how often they jam, and what grenades and sticky bombs break in and out of a vault |
| jobs | Whether villages own their chests, how fast a grudge fades |

One thing is deliberately not a setting: nothing makes a vault shell breakable.

### World loot

Added to vanilla chests, on by default, and never replacing what is there.

| Chest | Adds |
|---|---|
| Dungeons, mineshafts | Lockpicks, gold lock |
| Desert, jungle temples | Lockpicks, copper lock |
| Strongholds, outposts | Iron lock, keyring |
| Mansions, bastions | Diamond lock |
| Ancient cities | Diamond lock, lockpicks |

Netherite locks stay out of loot. Fitting a found lock hands you its key. Vault boxes roll normal loot tables, so mods like Artifacts can add to them with no special support.

## Locksmith

### Locksmith villager

A new profession. Any unemployed villager near a Locksmith's Bench takes the job, and new villages can grow a locksmith's shop. On by default, with one world setting to turn it off.

![Cutaway of a small locksmith's shop with a bench and key rack](https://github.com/grabartley/minecraft-heistcraft/blob/images/concept-art/design/locksmith.png?raw=true)

**Locksmith's Bench:** a heavy bench with a vise and a rack of key blanks. Crafted from two iron ingots and a lockpick over three planks.

**Villages:** one small shop per village at most, with a version for each of the five village biomes.

#### Trades

| Level | Sells | Buys |
|---|---|---|
| Novice | Lockpicks, keyring, spare key cutting | Iron nuggets |
| Apprentice | Gold lock and key, copper lock and key | Copper ingots |
| Journeyman | Iron lock and key | Gold ingots |
| Expert | Diamond lock and key, doorbell | Tripwire hooks |
| Master | A stethoscope and Waystation maps, if vaults are on | Diamonds |

**Selling keys:** a key only means something with its lock, so a bought lock comes with its key, using the same rule as crafting. Every purchase gets a fresh id, so two buyers never share a lock.

**Spare keys:** bring your key and an emerald, and get a copy of that same key. The locksmith never sells netherite locks.

## Village chests

### Stealing from a village

The loot chests and barrels in a village's houses belong to the village until they have been emptied. Looking inside costs nothing, and neither does putting back what was picked up. Taking an item, breaking the chest or blowing it up is theft. A chest a player placed is never the village's.

**Getting caught:** villagers who are awake and iron golems notice a thief the way a guard does, with the same markers and wedges. Nobody who saw nothing knows anything, even once the loot is missed. Being caught adds 25 to the village's grudge against that player. Everything taken from one chest is one theft, until a minute passes with nothing taken from it.

**The grudge:** a number from 0 to 200 for each player in each village, taken off the player's reputation with every villager there. Prices rise with it, and at 100 the village's golems attack. It falls by 20 each in-game day, near the village or not, and a village that forgives a player tells them so.

**Masked:** a thief in a heist mask is not recognised, so there is no grudge. The nearest villager rings the bell instead, and the village's golems chase the thief for 60 seconds or until they are 64 blocks away from the village. Leaving the game does not end the chase early. If no golem is within 48 blocks of the bell, one comes, at most once a day.

**What the player sees:** a line above the hotbar when they are caught, when golems turn on them and when they are forgiven, each with its own sound. Angry particles rise over whoever saw.

**Settings:** `villageChestsOwned` turns the rule off for new thefts, and `grudgeFadePerDay` sets how fast a village forgives.

## Keyhole switch and alarm lock

### Keyhole switch

A small wall plate that gives a redstone signal when used with the right key. It finally gives your redstone-only doors, like the portcullis and barred door, a keyed entry.

![A portcullis in a stone wall with a small keyhole plate beside it](https://github.com/grabartley/minecraft-heistcraft/blob/images/concept-art/design/keyhole.png?raw=true)

**Set up.** Craft a plate from any lock and a stone button, so it takes that lock's metal. Place it, then use a key on it. The first key used binds it for good, so your front door key can also run the gate.

**Use.** Right key: a 5 second pulse. Sneak with the key: latch on or off. Wrong key: it rattles.

**Picking.** Same minigame as a door. A success gives one pulse. Netherite cannot be picked.

**Break it.** You get the plate back, still bound to its key.

### Alarm lock

An upgrade to a lock you already own. Nothing new to place, nothing to wire, and burglars cannot spot it from a distance.

**Craft:** any unfitted lock + an Alarm Tumbler. The tumbler is a copper ingot and redstone dust. The lock keeps its id and keys.

**Looks:** one copper-coloured pixel on the side of the fitted lock. Fine up close, invisible from a few blocks away. The item tooltip says Alarmed.

**Trigger:** a snapped pick or giving up part way. A clean pick stays silent, so skill still beats it.

**Effect:** a loud bell heard 32 blocks away, doorbells within 8 blocks ring, and keyhole switches with the same id send a pulse for your own traps or lamps. A 10 second cooldown stops it being spammed. Heard only, like knocking: no chat message and no offline notice.

World settings: alarmsEnabled on, alarmRadius 32. On keyhole switches: keyholesEnabled on.

## Camouflage door and hatches

### Camouflage door

Shut, it is the wall. Each cell copies the block beside it in the doorway, so a brick wall stays a brick wall with no seam or hinge.

![A brick wall with no visible door](https://github.com/grabartley/minecraft-heistcraft/blob/images/concept-art/design/camo_closed.png?raw=true)

Shut: just a wall

![The same wall with a door swung open](https://github.com/grabartley/minecraft-heistcraft/blob/images/concept-art/design/camo_open.png?raw=true)

Open: a real doorway

**Copying.** Works with any full, solid block. Glowing or see-through blocks fall back to the closest allowed look. Sneak and use with a block item to pick a look by hand. A locked door needs its key for this.

**Locks and keyholes.** The lock stays hidden while the door is shut, so nothing gives it away. Pair with a keyhole switch hidden behind a painting.

**Tell.** Knocks sound like the copied block, but a sharp ear hears a hollow note. Light passes around it like a solid wall.

### Hatches

The door trick, turned flat. One item fills any floor opening up to 5 by 5, and even widths split into a pair. Locks work on them and on vanilla trapdoors too.

![A big iron hatch closed in a wooden floor](https://github.com/grabartley/minecraft-heistcraft/blob/images/concept-art/design/hatch_closed.png?raw=true)

Shut, with the seam down the middle

![The hatch open, showing a stone shaft below](https://github.com/grabartley/minecraft-heistcraft/blob/images/concept-art/design/hatch_open.png?raw=true)

Open, leaves standing at the sides

**Styles to start.** Oak hatch by hand. Iron hatch by redstone. Glass hatch by hand. Vault hatch, slow and heavy.

**Safety.** A hatch never closes onto anyone, and it never crushes. Vanilla trapdoors keep their size. The size rule only applies to hatches.

## Advancement tab

Knock Knock

Door To Door

It Fits!

Door Hoarder

Moat-ivated

Who's A Good Door?

Locked And Loaded

Head Janitor

Sweet Spot

Nerves Of Steel

Ding Dong

### A web, not a ladder

Nine or more branches start at the root, so builders and burglars each find their own way. No chain runs past three steps.

**Background:** one big locksmith's blueprint, 512 by 256, that scrolls with the tab and wraps without a seam.

**Icons:** the mod's own items everywhere. These are the real textures.

**Rewards:** goals give 50 experience and challenges give 100, both settings.

#### Hidden until earned

**Did You Try The Key?** Rattle a locked door while carrying its key

**Snap Decision.** Snap a pick

**Nice Try.** Try to pick netherite

**Ding Dong Ditch.** Ring a doorbell and run

**Nothing To See Here.** Lock a hidden door

**Mind The Gap.** Fall through your own hatch

**Security Theatre.** Set off your own alarm

Plus a hidden vault branch, with Smooth Criminal, Bank Job and Tax Evasion. The full list is in the PRD.

## Gate Lever

### Gate Lever

A portcullis takes no padlock. Pull a Gate Lever to raise or lower it, with no wire. You protect the gate by putting the lever inside your walls.

![A portcullis in a stone wall with a small block beside it, where a lever could sit](https://github.com/grabartley/minecraft-heistcraft/blob/images/concept-art/design/keyhole.png?raw=true)

**Link:** sneak and use the portcullis with a Gate Lever in hand, then place the lever within 16 blocks.

**Pull:** one pull raises or lowers the gate. The lever always shows the gate's real state.

**Both sides:** one gate can have many levers. One lever links to one gate.

**Security:** where you put it. A lever has no lock and no owner, so anyone who reaches it can pull it.

**Redstone:** still works for anyone who wants it, but it is never needed.

World settings: gateLeversEnabled on, gateLeverRange 16.
