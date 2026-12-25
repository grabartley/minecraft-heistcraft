# HeistCraft: Product Requirements

## How To Read This Document

This document states **what HeistCraft is**: the use cases it serves, who is allowed to do what, which side enforces each rule, and what it deliberately does not do. It is the reference for whether a proposed behaviour belongs in the mod.

It holds **no status**. Nothing here says what is built, in progress, or blocked, because progress lives on the project board and a second copy of it would drift within a week. A requirement belongs here whether it shipped months ago or has not been started. If merging a pull request would require editing this document, something in it is status and should be removed.

It holds **no reasoning**. Why the mod is built this way lives in the architecture decision records under [`adr/`](adr/), and the engineering standards it is built to live in the [shared mod standards](https://github.com/grabartley/grabartley-plugins/blob/main/plugins/minecraft-modding/standards.md). This document changes when requirements change, or when one turns out to be unclear.

Every requirement carries a stable identifier so it can be cited from an issue, a commit, or a review.

## 1. Product Summary

### The Problem

Minecraft has plenty to fight and plenty to dig up, and nothing to break into. Loot sits in chests that open for whoever walks up, a structure is beaten by killing what lives in it, and nothing rewards a player for watching, planning, or leaving unseen. Its doors do not help. There is one shape, one block wide and two high, and it cannot be locked, so neither the game nor a player on a shared server can put anything behind a door that matters.

### What The Mod Is

HeistCraft adds vaults to rob. Six rare structures hold illager treasuries behind sealed vault doors, in rooms that cannot be mined or blown open. The player finds one, cases it, picks the lock or drills the door, takes their share, and gets out. One heat level per structure decides whether it stays quiet, or its bells ring, the Counting Order comes, and the building's own trap starts. What a vault pays is stolen, and it is spent with a Fence hidden under a village, who sells the gear for the next, harder vault.

A heist can be planned and shared. Every vault can be robbed unseen, in disguise, or by force, and its inside changes every run. A Blueprint records what a player cases, a Plan Board turns it into a plan for a crew, and crewmates split the take fairly. A thief seen without a mask carries a wanted level home.

A heist is armed too. Heist gear, modern guns with mods built at a Gunsmith's Bench, quiet takedowns, explosives and gore shared with Nightborn open each approach. Beyond the vaults, a tax caravan, a village museum and a minecart bullion run can be robbed, and contracts, reputation, hideout upgrades and skill trees give a reason to keep robbing. Every heist is defined as data.

The tools of a heist belong to the player too. Locks, keys, and lockpicks work on **every door in the game**, including the plain oak door a player placed long before installing the mod. A single door item fills whatever opening it is placed into, up to five blocks wide and five high, in styles vanilla lacks and with motions vanilla's doors cannot make: sliding aside, rising into the ceiling, lowering into a bridge, opening in halves, or opening by themselves.

### The World It Belongs To

The mod fits Minecraft's own story. Illagers raid villages, and the Counting Order is the part of them that keeps what was taken. It is a criminal organisation: the vaults are its strongholds, the guards are its enforcers, and the loot inside was stolen from villages. A player who robs it is as much in the right as one who fights off a raid, whether they sneak past the guards or shoot them. The Order's members sound like illagers because they are illagers.

Villagers are its victims. They never punish a player for robbing or fighting the Order. They refuse stolen emeralds because those carry the Order's stamp and they fear being caught with them.

A Fence is a shady illager with ties to the Counting Order, who plays both sides. Villagers are afraid of the Fence, and the Fence hides from the Order too, which is why they live in a hidden room. Nobody knows what a Fence really wants, and the mod never says.

Most jobs rob the Counting Order. A few rob villages instead, and those are morally grey on purpose. The player chooses which kind of thief to be, and the mod never says whether it was right. The Order has no part in a village's own places. Villagers and their iron golems look after them, so they are guarded in a different way and need a different plan, and a village that catches a thief remembers it.

### How It Should Feel

The player starts as an amateur who smashes, shoots and runs, and grows into a professional with a clean way to do anything. They should feel like a badass at every step of that.

| Moment | What the player should feel |
|---|---|
| Casing a place and making a plan | Clever, and a step ahead |
| Inside, not yet noticed | Tension, and the pleasure of control |
| The alarm | Panic, determination and adrenaline, never "I have already lost" |
| The prize chest | Anticipation, then a thrill |
| Getting out | Professional pride: a silent ghost, a con artist who fooled everyone, or the hero of an action film |
| Firing a gun | Power. It is smooth and satisfying, and the world always answers it |
| Robbing a village | A real choice, with a price if it goes wrong and a way back |

### Design Pillars

Every rule in this document holds to these, and a new rule that breaks one does not belong in the mod.

| Pillar | Always | Never |
|---|---|---|
| **Every style is a power fantasy** | Ghost, Con and Loud pay alike (WAYS-9). What only a quiet run reaches is matched by what only a loud run reaches | A reward, a grade or a penalty that says one style is the right one |
| **Never restricted** | A player can use anything they can hold. Robbing more places widens what a Fence trades | An item its owner is not allowed to use, gear that needs a skill (TREE-2), or a place that has nothing for a player who finds it early (HEIST-79) |
| **Amateur to professional** | A crude way works from the start. Later gear adds a cleaner way to do the same thing | Later gear that is only a bigger number, or that makes the crude way stop working |
| **Tools work like real ones** | A tool does what a real one could, within Minecraft's world. Something for looks is something a thief would want to wear or own | A magic answer to a problem a real tool could solve |
| **Vanilla, with more** | The mod adds to vanilla. Where a vanilla mechanic does nothing useful it can change, behind a server setting (COMPAT-16) | A vanilla mechanic changed for good |
| **Pay follows cost** | A harder structure pays more for the gear, time and risk it takes, and a larger crew earns more in total. Gear that opens a way in is used up or wears out | A cheap way in that is always the best way in |
| **Trouble ends** | Every wanted level and every village's grudge fades, and the player can do something to end it sooner | A mistake a player carries forever |
| **The choice is the player's** | Most jobs rob criminals and a few rob villagers. The world reacts, and the mod does not judge | A message, a score or an ending that calls the player good or bad |
| **Solo is complete** | Every crew mechanic has a solo path. A crew earns a bonus | Content only a crew can reach |

### What Makes It Different

| Claim | Why it holds |
|---|---|
| A vault is broken into, never mined into | Its shell and its sealed door cannot be broken, pushed, or teleported past, so its sealed door is the only way into a vault room |
| Getting caught is a level, not a switch | A structure holds one heat value, raised by crimes that are seen and by noise, so staying quiet is a skill, and a loud run can still be fought to the end |
| Every player gets their own share | A deposit box rolls its items for each player once per run, so nobody arrives at a vault someone else emptied |
| Stolen goods have their own economy | Honest villagers refuse the stolen emeralds a vault pays, and a Fence turns them into the gear for the next vault |
| Works on doors the mod did not create | Per-door state lives beside the world, keyed by position, so a locked oak door is still a completely vanilla oak door |
| One item per style, not one per size | The door detects its opening on placement, so item count equals style count instead of style count times twenty |
| Access is an object, not a permission | A lock and its key share a UUID. Holding a matching key is the entire access check, so access can be given, copied, hidden, lost, or stolen |
| Uninstalling leaves an ordinary world | No vanilla block is ever replaced, so removing the mod leaves ordinary doors rather than holes |
| Configurable without a client | Every option is reachable from an operator command over SSH, with graphical configuration layered on top rather than being the only way in |

### Non-Goals

HeistCraft is not a dungeon to clear. Killing every guard does not open a vault. Only its sealed door does. It adds no vaults to chunks that already exist.

It is not a protection mod. It has no claims, no player regions, no ownership, no trust lists, and no permission system, and adding one is out of scope no matter how often locks invite the comparison. A lock secures a door against a player without the key; it has never secured anything against a player with a pickaxe. The one exception is a sealed vault in a generated structure, which no player can build or place. A player who retires one owns ordinary blocks.

It is not a decoration mod that happens to include doors. Every style it adds is a working door that participates in knocking, in locking unless a style's own rule says otherwise, and in sizing unless a style's own rule fixes its size. It does not add door-adjacent furniture. Blocks that serve a lock or a door's use, such as the doorbell, the keyhole switch, and the Locksmith's Bench, are not furniture. Nor are the blocks that serve a heist, such as the Plan Board, the Gunsmith's Bench, the contract board and the hideout upgrades. Nor are the decorative blocks that dress generated structures, which have no recipe and are never sold.

It does not notify players who are not there. Knocking and doorbells are sound, audible to players in range at the time, and nothing in the mod delivers a message to an offline player.

## 2. Release Scope

The first release is an alpha, and it is the heist from end to end. All six vault structures can be found, broken into, looted, and escaped alive in survival. The Counting Order and each building's own trap defend them, the heist kit opens them, and the Fence carries a player from the Waystation Strongroom to the Black Treasury.

It ships with the heist around the vault: three ways into every vault, guards who notice a player over time and show it above their heads and on screen, an inside that changes every run, planning with a Blueprint and a Plan Board, crews with roles and fair shares, downing, pickpocketing, watcher eyes, hounds, safes, and a heist summary, and a wanted level that follows a thief home.

It ships with heist gear, modern guns with their ammo, mods and Gunsmith's Bench, stealth weapons, explosives, quiet takedowns and gore, shared with Nightborn through one library. It ships with three more jobs, the tax caravan, the village museum and the minecart bullion run, with village chests that have to be stolen from, with contracts, reputation, hideout upgrades and three skill trees, and with every heist defined as data. Every model, animation and sound it needs ships with it.

It ships with everything a heist is made of, which a builder can use with no vault in sight: locks and keys on every door, a way through for a player without the key, doors that fill their openings, doors that slide, rise, lower, and open themselves as well as swing, and knocking and doorbells. It is configurable end to end by an operator with no client mod.

| The first release accepts | The first release does not accept |
|---|---|
| Heat, loot, and prices that are retuned after playtests | A vault that cannot be found, broken into, looted, and escaped alive in survival |
| Either picking mode as the default, minigame or timer | Any picking result, or any claim of being unseen, that a client can declare for itself |
| A style list smaller than the eventual one | A style that does not work with locking and knocking, or that ignores sizing, without a rule of its own saying so |
| Rough edges on uncommon opening shapes | A placement that consumes blocks the player did not intend to lose |
| Sounds and sprites that improve later | A door that looks unfinished at any size it can be built |
| Fewer advancements than the eventual set | A feature reachable only from a graphical screen, or an item, block, or option missing from the creative tab, the command tree, or the configuration screen |

An alpha tolerates unpolished. It never tolerates unsafe: nothing in the first release may duplicate an item, destroy one silently, or let a client decide something the server should have decided. Failsafe lava, after its warning, is the one exception.

### Deferred

| Deferred | Why |
|---|---|
| Ownership, permissions, and area protection | A different product. Locks are objects, not claims |
| Keypair cryptography for locks | UUID matching is sufficient for the threat model |
| Notifying offline players, and messaging beyond sound | Knocking is a sound in the world, not a mail system |
| Autodetected sizing on vanilla doors | Detection has no meaningful equivalent for a block the mod does not place |
| Sliding on vanilla doors | A vanilla door's swing is baked into its blockstate model |
| Non-rectangular doors | Filling a curved arch properly needs a door that is not a rectangle, which is a much larger change |
| Nested keyrings, and keys in shulker boxes or ender chests | Bounding the access check is what keeps it cheap on an interaction that happens constantly |
| Mullion posts on odd-width doors | An odd width places one leaf, so there is nothing to divide |
| Pipeline extension by other mods | Handler ordering is fixed at construction |
| Revolving doors | A revolving door turns continuously and has no closed or open state for locks and redstone to act on |
| Doors that give off light, including the prismarine door's window | Light from a door changes when it moves, which is a lighting update on every swing |
| Ice doors that melt | A door that removes itself would break the one-item-back guarantee on breaking |
| Automatic doors that open for mobs | An automatic door that opens for a zombie is a hole in the wall |
| Pet doors for untamed animals | An open flap for any animal is a door that lets everything in |
| A drawbridge that lowers onto blocks | Deciding what happens to a block in the deck's path is a griefing question the mod has no ownership model to answer |
| Stained glass patterns and banners on doors | One colour per door keeps the dye rule to a single value |
| Moving shadows from vault lamps | Block light cannot cast them, and the red beams and room pulse carry the alarm without them |

## 3. Actors

| Actor | What they need |
|---|---|
| **The player without the key** | A vault worth breaking into, a way through a lock that costs something, a fair chance to get out, and a way to get someone's attention on the other side of a door |
| **The keyholder** | To lock and unlock a specific door, and to carry access to many doors without losing their inventory to keys |
| **The player** | To place a door that fits, open it, and build with styles that suit what they are building |
| **The server operator** | To turn any feature off, vaults included, tune every value that is a setting, and do all of it from a command line over SSH with no client mod installed |
| **The pack author** | To ship a configuration, to know which values bound the mod's cost, and to add heists, gear, guns and mods as data with no code |

## 4. Domain Model

| Term | Definition |
|---|---|
| **Door** | Any block the game treats as a door, whether vanilla, added by this mod, or added by another mod |
| **Style** | One door design. A style is one item and one block, registered under one identifier, independent of size |
| **Opening** | The largest rectangle of walkable space containing the clicked column, standing on the floor beneath it |
| **Walkable column** | A column with a non-replaceable block beneath it and at least the minimum door height of replaceable space above it |
| **Replaceable space** | A block state the game reports as replaceable: air, grass, snow, water, and anything else vanilla lets a door replace. Glass, and a door already standing there, are wall |
| **Multi-block door** | A door filling an opening wider or taller than one by two, whose parts share one state and operate as one |
| **Leaf** | One swinging panel. A single-leaf door has one; a double door has two that open outward from the centre |
| **Motion** | How a style moves between closed and open. There are five: **swing** on a side hinge, **slide** sideways as one panel, **part** from the middle to both sides, **rise** upward, and **lower** outward on a floor hinge. Every style has exactly one |
| **Dyed door** | A style whose colour is chosen by dyeing the item. The colour is one of the sixteen vanilla dye colours, or none |
| **Tamed pet** | An entity the game reports as tamed by a player, whatever mod added it |
| **Attachment** | Per-door state stored beside the world and keyed by block position, rather than in the block. A lock is an attachment |
| **Lock** | An attachment carrying a UUID and a metal tier, applied to any door or trapdoor, tracking locked or unlocked independently of open or closed |
| **Built-in lock** | A lock that is part of a high security door from placement, cannot be fitted or removed, and is never drawn |
| **Gate Lever** | A placed lever linked to one portcullis with no wire |
| **Keyhole switch** | A placed block bound to one key, which gives a redstone signal for that key |
| **Alarmed lock** | A lock that sounds an alarm when a pick fails on it |
| **Trapdoor** | Any block the game treats as a trapdoor, whether vanilla or from another mod. It is one cell, and is never resized. It takes a lock the way a door does |
| **Hatch** | A door for a horizontal opening, sized by what it fills. It is not a door style, and has no motion from the door list |
| **Vault structure** | A generated structure holding one or more sealed vaults |
| **Job** | Anything a heist robs: one of the six vault structures, a tax caravan, a village museum or a minecart bullion run. Each has its own heat, ward, witnesses and share rules |
| **Heist definition** | The data file that holds every fact of one job (SCALE-1) |
| **Vault lamp** | A structure's lamp, which turns a red beam and pulses while its structure is at alarm or failsafe |
| **Bell pull** | A rope from a bell down to a cleat at chest height on the floor, where a bell is rung or cut off |
| **Reinforced shell** | The unbreakable, unobtainable blocks enclosing a vault room |
| **Sealed vault door** | A vault door in a vault structure, which cannot be broken |
| **Ward** | The space a job guards. A vault structure's ward keeps out teleporting in (HEIST-6), and a tax caravan's moves with its wagon (JOB-1) |
| **Heat** | One job's shared alarm level, from 0 to 100 |
| **Run** | The time from one re-arm of a structure to the next. A structure rolls its interior, its open side entries and each player's boxes once per run, so every visit in one run finds the same layout, and boxes already opened stay opened. A museum's run ends when it restocks (JOB-7). Each tax caravan, and each trip of a bullion cart, is a run of its own |
| **Visit** | One player's time inside a job's ward, from entering it to leaving it or dying, or to the end of a disconnect hold (HEIST-22) |
| **Getaway** | The first visit in a run that a player ends by leaving alive once they have taken the job's top prize, in that visit or an earlier one. For a museum crew, it is the visit JOB-7 counts as their success |
| **Heist clock** | What times and judges a heist. It starts for a player when they or a crew member first opens a lock, vault door, case or box on the job, breaks or drills one, or attacks a Counting Order member, in any visit of the run. It stops at that player's getaway. Casing, pickpocketing and prep jobs do not start it. Leaving and coming back does not reset it |
| **Run counter** | How many times a structure has re-armed. It starts at 0 and seeds the structure's rolls (ROLL-7) |
| **Approach** | How a vault is robbed: Ghost (unseen), Con (in disguise) or Loud (by force). Each vault favours one |
| **Main door** | A vault structure's front entrance |
| **Side entry** | A way into a vault structure other than its main door, built into its template: a sewer grate, a roof hatch, a vent, a weak wall, or a staff door. It leads into the building, never through a vault room's reinforced shell |
| **Watcher** | Anything that can notice a player: a Counting Order member or a Ledger Eye (AWARE-1) |
| **Awareness** | One watcher's value, from 0 to 100, of how close it is to reacting to one player. It is calm at 0, suspicious while above 0 and rising or held, searching while above 0 and falling, and alerted at 100 (AWARE-1) |
| **Suspicion** | A disguised player's highest awareness among a structure's guards (WAYS-5) |
| **Blueprint** | An item bound to one vault structure, recording the rooms its holder has cased |
| **Plan Board** | A placed block where a crew leader turns a cased Blueprint into a committed plan |
| **Crew** | One to `crewMaxSize` players who plan and rob together |
| **Role** | A crew member's job in a committed plan, whose perk applies while they carry its kit |
| **Loot bag** | A carried item that holds heavy loot |
| **Witness** | A Counting Order member who sees a crime (WANTED-1). A Ledger Eye sees crimes for heat only. For a theft from a village or a crime in a museum, a villager or iron golem who sees it (VILLAGE-2, JOB-5) |
| **Wanted level** | A player's level from 0 to 3, raised by crimes a witness saw, which follows them out of the vault |
| **Top prize** | What the prize chest pays: the main loot of a structure |
| **Prize chest** | The last container in a vault room, furthest from that room's door, and the hardest in the structure to reach and open. It holds the top prize, and is where a unique can be found. Boxes in other rolled rooms are not behind the vault door, so they are never the prize chest |
| **Unique** | An item found only in one structure's prize chest, with its own rarity and its own use (UNIQUE-2) |
| **Successful heist** | A run in which a player took the top prize and left the structure alive (REWARD-1) |
| **Clean run** | A successful heist in which nobody in the crew was downed or killed in that structure since it last re-armed. For a player alone, a totem of undying used there counts as being downed. It says nothing about being seen or heard |
| **Quiet run** | A run in which the top prize was taken as quietly as HEIST-17 says |
| **Share** | What one player takes from one deposit box |
| **Crew share** | The part of a full roll each crew member's boxes pay, set by the crew's size (SHARE-1) |
| **Deposit box** | A vault block that shows each player their own rolled items |
| **Rescue box** | The box at a structure's entrance that holds an owner's items saved from failsafe lava |
| **Seal** | An item won from a Deep Reserve |
| **Sovereign Key** | An item forged from Seals, which opens a netherite vault door |
| **Deed** | A rare item that retires the structure it came from |
| **Heist kit** | The survey map, stethoscope, rope cutters, and thermal drill |
| **Heist gear** | The items in 5.7 that open an approach rather than add damage |
| **Gun** | A weapon defined by one data file, `heistcraft:guns/<gun>.json`, whose rounds, wear and fitted mods are stored on the item |
| **Mod** | A part fitted to one of a gun's slots that changes its stats or looks, and shows on its model |
| **Gunsmith's Bench** | A placed block with one crafting grid that makes guns, parts, ammo and bench-made mods, and takes mods off guns |
| **Unaware** | A target attacked from within 60° of its back that is either a watcher not alerted to its attacker (AWARE-7), or any other creature or player that has not seen its attacker in the last 5 seconds |
| **Body** | A Counting Order member lying killed, knocked out or asleep inside a ward, which a guard can find (QUIET-3) |
| **Contract** | A job with one modifier, taken from a hideout's contract board, that pays a bonus when met |
| **Grudge** | What one village holds against one player it caught stealing, from 0 to 200, which fades with time and good deeds (5.11) |
| **Reputation** | A player's standing with the Fence, which only rises, and unlocks the Fence's contacts |
| **Skill** | Something a player learns with skill points in the Ghost, Con or Loud tree (5.12). A passive needs no key, and a power is used from the power bar |
| **Skill experience** | What robbing pays toward skill points (TREE-3) |
| **Hideout upgrade** | A block bought from the Fence that works only inside a hideout |
| **Stolen emeralds** | Emeralds paid by a deposit box, stamped as stolen, which only a Fence takes |
| **Fence** | An illager who trades in stolen emeralds, in the way a villager trades. A shady go-between with ties to the Counting Order, feared by villagers and in hiding from the Order |
| **Hideout** | A hidden room under a village building, home to one Fence |
| **Key** | An item carrying a UUID. Any key whose UUID matches a lock operates that lock |
| **Locksmith** | A villager profession that sells locks and picks and copies keys |
| **Keyring** | A container item holding keys, whose contents grant access exactly as loose keys do |
| **Lockpick** | An item enabling an attempt to unlock a lock without its key. Lockpicks come in the tiers 5.2 lists |
| **Rating** | The highest metal a pick works at its best on |
| **Metal tier** | The ordered difficulty axis shared by locks, keys, and picking: gold, copper, iron, diamond, netherite |
| **Server configuration** | The authoritative option values, stored per world, owned and written only by the server |
| **Client state** | Per-installation interface preferences, stored in the client's configuration directory and sent nowhere |

### Sizes

Height is measured in blocks from the floor upward. Width is measured perpendicular to the door's facing. A door's width and height are properties of the opening it filled, fixed at placement.

| Bound | Floor | Default |
|---|---|---|
| Minimum height | 2 | 2 |
| Maximum height | 2 | 5 |
| Minimum width | 1 | 1 |
| Maximum width | 1 | 5 |

The floors are physical: a door shorter than two blocks is not a doorway, and one narrower than a block cannot exist. There is no ceiling. The maximums are whatever an operator configures, and detection cost scales with the largest they allow, so the number they pick is the number the mod has to search to.

A two by one door is a vanilla-sized door, so at the default bounds the mod never refuses an ordinary doorway.

### What Counts As Part Of An Opening

| In | Out | Why not |
|---|---|---|
| Air, grass, snow, water | Glass, doors, and every other non-replaceable block | The opening is space a door could grow into, matching what vanilla lets a door replace |
| A column with ground beneath it | A column over a drop | A door standing on nothing is not a door in a doorway |
| A column at least the minimum height clear | A gap shorter than the minimum height | Not a doorway |
| Columns within the maximum door width of the click | Anything further away | The cost of a click must not depend on the size of the building it lands on |

## 5. Use Cases

The use cases run in the order a heist meets them: the vault, the way through a lock, and the Fence, then planning, crews, and the wanted level that follows a thief home, then gear, guns, quiet takedowns, the other jobs, contracts, and skills, then locks and keys, then doors, then configuration and advancements.

### 5.1 Rob A Vault

**Actor:** the player without the key.

Rare structures hide illager treasuries behind sealed vault doors. The player finds one, cases it, picks the lock or drills the door, takes their share, and gets out. Slip up and the bells ring, enemies flood in, and the building's own trap starts. Every vault can be robbed three ways, and each favours one.

Vaults are on by default. They can be turned off with `vaultsEnabled`, each structure can be turned off on its own, and every number here that CFG-14 makes an option can be set, as the `vaults` and `heists` sections list.

| Structure | Lock | Found in | Spacing and separation, in chunks | Failsafe | Favoured approach |
|---|---|---|---|---|---|
| Waystation Strongroom | Gold | Roadsides in plains, taiga, and meadows | 66, 22 | A bell only | Ghost |
| Tidewatch Customs House | Copper | Coasts and beaches | 84, 27 | Water floods the vault | Con |
| The Old Mint | Iron | Inside mountains | 96, 30 | Lava pours from the crucibles | Loud |
| The Bank | Gold, iron, and diamond, one level each | Plains, desert, and savanna | 120, 36 | The shaft cage drops, then the cistern floods the lowest level | Con |
| The Deep Reserve | Diamond | The deep dark's level | 120, 36 | A warden is called, then moat lava rises | Ghost |
| The Black Treasury | Netherite | Nether lava seas | 108, 36 | Floors drop into lava, in a boss fight | Loud |

#### Sealing A Vault

| Requirement | Statement |
|---|---|
| HEIST-1 | Vaults are a per-world option, on by default, and only ever affect newly generated chunks. Turning it off stops new vaults, and vaults that already generated keep working |
| HEIST-2 | A vault room is enclosed on all six sides by a reinforced shell. A structure whose vault room would reach a chunk older than it retires when it is found, with no key and no loot |
| HEIST-3 | A shell block and a sealed vault door cannot be broken in survival or adventure, cannot be moved by a piston, and resist explosions, withers, and dragons as bedrock does |
| HEIST-4 | Shell blocks have no item, no recipe, and no drop, so a player can never obtain or place one |
| HEIST-5 | A sealed vault door has a built-in lock of its level's metal. It cannot be taken, and no key for it exists in the world except where this section says. It stays locked with `locksEnabled` off, and can be picked with `lockpickingEnabled` off |
| HEIST-6 | Nothing teleports a player past a reinforced shell. Chorus fruit eaten outside a ward cannot land inside it, and ender pearls stop at solid blocks as they always do |
| HEIST-7 | A deposit box's items belong to the player viewing it, so hoppers, minecarts, and droppers cannot reach the loot |
| HEIST-8 | Creative and spectator players are not bound by the seal |

#### Heat

| Requirement | Statement |
|---|---|
| HEIST-9 | Each structure holds one heat value from 0 to 100, shared by everyone inside |
| HEIST-10 | Heat bands are quiet from 0, stirring from 25, alarm from 60, and failsafe from 90 |
| HEIST-11 | Being seen is not a crime. A watcher adds heat only when it sees a crime (AWARE-7). A crime is trespassing in a vault room or barracks, except in disguise as WAYS-4 says, picking a lock, pickpocketing, fighting, firing a gun, throwing an explosive, breaking a Ledger Eye (COOP-6), or looting. A snapped pick or a lock given up adds heat only if seen. Tripwires, sculk noise, loud movement, a hound's bark (COOP-7), a door kicked in, and unsuppressed shots that are heard (QUIET-2) add heat without a witness. A guard also adds heat for a body, fresh blood, or waking from a takedown (QUIET-6 to QUIET-8), and for a lamp he sees go dark (GUN-14). A vault room or barracks, for every rule here, is the space inside its own walls, floor, ceiling and doors. A player on the far side of a wall or in the doorway is not in it |
| HEIST-73 | Killing an NPC adds no heat unless a watcher sees it (AWARE-7), or a guard later finds the body (QUIET-6). Guards attack on sight only once a structure is at stirring or above, and only once their awareness of the player is full (AWARE-7). A struck guard fights back alone, and does not call others who did not see it |
| HEIST-12 | Heat cools by 1 every 5 seconds while a player is at the structure and it is quiet, or stirring with no Bellringer running, scaled by `heatCooling`. It stops cooling at alarm |
| HEIST-13 | Heat is shown through bells, the klaxon, lamps, music, enemy behaviour, and the heat panel |
| HEIST-70 | Inside a structure, a small panel in vanilla tooltip style sits in the top left of the screen. It shows the heat on a bar with the band limits marked, the band as a short line of text, and an item that stands for the band. It hides with the HUD and the debug screen, and when the player leaves |
| HEIST-71 | Each rise in heat shows a short line under the panel with its size and cause. Repeats of one cause share a line, at most three lines show, each fades after four seconds, and the panel gives a small jolt. Cooling shows no line |
| HEIST-72 | The panel shows the player's chance of a quiet run (HEIST-31): still possible while quiet, needs heat to fall while stirring, and banked once they have taken the top prize at quiet heat. At alarm or above the line goes away for the rest of the heist, and it says the lockers are open instead (WAYS-8). It never tells a player that going loud has failed the heist |
| HEIST-14 | At stirring, where a structure has guards, they walk to the last noise, or run to it when it was an unsuppressed gunshot (QUIET-1), and a Bellringer runs for a bell pull. Stopping the Bellringer lets heat cool. A rung bell raises heat to alarm |
| HEIST-15 | At alarm, where a structure has them, bells ring, shutters fall on side routes, and one squad leaves each barracks door. A squad is 2 Turnkeys, and one more for each player at the structure after the first, up to 9, scaled by `enemyScale`. Each alarm sends one squad from each door |
| HEIST-56 | In every structure, a klaxon, a recording of a real submarine dive alarm, sounds from the lamps through alarm and failsafe, and stops when heat falls below alarm. It is heard inside the building and near its outside, and no alarm cue depends on the music slider |
| HEIST-57 | Through alarm and failsafe, each vault lamp turns red beams that stop at walls and sweep a red patch across them, surfaces lit by block light pulse red for a player inside the structure, and the lamp's own light beats slowly. The pulse is drawn on the world only, so the first person hand, held items, and the interface keep their colours. All of it falls away as heat falls |
| HEIST-16 | At failsafe, a thirty second warning plays, then the structure's failsafe runs. Both wait while no player is at the structure, and go on from where they stopped |
| HEIST-17 | A vault's top prize raises heat to alarm if a watcher sees it taken (AWARE-7). A quiet run is one where heat was below stirring just before, and never reached alarm while the heist clock ran |
| HEIST-18 | Levels of one structure share one heat value |

Each act adds this much heat, scaled by `heatGain`. An act in the first group adds it only when a watcher sees the act (AWARE-7). At alarm or above, HEIST-78 limits what still counts. What a gunshot, a body or blood adds is in 5.10.

| Act | Heat |
|---|---|
| Seen: trespassing, picking a lock, pickpocketing, fighting, a gun fired, an explosive thrown or a Ledger Eye broken | 15 |
| Seen: a pick snapping | 20 |
| Seen: a lock given up part way | 6 |
| Seen: looting any box after the player's first in that run | 8 |
| A tripwire | 12 |
| Sprinting on the ground, unless on wool or carpet or in soft boots | 1 a second |
| Kicking in a door (5.12) | 10 |
| Sculk hearing something | 6 |
| A hound's bark, at most once every 5 seconds | 10 |
| A guard finding a door open that should be shut | 6 |

#### Being Noticed

No watcher reacts the moment it sees something. Each one has its own awareness of each player, which fills while it sees them do something worth noticing. The player sees it fill above the watcher's head, and a wedge on their screen points to every watcher that is noticing them.

| Requirement | Statement |
|---|---|
| AWARE-1 | Watchers are Counting Order members and Ledger Eyes (COOP-6). Counting Order hounds are not watchers (COOP-7), and neither are villagers and iron golems, who do not mind who robs the Order. They are watchers only for a theft from a village (VILLAGE-2) and for crimes in a museum (JOB-5). Each watcher holds one awareness value from 0 to 100 for each player, kept on the server. It is calm at 0, suspicious while it is above 0 and rising or held, searching while it is above 0 and falling, and alerted at 100 |
| AWARE-2 | A watcher's sight range is 16 blocks. It is 12 for a Counting Order member who can see the sky from his eyes while the world's time of day is from 13000 to 23000, 8 while the player sneaks, and 3 while the player has the Invisibility effect, whatever they wear. When more than one applies, the shortest counts, except that a player with the Glowing effect is seen at 16. A watcher sees a player within its sight range when the player's eyes or feet are within 80° left or right of the watcher's head facing and 60° above or below it, or 30° left or right and 30° above or below for a Ledger Eye's lens, and the line from the watcher's eyes to that point is clear. A line is clear when it passes through no block's collision shape, except blocks in the `heistcraft:see_through` tag: glass, every stained glass, every glass pane, iron bars, and this mod's glass, barred and portcullis doors and hatches. Tinted glass blocks sight. A smoke cloud (BOOM-3) that the line passes through, or that holds either end, blocks sight. A blinded watcher sees nothing (AWARE-10). Creative and spectator players are never seen |
| AWARE-3 | A watcher sees a thing that is not a player, such as a body (QUIET-6), blood (QUIET-8), a lamp going dark (GUN-14), a flare (GUN-18), a tracer's path or a laser's beam, when the thing's centre, or for a tracer's path or a laser's beam any point along it, passes the tests in AWARE-2 at a range of 16 blocks, or 12 at night as AWARE-2 says. What it then does happens at once, with no awareness |
| AWARE-4 | A seen player draws notice while they commit a crime (HEIST-11, WANTED-1) and for 3 seconds after each criminal act; while they are disguised and show a tell (WAYS-5); inside a structure at stirring or above, whenever they are not in an intact disguise; and from a Bailiff, whenever they are not in an intact disguise, at any heat. An intact disguise is a Counting Order uniform worn in the chest slot by a player who is not burned in that structure (WAYS-4, WAYS-7). Anything else draws no notice, so awareness does not rise |
| AWARE-5 | Every notice in AWARE-4 that is not a tell fills awareness at 100 a second divided by a reaction time: 0.5 seconds at a quarter of the watcher's sight range or closer, rising evenly to 3 seconds at its full sight range. The rate is halved while the player is more than 30° left or right of the watcher's head facing, and halved again while the light at the player's eyes is 4 or less, where the light is the larger of the block light and the sky light less the world's current sky darkening, as vanilla works it out for mob spawning. It is doubled for a player the Order recognises (5.6), and scaled by `noticeSpeed`. Tells fill it at the rates WAYS-5 gives, scaled by `suspicionGain` and by nothing in this requirement. Every source that applies at once adds up |
| AWARE-6 | Awareness goes to 100 at once when the player damages the watcher in any way, seen or not, with a melee blow, a shot, an arrow, a thrown weapon, a dart, or an explosion they set off, unless that damage kills it, knocks it out or puts it to sleep, when AWARE-10 applies instead. It also goes to 100 at once when the watcher sees the player fire a gun or throw an explosive inside a job's ward, or sees a tracer's path or a laser's beam that starts at the player's gun; inside a structure at alarm or above, whenever it sees a player who is not in an intact disguise; and for a bounty party member, toward its target from the moment it spawns until its party gives up (WANTED-6) |
| AWARE-7 | At 100 the watcher is alerted to that player. It sees a crime when it reaches 100, or is already at 100, while that crime draws notice (AWARE-4), that is while it goes on or within 3 seconds of its last act. A crime that goes on, such as trespassing or picking a lock, is seen once each time the watcher becomes alerted, and each separate act, such as looting a box, is seen once. Then it acts on what drew notice: a crime is seen (HEIST-11, WANTED-1), a disguise is seen through (WAYS-7), a guard at stirring or above attacks (HEIST-73), a struck Counting Order member fights back at any heat (HEIST-73), a Bailiff walks after the player (HEIST-60), and a bounty party member attacks its target (WANTED-6). A crime a Ledger Eye sees adds heat as a guard's does, and never a wanted level. An alert that none of these covers leads to a search (AWARE-9) and nothing else. Awareness stays at 100 while the watcher can still see the player and for 10 seconds after, for a Bailiff for as long as he walks after them, and for a bounty party member for as long as its party hunts |
| AWARE-8 | When nothing has drawn notice for 2 seconds, and any alerted hold has run out, awareness falls by 10 a second to 0 |
| AWARE-9 | A Counting Order member who stops seeing a player while his awareness of them is 50 or more searches. He walks at his normal walking speed to where he last saw them, turns to face four directions 90° apart for 1.25 seconds each, then walks back to his post, or for a patrol guard to the nearest point of his route (ROLL-4). While alerted, a member who may attack that player (HEIST-73), or a Bailiff walking after them (HEIST-60), follows them instead, pathing to their live position while he can see them and to where he last saw them while he cannot, and searches from there once his awareness falls below 100. A bounty party member always knows where its target is (WANTED-6). A Ledger Eye stops its sweep and turns toward that spot, up to 90° either side of the way it is mounted, and holds there while its awareness is above 0. A watcher who sees the player again goes on from its current value |
| AWARE-10 | A watcher that is killed, knocked out or put to sleep, or a Ledger Eye switched off or jammed, loses all its awareness. One blinded by a flare (GUN-18), a flashbang (BOOM-2) or a flashlight (5.9) sees nothing while blinded, and loses all its awareness of any player it is not alerted to. If a watcher loses its awareness before reaching 100, it reports nothing. One already alerted has already reported |
| AWARE-11 | Every watcher keeps its own value. One watcher reaching 100 raises no other watcher's awareness, but the heat it adds acts as HEIST-11 and HEIST-14 say |

#### Showing Who Has Noticed You

| Requirement | Statement |
|---|---|
| AWARE-12 | A marker floats 0.6 blocks above the head of each watcher whose awareness of the player is above 0, or 0.6 blocks in front of a Ledger Eye's lens. Only the player it concerns sees it. It is drawn within 32 blocks, is hidden when the line from the camera to it is not clear by the test in AWARE-2, and shows at the same size on screen at any distance, with its bottom tip on that point: its 9 by 12 pixel art drawn 1.5 times bigger, scaled with the GUI and rounded so each art pixel covers whole screen pixels. It fades out over 20 ticks once its awareness reaches 0 or its watcher is removed (AWARE-19) |
| AWARE-13 | The marker has three shapes, each with a 1 pixel outline over a 1 pixel shadow in black at 60% opacity, and its colour shows the awareness level. Suspicious: a yellow diamond outline, `#FFD83A`, whose inside fills from the bottom with yellow in proportion to awareness. Searching: the same diamond in orange, `#F28A1E`, with a white question mark inside, over the orange fill, which drains as awareness falls. Alerted: a red exclamation mark, `#E5382B`, outlined in white, with no diamond, that pops from 1.5 times its size to its own over 4 ticks, easing out, and stays until the alerted hold ends |
| AWARE-14 | Around the crosshair, on a ring of radius 36 GUI pixels, each watcher whose awareness of the player is above 0 has a wedge, an isosceles triangle with its base on the ring and its tip pointing outward toward the watcher, at its horizontal direction from the camera's facing, with straight ahead at the top. A wedge is 12 GUI pixels wide where it meets the ring, and its length is 6 pixels plus 12 times awareness divided by 100. A chevron 5 GUI pixels wide and 3 high inside a wedge points up or down when the watcher's eyes are more than 4 blocks above or below the player's eyes |
| AWARE-15 | A wedge has the same colour as its marker. A suspicious wedge is yellow, `#FFD83A`, with a white outline. A searching wedge has a white outline over orange, `#F28A1E`, at 40% opacity. An alerted wedge is solid red, `#E5382B`, with no outline, and flashes twice when it turns red, dropping to no opacity and back over 0.25 seconds each way, then stays until the hold ends |
| AWARE-16 | At most 8 wedges show, highest awareness first, and the nearer watcher first when two are equal. A wedge's direction and length ease toward their targets over 4 ticks, and it fades out over 20 ticks once its awareness reaches 0 or its watcher is removed (AWARE-19). A watcher on screen still has its wedge |
| AWARE-17 | Three sound events go with awareness, heard only by the player it concerns, in the Hostile Creatures volume, at pitch 1: `gb_awareness:notice_tick` at volume 0.6, a soft tick when a watcher's awareness first rises above 0, at most once every 3 seconds for that watcher; `gb_awareness:notice_tone` at volume 0.4, a held tone while any watcher's awareness is from 50 to 99, rising or falling; and `gb_awareness:notice_sting` at volume 1, a sharp sting when a watcher becomes alerted. They play whether or not the markers and wedges show |
| AWARE-18 | Markers and wedges hide with the HUD and the debug screen. `awarenessMarkers` and `awarenessWedges` are client state (UI-6), both showing by default, and each hides one of them. They belong to the shared `awareness` module, so with both HeistCraft and Nightborn installed there is one of each. `awarenessIndicators`, on by default, is a HeistCraft server setting: off, the server sends no awareness of HeistCraft's watchers to players and nothing is drawn or heard, while AWARE-1 to AWARE-11 still apply and the suspicion reading under the heat panel still shows |
| AWARE-19 | The server sends each player the watchers within 48 blocks whose awareness of them is above 0: an entity watcher by its entity id, whose live position the client reads, and a Ledger Eye by its block position, with the value rounded down to a whole number, or 1 if it is above 0 and below 1, and its state. It sends when the value or state changes, at most once every 2 ticks. It sends a removal once when a watcher's awareness of the player reaches 0, or the watcher dies, unloads or moves beyond 48 blocks, and for every watcher when the player changes dimension or `awarenessIndicators` is turned off. When every watcher is calm and every removal is sent, it sends nothing |

**Enforcement:** the server owns every watcher's awareness, what it sees, and what it does at 100. The client draws markers, wedges and sounds from what it is sent, and cannot report that it was not seen.

#### Fairness

| Requirement | Statement |
|---|---|
| HEIST-19 | One way out stays open at every heat, so a player is never sealed in with no exit |
| HEIST-20 | Every failsafe is warned of, and starts at the far end from the way out |
| HEIST-21 | Fluids from a failsafe stay inside the vault's ward |
| HEIST-35 | Lava from a failsafe destroys dropped items as lava always does. A world setting, on by default, controls this. Off, items that would burn go to a rescue box at the structure's entrance that only their owner can open |
| HEIST-22 | A player who disconnects mid-heist returns where they were, and heat stays as it was. A held place stops heat resetting, and does not let it cool. The player's place is held, and their heist clock stops, for `disconnectHoldMinutes`. After that, or if the structure re-arms first, the visit ends with no getaway, and the player returns at the main door with everything they carried |
| HEIST-78 | The alarm raises the stakes and never means certain death. At alarm or above, only a tripwire and seen looting add heat. Nothing else does, a found body, sprinting, trespassing, sculk and hounds included, so running or shooting the way out never starts the failsafe by itself. Release check: in playtests, a lone player in iron armour, carrying only what a Fence sells at that vault's level (5.3) and with no skills learned, gets out alive after at least 7 of 10 alarms |
| HEIST-79 | Every vault structure gives something to a player who finds it with only starter gear. One locker outside the vault room is always open, and rolls `gameplay/vault_locker` once per player, with no bonus pool (WAYS-8). A notice on a wall outside the vault room, which anyone can read, names the metal of the vault door, the picks, drill or key that open it, and the Fence level or structure each one comes from |

#### Getting In

| Requirement | Statement |
|---|---|
| HEIST-23 | Picking a sealed vault door follows the normal picking rules for its metal. A sealed vault door swings open by itself the moment it is picked, drilled or opened with a key, with no second click |
| HEIST-24 | A thermal drill opens any sealed vault door but netherite. It takes `drillSeconds`, 180 by default, raises heat to alarm, or to stirring with a Drill Muffler (UNIQUE-2), and stops if it is not defended, which means no player in survival or adventure is within 8 blocks, or 12 of a Muscle (5.5). It resumes when one returns, and is used up when it breaks through |
| HEIST-25 | Rope cutters on its pull disable a bell for that structure's run, a stethoscope gives a short sound when a pick is nearer the sweet spot, and a survey map points to the nearest vault of its structure type, or the nearest hideout |
| HEIST-26 | A netherite vault door opens only with a Sovereign Key, forged from Seals, three by default. A player gets one Seal from each Deep Reserve they rob |
| HEIST-27 | PICK-2 holds: a netherite vault door can never be picked |

#### Three Ways In

Every vault can be robbed three ways: Ghost (unseen), Con (in disguise) and Loud (by force). Each vault favours one, which means its favoured way in is open on every run. The shell stays unbreakable (HEIST-3): every extra way in is built into the template.

| Requirement | Statement |
|---|---|
| WAYS-1 | Every vault can be entered, looted and left by each of Ghost, Con and Loud |
| WAYS-2 | Each vault template holds 2 to 4 side entry sockets. Each run opens `sideEntriesOpen` of them, 2 by default, and one of them is always of the vault's favoured approach. The rest are bricked up with shell for that run |
| WAYS-3 | A side entry is one of five kinds. A sewer grate opens with a crowbar in 4 seconds. A roof hatch is reached by grappling hook and opens by hand. A vent is a 1 by 1 crawl, 6 to 12 blocks long, taken in the swimming pose. A weak wall opens only to a breaching charge or a sticky bomb, and raises heat to alarm. A staff door opens with a staff key, from a pickpocketed guard (COOP-5) or a forged copy (PLAN-9), and has an iron lock that can be picked |
| WAYS-4 | A Counting Order uniform is worn in the chest slot, with an armour value of 3. While a player wears one inside a Counting Order structure and their suspicion is below 100, trespassing (HEIST-11) is not a crime |
| WAYS-5 | A disguised player shows tells to each Counting Order member who can see them (AWARE-2), and each tell fills his awareness of them (AWARE-5): 5 a second while within 4 blocks of him, 10 while they sprint, 15 while they hold a weapon other than a pocket pistol or a concealed gun (5.9), 10 while they carry a loot bag, and 8 while they stand in a vault room or barracks. Rates add up and are scaled by `suspicionGain`, and halved for a run with forged papers (REP-2). Awareness falls as AWARE-8 says. The player's suspicion is the highest awareness any Counting Order member of the structure holds of them, never a Ledger Eye, shown under the heat panel |
| WAYS-6 | A disguised player's suspicion reaches 100 when any Counting Order member's awareness of them does, from any source in AWARE-4 to AWARE-6 |
| WAYS-7 | At 100 the player's cover is blown: heat rises to alarm, and the player is burned there. No uniform disguises them in that structure until it re-arms, including one they put on later |
| WAYS-8 | At alarm, each barracks squad leaves its lockers open. A barracks holds 2 to 4 lockers, in the room or, where shutters close it at alarm, in the hall just outside its door. Each rolls the `gameplay/vault_locker` table once per player: 3 to 5 rolls of food, arrows, iron, gold, 2 to 5 stolen emeralds, or a uniform. The first of these a player opens at alarm also rolls the vault's bonus pool (HEIST-31). A structure with no barracks has 2 of these lockers beside the way out that HEIST-19 keeps, which open at alarm too |
| WAYS-9 | Release check: in playtests, emeralds per minute for Ghost, Con and Loud runs of one vault are within 15% of each other, with no skills learned and again with each run's own tree filled |

Mixing is allowed. A run can start as a con and go loud when cover is blown.

#### Rewards

| Requirement | Statement |
|---|---|
| HEIST-28 | Loot scales with the difficulty of the structure: a whole run of each structure in the table below pays more than one of the structure above it. Box loot follows the metal of the lock, across gold, copper, iron, diamond, and netherite |
| HEIST-29 | Each player gets their own share of a vault once per run, however many others robbed it |
| HEIST-30 | A structure re-arms `rearmDays` in-game days, 7 by default, after the heist clock first starts for anyone in that run. Nothing done later in the run moves that day, and a structure nobody has touched does not re-arm. It re-arms for every player: guards, bells, and traps return, its doors lock again, and a new run begins. A re-arm waits for any restore still in progress, and until no player is nearby (ROLL-12) |
| HEIST-31 | A quiet run, judged as HEIST-17 says, opens a bonus deposit box. It rolls the vault's box table, and the vault's bonus pool on top. A loud run gets the same bonus pool from the lockers (WAYS-8). A player gets the bonus pool once per run, whichever way they reach it |
| HEIST-32 | The Whisper Pick, the Vault Crown and the Skeleton Key are found only in the Black Treasury, as its uniques (UNIQUE-2) |
| HEIST-43 | All vault loot comes from data-driven loot tables, one per metal, that another mod or a data pack can change like any other table |
| HEIST-44 | A box rolls its table through the game's loot system as a chest does, with its position, the opening player, and their luck |
| HEIST-45 | Items another mod adds to a vault table reach the player. A deposit box never caps or filters what a table returns, and settings act only on the number of rolls and on this mod's own entries |
| HEIST-46 | A box rolls once per player until the structure re-arms, and shows the same items however often that player opens it before then |
| HEIST-47 | A box opens as a normal container screen, showing the viewing player's own items. The prize chest opens as UNIQUE-5 says |
| HEIST-36 | A Skeleton Key has one use, and opens one sealed vault door below netherite. It does nothing to a player's lock |
| HEIST-48 | With no player inside, a structure's heat falls to quiet after `heatResetMinutes`. A player who disconnected inside counts as inside for `disconnectHoldMinutes` |
| HEIST-51 | When heat falls to quiet after a failsafe, the structure restores itself: fluids drain, and shutters, cages, and floors return. This does not depend on `rearmDays`, carries on after a restart, and waits if heat climbs back to alarm |
| HEIST-52 | A Sovereign Key is forged by using a Seal on a Locksmith's Bench while carrying `sealsRequired` Seals, which are used up. The key is used up when it opens a netherite vault door |
| HEIST-53 | With `deepReserveEnabled` off, Seals come from a Bank's lowest level. With both off, the Black Treasury does not generate |
| HEIST-54 | A sealed vault door is a `vault_door` placed by the structure, whatever its metal, and opens by use like one |
| HEIST-55 | A survey map skips vaults its holder has taken a share from since it last re-armed, and is bought for one structure type |
| HEIST-49 | The Whisper Pick is a lockpick that makes no scrape |
| HEIST-50 | The Vault Crown is worn in the head slot, as a trophy with no armour value |
| HEIST-58 | Vault loot pays about one lockpick per ten shares. A deposit box pays emeralds as stolen emeralds and never as emerald blocks, and only emeralds carry the stolen mark, so other loot stacks with ordinary items |
| HEIST-74 | Some deposit boxes carry a lock that must be picked before the box opens. The prize chest and the bonus box always do, and about a third of ordinary boxes do. The prize chest and the bonus box take the vault's hardest metal, and an ordinary box one of the vault's own metals. A box lock is never netherite, so it can always be picked. In the Black Treasury every box lock is diamond |
| HEIST-75 | A box lock is drawn on the box as a padlock in its metal, so its tier can be read before trying it. Picking it removes the padlock and leaves the box open to everyone |
| HEIST-76 | A player who took the top prize is paid once more when they leave the structure alive, at the moment the heat panel hides. The payment is rolled from the data-driven `gameplay/vault_getaway/<vault>` table: the stolen emeralds and extra rolls below. A clean run with all the loot (REWARD-2) gets one more roll, whichever approach was used. The success moment plays with it (REWARD-3) |
| HEIST-77 | Each vault's facts, its lock metals, survey map prices, Seals, failsafe and advancements, are data. A data pack can add a vault from its structure, placement, pools and one heist definition (SCALE-1), using the failsafes the mod ships |

What one player earns alone from one run. The last two columns are averages for a run that takes all the loot (REWARD-2), with the payout and no bonuses.

| Structure | Bonus pool, 1 or 2 rolls | Getaway payout, in stolen emeralds | Getaway extra rolls | Whole run, stolen emeralds | Whole run, total value |
|---|---|---|---|---|---|
| Waystation Strongroom | 80% 3 to 6 stolen emeralds, 20% a golden apple | 4 to 8 | 1 | 18 | 49 |
| Tidewatch Customs House | 80% 4 to 8 stolen emeralds, 20% a trident | 6 to 10 | 1 | 33 | 73 |
| The Old Mint | 60% 2 to 4 diamonds, 40% an enchanted book | 8 to 14 | 1 or 2 | 41 | 149 |
| The Bank | As the Deep Reserve | 12 to 20 | 1 or 2 | 102 | 385 |
| The Deep Reserve | 70% 3 to 6 diamonds, 30% a netherite scrap | 36 to 48 | 2 | 120 | 395 |
| The Black Treasury | 75% 1 to 3 netherite scrap, 25% a netherite ingot | 68 to 84 | 2 or 3 | 122 | 616 |

Total value is in stolen emeralds. It counts a gold ingot as 1, a diamond as 3, 4 iron ingots as 3, a netherite scrap or ancient debris as 12, a netherite ingot as 52, and a block as what it is made of. Other items count as nothing. A Deep Reserve run also pays a Seal (HEIST-26).

A box rolls its metal's table 3 to 5 times for gold, 3 to 6 for copper, 4 to 6 for iron, 4 to 7 for diamond and 5 to 8 for netherite. A Deep Reserve box rolls 8 to 11 times, since that structure has few boxes.

An extra roll gives one of: 6 to 14 stolen emeralds (30%), 4 to 9 gold ingots (18%), 4 to 8 bottles o' enchanting (16%), 1 to 3 diamonds (12%), 2 to 4 ender pearls (10%), 1 or 2 golden apples (8%), a netherite scrap (4%), or an enchanted golden apple (2%).

#### Pulling It Off

A successful heist should feel great every time, and make the player feel like a professional. The reward is what they see and hear as much as what they are paid.

| Requirement | Statement |
|---|---|
| REWARD-1 | A heist succeeds when a player who took the top prize leaves the structure alive. Being seen, raising the alarm, firing guns and killing guards never make a success count for less |
| REWARD-2 | How well it went is judged on three things: whether the player got all the loot, how many times anyone in the crew was downed or killed, and whether the player found a unique. All the loot means every deposit box and the prize chest. The bonus box (HEIST-31), barracks lockers (WAYS-8) and the crew box (SHARE-4) do not count toward it, and neither do safes and pickpocketed items |
| REWARD-3 | On a success, as the player gets out, a success sound and an animated banner in the top third of the screen play together. The banner shows the result's name and an emblem that draws itself in, and the results table below sets what each outcome adds. A unique found in the run adds its picture beside the emblem and one more second |
| REWARD-4 | Each approach has its own version of the sound and the banner, equal in length and loudness. Ghost: low strings and a soft bell, with an emblem that forms out of smoke. Con: a light brass line and a card snap, with an emblem stamped like a wax seal. Loud: drums and horns, with an emblem struck in sparks |
| REWARD-5 | A visit counts as Loud once heat was at alarm or above during it, or the player fired an unsuppressed gun in it. Otherwise it is Con if the player wore a uniform inside in disguise, and Ghost if not. A getaway counts everything since the heist clock started, not only its own visit |
| REWARD-6 | Four moments each have their own sound and visual, and none is made dull so that another stands out. Opening the vault door: a deep boom, and dust from the frame, over 2 seconds. Opening the prize chest: as UNIQUE-5 says. Getting out: the banner. Seeing the total: the emeralds count up over 2 seconds with a coin sound that climbs in pitch and lands on a final chord (COOP-10) |
| REWARD-7 | Each player sees and hears the result of their own run. The banner never takes the controls away, never covers the middle third of the screen, and never makes the alarm or an enemy quieter |

| Result | When | Sound and banner |
|---|---|---|
| Got Away | Any success | 3 seconds: the approach's tune and emblem |
| Cleaned Out | All the loot | 4 seconds: adds a rush of coins, and an emblem filled with gold |
| Not A Scratch | A clean run | 4 seconds: adds a rising second part, and a bright ring that closes round the emblem |
| The Perfect Job | All the loot on a clean run | 6 seconds: both of those, a full ending chord, and gold sparks that fall from the emblem |

#### Uniques

The prize chest gives players a reason to rob a structure again.

| Requirement | Statement |
|---|---|
| UNIQUE-1 | Every vault structure has at least one prize chest, and it is the hardest thing in the structure to get. In a structure with several vault rooms, it is in the one with the hardest lock. Each player rolls their own top prize from it, with a chance of a unique |
| UNIQUE-2 | Every vault structure has three uniques of its own, listed below: one common, one uncommon and one rare. Some are tools or weapons that work the way a real one could, and some are only for looks. Each can be used by whoever holds it |
| UNIQUE-3 | A top prize always pays the structure's ordinary prize, and has a chance of one unique on top: 20% in a Waystation, Customs House or Mint, 25% in a Bank, 30% in a Deep Reserve and 50% in a Black Treasury. Of the uniques found, 60% are the common one, 30% the uncommon and 10% the rare. Each top prize a player takes from one kind of structure with no unique in it adds 5 points to their next chance there, until they find one |
| UNIQUE-4 | Once its lock is open and before it is opened, coloured light moves around the prize chest and tells the player what to expect. An ordinary prize is one white ring that turns once every 4 seconds, over a low hum. A unique or a Deed is two purple rings that cross each other and turn once every 1.5 seconds, over a rising chime. The light surrounds the chest and is not a beam. The rings are drawn as part of the chest, not as particles |
| UNIQUE-5 | Opening the prize chest plays an opening animation, then a loot screen that shows each item turning slowly with its name. An ordinary prize takes 1.5 seconds and a chord. A unique takes 3 seconds: the lid shakes, light spills out of it, and the unique rises on its own before the rest is shown. Any key skips to the items, and taking damage closes the screen with the items safe in the chest |
| UNIQUE-6 | The first time a player finds each unique is a moment of its own: a distinct sound, and a notice that unrolls at the top of the screen for 5 seconds, after the loot screen closes, with the item, its name, and how many of the 18 uniques they have found. It plays once per unique for each player. Later finds keep the light, the animation and the loot screen. A Deed, a Seal and a Fence-only part each get the same moment the first time, and are not counted as uniques |
| UNIQUE-7 | The chest holds the same roll however often it is looked at, as any box does (HEIST-46). The roll is made when its lock opens, or for each other player when they first come within 16 blocks of it unlocked, and each player sees the light for their own roll |

| Structure | Common | Uncommon | Rare |
|---|---|---|---|
| Waystation Strongroom | **Toll Keeper's Cap.** A head item for looks | **Road Warden's Cosh.** A cosh (GUN-13) that knocks out for 180 seconds instead of 120, with 400 durability | **Pocket Watch.** Carried, it shows the time spent in the current visit and that vault's time limit (COOP-11) under the heat panel |
| Tidewatch Customs House | **Harbour Master's Coat.** A chest item for looks | **Smuggler's Case.** A loot bag that looks like luggage, so carrying it is no tell for a disguised player (WAYS-5) | **Boarding Hook.** A grappling hook (KIT-5) that reaches 32 blocks instead of 24, with 256 uses |
| The Old Mint | **Engraver's Loupe.** Held in the other hand while picking, it adds 20% to the pick's hint reach | **Recut Die.** Carried, it strikes the Order's stamp off, so a Fence launders 2 stolen emeralds into 1 instead of 3 | **Gilding Kit.** Fitted to any gun, it plates the metal in gold, the only way to get a gold gun. It takes no mod slot, changes only its looks and comes off again |
| The Bank | **Banker's Waistcoat.** A chest item for looks | **Diamond Drill Bit.** Carried by the player who places a thermal drill, it cuts the drill's time by a third. 4 uses | **Cashier's Pistol.** A pocket pistol with a suppressor built in, which takes no slot and never wears out |
| The Deep Reserve | **Reserve Mask.** A dark mask with a sculk pattern, which works as a heist mask (KIT-3) | **Padded Haul Bag.** A loot bag that holds 150 weight, and slows its carrier at 100 and 130 instead of 50 and 80 | **Drill Muffler.** Carried by the player who places a thermal drill, it makes the drill raise heat to stirring instead of alarm, and take half as long again. 3 uses |
| The Black Treasury | **Skeleton Key** (HEIST-36) | **Whisper Pick** (HEIST-49) | **Vault Crown** (HEIST-50) |

The cap, the coat and the waistcoat give the armour of the same leather piece and can be dyed. The mask works as KIT-3 says. The Drill Bit and the Drill Muffler work together, so a drill with both takes its usual time and raises heat only to stirring. Both work on a safe (COOP-9) as on a door, and each drill placed spends one use of each one carried. A unique that a setting rules out gives its share to the structure's other two. A Fence buys uniques (FENCE-12), so a second copy is still worth finding.

#### Keeping A Vault

| Requirement | Statement |
|---|---|
| HEIST-37 | A top prize also has a chance of a Deed, `deedChance`, 5% by default. It records the structure whose prize chest rolled it, and belongs to that structure |
| HEIST-38 | Using a Deed on that structure's vault door, at quiet heat, retires the structure. Only that structure's Deed works, and it may be used on a later visit |
| HEIST-39 | Retiring turns every shell block into an ordinary vanilla block, stops its guards, traps, and re-arming, and lifts its ward |
| HEIST-40 | Retiring turns each sealed vault door into an ordinary door with a built-in lock of its metal, and gives the player using the Deed one key per door |
| HEIST-41 | Deposit boxes not yet taken from are lost when a structure retires, while rescue boxes stay, and the player is warned before confirming |
| HEIST-42 | Deeds can be turned off. Off, a Deed does nothing |

#### Enemies

| Requirement | Statement |
|---|---|
| HEIST-33 | The Counting Order is an illager faction, the criminals who guard what illagers stole from villages. Its members are the Turnkey, the Bellringer, the Clerk, the Bailiff, and the Auditor, and they use illager voices |
| HEIST-34 | The Auditor is the Black Treasury's boss, with 200 health and 10 damage. Each stolen emerald the player carries, up to 256, adds 1.5 health and 0.04 damage, and each player after the first, up to 5 in all, adds half as much health again |
| HEIST-59 | Every bell has a pull a Bellringer can reach on foot, on a route that crosses the room so a player can stop him. A short ring at the pull swings the bell. A blocked Bellringer stands down, and a cut pull looks cut |
| HEIST-60 | A Bailiff stands at his post until he is alerted to a player (AWARE-7) or the structure reaches alarm, then walks after them until they die or leave. He never sprints or leaps, so a sprinting player escapes and a player who stops is caught. With no player inside, he walks back |
| HEIST-61 | A Bailiff's heavy armoured tread is heard through walls at short range |
| HEIST-62 | Each Counting Order member has its own walk, idle actions, action or attack, hit reaction, and death |
| HEIST-63 | Every attack has a wind up a player can read, and its hit lands when the animation shows it |

#### More To A Heist

These fill the gaps between planning and payout: getting a downed friend out, new security to beat, and a payoff screen worth earning.

| Requirement | Statement |
|---|---|
| COOP-1 | **Downed.** A player inside a ward who would die, with a crewmate standing inside the same ward, is downed instead, after any totem of undying. Downed, they crawl at 30% speed, in water and while falling too, for 30 seconds, or 45 as Muscle, can fire a one-handed gun where they look and can do nothing else, climbing, rising in powder snow, hopping out of water, gliding and picking things up included. A crewmate holding use on them for 3 seconds, or the interact key with a gun in hand (AIM-2), revives them at 6 health. Letting go starts the 3 seconds again, and the time downed runs on meanwhile. A downed player has 10 health that nothing heals, and dies when it or the time runs out. When the time runs out, whoever put them down gets the kill. A Nightborn vampire is never downed this way, as Nightborn has its own rules for them. `downedEnabled` turns it off |
| COOP-2 | Guards attack a downed player as any other, but nothing hurts them for the first half second. A player alone in a ward is never downed. Disconnecting while downed is a death. When no crew member in the ward is left standing, every downed member dies at once. A crew member helpless under Nightborn's own rules is not standing and can revive nobody |
| COOP-3 | **Weather and time.** A noise made where rain is falling and the sky can be seen is heard 75% as far. This covers every heard-at range: guns, explosions, grenade bursts and noisemakers. The vanilla sound of a blast keeps its range. Snow and dry biomes give no cover. At night, a guard outdoors sees less far, as AWARE-2 says |
| COOP-4 | **Shift change.** Guard posts change at in-game dawn and dusk for 30 seconds, while half of them stand empty: 10 seconds to walk off, 10 empty and 10 to walk back. The halves take turns, the smaller one first. A guard who is alerted, searching or checking a noise stays, and nothing changes at alarm or above or with nobody within 32 blocks |
| COOP-5 | **Pickpocketing.** Sneak within 1.5 blocks of an unaware Counting Order member and hold use for 40 ticks to take one thing. A Turnkey has a staff key half the time. With a wax tablet in the other hand, it takes an impression instead (PLAN-9). Otherwise it rolls `gameplay/pickpocket` once: 1 to 3 stolen emeralds 60% of the time, 4 to 8 gold nuggets 25%, a lockpick 10% and a gold lock 5%. Each player can take one thing from each member once per run. Pickpocketing is a crime (HEIST-11), and draws notice from the victim too if he can see them (AWARE-2) |
| COOP-6 | **Watcher eyes.** A Ledger Eye is a wall block that watches for crimes as AWARE-2 says, sweeping 90° every 4 seconds. A wire kit turns it off in 3 seconds as Engineer or 6 without, and a redstone jammer turns it off while jammed. Breaking one is a crime. It has no recipe and drops nothing |
| COOP-7 | **Guard hounds.** Bank, Deep Reserve and Black Treasury runs hold 1 to 2 Counting Order hounds. A hound smells a player within 6 blocks through walls and barks, which adds heat as 5.1 lists. Cooked meat thrown near it distracts it for 20 seconds, and a sleep dart puts it to sleep |
| COOP-8 | **Pings.** A rebindable key, the middle mouse button by default, marks the block or creature the player looks at within 128 blocks for their crew for 10 seconds, at most once a second |
| COOP-9 | **Safes.** Bank, Deep Reserve and Black Treasury runs hold one combination safe. Its dial has 3 numbers from 0 to 39. Turning it with a stethoscope in the other hand gives a click at each right number. Without one, a thermal drill opens it in 90 seconds and raises heat as it does on a door (HEIST-24). It rolls `gameplay/vault_safe` once per player: 8 to 14 stolen emeralds and 2 rolls of the vault's hardest box table |
| COOP-10 | **Heist summary.** When a player leaves a ward having taken anything, a vanilla-style screen shows the time inside, the heist clock, the approach (REWARD-5), the result (REWARD-2), any unique found, times downed, kills, knock-outs, boxes opened, emeralds taken, plan bonus, contract bonus, crew cuts and skill experience (TREE-14), all for that visit. The approach is shown as a style and never as a grade. The total counts up as a moment of its own (REWARD-6). It opens once the success visual has played. Any key closes it |
| COOP-11 | **Elite challenges.** Each vault has 3: a getaway with the heist clock under its time limit (Waystation 6 minutes, Customs House 8, Mint 10, Bank 14, Deep Reserve 16, Black Treasury 20), nobody downed or killed, and all the loot (REWARD-2). Each one met pays a 10% bonus (SHARE-9). All three in one run grant that vault's elite advancement |
| COOP-12 | **Records.** The game keeps each player's best getaway time on the heist clock, and most stolen emeralds taken in one run by their getaway, per vault type as statistics, shown on the summary screen |

#### Building The Structures

| Requirement | Statement |
|---|---|
| HEIST-64 | In every variant, biome, and rotation, every room and fixture can be reached on foot from a way in, apart from an alarm lamp hung out of reach, and guards can walk every route a player can. Guards walk and stand on floors, stairs and slabs, and never on furniture such as a table, desk, counter, chest or bed |
| HEIST-65 | A stair rises one block per run and meets the ground at any site. A door joins two different spaces, unless the building has another way in round it, and a pair of leaves has nothing between them |
| HEIST-66 | A shut shutter or cage closes what it guards, so no walkable route gets round it. The way out HEIST-19 keeps is the one exception |
| HEIST-67 | Every structure looks like a real building its owners could use. Nothing floats, no barrier stands without a reason, and no shell or jacket shows above ground without a building around it. Every fixture is visibly held up by something real: a lamp by a bracket, chain or mounting that meets it and the wall or ceiling, and a bell rope by the bell, ring or pulley it hangs from, with no gap at either end. No tree stands within 8 blocks of a vault structure's main door, or in the 5 block wide path 16 blocks out from it. Every floor block of a vault room a player can stand on has a block light of at least 7 until the alarm, and every deposit box and the prize chest at least 10 |
| HEIST-68 | Every room can be named by looking at it, and every structure holds lore books and a room built around a story |
| HEIST-69 | A structure's decorative blocks, which do not include bell pulls, have no effect on play, sit in the creative tab, and drop nothing when broken |

#### A New Inside Every Run

The building stays where it is, but its insides change every run, so casing and prep matter every time. The outer building, its siting, the reinforced shell and the main door stay fixed.

| Requirement | Statement |
|---|---|
| ROLL-1 | Each vault template marks room sockets inside its shell. Each socket has a pool of at least 3 room variants in `heistcraft:vault_rooms/<vault>/<socket>`, and each run fills each socket from its pool |
| ROLL-2 | Each vault has at least 2 places its vault room can stand, and each run picks one and which way its door faces |
| ROLL-3 | Each room variant marks box spots. Counting ordinary, prize and bonus boxes together, a vault usually has 4 in a Waystation, 6 in a Customs House, Deep Reserve or Black Treasury, 7 in a Mint and 17 in a Bank. Each run places from 2 fewer to 2 more than that and picks which carry box locks as HEIST-74 says |
| ROLL-4 | Each room variant marks 1 to 3 guard posts and its patrol routes. A run fills 60% of the posts, rounded up, and picks one route per patrol |
| ROLL-5 | A run places tripwires, bell pulls, alarm lamps and watcher eyes at marked spots in the room variants it chose, and opens side entries as WAYS-2 says |
| ROLL-6 | Each player's top prize is rolled from `gameplay/vault_prize/<vault>`, and its unique from the vault's own data, which lists its uniques, their rarity and the chance UNIQUE-3 gives |
| ROLL-7 | A run is rolled from the world seed, the structure's position and its run counter, which starts at 0 and rises by 1 at each re-arm. The same run always builds the same blocks |
| ROLL-8 | A structure re-rolls when it re-arms (HEIST-30), and only while no player is nearby (ROLL-12). It rebuilds its interior through the restore path HEIST-51 already uses, after the rest of the restore, and moves any dropped items and anything stashed in a container inside to the rescue box at its entrance (HEIST-35), or to its entrance where it has none. Items left at the entrance never despawn |
| ROLL-9 | Every room variant, in every socket it can fill, passes the structure audit twice: with every spot kept, and with every box, every post and all but one route of each patrol dropped. The audit also draws 256 whole rolls per vault type and walks each distinct choice of rooms among them, and walks every other arrangement of the vault's own pieces once with a rolled interior. The real-terrain site check (#210) walks one roll for each socket the vault room can stand in. Every room in a socket shows the same outside face, so only the vault room's place changes what meets the terrain or the rest of the vault. All of it runs in `./gradlew check` |
| ROLL-10 | `interiorRerollEnabled` turns re-rolling off, so a structure keeps its first layout |
| ROLL-11 | Every structure the mod generates repairs itself, so every job can be run again however it was left: its outer building and grounds as well as its interior. A vault, bank or other ward structure repairs when it re-arms, with its re-roll (ROLL-8), and still repairs at re-arm when `interiorRerollEnabled` is off. Any other generated structure, such as a hideout, a Locksmith's shop, a museum or a bullion station, repairs `structureRepairMinutes` after it last lost a block, 10 by default. A repair puts back every block of the structure's template that was broken, burned, blown up or changed, removes blocks players placed in its footprint, except hideout upgrades and Plan Boards, which stay with all they hold, and moves their items and any dropped items to the rescue box at its entrance (HEIST-35), or to its entrance where it has none. A museum's case and relic are not part of this repair, and come back only as JOB-7 says |
| ROLL-12 | A repair never happens while a player is nearby, meaning within the structure's footprint or 32 blocks of it. Then it is put off and tried again every 30 seconds until no player is nearby, so a repair is never seen happening. It carries on after a restart |
| ROLL-13 | `structureRepairEnabled` turns repairs off. A retired structure (HEIST-39) never repairs |

**Not supported:** retiring a structure with another structure's Deed; turning a retired structure back into a vault; breaking into a vault in survival by any means but its sealed door; vaults in chunks that already exist; a Bellringer ringing a bell any way but by its pull.

**Enforcement:** the server owns heat, suspicion, the seal, every failsafe, each run's roll, each player's share, the result of a run, and which uniques a player has found. It tells a client the colour of its own prize chest's light and nothing else about what is inside. A client cannot report that it was unseen.

### 5.2 Get Through A Locked Door Without The Key

**Actor:** the player without the key.

Holding a lockpick, the player right-clicks a locked door. By default this opens the minigame, where the player aims the pick to find a hidden sweet spot and turns the lock. With the minigame off, a timer scaled by the lock's metal runs while the player stays near the door with the pick in hand, and they do not need to keep holding use. In both modes a picking animation plays for everyone who can see them. On success the lock is unlocked and stays on the door.

| Pick | Rated for | Durability | Comes from |
|---|---|---|---|
| Lockpick | Copper | 24 | Crafting, locksmiths, loot |
| Steel Pick | Iron | 16 | A Fence |
| Master Pick | Diamond | 10 | A Fence, and rarely deep vault loot |
| Whisper Pick | Diamond | 24 | The Black Treasury |

| Pick against lock | Effect |
|---|---|
| Matched or better | The lock's own numbers, below. A better pick than needed adds 4 degrees of hint reach each side |
| One tier under | A sweet spot about half as wide, two thirds of the hint reach, the bar fills about 1.5 times as fast |
| Two or more under | A one degree sweet spot, 2 degrees of hint reach, the bar fills in 2 ticks |

The pick turns through 180 degrees. A lock's own numbers, for a pick matched to it:

| Lock | Sweet spot, in degrees | Hint reach, in degrees each side | Bar fills in | On the timer |
|---|---|---|---|---|
| Gold | 21 | 40 | 24 ticks | 40 ticks |
| Copper | 13 | 28 | 18 ticks | 60 ticks |
| Iron | 7 | 7 | 15 ticks | 100 ticks |
| Diamond | 5 | 6 | 14 ticks | 160 ticks |

| Requirement | Statement |
|---|---|
| PICK-1 | Picking difficulty scales across the metal tiers from gold, through copper, iron, and diamond, to netherite |
| PICK-2 | A netherite lock cannot be picked at all, and an attempt fails immediately with feedback rather than running a timer that can never succeed |
| PICK-3 | Picking is either the interactive minigame, where the player aims the pick to find a hidden sweet spot and turns the lock to test it, and whose sweet spot width, hint reach, and strain limit are set by the lock's metal tier and the pick's rating, or, with the minigame off, a timed attempt whose duration is set by the tier |
| PICK-4 | The picking player is shown progress for the duration of the attempt: how far the lock turns and the strain building in the minigame, or the action bar on the timer |
| PICK-5 | A lockpick wears as a tool, and wear stays on the pick. A full strain bar breaks the pick outright. A worn pick starts an attempt with the share of durability it has already lost shown on the bar, so the bar has less room to fill, in step with the durability it has left. Strain never eases during an attempt, except by the Fence's one use item for it. Abandoning an attempt costs four. Strain left when the player opens the lock, abandons it, or disconnects spends that share of the durability left, rounded up, so only a clean pick costs nothing. An attempt ended by something other than the player, such as an operator changing the picking settings, costs nothing. A creative player's pick never wears |
| PICK-18 | When a pick breaks, a snap animation plays and the next pick loads for another try at the same sweet spot, preferring one of the same kind. With no picks left the attempt ends |
| PICK-19 | Unworn picks of one kind stack to 16. A pick that takes wear leaves its stack and becomes a single item with a durability bar, as a tool does |
| PICK-20 | The picking screen shows how many lockpicks the player has for this lock |
| PICK-6 | Success sets the lock to unlocked and leaves it attached to the door, consuming nothing but the wear PICK-5 sets |
| PICK-7 | Moving away, switching items, or the door being opened or broken ends the attempt cleanly |
| PICK-8 | A player disconnecting mid-attempt leaves no residual state |
| PICK-9 | A picking animation plays for the picking player and for every other player who can see them |
| PICK-10 | The animation runs for the duration of the attempt and stops when it ends, however it ended |
| PICK-11 | A client cannot suppress its own picking animation |
| PICK-12 | Picking can be disabled independently of locks |
| PICK-13 | The interactive minigame replaces the timer against the same server-side validation, and a server can fall back to the timer |
| PICK-14 | The server holds the solution and validates every attempt. The client renders and sends input only |
| PICK-15 | Any pick can try any lock but netherite, on the terms the table above sets, whether the lock is a player's or a vault's |
| PICK-16 | The server reads the rating from the held pick, so a client cannot claim a better one |
| PICK-17 | While no Fence can be found, because vaults or the Fence are off, a master locksmith sells Steel and Master Picks at 32 and 64 emeralds |

**Not supported:** picking a netherite lock; picking without a lockpick; picking invisibly; a client declaring an attempt successful; picking a door that carries no lock.

**Enforcement:** the server. The attempt, its duration, its outcome, and the animation are all server-driven, because a client that can declare a lock picked is trivially exploitable.

### 5.3 Fence Stolen Goods

**Actor:** the player.

Honest villagers are afraid to be caught with the stamped emeralds a vault pays, and refuse them. The player finds a hidden hideout under a village, where a Fence takes stolen emeralds and sells the gear for the next vault, so small vaults pay for what opens big ones.

| Level | Comes after |
|---|---|
| Novice | Nothing |
| Apprentice | A Customs House or Mint |
| Journeyman | A Bank |
| Expert | A Deep Reserve |
| Master | Two Deep Reserve top prizes, from one structure or two |

What each level sells is under The Fence's Shelf below. The Fence's contacts and hideout upgrades are in 5.12.

| Requirement | Statement |
|---|---|
| FENCE-1 | A trade with any villager refuses a stolen stack, in the trade screen and through autofill |
| FENCE-2 | A Fence is paid in stolen emeralds only, and pays in them for the loot they buy (FENCE-12). Goods they sell are never stamped |
| FENCE-3 | A Fence launders stolen emeralds into ordinary ones, 3 for 1, up to 32 ordinary ones between restocks, so a player is never stuck with them |
| FENCE-4 | A Fence levels by selling goods. They reach Apprentice after sales worth 34 stolen emeralds, which is about two Waystations, and each later level after 60 more. Laundering teaches nothing. `fencePriceScale` scales their prices, not how fast they learn |
| FENCE-5 | With `vaultsEnabled`, `stolenOnly` or `fenceEnabled` off, stolen emeralds spend anywhere, and a Fence still standing takes both kinds |
| FENCE-6 | A Fence's offers follow `vaultsEnabled` and `drillEnabled`. With vaults off they drop survey maps, drills, Blueprints and laundering, and keep the rest of their shelf. With `wantedEnabled` off they do not lower wanted levels. With `skillsEnabled` off they do not make a player forget skills. With `gunsEnabled` off they sell no guns, ammo or gun mods |
| FENCE-7 | With `vaultsEnabled` and `fenceEnabled` on, `hideoutChance` of newly generated villages hold one hideout, in the village's style, in plains, desert, savanna, snowy, and taiga villages |
| FENCE-8 | A hideout is reached by a hidden way down from an ordinary building, with a clue above ground. It stays dry and survives a raid |
| FENCE-9 | A hideout holds one persistent Fence, who never despawns, and their job site block, which has no recipe, sits in the creative tab, and drops nothing when broken |
| FENCE-10 | With vaults or the Fence off, a new village has no reachable hideout and no Fence. Fences already in the world keep trading |
| FENCE-11 | Hideouts are added without overriding vanilla's village data, and a data pack can change them |
| FENCE-12 | A Fence sells the goods of a level once they have reached that level (FENCE-4) and the player has taken the top prize of a structure named beside it, or of a harder one, which is any lower in the structure table in 5.1. A level whose named structures are all turned off, or any level with `vaultsEnabled` off, needs only the Fence's own level. Novice goods are open to everyone. A Fence also buys what only a heist can bring: a museum relic for 24, and a unique (UNIQUE-2) for 16 if common, 32 if uncommon and 64 if rare, from a player who has taken a top prize from that unique's structure. What a player has robbed is remembered for them and holds at every Fence |
| FENCE-13 | Every text about a Fence, in the guidebook and elsewhere in the game, fits their lore: ties to the Counting Order, feared by villagers, and in hiding from the Order. It can hint at why they do it, and never gives an answer. The fear is told in the writing only, and villagers do not act differently near a Fence |
| FENCE-14 | A Fence looks like an illager and uses illager voices for every sound they make, trading included. Only the look and the voice are an illager's. In everything else, a Fence behaves as a villager trader does: they never attack, illagers and iron golems treat them as they treat a villager, and they do not count as a raider |

#### The Fence's Shelf

Prices are in stolen emeralds, scaled by `fencePriceScale`. A Fence restocks as a villager does. Between restocks they sell 1 each of soft boots, the signet, a lowered wanted level and forgetting skills, 2 each of Steel Picks, Master Picks, thermal drills and each survey map, and 4 of everything else.

| Fence level | Item | Price |
|---|---|---|
| Novice | Lowering a wanted level | 8, 16 or 32, by level (WANTED-5) |
| Novice | Forgetting every skill, for all points back | 16 (TREE-6) |
| Novice | Rope cutters | 8 |
| Novice | Blueprint | 2 |
| Novice | Survey map to a Customs House | 12 |
| Novice | Survey map to a Mint | 14 |
| Novice | Service pistol | 12 |
| Novice | Cosh, heist mask, crowbar, noisemaker (4), flare gun | 4 each |
| Novice | 24 standard pistol rounds | 2 |
| Novice | Gun oil | 2 |
| Novice | Crew's Notebook | 1 |
| Apprentice | Steel Pick | 28 |
| Apprentice | Survey map to a Bank | 30 |
| Apprentice | Pocket pistol, tranquilliser pistol | 10 each |
| Apprentice | Revolver | 16 |
| Apprentice | Suppressor | 12 |
| Apprentice | Paint marker, throwing knives (8), grappling hook, chest rig, saddlebags, wax tablet | 6 each |
| Apprentice | 24 subsonic or rubber pistol rounds | 3 |
| Journeyman | Master Pick | 50 |
| Journeyman | Thermal drill | 48 |
| Journeyman | Lock oil. Empties the strain on a lock once, by itself, when it passes 75% | 20 |
| Journeyman | Survey map to a Deep Reserve | 44 |
| Journeyman | Glass cutter | 14 |
| Journeyman | Pump shotgun | 20 |
| Journeyman | Submachine gun | 28 |
| Journeyman | Redstone jammer, fibre wire | 14 each |
| Journeyman | Frag, flash or smoke grenade | 3 each |
| Journeyman | Breaching charge, caltrops (8), wire kit | 6 each |
| Journeyman | 4x scope, drum magazine, quick release | 14 each |
| Journeyman | 12 breaching shells | 6 |
| Journeyman | Automatic sear | 16 |
| Expert | Soft boots. Sprinting in them adds no noise heat | 40 |
| Expert | Manacles. Used on a Bellringer, they hold him still for 10 seconds, once | 30 |
| Expert | Carbine | 36 |
| Expert | Net launcher, harpoon gun, gas launcher | 18 each |
| Expert | Sticky bomb, sleep gas grenade | 5 each |
| Expert | Detonator | 10 |
| Expert | Heavy suppressor, match grade barrel, marksman stock | 18 each |
| Expert | 24 armour-piercing or hollow-point rounds | 6 |
| Expert | Rifled barrel | 18 |
| Master | Survey map to a Black Treasury | 60 |
| Master | Fence's signet, a trophy | 64 |
| Master | Marksman rifle | 48 |
| Master | 8x scope, sculk lens | 24 each |
| Master | Precision bolt | 20 |

Each deposit box, except in a Waystation, has a 5% chance to hold one mod that only the Fence sells, each as likely, from the vault's Fence level or below: Apprentice for a Customs House or Mint, Journeyman for a Bank, Expert for a Deep Reserve and Master for a Black Treasury. Each top prize in a Mint, Bank or Deep Reserve has a 25% chance of one Fence-only part, each as likely, from the parts 5.9 lists for that structure.

**Not supported:** hideouts in existing villages; a villager becoming a Fence; a stolen stamp on goods a player did not steal.

**Enforcement:** the server owns trades and the stolen stamp.

### 5.4 Plan A Heist

**Actor:** the player without the key.

Planning is optional, and a planned run is safer and pays 15% more. A blind run is always possible. The player cases a vault with a Blueprint, marks its guards, and takes the plan to a Plan Board, where the crew leader picks an approach and a role for each member.

| Requirement | Statement |
|---|---|
| PLAN-1 | A Blueprint is crafted from a map, a feather and an ink sac, or bought from the Fence for 2 stolen emeralds. It binds to the first vault structure its holder enters the ward of, and shows that structure's name |
| PLAN-2 | A Blueprint records what its holder sees. A room is cased when the holder has a clear line of sight to its centre from within 12 blocks for 2 seconds. A cased room shows its name, its doors and box locks with their metals, its box count, guard posts, bell pulls, tripwires, watcher eyes (COOP-6), and any side entry, marked open or bricked up |
| PLAN-3 | Using a Blueprint opens a map screen of the structure's cased rooms, drawn as a blueprint: light blue lines on blue paper |
| PLAN-4 | Casing follows HEIST-11: looking is not a crime, and casing from outside the ward adds no heat |
| PLAN-5 | Looking through a spyglass at a Counting Order member for 1 second, with a Blueprint in the other hand, marks him. A marked guard is outlined through walls for every crew member for `markSeconds`, 60 by default, and his patrol route is drawn on the Blueprint |
| PLAN-6 | A Blueprint goes out of date when its structure re-arms. It then shows "Out of date" and records nothing until it is used to start a new casing, which clears it |
| PLAN-7 | A Plan Board is crafted from 4 paper, 4 sticks and a map. Placing a cased Blueprint on it opens the plan screen. The crew leader picks the approach, the way in, the way out, a role for each crew member and a gear checklist, then commits the plan. A crew holds one committed plan per structure |
| PLAN-8 | A heist follows its plan when every crew member went in by the planned way on the visit in which the heist clock started and on every visit after it, and, while the clock ran, heat never reached alarm for Ghost, or no crew member's cover was blown for Con. A heist that follows its plan pays every crew member a bonus of `planBonus`, 15% by default (SHARE-9) |
| PLAN-9 | Prep jobs are optional. Each gives one advantage that lasts until the structure re-arms, listed below |

| Prep job | How | Advantage |
|---|---|---|
| Uniforms | Rob a tax caravan (JOB-1) | Each of its 4 escorts drops a Counting Order uniform when knocked out or killed |
| Key impression | Hold a wax tablet (KIT-10) against a guard's key ring for 3 seconds while pickpocketing him (COOP-5) | At the Locksmith's Bench, the impression and an iron ingot make one staff key for that structure. It opens every staff door there until the structure re-arms |
| Duty roster | Take the Duty Roster book from a Clerk's desk in the structure or from a caravan | The Blueprint shows when the next shift change (COOP-4) comes |
| Bullion run | Rob a minecart bullion run (JOB-8) | 2 breaching charges, on top of the bullion |

**Enforcement:** the server decides when a room is cased, what a Blueprint records, and whether a run followed its plan.

### 5.5 Rob With A Crew

**Actor:** the player without the key, and their crew.

A crew plans and robs together. Roles are not classes: a player gets a role's perk only when the committed plan gives them that role and they carry its kit.

| Requirement | Statement |
|---|---|
| CREW-1 | A crew is 1 to `crewMaxSize` players, 4 by default. The first player to place a Blueprint on a Plan Board leads it. Others join by using that board within 8 blocks while the leader's plan screen is open |
| CREW-2 | `/heistcraft crew` has `create`, `invite <player>`, `join <member>`, `leave`, `kick <player>` and `list`, at permission level 0. Only the leader can invite and kick |
| CREW-3 | A crew lasts until it is disbanded. When the leader leaves, the member who joined first leads. Crews persist across restarts |
| CREW-4 | Inside a structure, crew members see each other's name tags through walls within 64 blocks, share spyglass marks and pings (COOP-8), and see each other's state under the heat panel: fine, downed or out |
| CREW-5 | A player holds one role per committed plan. Its perk applies only while they carry its kit anywhere in their inventory |
| CREW-6 | Two-player moments are built into templates: a twin keyhole lock whose two keyholes, 6 blocks apart, must both turn within 20 ticks; a portcullis winch that holds the gate up while use is held and drops it 1 second after release; a pressure plate that holds a door open while pressed |
| CREW-7 | Every two-player moment has a solo path. A twin keyhole lock can be picked alone as diamond, taking twice as long. A winch can be jammed for 10 seconds with a wire kit. A pressure plate is held down by a dropped item stack, as vanilla plates are |

| Role | Kit | Perk |
|---|---|---|
| Mastermind | Blueprint | Their spyglass marks last 120 seconds instead of 60 |
| Locksmith | Any lockpick and a stethoscope | Picking's sweet spot is the nearest width to 20% wider and always at least one step wider, and picks snap 25% less often. A pick far under the lock stays shut |
| Lookout | Spyglass | Marks reach 96 blocks, and a marked guard shows which way he is looking |
| Engineer | Wire kit (KIT-11) | Jams a shutter for 10 seconds, turns off a watcher eye in 3 seconds and cuts a tripwire in 1. Without the role, a wire kit does the same at twice the time |
| Muscle | 3 or more pieces of iron armour or better, worn | Defends a drill from 12 blocks instead of 8 (HEIST-24), and stays downed 15 seconds longer (COOP-1) |
| Wheelman | A saddle, boat or minecart in the inventory | Their mount, boat or cart carries one extra loot bag (SHARE-5) |

#### Fair Loot For Crews

Each player still rolls their own loot, but the rolls shrink as the crew grows, so a crew of four takes twice what one player takes, not four times. Crew-only boxes make up the difference for teams that work together.

| Crew size | Each member's share | Crew total, against one player |
|---|---|---|
| 1 | 100% | 100% |
| 2 | 75% | 150% |
| 3 | 60% | 180% |
| 4 | 50% | 200% |
| 5 or more | 45% | 225% for 5 |

| Requirement | Statement |
|---|---|
| SHARE-1 | The roll count of a deposit box, a barracks locker, a safe, a job's strongbox and the bonus pool, and the getaway payout (HEIST-76), its emeralds included, are multiplied by the share for the player's crew size in `crewShareScale`. So is what a safe or a job's strongbox pays as a set amount, rounded to the nearest whole item and never below 1. The bonus pool is scaled the same whether it comes from the bonus box or a locker. A fractional roll becomes the chance of one more roll. A box pays fewer emeralds because it rolls fewer times: the size of a stack it does roll is not cut a second time. The top prize itself, Seals and Deeds are not scaled, and neither are rescue boxes and pickpocketing |
| SHARE-2 | Crew size is the number of crew members who have been inside the structure's ward for at least 60 seconds of the current run. Anyone the player was crewed with in the ward, or turned the twin keyholes with, keeps counting until the next re-arm, or until a vault nobody robbed has stood empty for `rearmDays`, so leaving the crew does not raise a share. A player who worked with nobody is a crew of 1 |
| SHARE-3 | A share counts only for a crew member who was inside the ward for at least 60 seconds of the run. Until then an ordinary, top or bonus box, a locker, a safe or a strongbox stays shut for them and says how many seconds are left. A player with no crew never waits |
| SHARE-4 | A crew box stands behind a twin keyhole lock (CREW-6), and every vault holds one. Opening it rolls `gameplay/vault_crew` once, at full share, for each player inside the ward at that moment who opened its lock or is in the crew of someone who did. Anyone else finds nothing in it until the next re-arm, and cannot spend it for the others. A player in creative mode gets a roll of their own that does not count as the crew's |
| SHARE-5 | A loot bag is crafted from 3 leather, 2 string and an iron ingot, and holds up to 100 weight. Heavy loot, any item with a weight of 10 or more, can be carried only in a loot bag. Weights are data in `heistcraft:loot_weight`: a gold ingot 4, a gold block 36, an item in the `heistcraft:top_prizes` tag 25, a museum relic 25, and a unique 1, so a player can always carry one out. An item with no weight listed weighs 64 divided by its stack size, from 1 to 8. The rule holds inside a structure that has not been retired, for players who are not in creative mode: heavy loot goes from a box or the floor straight into a carried bag with room, and stays where it is without one. A bag cannot hold another bag or a bundle, and does not go in a bundle or a shulker box |
| SHARE-6 | A player carrying a bag over 50 weight moves 10% slower, and over 80 weight 25% slower and cannot sprint. The weight of every bag carried adds up. A bag can be thrown up to 8 blocks with use, for a crewmate to catch, and keeps everything in it |
| SHARE-7 | A player can rob a vault again on each run after it re-arms, for the full take. A re-arm empties and locks every box again, or leaves them with no lock while `locksEnabled` or `lockpickingEnabled` is off |
| SHARE-8 | The server owns every roll and every split. A client never reports its own share |
| SHARE-9 | The plan bonus, each elite challenge and a contract each pay a percentage of the stolen emeralds the player took in that run up to their getaway, from its deposit boxes, crew box, prize chest, lockers, safe or strongbox, and getaway payout. Each is worked out on that sum before any bonus, so bonuses add together and never multiply, and each is rounded to the nearest whole emerald. The plan bonus and elite challenges are paid as stolen emeralds with the getaway payout. The plan bonus leaves out anything taken before the plan was committed |

**Enforcement:** the server owns crews, roles, every roll, and every split.

### 5.6 Shake Off A Wanted Level

**Actor:** the player without the key.

Each player has a wanted level from 0 to 3 that follows them out of the vault. It is the Counting Order that wants them, not the villages it steals from. Only crimes a witness saw count, and a mask keeps the thief unknown.

| Level | Earned by | What happens to that player |
|---|---|---|
| 0 | Nothing seen, or every crime done masked | Nothing |
| 1 | Any crime seen by a witness while unmasked | The Order knows their face. Unless they wear a heist mask or an intact disguise, its members' awareness of them fills twice as fast (AWARE-5), in every structure |
| 2 | Seen taking a top prize, or seen killing a guard | As level 1, and each squad that answers an alarm they raise has one more Turnkey |
| 3 | A failsafe ran while they were in the ward, or a level 2 offence while already at 2 | As level 2, and bounty parties hunt them |

| Requirement | Statement |
|---|---|
| WANTED-1 | A witness is a Counting Order member who sees a player commit a crime (AWARE-7). A crime is any act HEIST-11 lists done inside a job's ward |
| WANTED-2 | A player wearing a heist mask in the head slot is never identified. A crime they commit raises structure heat as usual and never their wanted level |
| WANTED-3 | A level falls by one after `wantedDecayDays`, 2 in-game days by default, with no new seen crime. It falls twice as fast while the player is more than 1000 blocks from where the level was last raised. Each night slept through in their Safe House Bed (HIDE-1) takes one more day off the wait |
| WANTED-4 | Identification records the player's 4 armour slots and their mount. Changing at least 2 of the 4 armour items, out of sight of every witness, lowers the level by one, once per level |
| WANTED-5 | A Fence lowers the level by one for 8 stolen emeralds at level 1, 16 at level 2 and 32 at level 3 |
| WANTED-6 | At level 3, every `bountyIntervalMinutes` of real time, 20 by default, a bounty party of 1 Bailiff and 3 Turnkeys spawns on the surface 64 to 96 blocks from the player and hunts them. A party gives up when the player is more than 160 blocks away for 60 seconds, or when the level falls |
| WANTED-7 | No bounty party spawns within 48 blocks of the player's respawn point, in the Nether or the End, or on Peaceful difficulty |
| WANTED-8 | Wanted levels are per player. A crewmate's crimes never raise another player's level |
| WANTED-9 | The level shows as 1 to 3 small bell icons beside the hotbar, and nothing at 0. A raised level plays the klaxon once, quietly |
| WANTED-10 | `wantedEnabled` turns it all off, and `bountyPartiesEnabled` turns off only the parties. The server owns every level |
| WANTED-11 | Robbing or fighting the Counting Order never costs a player anything with villagers or iron golems: no higher prices, no refused trades and no attacks. Stealing from a village is another matter (5.11). Hurting a villager or an iron golem is answered as vanilla answers it, and never changes a wanted level |

**Enforcement:** the server owns every wanted level and every bounty party.

### 5.7 Gear Up For A Heist

**Actor:** the player without the key.

Heist gear opens approaches rather than adding damage. Each item but the uniform has one recipe, and most are also on the Fence's shelf from the level shown. Guns, stealth weapons and explosives follow in 5.8.

| ID | Item | Made from | What it does | Fence |
|---|---|---|---|---|
| KIT-1 | Noisemaker | A note block and 4 iron nuggets make 4 | Thrown like a snowball, rings for 3 seconds where it lands. Guards within 16 blocks walk to it as they do to noise at stirring (HEIST-14). Adds no heat | Novice |
| KIT-2 | Counting Order uniform | Not crafted. A Turnkey or Clerk knocked out drops one every time, and one killed drops one 25% of the time | Chest slot, armour 3, 120 durability. Disguises its wearer (WAYS-4) | Never sold |
| KIT-3 | Heist mask | 3 leather and a dye, dyeable like leather armour | Head slot, armour 1. Keeps the wearer unknown (WANTED-2) and hides their name tag from players outside their crew | Novice |
| KIT-4 | Crowbar | 3 iron ingots in a diagonal line | Opens a sewer grate in 4 seconds, and a block a data pack tags as a supply crate in 1. Strikes for 5 as a weapon. 250 durability | Novice |
| KIT-5 | Grappling hook | A crossbow, a tripwire hook and 4 string | Fires up to 24 blocks at a block edge in sight and pulls its user up to it in under 1 second. 2 second cooldown, 64 uses | Apprentice |
| KIT-6 | Breaching charge | A TNT, an iron ingot and a slimeball | Placed on a weak wall, bursts after 4 seconds, opens that wall and hurts creatures as TNT of power 2 does, breaking no other block. Raises heat to alarm | Journeyman |
| KIT-7 | Caltrops | 4 iron nuggets make 8 | Thrown, covers 3 by 3 blocks for 60 seconds. A creature that walks on them gets Slowness II for 3 seconds | Journeyman |
| KIT-8 | Chest rig | 4 leather, 2 string and an iron ingot | Carried, opened like a bundle. Holds 8 stacks of rounds, shells and grenades. Reloads draw from it first (AMMO-5) | Apprentice |
| KIT-9 | Saddlebags | 4 leather and 2 chests | Put on a saddled horse, donkey or mule. It carries 2 loot bags (SHARE-5) | Apprentice |
| KIT-10 | Wax tablet | A honeycomb and a paper | Takes a key impression (PLAN-9) | Apprentice |
| KIT-11 | Wire kit | 2 iron nuggets, a redstone and a string | Engineer's kit (CREW-5). 64 uses | Journeyman |
| KIT-12 | Glass cutter | A diamond, an iron ingot and a slimeball | Held against a glass block or pane for 2 seconds, takes it out whole and gives it to the player. Held against a museum case for 8 seconds, opens it (JOB-4). No guard hears it. It does not cut reinforced shell, doors or hatches. 32 uses | Journeyman |

The Uniforms prep job (PLAN-9) is the one exception to KIT-2: a tax caravan's escorts drop a uniform when killed as well as when knocked out.

**Enforcement:** the server owns every use of gear, and what it opens.

### 5.8 Fight With Guns

**Actor:** the player without the key.

#### Every Weapon Works On Every Target

Guns, stealth weapons and explosives work on every living mob in the game, vanilla or added by another mod, and on other players:

- Vanilla mobs, villagers, illagers, piglins and other mods' mobs all take damage, bleed, can be knocked out, slept, netted and wired
- Players are hit by every weapon when the server's PvP is on. A knock-out, sleep dart or net on a player blacks out or slows their screen for the same time a guard would be out
- Bosses (the Ender Dragon, the Wither, the Warden, the Auditor) take damage but cannot be knocked out, slept, netted or wired
- Dismemberment follows the body shape: humanoid mobs and players lose parts as in Nightborn, and a body shape the mod does not know only bleeds. Which mobs can be maimed is data, so other mods can add theirs
- Shooting a villager or an iron golem angers villagers and golems as any attack does in vanilla, and never changes a wanted level (WANTED-11)

#### Guns

HeistCraft's guns are modern: cartridges and quick reloads, on the same model as Nightborn's guns. They handle the way players expect of a modern gun: attack fires, holding use aims down the sights, and R reloads. A gun can be fired from the hip or aimed, and each looks, moves and shoots differently. Every stat below is the default in that gun's data file, `heistcraft:guns/<gun>.json`, so the data file is the one place a gun is defined.

| Requirement | Statement |
|---|---|
| GUN-1 | A shot is a fast projectile, never an instant hit. It flies at 8 blocks a tick from a pistol, a revolver or a submachine gun and 12 from a carbine or rifle, falls 0.01 blocks a tick per tick, stops at the first solid block not in `gb_guns:penetrable` (AIM-13), and never breaks a block. Shotgun pellets fly at 6 |
| GUN-2 | A shot deals full damage out to its true range, then falls evenly to nothing at its spent range |
| GUN-3 | Attack fires. Holding attack fires again at the gun's fire interval on an automatic gun, and once per press on the others |
| GUN-4 | Aiming and hip fire follow AIM-1 to AIM-14 below. Spread is the gun's aimed value while it is aimed and its hip value while it is not, adjusted by AIM-3, AIM-5 and AIM-6. It is the moving value while the shooter moves unaimed, while they jump, and for 20 ticks after being hit, aimed or not, as in Nightborn's GEAR-15 |
| GUN-5 | Each shot kicks the view up by the gun's recoil, which settles back over 6 ticks |
| GUN-6 | A one-handed gun fires from the main hand, or from the other hand when the main hand holds a one-handed gun too (AIM-11). Two-handed guns fire only while the other hand is empty |
| GUN-7 | A hit on the head zone (Nightborn's GORE-7) deals 1.5 times damage, or 2 times from a marksman rifle |
| GUN-8 | A shot costs 1 durability. Guns are mended with iron ingots or by combining two of the same gun |
| GUN-9 | `gunDamage` scales every gun's damage, 100% by default |

| Gun | Hands | Feeds | Damage | Fire interval | True and spent range | Spread aimed, hip and moving | Recoil | Reload, partial and empty | Heard at | Durability |
|---|---|---|---|---|---|---|---|---|---|---|
| Service pistol | One | 12 pistol rounds | 6 | 4 ticks, semi | 24 and 48 | 1°, 3° and 5° | 2° | 1.2 s and 1.6 s | 48 | 600 |
| Pocket pistol | One | 2 pistol rounds by hand | 7 | 6 ticks, semi | 10 and 24 | 2°, 4° and 6° | 3° | 2.0 s for both | 40 | 300 |
| Revolver | One | 6 pistol rounds, by hand or speedloader | 10 | 10 ticks, semi | 28 and 56 | 0.5°, 3° and 5° | 6° | 0.6 s a round, 1.5 s with a speedloader | 56 | 800 |
| Pump shotgun | Two | 6 shells by hand | 8 pellets of 2.5 | 16 ticks, pump | 6 and 20 | 6°, 8° and 12° cone | 8° | 0.7 s a shell | 64 | 500 |
| Submachine gun | Two | 30 pistol rounds | 3 | 2 ticks, automatic | 16 and 32 | 2°, 4° and 8° | 1° a shot | 1.8 s and 2.4 s | 56 | 900 |
| Carbine | Two | 20 rifle rounds | 8 | Bursts of 3, 2 ticks apart, 8 ticks between bursts | 40 and 80 | 0.5°, 3° and 5° | 2° a shot | 2.0 s and 2.6 s | 64 | 900 |
| Marksman rifle | Two | 5 rifle rounds | 18 | 30 ticks, bolt | 96 and 192 | 0.1°, 5° and 8° | 10° | 2.5 s and 3.2 s | 80 | 500 |

Against the Counting Order (Clerk 12 health, Bellringer 16, Turnkey 24 with 2 armour, Bailiff 44 with 14 armour and 4 armour toughness): a service pistol drops a Clerk in 2 body shots and a Bellringer in 1 headshot and 2 body shots. Under vanilla's armour rule a Bailiff takes 15 pistol body shots, or 6 armour-piercing carbine rounds (armour-piercing rounds count his armour as a quarter).

#### Aiming Down The Sights And Handling

These are the mechanics players expect from a modern shooter, mapped to Minecraft's keys. All of it lives in the shared `guns` module (LINK-1), so Nightborn's guns handle the same way once they move onto it (grabartley/minecraft-nightborn#632). Each gun's values are in its data file. Every gun in this section and in Stealth Weapons and Fun And Utility Guns follows it.

| Gun | Aim time | Move speed aimed | Sprint to fire | Draw |
|---|---|---|---|---|
| Service pistol, pocket pistol, revolver | 4 ticks | 100% | 3 ticks | 6 ticks |
| Submachine gun | 5 ticks | 75% | 3 ticks | 10 ticks |
| Pump shotgun | 6 ticks | 60% | 4 ticks | 10 ticks |
| Carbine | 6 ticks | 50% | 5 ticks | 10 ticks |
| Marksman rifle | 8 ticks | 40% | 6 ticks | 14 ticks |

The tranquilliser pistol, paint marker, flare gun and redstone jammer use the service pistol's row and spread. The net launcher, harpoon gun and gas launcher use the pump shotgun's row and its spread. They fire one projectile, so the shotgun's 8° pellet cone does not apply to them. What is left is 0° when still, aimed or not, and up to 4° on the move. The Ledger Gun is a revolver.

| Requirement | Statement |
|---|---|
| AIM-1 | With a gun in the main hand, attack fires and holding use aims down the sights. Releasing use stops aiming. `aimToggle` (UI-6) makes one press of use start aiming and the next stop. Attack and use never break, place or use a block or a creature while a gun is in the main hand |
| AIM-2 | An interact key, rebindable, O by default, uses the block or creature the player looks at as an empty hand would, so a player with a gun out can open a door, press a button or pick up a body. It stands in for use in every gesture, held or sneaking ones too: sneak and interact picks up or puts down a body (QUIET-4), and holding interact pickpockets (COOP-5). Knocking (KNOCK-1) needs an empty hand |
| AIM-3 | Aiming raises the gun to the eye over the gun's aim time, longer by 1 tick with a 4x scope or 2 ticks with an 8x scope. Over that time the view zooms to 1.25 times, or to the optic's zoom, and spread moves evenly from the hip value to the aimed value. Lowering takes the same time. A shot fired part way uses the spread reached so far |
| AIM-4 | While aiming, the crosshair is hidden and the gun's sights or scope show where the shot goes. While not aiming, the crosshair shows the current spread and opens as it grows |
| AIM-5 | While aiming, the shooter moves at the gun's aimed move speed and cannot sprint. Walking while aimed doubles the aimed spread, still never more than the hip value |
| AIM-6 | Each hip shot adds 0.5° of spread, up to the gun's moving value, and spread shrinks back by 4° a second. Aimed shots add none. A shotgun's pellet cone grows and shrinks the same way |
| AIM-7 | Each shot kicks the view up by the gun's recoil (GUN-5) and to one side by a random amount up to a quarter of it. Upward kick is the same every shot, so it can be learned and pulled down. Sneaking scales both by 0.75 |
| AIM-8 | While sprinting, the gun is lowered. Pressing attack or use stops the sprint, and the gun fires or aims once its sprint to fire time has passed |
| AIM-9 | A gun cannot fire for its draw time after it is selected or picked up into the hand. Switching away is instant |
| AIM-10 | Aimed through a 4x or 8x scope, the view sways slowly. Holding the sprint key while aimed holds the breath, since sprinting is not possible while aimed: the sway stops for up to 5 seconds, then returns, and breath cannot be held again for 3 seconds |
| AIM-11 | With a one-handed gun in each hand, attack fires the main hand gun and use fires the other. Neither can be aimed, and each keeps its own hip spread |
| AIM-12 | Attack with an empty gun plays a dry click, and a second press starts a reload. With a gun in each hand (AIM-11), use does the same for the other hand's gun, and clears its jam. R reloads the main hand gun first, then the other |
| AIM-13 | A shot passes through a block in the `gb_guns:penetrable` tag, which holds glass, glass panes, leaves, the vanilla wooden doors, trapdoors, fences and gates, and this mod's wood and glass door and hatch styles, losing 20% of its damage each time, through at most 2. It breaks nothing. Every other block stops it (GUN-1). A breaching shell's slug stops at the first door it hits (LOCK-20) |
| AIM-14 | An inspect key, rebindable, I by default, plays the gun's inspect clip. A bash key, rebindable, Y by default, strikes with the gun for 3 damage from a one-handed gun or 4 from a two-handed one, with knockback, once every 20 ticks |

**Not supported:** switching a gun's fire mode, since each gun is built for one; aim assist.

#### How A Gun Feels

A gun is a powerful tool and never feels like an ordinary one. Every gun should be satisfying to fire. All of this lives in the shared `guns` module (LINK-1), so Nightborn's guns get it too, and each gun's flash, casing and sounds come from its data file.

| Requirement | Statement |
|---|---|
| FEEL-1 | Each shot shows a muzzle flash at the barrel, in first and third person, sized by the gun. A flash hider or suppressor removes it. A shot leaves one thin wisp of pale smoke at the barrel, at most a quarter of a block wide and 40% opaque, which rises and is gone in 10 ticks. While aiming, no smoke is drawn over the middle third of the screen |
| FEEL-2 | A gun that ejects a casing throws one to the side on each shot, or on each pump or bolt for those guns, and a revolver drops its spent casings on reload. A casing bounces, clinks on the block it lands on and fades after 3 seconds |
| FEEL-3 | A shot that hits a block plays an impact sound and throws particles that fit the block's material: stone chips, wood splinters, metal sparks with a ricochet, glass, dirt or sand puffs, and a splash on water. A sleep dart throws the particles but plays none of these impact sounds |
| FEEL-4 | A hit on a creature or player plays a short hit confirm sound to the shooter and marks the crosshair for 6 ticks, with a stronger version for a headshot and another for a kill. While aiming, the mark shows at the centre of the screen |
| FEEL-5 | Each shot shakes the shooter's view a little, scaled by the gun's recoil, on top of the kick in GUN-5. Explosions shake the view of players near them. `cameraShake` (UI-6) sets how strong it is |
| FEEL-6 | A shot passing within 2 blocks of a player who did not fire it plays a near-miss crack to that player. A sleep dart makes no crack |
| FEEL-7 | A shot fired under a roof has a short, tight echo. One fired in the open has a long tail. The far fire sound (ART-3) is what players beyond 32 blocks hear |
| FEEL-8 | A gun is never clunky. It answers a press at once, and drawing, aiming, firing and reloading run smoothly into each other, with a sound and an animation for each (ART-2, ART-3) |

**Enforcement:** the server decides every shot, hit and kill, and tells clients which effects to draw. Clients draw flashes, casings, particles, shake and sounds only.

#### Stealth Weapons

"Unaware" is as the domain model defines it. For a thrown knife, the attack comes from where it was thrown. A mob's back is its body's, not its head's.

| ID | Weapon | Made from, at the bench | What it does | Fence |
|---|---|---|---|---|
| GUN-10 | Fibre wire | 4 string and 2 iron nuggets | Hold use within 2 blocks of an unaware target for 40 ticks. Both are held still, then the target dies with no sound. Letting go sooner frees the target unhurt and costs no use. A target the wire does not kill, such as one saved by a Totem of Undying, goes free. Either way the target now knows you are there: a guard or other watcher is alerted, and anyone else stays aware of you for 5 seconds. The struggle is fighting, a crime (HEIST-11). On a player it deals 20 damage. 32 uses | Journeyman |
| GUN-11 | Throwing knife | An iron ingot and a stick make 4 | Thrown 20 blocks. Deals 6, or 12 to an unaware target. Silent, stacks to 8, and is picked back up. After 20 blocks it drops to the ground and hurts nobody. A knife slowed by water sinks, hurts nobody and can be picked up | Apprentice |
| GUN-12 | Tranquilliser pistol | Frame, short barrel, trigger group | One dart, 24 blocks true range, 1.5 second reload. A mob sleeps for 60 seconds. A player gets Blindness and Slowness IV for 5 seconds. Darts: an arrow and a fermented spider eye make 4 | Apprentice |
| GUN-13 | Cosh | 2 leather, an iron ingot and a stick | One blow knocks an unaware target out for 120 seconds. An aware target takes 3. 200 durability | Novice |

#### Fun And Utility Guns

Each fires one round and reloads in 2 seconds unless stated.

| Gun | Made from, at the bench | Heard at | Durability |
|---|---|---|---|
| Redstone jammer | Frame, short barrel, trigger group, a comparator | 8 blocks | 200 |
| Net launcher | Frame, long barrel, trigger group, spring, a lead | 16 blocks | 200 |
| Harpoon gun | Frame, long barrel, trigger group, stock, a lead | 16 blocks | 200 |
| Paint marker | Frame, short barrel, trigger group, spring, a glass bottle | 8 blocks | 400 |
| Flare gun | Frame, short barrel, trigger group, a flint | 32 blocks | 150 |
| Gas launcher | Frame, long barrel, trigger group, stock, 2 copper ingots | 24 blocks | 200 |

| ID | Gun | Ammo, at the bench | What it does | Fence |
|---|---|---|---|---|
| GUN-14 | Redstone jammer | Jammer dart: a redstone, a copper ingot and an arrow make 2 | Cuts all redstone power within 6 blocks of where the dart lands for 600 ticks: lamps go dark, shutters and tripwires stop, powered rails carry nothing. A shutter that is due to fall falls once the jam ends. A guard who sees a lit lamp go dark (AWARE-3) raises heat to stirring | Journeyman |
| GUN-15 | Net launcher | Net: 4 string and a slimeball | Pins a target for 80 ticks within 16 blocks. A pinned creature cannot move or act. A pinned player cannot move or climb on anything, but can still fight. A Bailiff's raised shield stops a net from the front, as it stops a bullet. A boss is slowed by 50% instead. The net opens as it flies, and catches anything it touches that no wall is in the way of. A net that hits nothing is lost, and so is a net slowed by water | Expert |
| GUN-16 | Harpoon gun | Harpoon: an iron ingot and a string, picked back up | Within 24 blocks, pulls a creature no wider than 2 blocks, an item or a loot bag towards the shooter at 0.8 blocks a tick. Fired at a block, then at a second block within 24, it strings a zipline that carries a player at 0.6 blocks a tick for 120 seconds. Use either end to ride. The line needs a clear path between the two harpoons, and both drop when it comes down. A harpoon slowed by water sinks and can be picked up | Expert |
| GUN-17 | Paint marker | A dye makes 8 paint pellets. Holds 16 | Marks a creature for `markSeconds` (PLAN-5) | Apprentice |
| GUN-18 | Flare gun | Flare: a paper, a gunpowder and a glowstone dust make 2 | The flare lights its landing spot at level 15 for 30 seconds and gives Glowing to creatures within 6 blocks. A watcher that sees it (AWARE-3) from within 8 blocks is blinded for 2 seconds (AWARE-10). The light goes when the flare does | Novice |
| GUN-19 | Gas launcher | Sleep gas grenades (BOOM-4) | Throws a grenade 32 blocks | Expert |
| GUN-20 | The Auditor's Ledger Gun | Pistol rounds | A golden revolver, dropped by the Auditor, one per player per kill. Damage 12, otherwise a revolver. Each kill of a hostile mob with it drops 1 stolen emerald, up to 16 per player per in-game day. Has no recipe | Never sold |

#### Explosives

Hold use to pull the pin and cook, release to throw up to 24 blocks. Grenades stack to 16, sticky bombs to 8.

| ID | Item | Made from, at the bench | What it does | Fence |
|---|---|---|---|---|
| BOOM-1 | Frag grenade | An iron ingot, 2 gunpowder and a tripwire hook | Bursts 60 ticks after the pin, as an explosion of power 2.5. Creatures within 5 blocks with a clear line take 4 more and a limb roll (GORE-1) | Journeyman |
| BOOM-2 | Flashbang | An iron ingot, a gunpowder and a glowstone dust | Bursts after 40 ticks. Within 8 blocks, players facing it get Blindness and Nausea for 4 seconds, and mobs see nothing for 4 seconds | Journeyman |
| BOOM-3 | Smoke grenade | An iron ingot, a gunpowder and a charcoal | A cloud of radius 4 for 400 ticks that blocks sight. Nothing inside it is seen | Journeyman |
| BOOM-4 | Sleep gas grenade | An iron ingot, a gunpowder and a phantom membrane | A cloud of radius 4 for 100 ticks. Mobs inside sleep for 60 seconds. Players inside get Blindness and Slowness IV for 5 seconds | Expert |
| BOOM-5 | Sticky bomb | A TNT, a slimeball and a redstone | Sticks to the block or creature it hits, and to minecarts, boats and wagons, moving with them. Waits until its detonator fires it, as an explosion of power 3 | Expert |
| BOOM-6 | Detonator | An iron ingot, a copper ingot, a redstone torch and a button | Sneak and use with a sticky bomb in the other hand to link it, up to 5 bombs. Use fires every linked bomb within 64 blocks | Expert |
| BOOM-7 | All explosives | | Never break a reinforced shell or a sealed vault door (HEIST-3). Outside a ward they break blocks as TNT does, by `explosivesBreakBlocks`, on by default. Inside a ward they break nothing, by `explosivesBreakBlocksInWard`, off by default. Every explosion raises heat to alarm | |

A breaching charge is placed only on a weak wall, and breaks no other block, inside a ward or out (KIT-6). Opening a weak wall (WAYS-3) is not breaking blocks under BOOM-7: a breaching charge or a sticky bomb opens one inside a ward whatever `explosivesBreakBlocksInWard` says.

#### Ammo, Reloading And Cleaning

Modern guns keep Nightborn's model of ammo and wear on the item, without priming, ramming or heavy fouling.

| Ammo | Fits | Effect against standard |
|---|---|---|
| Standard | All | As the gun's stats |
| Subsonic | Pistol and rifle rounds | 80% damage. Heard at half the gun's range. With a suppressor, players hear it at 4 blocks and nobody reacts (QUIET-1) |
| Hollow point | Pistol and rifle rounds | 125% damage to a target with no armour, 75% to one with any. Twice the limb roll chance |
| Armour piercing | Rifle rounds | The target's armour counts as a quarter. Shields do not block it |
| Rubber | Pistol rounds and shells | 50% damage. A mob brought to 0 health is knocked out for 120 seconds instead of dying. A player cannot be killed by it and is left at 1 health |
| Breaching shell | Shells | One slug, 10 damage. A wooden or iron door hit within 4 blocks loses its lock, which breaks, and swings open if it has room to (LOCK-20). Never a sealed vault door. Heard at 80 |
| Tracer | Rifle rounds | Draws its path for 2 seconds. A watcher who sees the path (AWARE-3) is alerted to the shooter (AWARE-6) |
| Silver | All | Counts as silver for Nightborn through `c:ammunition/silver` (LINK-4) |

| Requirement | Statement |
|---|---|
| AMMO-1 | A gun stores, on the item, its loaded rounds, the chambered round, its ammo type, its fitted mods and its wear, so all of it stays with the gun when it is dropped, traded or stored |
| AMMO-2 | A gun holds its own rounds, up to the capacity in its table. There are no magazine items: the Magazine mod slot (extended, drum, quick release) is how a gun holds more or reloads faster. Rounds dropped on a gun in the inventory load it, as Nightborn fills a gun with gunpowder |
| AMMO-3 | Reload is a rebindable key, R by default, which reloads any gun that is not full, or a second press of attack on an empty gun (AIM-12). Reloading takes rounds of the gun's loaded type first, then any type that fits. A partial reload keeps the chambered round, so the gun holds one more |
| AMMO-4 | A player cannot sprint while reloading. Sprinting stops a reload, and a reload of rounds by hand keeps the rounds already loaded. Firing stops a by-hand reload |
| AMMO-5 | A reload takes from a chest rig first, then any carried item in the `c:ammo_carriers` tag, such as Nightborn's cartridge box, then the inventory |
| AMMO-6 | The first `gunCleanShots` shots after cleaning, 60 by default, never jam. After that each shot may jam, at `gunJamStart` 2% rising by 1% a shot to `gunJamMax` 15%. A jam clicks, and one press of attack clears it in 20 ticks. `gunJamsEnabled` turns jams off |
| AMMO-7 | Gun oil is made from a glass bottle, a kelp and a coal, with 16 uses. Held in the main hand with the gun in the other hand, holding use for 60 ticks clears all wear, for one use. Any item in the `c:tools/gun_cleaning` tag, such as Nightborn's cleaning kit, does the same |
| AMMO-8 | A suppressor lasts 150 shots, then becomes a worn suppressor that does nothing until it is rebuilt at the bench with 2 iron ingots |
| AMMO-9 | A gun that goes fully under water jams on its next shot. Rain does nothing |
| AMMO-10 | The tooltip shows rounds loaded and capacity, the ammo type and the fitted mods. A bar under the durability bar shows wear |
| AMMO-11 | While a gun is held, a counter beside the hotbar shows rounds loaded, capacity, the ammo type and the rounds of that type carried. It turns red with 25% or less loaded, and shows the reload key when empty. Text and colour both carry it (A11Y-1) |
| AMMO-12 | The first time a player holds a gun, the action bar names its controls with the player's own keys: fire, aim, reload, interact, inspect and bash. It shows once per player, and the guidebook (5.36) repeats it |

`gunsEnabled` turns guns off: off, guns, ammo and gun mods leave the recipes and the Fence's shelf.

**Not supported:** a shot that hits instantly; a shot that breaks a block; knocking out, sleeping, netting or wiring a boss; magazine items; a separate screen for loading or fitting mods.

**Enforcement:** the server owns every shot, hit, jam, reload and explosion. A client draws the view kick, the zoom, the sway and the shot it is told about. For aiming, the client sends only when the player starts and stops aiming. The server times the aim itself (AIM-3) and works out spread and move speed from it, never from a value the client sends.

### 5.9 Build And Mod A Gun At The Gunsmith's Bench

**Actor:** the player without the key.

#### Weapon Mods

Every gun has mod slots. A fitted mod shows on the gun's model in first and third person, so a crewmate can read a loadout at a glance. Which slots a gun has and which mods fit it live in the gun's data file.

| Requirement | Statement |
|---|---|
| MOD-1 | A gun holds at most one mod per slot. Any mod is fitted by dropping it on the gun in the inventory, anywhere, with no screen. A mod dropped on a gun whose slot is taken swaps in and hands back the old one. A mod that does not fit the gun is refused with a sound and a line naming the guns it fits |
| MOD-4 | A gun placed alone in the bench grid lists each fitted mod beside the output, as BENCH-3 lists matching recipes. Picking one takes it off and gives it back as an item |
| MOD-2 | Mod effects multiply the gun's stats and stack across slots |
| MOD-3 | A mod marked bench-made is crafted at the bench. The rest come only from the Fence or vault boxes |

The Auditor's Ledger Gun takes every mod the revolver does. The tranquilliser pistol and the fun and utility guns take a red dot and finishes.

| Slot | Mod | Effect | Fits | Source |
|---|---|---|---|---|
| Muzzle | Suppressor | No reaction to the sound (QUIET-1). Players hear it at 8 blocks, or 12 from a rifle. 95% damage. Wears out after 150 shots | Service pistol, SMG, carbine, marksman rifle | Fence |
| Muzzle | Heavy suppressor | No reaction to the sound (QUIET-1). Players hear it at 4 blocks, or 6 from a rifle. 90% damage. Wears out after 300 shots | Carbine, marksman rifle | Fence |
| Muzzle | Compensator | 60% recoil. Heard 8 blocks further | Service pistol, shotgun, SMG, carbine | Bench-made: 2 iron ingots, a copper ingot |
| Muzzle | Flash hider | No muzzle flash, so a guard more than 16 blocks away who did not see the shooter cannot place them | Carbine, marksman rifle | Bench-made: 2 iron ingots, a coal |
| Muzzle | Choke | Pellet cone 60%, aimed, hip and moving | Shotgun | Bench-made: 2 iron ingots |
| Optic | Red dot | Aimed spread 70% | All but the pocket pistol | Bench-made: an iron ingot, a glass pane, a redstone |
| Optic | 4x scope | Aim zoom 4 times | Revolver, carbine, marksman rifle | Fence |
| Optic | 8x scope | Aim zoom 8 times | Marksman rifle | Fence |
| Optic | Sculk lens | Aim zoom 2 times. While aiming, outlines living creatures within 16 blocks through walls | Carbine, marksman rifle | Fence |
| Underbarrel | Laser | Hip and moving spread 60%. A watcher who sees the beam (AWARE-3) is alerted to the shooter (AWARE-6) | Service pistol, shotgun, SMG, carbine | Bench-made: an iron nugget, a redstone, a glass pane |
| Underbarrel | Flashlight | The interact key (AIM-2), pressed while looking at nothing it could use, toggles a light of level 12 ahead. Shone at a watcher within 8 blocks, blinds it for 20 ticks (AWARE-10) | Service pistol, shotgun, SMG, carbine | Bench-made: an iron ingot, a glowstone dust |
| Underbarrel | Grip | 75% recoil | Shotgun, SMG, carbine | Bench-made: 2 sticks, a leather |
| Underbarrel | Bayonet | Bash (AIM-14) deals 6 | Shotgun, carbine | Bench-made: an iron ingot, an iron nugget |
| Magazine | Extended | 150% capacity: pistol 18, SMG 45, carbine 30, rifle 8 | Service pistol, SMG, carbine, marksman rifle | Bench-made: 3 iron ingots |
| Magazine | Drum | 200% capacity. Reloads take 150% as long, and the holder moves at 90% | SMG, carbine | Fence |
| Magazine | Quick release | Reloads take 70% as long | Service pistol, SMG, carbine | Fence |
| Barrel | Long | 130% true and spent range. Heard 8 blocks further | Revolver, shotgun, carbine, marksman rifle | Bench-made: a long barrel |
| Barrel | Short | 70% true and spent range. Counts as concealed (Stock: Folding) | Revolver, shotgun | Bench-made: a short barrel |
| Barrel | Match grade | Aimed spread 50% | Carbine, marksman rifle | Fence |
| Stock | Folding | The gun is concealed: holding it adds no suspicion (WAYS-5) until it is fired or aimed | Service pistol, shotgun, SMG | Bench-made: 2 iron ingots |
| Stock | Padded | 70% recoil | Shotgun, carbine, marksman rifle | Bench-made: a stock, a wool |
| Stock | Marksman | Aimed spread 70%, aim zoom plus 0.5 | Carbine, marksman rifle | Fence |
| Finish | Netherite, camo, engraved | Looks only | All | Bench-made: 4 of the material, or a green and a brown dye for camo, an amethyst shard for engraved |

#### The Gunsmith's Bench

The Gunsmith's Bench makes guns, parts, ammo and bench-made mods, and takes mods off guns. Its screen is one vanilla crafting screen with no tabs.

| Requirement | Statement |
|---|---|
| BENCH-1 | The Gunsmith's Bench is crafted from 3 iron ingots across the top, a plank, a smithing table and a plank across the middle, and 3 planks across the bottom. It faces the player who places it |
| BENCH-2 | Using it opens a vanilla-style crafting screen, 176 pixels wide, with a 3 by 3 grid, an output slot, and the player's inventory and hotbar at the bottom. Items left in the grid return to the player when the screen closes, as a crafting table's do. A panel on the left, opened and closed as vanilla's recipe book is and open the first time, lists every bench recipe under six tabs: guns, parts, ammo, mods, explosives, and gear. Recipes the player has the items for come first, and the rest are greyed out with the missing items in red. Clicking a recipe moves its items into the grid |
| BENCH-3 | Its recipes are shapeless: the items can go in any slots. It makes parts, guns, ammo, speedloaders, bench-made mods, stealth weapons, fun guns, explosives and gear marked "at the bench". When the grid matches more than one recipe, every match is listed beside the output slot, as a stonecutter lists its recipes, and the player picks one |
| BENCH-4 | Shift-clicking the output makes as many of the picked recipe (BENCH-3) as the grid allows, as a crafting table does, so a stack of rounds is one click |
| BENCH-5 | Mods are fitted in the inventory (MOD-1) and taken off in the grid (MOD-4). The bench has no mod slots |
| BENCH-6 | A worn suppressor is rebuilt in the grid with 2 iron ingots, into an ordinary suppressor. A worn heavy suppressor comes back as an ordinary one too |
| BENCH-7 | Every bench recipe is data, of the `heistcraft:gunsmithing` recipe type, so a data pack can change it. EMI and JEI show them under one Gunsmithing category, written once (UI-8) |

| Part | Made from | Also from |
|---|---|---|
| Frame | 4 iron ingots | |
| Short barrel | 2 iron ingots, a copper ingot | |
| Long barrel | 3 iron ingots, a copper ingot | |
| Trigger group | An iron ingot, a redstone, a tripwire hook | |
| Spring | 2 iron nuggets | |
| Stock | 3 planks, a leather | |
| Automatic sear | Not crafted | Fence at Journeyman, Bank and Deep Reserve top prizes |
| Rifled barrel | Not crafted | Fence at Expert, Mint and Bank top prizes |
| Precision bolt | Not crafted | Fence at Master, Deep Reserve top prizes |

| Made at the bench | Parts |
|---|---|
| Service pistol | Frame, short barrel, trigger group, spring |
| Pocket pistol | Frame, short barrel, trigger group |
| Revolver | Frame, short barrel, trigger group, 2 iron ingots |
| Pump shotgun | Frame, long barrel, trigger group, stock |
| Submachine gun | Frame, short barrel, trigger group, automatic sear, spring |
| Carbine | Frame, rifled barrel, trigger group, automatic sear, stock |
| Marksman rifle | Frame, rifled barrel, precision bolt, stock |
| Speedloader | An iron ingot, a leather |

Some bench recipes take the same items: the pocket pistol and the tranquilliser pistol, the choke and the folding stock, the compensator and the short barrel, and pistol and rifle rounds. BENCH-3's list of matches is how the player picks.

| Ammo made at the bench | Items in the grid | Makes |
|---|---|---|
| Pistol rounds | A copper ingot, a gunpowder, 2 iron nuggets | 12 |
| Rifle rounds | A copper ingot, a gunpowder, 2 iron nuggets | 6 |
| Shotgun shells | A paper, a gunpowder, 4 iron nuggets | 6 |
| Subsonic | Standard rounds and a slimeball | As many as went in, up to 24 |
| Hollow point | Standard rounds and a flint | As many as went in, up to 24 |
| Armour piercing | Rifle rounds and a diamond | 12 |
| Rubber | Standard pistol rounds or shells and a kelp | As many as went in, up to 24 |
| Breaching shells | Shells and a fire charge | 4 |
| Tracer | Rifle rounds and a glowstone dust | As many as went in, up to 24 |
| Silver | Standard rounds and silver nuggets from any mod in `c:nuggets/silver` | As many as went in, up to 24 |

**Not supported:** two mods in one slot; fitting a mod the gun's data file does not list for it; a bench screen with tabs or mod slots.

**Enforcement:** the server owns every bench recipe, every fitted mod, and what each mod does.

### 5.10 Take Out A Guard Quietly

**Actor:** the player without the key.

Quiet weapons are Ghost tools. Heat still follows HEIST-11: only what is seen or heard counts.

| Requirement | Statement |
|---|---|
| QUIET-1 | An unsuppressed shot always gets a response from whoever hears it, seen or not, and from nobody else. A shot is heard only within its heard-at range, measured from where it was fired. Every Counting Order member within that range reacts at once: Turnkeys run to where it came from, a Bellringer runs for his pull, a Bailiff turns toward it and readies himself, and a Clerk takes cover. Nothing reacts to the sound of a suppressed shot, anywhere, however close |
| QUIET-2 | An unsuppressed shot heard by any Counting Order member inside a ward raises that ward's heat to at least stirring at once, wherever it was fired from. Each heard shot fired inside the ward then adds noise heat without a witness, as loud movement does: 10 from a pistol, revolver or submachine gun, at most 10 a second, and 15 from a shotgun, carbine or rifle. In the Deep Reserve, which has no guards, the sculk hears shots the same way. A shot nothing hears adds no heat. A breaching shell that is heard, or any explosion, raises heat to alarm. At alarm or above, shots add no more heat (HEIST-78) |
| QUIET-3 | A Counting Order member killed inside a ward leaves a body that lasts until the structure re-arms. One knocked out or asleep lies as a body until he wakes |
| QUIET-4 | Sneak and use on a body picks it up. Carrying one, a player moves at 60% speed, cannot sprint, and holds nothing. Sneak and use again puts it down |
| QUIET-5 | A body is hidden when it lies in a space closed by solid blocks on at least 4 of its 6 sides, or under at least 2 blocks of water. A hidden body is never found |
| QUIET-6 | A guard who sees (AWARE-3) a body that is not hidden raises heat by 20 for a dead one or 10 for one knocked out, once per body |
| QUIET-7 | A guard who wakes from a knock-out or sleep raises heat to at least stirring |
| QUIET-8 | A guard who sees (AWARE-3) blood splatter less than 60 seconds old within 8 blocks raises heat to at least stirring |
| QUIET-9 | Anywhere in the world, an unsuppressed shot sends villagers within its heard-at range running for cover and makes passive animals bolt. Iron golems within that range turn toward it, and hostile mobs within it come to look. Nothing further away reacts |

A suppressor stops the reaction to the sound, not to what is seen. A guard who sees the shot fired, is hit by it, or finds a body or blood still reacts (AWARE-6, QUIET-6, QUIET-8). A suppressed shot's heard-at range is only how far players hear it. A worn suppressor does nothing (AMMO-8), so its shots count as unsuppressed. A gadget gun or a dart draws no reaction by sound.

| Action | Heard at | Heat inside a ward |
|---|---|---|
| Fibre wire, cosh, throwing knife, sleep dart | Not heard | None unless seen |
| Suppressed shot with subsonic rounds | 4 blocks, by players only | None unless seen |
| Suppressed shot | 8 blocks, or 12 from a rifle, by players only. With a heavy suppressor, 4 or 6 | None unless seen |
| A gadget gun, GUN-14 to GUN-19 | 8 to 32 blocks, per gun | None unless seen |
| Unsuppressed pistol, revolver or submachine gun | 40 to 56 blocks, per gun | If heard, at least stirring, then 10 a shot, at most 10 a second |
| Shotgun, carbine or marksman rifle | 64 to 80 blocks, per gun | If heard, at least stirring, then 15 a shot |
| Breaching shell | 80 blocks | Straight to alarm if heard |
| Any explosion | 64 to 80 blocks | Straight to alarm |

#### Gore And Dismemberment

Gore and dismemberment follow Nightborn's GORE-1 to GORE-17: blood from where a shot went in, splatter that fades, a lost part at the point of impact, open wounds that bleed, a head lost only on a killing blow, and a client option for Full, Reduced or Off. The code is the shared gore module (LINK-2).

| Requirement | Statement |
|---|---|
| GORE-1 | A gun hit rolls for a lost part at its point of impact. The chance is 20% from a shotgun at 5 blocks or closer with 5 or more pellets landing, a marksman rifle or a frag grenade's shrapnel, 40% from a hollow point from any gun, and 0% from anything else |
| GORE-2 | A killing headshot from a marksman rifle takes the head 50% of the time |
| GORE-3 | Which mobs can lose parts is data. Humanoid vanilla mobs, villagers, illagers, piglins and players are in it. A body shape not in it only bleeds |
| GORE-4 | The Auditor, the Warden, the Wither and the Ender Dragon never lose parts |
| GORE-5 | `dismembermentEnabled` turns lost parts off. `playersCanBeMaimed`, on by default, lets players lose parts, and a player's hit on another player also needs PvP |
| GORE-6 | `goreLevel` is a client option: Full, Reduced or Off, Full by default. It changes only what is drawn, never what happens |

**Enforcement:** the server owns bodies, whether one is hidden or found, and every limb roll. `goreLevel` changes only what a client draws.

### 5.11 Pull Another Job

**Actor:** the player without the key.

Three more jobs join the six vaults. The tax caravan and the bullion run belong to the Counting Order, and the museum belongs to its village. Every job has its own heat value, ward, witnesses and share rules, as a vault does. Where a heist rule says structure, it holds for every job.

For the success rules in 5.1, a job's strongbox or relic counts as its top prize. Taking it is all the loot (REWARD-2). These jobs have no prize chest, no uniques, no getaway payout and no failsafe, so heat above alarm does nothing more.

| Requirement | Statement |
|---|---|
| JOB-1 | **Tax caravan.** Every `caravanIntervalDays` in-game days, 3 by default, a tax wagon leaves a village that has a hideout for another village within 512 blocks, at 0.15 blocks a tick. With no village in reach, none leaves. One that arrives unloads and is gone, with its escort, once no player is within 64 blocks. A Clerk drives it and 4 Turnkeys walk beside it. Its ward is 32 blocks around the wagon and moves with it |
| JOB-2 | When a caravan's heat reaches stirring, the Clerk rings a hand bell. 60 seconds later 4 Turnkeys and a Bailiff arrive from the direction it came |
| JOB-3 | A caravan stops when one of its 2 horses dies or is netted, its path is blocked, or a sticky bomb fires on the wagon. Its strongbox has an iron box lock and rolls `gameplay/caravan_strongbox` once per player: 10 to 16 stolen emeralds and 2 rolls of the iron box table. The Duty Roster (PLAN-9) is in the Clerk's satchel. A caravan that has been stopped does not set off again. It and its escort are gone once no player has been within 64 blocks for 60 seconds |
| JOB-4 | **Village museum.** Its ward is the building and 8 blocks around it. `museumChance` of new plains, desert, savanna, snowy and taiga villages, 10% by default, hold a museum. It shows one relic in a glass case, which can be seen from outside through a window. No Counting Order member works there. By day a villager curator stands by the case and visitors are welcome. By night a villager watchman walks the rooms with a lantern, an iron golem stands guard, and being inside is trespassing |
| JOB-5 | Smashing or cutting the case, breaking any block of the museum, and taking the relic are crimes there too. Villagers who are awake and iron golems are the watchers for every crime in a museum. The case can be opened the two ways below. Under the relic is a pressure plate: lifting the relic trips it and raises heat to alarm, unless the player uses the relic while holding a stack that weighs 25 or more (SHARE-5), such as 25 cobblestone, which is left on the plate in its place |
| JOB-6 | At stirring, the curator or watchman goes to look at the last noise. At alarm, or when a watcher sees the relic taken, which raises heat to alarm, he rings the village bell, and steel shutters drop over every museum door and window but the way out HEIST-19 keeps, for 30 seconds. The museum's golem attacks a thief it is alerted to. A Counting Order uniform is no disguise here. An unsuppressed shot that a villager or golem inside the museum hears adds heat as QUIET-2 says |
| JOB-7 | A relic is one of four, each as likely: a gilded idol, a cracked bell, a painted urn or a founder's sceptre. It is a block a player can put on show at home, or sell (FENCE-12). It is heavy loot, so it needs a loot bag (SHARE-5). When a crew member gets away with the relic, it is a success (REWARD-1) for every crew member who was in the ward for at least 60 seconds and leaves it alive. A museum restocks its case and relic after `rearmDays` |
| JOB-8 | **Minecart bullion run.** Its ward is 32 blocks around the cart and moves with it. Two Counting Order stations generate as a pair, 200 to 400 blocks apart and joined by powered rail, at a spacing of 80 chunks and a separation of 24. An armoured cart runs between them every 12000 ticks at 0.4 blocks a tick, with 2 Turnkeys in guard carts behind it |
| JOB-9 | A bullion cart stops when its rail is broken, its power is jammed (GUN-14), or a sticky bomb fires on it. Its strongbox has a gold box lock and rolls `gameplay/bullion_cart` once per player: 4 gold blocks, which are heavy loot (SHARE-5), and 2 breaching charges. One pair of stations pays each player once every `rearmDays`, or once ever at 0. Until then every cart on that line shows them an empty strongbox, which is not a share. A stopped cart goes on once its rail is whole and no player has been within 64 blocks for 60 seconds, and the next one leaves on time |

| Opening the case | What it needs | How long | What hears it |
|---|---|---|---|
| Smashing it | Anything in hand, or 3 blows with bare hands | One blow | Every villager who is awake and every iron golem within 24 blocks. One of them hearing it raises heat to stirring. Breaking a museum window is heard the same way |
| Cutting it | A glass cutter (KIT-12) | 8 seconds, starting again if the player lets go | Nothing |

`caravanEnabled`, `museumEnabled` and `bullionRunEnabled` turn each job off, and `bullionRarity` scales the bullion run's spacing and separation.

#### Stealing From Villages

Houses in a vanilla village have chests with loot in them. They belong to the villagers, so taking what is inside is theft, and a player who wants it has to do it without being caught. A village that catches a thief holds a grudge, which fades with time, and which the player can make up for.

A **grudge** is a number from 0 to 200 that one village holds against one player. Every villager and iron golem of that village treats the player as if their vanilla reputation were that much lower. A village's own are those within 32 blocks of the bounds it generated with.

| Requirement | Statement |
|---|---|
| VILLAGE-1 | A chest that a village generates with loot in it belongs to that village until it has been emptied and nothing can be given back to it (VILLAGE-6). After that it is an ordinary chest. A chest a player placed never belongs to a village. In a village that already exists, a chest nobody has opened yet belongs to it. A barrel with loot in it counts as a chest. A chest counts as emptied when a player next uses it and finds nothing inside |
| VILLAGE-2 | Taking an item out of a village's chest, breaking or blowing up that chest, and the museum crimes JOB-5 names are thefts from a village. Locking a village's chest or carrying it off with another mod counts as breaking it. Looking inside a chest is not a theft, and neither is moving things about inside it or putting back what was picked up before closing it. A player's own things left in a village's chest belong with it once they close it. Villagers who are awake and iron golems are watchers for these acts, by the rules in AWARE-2 to AWARE-11, with the same markers and wedges. A player is caught when one of them is alerted (AWARE-7). The whole village then knows |
| VILLAGE-3 | Being caught adds to the grudge as the table below says. Vanilla's own rules do the rest: villagers charge more, and iron golems attack a player whose reputation is -100 or lower. Villagers never refuse to trade. All that a player takes from one chest counts as one theft, until 60 seconds pass with nothing taken from it |
| VILLAGE-4 | A player nobody caught pays no price, even after the loot is missed. One caught wearing a heist mask is not recognised, so the village holds no grudge. Instead the nearest villager who is awake rings the village bell, and every iron golem of the village attacks the masked player for 60 seconds, or until they are 64 blocks away from the bounds the village generated with. Leaving the game does not end the chase early. If no golem is within 48 blocks of the bell, one comes, at most once a day in each village. A village with no bell does the same from where the theft was. A golem a player built never attacks a player, as in vanilla, so it does not count |
| VILLAGE-5 | A grudge falls by `grudgeFadePerDay`, 20 by default, each in-game day, whether or not anyone is near the village. One chest is forgotten after 2 days. A relic is forgotten after 7, and golems stop attacking over it after 2. The worst grudge there can be is gone after 10 |
| VILLAGE-6 | A caught thief has 10 minutes to give the loot back: into the chest it came from, onto the relic's plate, or by using it on any villager of that village. The same items in the same number count, even if they are not the same ones. Giving everything back removes what that theft added to the grudge, except the 25 for a museum's case or walls, and golems chasing the player over it, masked or not, stop at once |
| VILLAGE-7 | Good deeds in a village lower its grudge as the table below says. Each villager within 16 blocks shows vanilla's green sparkle when one counts. A grudge never goes below 0, so good deeds cannot be saved up for a later theft. They still earn what vanilla gives for them |
| VILLAGE-8 | The player always knows where they stand. Being caught shows "The village knows what you did", with a villager's refusing sound and angry particles over whoever saw. Golems turning on them shows "The village's golems are after you", with a low clang of iron. A grudge reaching 0 shows "The village has forgiven you", with a villager's agreeing sound. Each shows above the hotbar |
| VILLAGE-9 | A theft from a village never raises a wanted level, since the Order does not care about it |
| VILLAGE-10 | `villageChestsOwned` turns the chest rule off, and every village chest is then free to take from, as in vanilla. It leaves the museum as it is, and a grudge a village already holds goes on fading |

| Caught doing this | Grudge | What it does on its own |
|---|---|---|
| Taking from a village's chest, or breaking one | 25 | Trades cost 2 to 5 emeralds more. Four in a day bring the golems |
| Opening the museum's case, or breaking a block of the museum, once per visit | 25 | The same |
| Taking the relic | 125 in all, with the case | Trades cost 7 to 25 emeralds more, and golems attack on sight |

Being inside a museum at night, or fighting there, adds heat and no grudge. Hurting a villager or a golem is answered by vanilla, on top.

| Good deed in that village | Grudge removed | Most in a day |
|---|---|---|
| Helping to win a raid, by killing at least one raider | All of it | |
| Curing a zombie villager | 50 | |
| Killing an illager who is not in a raid | 10 | 40 |
| Killing any other hostile mob within 16 blocks of a villager | 2 | 20 |
| Trading with a villager | 1 a trade | 10 |

**Not supported:** museums and bullion stations in chunks that already exist; villagers noticing what a hopper takes out of a chest.

**Enforcement:** the server owns each job's heat, its route, and each player's roll, which chests belong to a village, and who was caught.

### 5.12 Take A Contract, Build A Name And Learn New Skills

**Actor:** the player without the key.

A contract board, reputation, hideout upgrades and skill trees give a reason to keep robbing.

| Requirement | Statement |
|---|---|
| CONTRACT-1 | Every hideout has a contract board block, which has no recipe, sits in the creative tab and drops nothing when broken. It offers each player up to 3 contracts of their own, and new ones at each in-game dawn. A player holds one contract at a time, for 7 in-game days from taking it, and can give it up at any board. It fails when the days run out or its modifier can no longer be met. Failing or giving up costs nothing else |
| CONTRACT-2 | A contract names one job within 2000 blocks that the player has not robbed in its current run, or the next caravan to leave a village in that range, and one modifier. It is finished at the player's getaway, and judged on all that happened while the heist clock ran: No kills, no Counting Order member dies. Fast, the clock is under 10 minutes. Clean name, the player's wanted level stays 0. The ledger, bring out the Clerk's ledger, an extra item in that run. Ghost, heat never reaches stirring. Loud, survive the failsafe. A modifier is offered only for a job that can meet it |
| CONTRACT-3 | A finished contract pays a bonus of 50% (SHARE-9), collected from any Fence, and 3 reputation. A museum and a bullion run pay no stolen emeralds, so their contracts pay 12 and 18. `contractBonus` scales all three |
| REP-1 | Each player has reputation, starting at 0. Any heist they take a share from gives 1, and a contract gives 3. It never falls |
| REP-2 | Reputation unlocks contacts at the Fence. At 10, the Forger: a staff key for a named structure without an impression for 12 stolen emeralds, or forged papers for 8, which halve suspicion gain (WAYS-5) for one run. At 25, the Inside Man: for 16, one staff door of a named structure stands unlocked until it next re-arms. At 40, the Armourer: Fence-only mods cost 20% less |
| HIDE-1 | Hideout upgrades are blocks bought from the Fence, which work only inside a hideout. A Fence sells them from Novice, 1 of each between restocks. The Gun Rack, 32 stolen emeralds, holds 8 guns and clears their wear each in-game night. The Planning Table, 24, shows every crew member's Blueprints of one structure merged into one map. The Safe House Bed, 20, sets a respawn point, and sleeping in it helps a wanted level fall (WANTED-3) |

`contractsEnabled` turns contracts off.

#### Skill Trees

Every job teaches a thief something. A player spends what they learn in three trees, one for each approach: **Ghost**, **Con** and **Loud**. They can fill one tree, mix all three, and in time learn everything.

| Requirement | Statement |
|---|---|
| TREE-1 | Each tree has 10 skills and costs 30 skill points to fill. All three are open to every player from the start, and learning from one never closes another |
| TREE-2 | No item, place, trade, role or plan ever needs a skill. A skill makes the player better at something everyone can already do, or adds a move of its own. No skill is tied to an approach, though one that needs a disguise, or guards, does nothing without them. Where a skill changes a number stated elsewhere in this document, the number stated there is without skills |
| TREE-3 | Robbing pays skill experience, as the table below says, by the job and never by the approach. A player is paid in full when their heist succeeds (REWARD-1, JOB-7), as they leave the ward. In a vault structure, a player who opened a deposit box and then dies in the ward, or leaves it without the top prize, is paid a quarter. A run pays a player no more than its full amount, so a quarter already paid comes off the rest. A bullion run pays only when its strongbox does (JOB-9). A contract's experience is paid with the contract, on top of the run's |
| TREE-4 | The first skill point costs 200 experience and each one after costs 1% more than the one before, rounded to the nearest whole number. One Waystation pays the first point. Averaged over the six vaults, filling one tree takes about 14 successful heists, and all three about 56. A player whose points, earned and given (TREE-18), are enough for every skill earns no more |
| TREE-5 | A skill is learned on the skill screen, anywhere and at any time, for its cost in points. It needs the skills named beside it first, each at rank 1 or higher. Ranks are learned in order, and each replaces the one before |
| TREE-6 | Skills are never lost, on death or otherwise. A Fence makes a player forget every skill and gives back every point spent, for the price in 5.3. This empties the power bar, and cooldowns go on |
| TREE-7 | A passive needs no key. A power is used from the power bar, which has five slots with a rebindable key each: R, G, V, B and N by default. On the skill screen the player drags a power onto a slot, drags one slot onto another to swap them, and drags a power off to clear its slot. A power on no slot cannot be used. A power just learned goes to the first empty slot from the second on, then to the first slot, and stays off the bar if it is full. While the player holds a gun that is not full, a key shared with reload only reloads (AMMO-3) |
| TREE-8 | A power costs nothing but its cooldown, and what its row says. It cannot be used while downed, picking a lock, carrying a body, or held still by another player or creature. If it has no target or a condition is not met, it is not used, no cooldown starts, and the action bar says why. Using one is not a crime, a tell or a noise unless its row says so. Effects end on death or disconnecting. Cooldowns run in game time and go on through both |
| TREE-9 | A power never works on a player. In the skill tables, a guard is a Turnkey, Clerk or Bellringer who is not in a bounty party. A power never works on a Bailiff, the Auditor, a hound or a bounty party unless its row names them, and no Ghost or Con power that acts on guards works on a Bellringer running for his pull. A guard counts as alerted while he is alerted to any player |
| TREE-10 | A skill that heals, or changes damage dealt or taken, does so only inside a job's ward or while a bounty party hunts the player, and never changes damage between players. A change to how a gun handles, or to how far the player can fall, works anywhere. Gun handling changes only for HeistCraft's guns |
| TREE-11 | Cuts to the same number from skills, roles, uniques, gun mods and forged papers multiply together, and never take away more than 80% in all. A skill or unique that sets a number to 0 is not held to this |
| TREE-12 | No skill raises what a job pays |
| TREE-13 | The skill screen opens with a rebindable key, K by default, and is titled Tricks Of The Trade. It is drawn as a blueprint pinned to a workbench, in the style of the plan screen, and is never a plain menu. Each tree is a band read left to right, Ghost over Con over Loud, with its approach's emblem (REWARD-4). A skill sits one column right of the deepest skill it needs. Its line is drawn in chalk, lights up once the skill is learned, and crosses no skill and no line it is not joined to. Hovering a skill shows its rank, what the next rank does in real numbers, its cost and what it needs. The top of the screen shows free points, points spent, and a bar of experience toward the next point. The power bar sits at the bottom. The points and the power bar stay in place while the trees scroll by mouse wheel, scrollbar or keys, and the screen zooms out as one piece only where it would not fit otherwise |
| TREE-14 | The heist summary (COOP-10) shows the experience a visit paid, filling its bar. Experience paid on death, or with a contract, shows above the hotbar instead, after the respawn if there is one, as "+50 skill experience" with its own number. A new point plays a short rising chime, `heistcraft:skill_point`, and shows "You learned something" above the hotbar, with the skill screen's key |
| TREE-15 | Skills, their ranks, costs, needs and places on the screen are data. The server checks TREE-13's layout rules when it starts, and logs any skill that breaks them |
| TREE-16 | With Nightborn installed, one key opens one skill screen with a tab for each mod the player has a tree in. The power bar has a page of five slots for each mod, on the same five keys, and a rebindable key, full stop by default, turns the page. Experience, points and skills stay separate, and neither mod's skills change the other's |
| TREE-17 | `skillsEnabled` off, no skill works, no experience is paid, and the skill key says "Skills are off in this world". What a player has learned is kept for when it is turned on again. `skillXpScale` scales all experience paid |
| TREE-18 | `/heistcraft skills points <player> <amount>` gives a player points, which do not raise the cost of the next one, and `/heistcraft skills reset <player>` makes them forget every skill at no cost. Both need operator permission level 2 |

| Job | Skill experience |
|---|---|
| Waystation Strongroom | 200 |
| Tidewatch Customs House | 300 |
| The Old Mint | 400 |
| The Bank | 600 |
| The Deep Reserve | 700 |
| The Black Treasury | 900 |
| Tax caravan | 100 |
| Village museum, minecart bullion run | 200 |
| A finished contract | 150 |

**Ghost.** Nobody ever knows the player was there.

| Skill | Kind | Cost by rank | Needs | Cooldown | What it does |
|---|---|---|---|---|---|
| Light Feet | Passive | 1, 1, 2 | None | | Sprinting adds 25%, 50%, then 75% less heat, and the player falls 1, 2, then 3 blocks further before taking damage |
| Low Profile | Passive | 1, 1, 2 | Light Feet | | A sneaking player is seen from 7, 6, then 5 blocks instead of 8 (AWARE-2) |
| Soft Touch | Passive | 1, 1, 2 | Light Feet | | Strain builds 10%, 20%, then 30% slower while picking a lock. With the minigame off, picking takes that much less time |
| Whistle | Power | 2 | Light Feet | 15 s | The nearest guard within 16 blocks who is not alerted, and has not answered a whistle in the last 60 seconds, walks to where the player stood, looks around for 5 seconds, then goes back to his post |
| Quick Crouch | Passive | 1, 1 | Low Profile | | The player sneaks at 45%, then 60% of walking speed instead of 30%. Swift Sneak adds to it, up to walking speed |
| Listen | Power | 2 | Low Profile | 45 s | For 10 seconds the player hears so well that every Counting Order member and hound, a Bailiff, the Auditor and bounty parties included, within 20 blocks who moved, spoke or attacked in the last 2 seconds is outlined through walls. Sprinting ends it |
| Slip Away | Power | 2 | Low Profile | 60 s | Only while no watcher can see the player. Every guard within 24 blocks who is alerted to them or searching for them loses the trail: he searches the spot where he last saw them once (AWARE-9), then goes back to his post. His awareness drops to 50 at once and falls from there. A Ledger Eye's drops to 0. A structure's heat stays as it is |
| Dead Weight | Passive | 1, 2 | Whistle | | Rank 1 carries a body at 80% speed instead of 60%. Rank 2 carries one at full walking speed, and a guard the player drops with a cosh or fibre wire while sneaking falls into their arms, already carried and with no sound |
| Blind Spot | Power | 4 | Slip Away and Dead Weight | 300 s | For 12 seconds every watcher's sight range to the player, a Bailiff's and the Auditor's included, is 4 blocks, as one more of the ranges in AWARE-2. It ends if the player hurts anything, fires a gun or throws an explosive |
| Long Night | Passive | 3 | Blind Spot | | A creature the player knocks out or puts to sleep stays down 50% longer, and Ghost cooldowns are 20% shorter |

**Con.** The player walks in the front door and nobody says a word.

| Skill | Kind | Cost by rank | Needs | Cooldown | What it does |
|---|---|---|---|---|---|
| Straight Face | Passive | 1, 1, 2 | None | | Every tell (WAYS-5) fills awareness 15%, 30%, then 45% slower |
| Easy Stride | Passive | 1, 1 | Straight Face | | Sprinting in disguise is a tell of 5 a second instead of 10, then none. It still makes noise |
| Light Fingers | Passive | 1, 1, 2 | Straight Face | | Pickpocketing takes 32, 24, then 16 ticks instead of 40, and a key impression 2.5, 2, then 1.5 seconds instead of 3. At rank 3 a Turnkey always gives a staff key (COOP-5) |
| Smooth Talk | Power | 2 | Straight Face | 45 s | In disguise, on a guard the player looks at within 4 blocks who is not alerted. He and every other guard within 6 blocks of him who is not alerted loses all awareness of them, and for 20 seconds nothing they do is a tell to those guards |
| Grease A Palm | Power | 2 | Light Fingers | 60 s | In disguise or not, on a guard the player looks at within 3 blocks who is not alerted. It costs 3 stolen emeralds. For 45 seconds he looks the other way: his awareness of the player stays at 0, and he does nothing about a body, blood, a dark lamp or an open door he sees. It ends if the player hurts him, or he hears an unsuppressed shot |
| Belongs Here | Passive | 2, 2 | Easy Stride | | Standing in a vault room or barracks in disguise is a tell of 4 a second instead of 8, then none |
| Give An Order | Power | 2 | Smooth Talk | 45 s | In disguise, the player looks at a Turnkey or Clerk within 8 blocks who is not alerted and uses it, then uses it again within 10 seconds on a block within 24. He walks as near to it as he can get, stays for 20 seconds, then goes back to his post. Without the second use, nothing happens and no cooldown starts |
| Quick Change | Power | 3 | Give An Order | None | Once per run, in a structure where a uniform is a disguise (WAYS-4), and only while no watcher can see the player. The player spends 2 seconds turning out a uniform they wear or carry, and taking damage stops it, leaving it unused. The uniform is then worn, and disguises them in that structure even if they were burned there (WAYS-7). Every guard and Ledger Eye there loses all awareness of them. So does a Bailiff, who goes back to his post, even at alarm, until he is alerted to them again |
| Surprise Inspection | Power | 4 | Belongs Here and Quick Change | 300 s | In disguise, at quiet or stirring heat. Every guard within 16 blocks who is not alerted stops, turns to the nearest wall and stands to attention for 20 seconds, seeing nothing. It ends for a guard who is hurt, and for all of them if one hears an unsuppressed shot |
| Nothing To See | Passive | 3 | Surprise Inspection | | The first time in each run that the player's cover is blown, heat rises to stirring instead of alarm, unless it is already higher. Con cooldowns are 20% shorter |

**Loud.** The player is the hero of an action film.

| Skill | Kind | Cost by rank | Needs | Cooldown | What it does |
|---|---|---|---|---|---|
| Grit | Passive | 1, 1, 2 | None | | The player takes 10%, 20%, then 30% less damage, from anything vanilla's Resistance effect helps against |
| Fast Hands | Passive | 1, 1, 2 | Grit | | Reloads take 10%, 20%, then 30% less time, and recoil is cut by the same |
| Kick It In | Power | 2 | Grit | 15 s | Kicks open a shut door that swings on hinges, within 2 blocks, with no lock or a gold or copper one. The lock stays on the door, unlocked. Counting Order members, a Bailiff and hounds included, and hostile mobs within 2 blocks behind the door take 4 damage, are thrown back 3 blocks and cannot act for 2 seconds. It is a crime as picking a lock is, adds heat as the table in 5.1 says, and sets off an alarmed lock. It never opens a vault door, a staff door, a door that a hand could not open with its lock off (DOOR-3), or a locked door with `lockpickingEnabled` off |
| Heavy Lifter | Passive | 1, 2 | Grit | | A loot bag's two slowdowns (SHARE-6) are 5% and 15% instead of 10% and 25%, then none and 10%. At rank 2 the player can sprint at any weight |
| Adrenaline | Power | 2 | Grit | 45 s | Heals 6 health over 4 seconds, and gives Speed I for 8 |
| Drill Hand | Passive | 1, 1, 2 | Kick It In | | A thermal drill the player places takes 10%, 20%, then 30% less time, on a door or a safe |
| First Through The Door | Passive | 2 | Kick It In | | Inside a ward, for 5 seconds after the player opens a locked door with a lockpick, drill, kick, Skeleton Key, explosive or breaching shell, or blows open a weak wall, their guns deal 25% more damage, and aim time and sprint to fire time are halved |
| Heads Down | Power | 2 | Fast Hands | 60 s | For 8 seconds, a guard hit by the player's shots, or passed by one within 3 blocks, ducks for 2 seconds. A ducking guard does not move, attack or ring a bell. After ducking, a guard cannot be made to duck again for 2 seconds |
| Showdown | Power | 4 | Heads Down and First Through The Door | 300 s | For 12 seconds reloads take half the time, hip shots use the gun's aimed spread, and the player takes 25% less damage. Each Counting Order member they kill or knock out adds 1 second, up to 20 in all |
| Last One Standing | Passive | 3 | Showdown | | Once per run, inside a ward, damage that would down or kill the player leaves them at 4 health instead, and nothing hurts them for 2 seconds. It does not stop damage from another player, the void or `/kill`, in either part. It comes before a totem of undying, and does not count as being downed. Loud cooldowns are 20% shorter |

Each power's clip plays alongside the effect and never delays it, except Quick Change, whose clip is the change itself. The user sees their arms in first person, and everyone else sees the whole body.

| Power | What everyone sees and hears | What only the user sees and hears |
|---|---|---|
| Whistle | Two fingers to the mouth, and a low two-note whistle heard for 16 blocks | A ripple on the ground where the guard will go |
| Listen | A hand cupped to the ear | The world's other sounds drop to half, and each outlined guard's footsteps are heard clearly |
| Slip Away | The player ducks a shoulder and turns. No sound | A soft breath out, and each marker that clears drains away |
| Blind Spot | The player drops low, arms in. No sound | The screen's edges darken, with a slow heartbeat until it ends |
| Smooth Talk | An open-handed shrug, and the guard's short grunt of agreement | His marker drains away |
| Grease A Palm | A coin passed low from hand to hand, with a clink heard for 4 blocks | A small coin over the guard until it wears off |
| Give An Order | A pointed finger, a finger snap, and the guard's reply | An outline on the chosen guard, then on the chosen block |
| Quick Change | A coat turned and pulled on, with cloth sounds heard for 4 blocks | A ring that fills round the crosshair over the 2 seconds |
| Surprise Inspection | A clap, a stiff salute, and boots stamping together | A small clock beside the power bar |
| Kick It In | A boot to the door and a deep wooden or metal slam, heard for 24 blocks | A short camera shake (FEEL-5) |
| Adrenaline | A fist to the chest and a sharp breath | Three quick heartbeats, and the screen's edges warm for a moment |
| Heads Down | A braced, leaning stance. Ducking guards cover their heads and shout | A crack on each shot that makes a guard duck |
| Showdown | A roll of the shoulders and a drum hit heard for 16 blocks | Low drums until it ends, with a beat for each second added |

**Not supported:** a class a player must choose; powers used on players; Counting Order members with skills; experience for doors, picking, kills or trades.

**Enforcement:** the server owns contracts, whether one was met, and every player's reputation. It also owns experience, points, skills, cooldowns and every power's effect. A client asks to learn a skill, fill a slot or use a power, and the server checks it.

### 5.13 Lock A Door And Carry The Key

**Actor:** the keyholder.

The player crafts a lock in a metal, which arrives with one matching key. They apply it to any door, vanilla or not. From then on the door is theirs to lock and unlock, and anyone holding a matching key can do the same.

| Requirement | Statement |
|---|---|
| LOCK-1 | A lock applies to any door or trapdoor in the game except the saloon door, the portcullis, and a door with a built-in lock, and the block remains the block it was. Fitting one to those is refused with feedback, and the lock is kept |
| LOCK-2 | A lock and its key share a UUID, and only a matching UUID operates that lock |
| LOCK-3 | A lock is crafted in a metal tier and ships with one matching key. A lock with no id, from the creative tab or a command, gets a fresh id and hands over one matching key each time it is fitted |
| LOCK-4 | Keys are copied by crafting a key with a metal bar, or by a locksmith, preserving the UUID and changing only the style |
| LOCK-5 | Lock state is tracked independently of door state, so a door may be locked while open |
| LOCK-6 | A key carried anywhere in the player's loose inventory, including the hotbar and offhand, grants access where nothing turns a lock: a keyhole switch, a silenced alarm, a camouflage door's look. Turning a door's lock needs the key in hand, as LOCK-15 says |
| LOCK-7 | A key inside a keyring grants access exactly as a loose key does |
| LOCK-8 | A keyring holds `keyringCapacity` keys, 12 by default |
| LOCK-9 | A keyring cannot contain a keyring |
| LOCK-10 | The access check searches loose inventory and keyrings only, and never any other container |
| LOCK-11 | The access check short-circuits on the first match |
| LOCK-12 | Locks can be disabled entirely, with documented behaviour for locks already placed that does not silently unlock every door on the server |

#### Interactions

| Input | Condition | Result |
|---|---|---|
| Right-click | Unlocked, matching key not in hand | Door opens normally |
| Right-click | Locked, matching key not in hand | Lock rattle and feedback, **even when the key is in the inventory** |
| Right-click | Holding the matching key, loose or on a keyring | Toggles locked and unlocked. The door does not open |
| Right-click | Holding a key that does not fit a locked door | Lock rattle and a no key line |
| Right-click | Holding a lockpick, on a lock that can be picked | Lockpick attempt |

| Requirement | Statement |
|---|---|
| LOCK-13 | Holding a key never opens a door by itself. Unlocking and opening are two deliberate steps. A sealed vault door is the one exception (HEIST-23) |
| LOCK-14 | A locked door gives rattle feedback rather than opening, including for a player carrying its key without holding it |
| LOCK-15 | A plain right-click with the tool in hand operates the lock: a key, or a keyring holding it, locks and unlocks, and a lockpick picks. Sneaking changes nothing, so every lock action is one gesture |

#### Removing A Lock

| Requirement | Statement |
|---|---|
| LOCK-16 | Breaking a door carrying a fitted lock removes the lock and drops it as an item alongside the door. A built-in lock follows BUILTIN-8 |
| LOCK-17 | A dropped lock retains its UUID, so every existing key still operates it after it is applied to another door |
| LOCK-18 | A configuration option destroys the lock instead of dropping it when a locked door is broken |
| LOCK-19 | Breaking any part of a multi-block door drops exactly one lock, not one per block |
| LOCK-20 | Every removal route behaves identically, including breaking, replacement, explosion, command, and piston, except a breaching shell. A piston destroys a door, so its lock drops. A piston moves a trapdoor, so its lock moves with it. A breaching shell (5.8) destroys a fitted lock whatever `dropLockOnBreak` is set to. On a wooden or iron door the shell hits (5.8) that has a built-in lock, it unlocks the lock and swings the door open, and the lock stays. A door with no room to swing still loses its lock, stays shut, and the shooter is told why. A player breaches only a door they could break, so spawn protection, adventure mode and another mod's land claims all protect it |
| LOCK-21 | Breaking in creative mode drops nothing, matching vanilla |

**Not supported:** ownership, trust lists, or transfer; revoking a key that has been given away or stolen; locking a container, a chest, or anything that is not a door, a trapdoor, or a keyhole switch, other than the locks a vault puts on its own deposit boxes; a lock surviving its door's removal.

**Enforcement:** the server. Lock state, the access check, and every interaction outcome are decided server-side. A client cannot assert that it holds a key.

### 5.14 Use A Door With A Built-In Lock

**Actor:** the keyholder, and the player without the key.

High security doors have their lock built into the door, and the player placing one gets its key.

| Door | Built-in lock |
|---|---|
| `vault_door` | Iron |
| `netherite_door` | Netherite |
| `vault_hatch` | Iron |

| Requirement | Statement |
|---|---|
| BUILTIN-1 | A door in the table above has a lock of the configured metal from the moment it is placed. The table gives the defaults |
| BUILTIN-2 | A newly made door item has no lock id, whether crafted, smithed, or from the creative tab, so doors stack as usual |
| BUILTIN-3 | Placing a door item with no id gives the door a new id and the configured metal, and gives the placing player one matching key. An item with an id keeps its metal, and placing it gives no key, even with `builtInLocksEnabled` off |
| BUILTIN-4 | A built-in lock starts unlocked by default |
| BUILTIN-5 | Keys, keyrings, locking, unlocking, picking, and redstone follow the same rules as a fitted lock of that metal |
| BUILTIN-6 | A padlock cannot be fitted to one of these doors. The attempt is refused with feedback, and the lock is kept |
| BUILTIN-7 | No lock is drawn on one of these doors, open or shut |
| BUILTIN-8 | Breaking one of these doors returns the door with its lock id and metal, so its keys keep working. Where LOCK-18 destroys a lock, it returns the door with no id: with `dropLockOnBreak` off a locked door loses its id, and an unlocked one keeps it |
| BUILTIN-9 | One of these doors standing with a fitted lock treats that lock as its built-in lock, keeping its metal, keys, and any tumbler. One standing with no lock has none until it is broken and placed again |

**Not supported:** removing a built-in lock; a different metal per crafted door.

**Enforcement:** the server. A built-in lock is a lock in every rule that decides access.

### 5.15 Find Locks In The World

**Actor:** the player.

A survival player opens a dungeon chest and finds a lockpick or a lock, and meets the mod by exploring.

| Chest | Chance of one item | The item |
|---|---|---|
| Dungeons | 20% | Lockpick 75%, gold lock 25% |
| Mineshafts | 10% | Lockpick 75%, gold lock 25% |
| Desert temples | 20% | Lockpick 75%, copper lock 25% |
| Jungle temples | 25% | Lockpick 75%, copper lock 25% |
| Strongholds | 15% | Iron lock 67%, keyring 33% |
| Pillager outposts | 20% | Iron lock 67%, keyring 33% |
| Woodland mansions | 15% | Diamond lock |
| Bastion treasure rooms | 20% | Diamond lock |
| Other bastion chests | 6% | Diamond lock |
| Ancient cities | 15% | Lockpick 67%, diamond lock 33% |

| Requirement | Statement |
|---|---|
| LOOT-1 | Vanilla chests roll the items above, at the chances above |
| LOOT-2 | Added loot never replaces what a chest would otherwise hold |
| LOOT-3 | A netherite lock is never found as loot |
| LOOT-4 | A lock found as loot has no id. Fitting a lock with no id gives the fitting player a matching key, and each fit gets its own id |
| LOOT-5 | World loot can be turned off, taking effect on the next chest rolled |
| LOOT-6 | Loot is added to a table and never replaces one, so other mods that change the same chests keep working |
| LOOT-7 | A chest gains at most one item from this mod. `worldLootWeight` scales how often that happens, from 0 to 500% of the chance above |
| LOOT-8 | `lockLootEnabled` covers locks and the keyring, and `pickLootEnabled` covers lockpicks. Turning one off does not make the other more common |

**Not supported:** loot in chests that have already rolled; a key found without its lock; other mods' loot tables.

**Enforcement:** the server rolls loot.

### 5.16 Trade With A Locksmith

**Actor:** the player.

A villager working a Locksmith's Bench sells lockpicks and locks, and copies keys. Higher levels sell higher tier locks.

Prices are in ordinary emeralds. The number after each price is how many times that trade can be made between restocks. A locksmith pays 1 emerald for what they buy, up to 16 times.

| Level | Sells | Buys |
|---|---|---|
| Novice | 2 lockpicks for 1 (12 times), keyring for 4 (6), key copying for `keyCopyEmeralds` (12) | 18 iron nuggets |
| Apprentice | Gold lock and key for 4 (8), copper lock and key for 3 (8) | 4 copper ingots |
| Journeyman | Iron lock and key for 8 (8) | 3 gold ingots |
| Expert | Diamond lock and key for 24 (8), doorbell for 6 (6) | 4 tripwire hooks |
| Master, with vaults enabled | Stethoscope for 16 (4), survey map to a Waystation for 8 (3) or to a hideout for 10 (3) | A diamond |

| Requirement | Statement |
|---|---|
| SMITH-1 | The Locksmith's Bench is a craftable job block, and an unemployed villager near one becomes a locksmith |
| SMITH-2 | A locksmith trades as the table above says |
| SMITH-3 | A bought lock comes with one matching key, as a crafted one does |
| SMITH-4 | Every lock bought has a new id, so two buyers never share a lock |
| SMITH-5 | Key copying takes the player's key and payment. The player keeps the key and gets one copy with the same id. It is available from the novice level |
| SMITH-6 | A locksmith never sells a netherite lock |
| SMITH-7 | Newly generated villages may hold a locksmith's shop, at most one per village, with a variant for each of the plains, desert, savanna, snowy, and taiga villages |
| SMITH-8 | Locksmiths can be turned off. Off, the bench gives no job and no new shops generate. Locksmiths already in the world keep trading |
| SMITH-9 | Shops are added without overriding vanilla's village data, so other mods' village additions keep generating |
| SMITH-10 | A locksmith offers every trade of a level, not a random two |
| SMITH-11 | One shift click on a result buys one lock with one key, or one copied key. A full inventory refuses a lock and gives no key |
| SMITH-12 | Key copying takes a key of any metal, and the copy is the same metal. A key not cut to any lock cannot be copied |
| SMITH-13 | With vaults off, the master level sells only the picks PICK-17 names, 2 of each, and buys diamonds. With `vaultsEnabled` on, it sells the kit the table lists. With `fenceEnabled` off as well, it also sells rope cutters for 12, a thermal drill for 48 while `drillEnabled` is on, the picks PICK-17 names, and the heist gear the Fence sells, at the Fence's price. It then sells a survey map for each structure type that generates: 8 for a Waystation, 12 for a Customs House, 16 for a Mint, 24 for a Bank, 28 for a Deep Reserve and 32 for a Black Treasury. None of these needs a robbery first. It stocks 2 drills, 3 of each map, 2 of each pick and 4 of everything else. These offers follow the settings each time a trade opens. Master Craftsman is earned by any trade with a master locksmith |
| SMITH-14 | `locksmithShopsEnabled` and `locksmithEnabled` apply to chunks generated after a change, with no restart |

**Not supported:** a villager that copies a key it has not been handed; shops in existing villages; a locksmith who picks locks for the player.

**Enforcement:** the server owns trades and mints every id.

### 5.17 Hear A Lock Being Tampered With

**Actor:** the keyholder.

An alarmed lock rings out when a pick fails on it. It takes one crafting step, needs no wiring, and burglars cannot see it from a distance.

| Requirement | Statement |
|---|---|
| ALARM-1 | Crafting an unfitted lock with an alarm tumbler gives the same lock, alarmed. It keeps its id and metal, and its keys still work |
| ALARM-2 | An alarm tumbler is crafted from a copper ingot and redstone dust |
| ALARM-3 | An alarmed lock looks like any other from a few blocks away. It carries one small detail seen close up, and its item tooltip says so |
| ALARM-4 | A snapped pick and giving up part way each set it off. A clean pick does not |
| ALARM-5 | Timer picking sets it off by giving up part way |
| ALARM-6 | An alarm plays a bell to every player in a configured radius, rings doorbells within eight blocks, and pulses loaded keyhole switches sharing the lock's id within that radius |
| ALARM-7 | One lock alarms at most once every ten seconds by default |
| ALARM-8 | Alarms can be turned off, and an alarmed lock then acts as a plain one |
| ALARM-9 | A lock with no alarm data counts as not alarmed |
| ALARM-10 | An alarm finds switches and doorbells only in loaded chunks inside its radius |
| ALARM-11 | Losing the pick by giving up counts as a snapped pick, so `alarmOnGiveUp` off does not silence it. Having a lock taken away mid attempt, by a setting or by someone unlocking it, is not a failure |

**Not supported:** an alarm message of any kind; notifying an offline player; removing the tumbler; crafting a tumbler into a door with a built-in lock.

**Enforcement:** the server decides that an attempt failed and who hears it.

### 5.18 Operate Redstone With A Key

**Actor:** the keyholder.

A small plate on the wall gives a redstone signal for the right key. A portcullis or other redstone door gets a keyed entry.

| Requirement | Statement |
|---|---|
| SWITCH-1 | A keyhole switch is crafted from any lock and a stone button, and takes that lock's metal. The lock's id is not kept |
| SWITCH-2 | A keyhole switch goes on any wall, floor, or ceiling |
| SWITCH-3 | The first key used on an unbound switch binds it for good. An unbound switch gives no signal |
| SWITCH-4 | Use with a matching key gives a five second pulse by default. Sneak and use with a matching key latches the signal on or off |
| SWITCH-5 | Keys count from everywhere LOCK-6 and LOCK-7 allow |
| SWITCH-6 | Use without a matching key rattles |
| SWITCH-7 | A lockpick starts the normal picking flow at a bound switch's metal, and success gives one pulse. Netherite cannot be picked |
| SWITCH-8 | Breaking a switch returns it, still bound |
| SWITCH-9 | A locked door still refuses redstone, so a door opened by a switch is left unlocked |
| SWITCH-10 | Switches can be turned off, and a switch then gives no signal |
| SWITCH-11 | There is one switch per metal, named after it, as there is one lock per metal. Only a key in the main hand can bind a switch |
| SWITCH-12 | Two players flipping one latch in the same tick count as one flip |

**Not supported:** rebinding a switch; a switch that opens a door without redstone; an unbound switch that any key operates.

**Enforcement:** the server decides access and drives the signal.

### 5.19 Lock A Trapdoor And Fill A Floor

**Actor:** the player.

Locks fit trapdoors. A hatch fills a floor opening with one item, the way a door fills a wall.

| Hatch | Material | Opens by |
|---|---|---|
| `oak_hatch` | 6 oak planks | Hand |
| `iron_hatch` | 6 iron ingots | Redstone only |
| `glass_hatch` | 6 glass | Hand |
| `vault_hatch` | 5 iron ingots, iron block | Hand, slowly, with a built-in lock |

| Requirement | Statement |
|---|---|
| HATCH-1 | Every lock rule that applies to a door applies to a trapdoor, vanilla or from another mod. The lock is drawn near the free edge, on both faces, shut or open |
| HATCH-2 | A hatch fills the largest rectangle of horizontal opening containing the clicked cell, up to a configured maximum. The default is five by five |
| HATCH-3 | Openings that are too small, or not open space, are refused with a message, and the item is kept |
| HATCH-4 | An even length splits into a pair of leaves that hinge on opposite sides, and sneak-placing forces one leaf |
| HATCH-5 | Any part of a hatch opens the whole hatch, and redstone applies to the whole hatch |
| HATCH-6 | Breaking any part of a hatch returns exactly one item and at most one lock |
| HATCH-7 | A hatch never closes onto an entity, and never traps one |
| HATCH-8 | Hatches work with knocking, and every lock rule that applies to a door applies to a hatch |
| HATCH-9 | A vanilla trapdoor keeps its size |
| HATCH-10 | A hatch identifier ends in `_hatch`, and the STYLE rules do not apply to hatches |
| HATCH-11 | A vault hatch takes `vaultDoorSeconds` to open or close, as VAULT-1 to VAULT-4 say of a vault door |
| HATCH-12 | A cell can hold a hatch if it and the cell above it are open. The clicked level needs a floor block within reach, which is a solid block with open space above it |
| HATCH-13 | An opening wider than the maximum gets the largest hatch centred on the click, as SIZE-9 says of a door |
| HATCH-14 | An even longer side splits, and the leaves hinge at its two ends. Otherwise one leaf hinges along the longer side. A square leaf hinges on the side away from the placer |
| HATCH-15 | A shut hatch is flush with the top of its level. An open leaf stands above the floor over its hinge row, and a thin rail stays on that edge of the hole |
| HATCH-16 | Each hatch style sets how long it takes to move |
| HATCH-17 | A vault hatch will not start moving while an entity is in the space it sweeps, which includes anyone standing on it, and it shares the vault door's wheel and bolts |
| HATCH-18 | A hatch recipe is its own shape, because six in a three by two would be a vanilla trapdoor or a glass pane recipe |

**Not supported:** a sized vanilla trapdoor; a hatch in a ceiling; a hatch that opens downward onto what is below it; a hatch more than two leaves wide.

**Enforcement:** the server resolves the opening, places the hatch, and owns its state.

### 5.20 Place A Door That Fills The Opening

**Actor:** the player.

The player builds an opening, holds a door item, and clicks into it. The mod resolves the opening from the clicked position, and a door filling it appears, split into two leaves if it is wide enough to need them. The player never chose a size; they built one.

| Requirement | Statement |
|---|---|
| SIZE-1 | An opening is the largest rectangle of walkable space containing the clicked column, standing on the floor beneath it |
| SIZE-2 | The floor is found by looking down from the clicked position, no further than the maximum door height |
| SIZE-3 | A column joins the opening only if it has ground beneath it and at least the minimum door height of replaceable space above it |
| SIZE-4 | Of every rectangle covering the clicked column, the one with the largest area wins |
| SIZE-5 | Ties are broken in favour of the wider rectangle, then the one sitting most centrally on the clicked column |
| SIZE-6 | Clicking anywhere up a doorway resolves to the same opening |
| SIZE-7 | The search never looks further than the maximum door width to either side of the click, nor further than the maximum door height up or down, so the cost of a click is independent of the surrounding build |
| SIZE-8 | The resolved opening never exceeds the configured maximum in either dimension, by construction rather than by a later check |
| SIZE-9 | An opening larger than the maximum yields a maximum-size door centred on the clicked position, never a refusal |
| SIZE-10 | Open ground under open sky is an opening with no walls, and yields the largest door the configuration allows, centred on the click |
| SIZE-11 | An opening smaller than the configured minimum is refused. It is never rounded up into the surrounding blocks |
| SIZE-12 | Every refusal carries a machine-readable reason with shipped English text |
| SIZE-13 | The sizing refusal reasons are: the clicked block is not open space, no ground was found within reach, and the opening is smaller than the minimum. A style with placement rules of its own adds its own reasons, such as the wall a sliding door needs beside it |
| SIZE-14 | Detection reads block states and nothing else |
| SIZE-15 | A bounds change takes effect on the next placement, with no restart |
| SIZE-16 | Doors already placed are unaffected by a bounds change |

**Not supported:** placing into a non-rectangular opening and getting a non-rectangular door; detection on doors this mod did not place; a door whose floor is more than the maximum door height below the click; a doorway with a step in its floor resolving as one opening rather than two.

**Enforcement:** the server. Detection, refusal, and placement all resolve server-side against the server's configuration.

### 5.21 Get A Double Door Where One Is Needed

**Actor:** the player.

A door sweeps its full width perpendicular to the wall on a single hinge, so a wide leaf needs as much clear floor in front of it as it is wide. Even widths therefore split by default, halving the sweep, and a player who wants a single leaf sneaks while placing. Odd widths stay whole, because the only ways to split them are an uneven pair or a mullion post, and a single leaf beats both.

| Opening width | Default result |
|---|---|
| 1 | Single leaf, matching vanilla |
| Any even width | Double door, split evenly down the middle |
| Any odd width | A single leaf filling the whole opening |

| Requirement | Statement |
|---|---|
| SPLIT-1 | Doors of even width, two blocks and over, split into double doors by default |
| SPLIT-2 | Odd widths do not split. They place one leaf across the whole opening, because an even split is impossible and an uneven one reads as a mistake |
| SPLIT-3 | Sneak-placing forces a single leaf at any width |
| SPLIT-4 | Both leaves of a double door open and close together from one interaction |
| SPLIT-5 | Hinges mirror so the leaves open outward from the centre and never clip through each other |
| SPLIT-6 | Splitting is configurable, and disabling it produces a single leaf at every width |
| SPLIT-7 | SPLIT-1 to SPLIT-6 apply to doors that swing, and sneak-placing affects no other motion |
| SPLIT-8 | A door that slides moves as one panel at every width |
| SPLIT-9 | A door that parts divides at its centre line at every width, including width one and odd widths |
| SPLIT-10 | A door that rises or lowers never splits, at any width |

**Not supported:** a central mullion post; an uneven split; a door whose leaves open in opposite directions; splitting into more than two leaves; a split portcullis, roller shutter, or drawbridge; a shoji door in two panels.

**Enforcement:** the server. The split is decided at placement, server-side.

### 5.22 Open And Close A Door

**Actor:** the player.

Right-clicking a door opens or closes it. Every part of a multi-block door moves together, and redstone drives the whole structure rather than a single block.

| Requirement | Statement |
|---|---|
| DOOR-1 | Every right-click on one of the mod's own doors that a lock does not claim resolves through that door's ordered pipeline, and the first handler to claim the interaction stops the chain |
| DOOR-2 | Lock interactions on any door, the mod's own or any other, are claimed before the door's own handling and before its pipeline. Other doors never reach the pipeline. [ADR 0041](adr/0041-a-lock-claims-the-click-before-any-door-sees-it.md) records the order |
| DOOR-3 | A door that vanilla does not allow to be opened by hand is not opened by hand by this mod either |
| DOOR-4 | Every block of a multi-block door opens and closes in sync from a single interaction. The Dutch door is the one exception, and its two parts follow the DUTCH rules |
| DOOR-5 | Redstone applies to a multi-block door as a whole, not to individual blocks |
| DOOR-6 | Breaking any part of a multi-block door removes the whole door and returns exactly one door item |
| DOOR-7 | Two players interacting with the same door in the same tick leave it in a coherent state, and both see the same result |
| DOOR-8 | Every door, hatch, pet flap and gate lever animates when it opens and closes. Each movement has one animation authored in Blockbench, and closing plays it backwards. The vault door keeps its own animation |
| DOOR-9 | How long a door takes comes from its animation's length, scaled by the size of the part that moves: one leaf's width (half for a double door, the whole width for a panel) and its height. A 1x2 door opens in a few ticks. While it moves, a door holds both its shut and open spaces, so nothing passes a part-open leaf |

**Not supported:** opening one leaf of a double door independently; opening part of a multi-block door, other than the upper part of a Dutch door; other mods inserting their own handlers into the pipeline.

**Enforcement:** the server. Door state is server-owned, and the client renders what it is told.

### 5.23 Build With Styles Vanilla Does Not Have

**Actor:** the player.

The player crafts a door in a style vanilla lacks, using the same recipe shape as a vanilla door, and finds it in the creative tab alongside every other style.

| Requirement | Statement |
|---|---|
| STYLE-1 | A style is one item and one block registered under one identifier, independent of size |
| STYLE-2 | Every style works with knocking, and every style works with locking except the saloon door, which refuses one, and the portcullis, which refuses one and is worked by a Gate Lever. Every style works with sizing except the saloon door (STYLE-21), and with splitting as far as its motion allows (SPLIT-7 to SPLIT-10) |
| STYLE-3 | Identifiers are lower case letters, digits, and underscores, and end in `_door` |
| STYLE-4 | Recipes follow vanilla: six of the style's material filling the left two columns of a crafting grid yields three doors. A style made of two materials substitutes the second into that shape rather than inventing a new one, and a style whose material is scarce enough that six of it is absurd is upgraded from an existing door at a smithing table instead |
| STYLE-5 | Every style appears in the mod's creative tab |
| STYLE-6 | Styles render with the transparency their material needs, so a glazed door is not drawn as a solid one |
| STYLE-7 | Every style is distinct from what vanilla already provides, rather than a duplicate of it |
| STYLE-8 | The style range covers glazed and part-glazed doors, metals beyond vanilla's iron and copper, stone, the building blocks of vanilla's biomes and structures that have no door of their own, decorative variants, and doors that move in ways a vanilla door cannot |
| STYLE-9 | The mod ships the styles in the catalogue below, and no others |
| STYLE-10 | A style opens by hand, by redstone only, by Gate Lever or redstone, or by itself, as the catalogue states, and which it is, is documented |
| STYLE-11 | Every style has exactly one motion, and the catalogue states it |

#### Catalogue

Materials follow STYLE-4. Where two are listed, the second substitutes into the vanilla door shape; where an upgrade is listed, the door is made from the named door at a smithing table.

| Identifier | Name | Material | Motion | Opens by |
|---|---|---|---|---|
| `glass_door` | Glass Door | Glass | Swing | Hand |
| `windowed_door` | Windowed Door | Oak planks, glass | Swing | Hand |
| `gold_door` | Gold Door | Gold ingots | Swing | Redstone only |
| `netherite_door` | Netherite Door | Iron door, upgraded with a netherite ingot | Swing | Redstone only |
| `deepslate_door` | Deepslate Door | Polished deepslate | Swing | Hand |
| `quartz_door` | Quartz Door | Quartz blocks | Swing | Hand |
| `barn_door` | Barn Door | Spruce planks, sticks | Swing | Hand |
| `screen_door` | Screen Door | Oak planks, string | Swing | Hand |
| `barred_door` | Barred Door | Iron bars | Swing | Redstone only |
| `saloon_door` | Saloon Door | Spruce planks, sticks | Swing | Hand |
| `stained_glass_door` | Stained Glass Door | Glass panes, iron nuggets. Dyed door | Swing | Hand |
| `keep_door` | Keep Door | Dark oak planks, iron ingots | Swing | Hand |
| `tuff_brick_door` | Tuff Brick Door | Tuff bricks, copper ingots | Swing | Hand |
| `sandstone_door` | Sandstone Door | Chiseled sandstone | Swing | Hand |
| `prismarine_door` | Prismarine Door | Prismarine, sea lantern | Swing | Hand |
| `purpur_door` | Purpur Door | Purpur blocks, end rod | Swing | Hand |
| `gilded_blackstone_door` | Gilded Blackstone Door | Polished blackstone bricks, gold ingot | Swing | Hand |
| `amethyst_door` | Amethyst Door | Amethyst shards, calcite | Swing | Hand |
| `ice_door` | Ice Door | Packed ice | Swing | Hand |
| `mushroom_door` | Mushroom Door | Red mushroom blocks, mushroom stem | Swing | Hand |
| `bone_door` | Bone Door | Bone blocks | Swing | Hand |
| `sculk_door` | Sculk Door | Sculk, polished deepslate | Swing | Hand |
| `bookshelf_door` | Bookshelf Door | Bookshelves | Swing | Hand |
| `porthole_door` | Porthole Door | Spruce planks, copper ingot | Swing | Hand |
| `wrought_iron_door` | Wrought Iron Door | Iron bars, gold nuggets | Swing | Redstone only |
| `dutch_door` | Dutch Door | Oak planks, oak trapdoor | Swing | Hand |
| `vault_door` | Vault Door | Iron ingots, iron block | Swing | Hand |
| `pet_door` | Pet Door | Oak planks, leather | Swing | Hand |
| `shoji_door` | Shoji Door | Cherry planks, paper | Slide | Hand |
| `curtain_door` | Curtain | White wool, gold nugget. Dyed door | Part | Hand |
| `automatic_door` | Automatic Door | Glass, sculk sensor | Part | Itself |
| `portcullis_door` | Portcullis | Iron bars, dark oak planks | Rise | Gate Lever or redstone |
| `roller_shutter_door` | Roller Shutter | Iron ingots, chains | Rise | Hand |
| `drawbridge_door` | Drawbridge | Spruce planks, chains | Lower | Hand |
| `camouflage_door` | Camouflage Door | Cobblestone, ink sacs | Swing | Hand |

A name drops the word "Door" where the thing is not called a door in English. The identifier keeps it, per STYLE-3.

#### Styles With Their Own Rules

| Requirement | Statement |
|---|---|
| STYLE-12 | A dyed door is crafted undyed and takes a colour by crafting it with one dye, which replaces any colour it had. The colour travels with the door: from the item onto the placed door, and back onto the item when broken |
| STYLE-13 | An undyed stained glass door draws the vanilla glass texture, and a dyed one draws the vanilla stained glass texture of its colour, both by reference rather than a copy. An undyed curtain is white |
| STYLE-14 | Every part of a multi-block dyed door shows the one colour, and dyeing never produces a second style identifier |
| STYLE-15 | The bookshelf door draws the vanilla bookshelf texture by reference rather than a copy |
| STYLE-16 | A closed bookshelf door fills the full depth of its block, so it sits flush with bookshelves beside and above it. Open, it is as thin as any door |
| STYLE-17 | Withdrawn. It described the burrow door, which was dropped |
| STYLE-18 | The amethyst door chimes when it opens and when it closes, and knocks with an amethyst sound |
| STYLE-19 | The sculk door opens and closes without a sound and without a vibration, so it never triggers a sculk sensor, a sculk shrieker, or a warden |
| STYLE-20 | A sculk door is still knocked on audibly, with a muffled knock, and a locked sculk door still rattles |
| STYLE-21 | The saloon door is always one block wide and two high, and never sizes or splits. Its short leaf leaves a gap above and below, swings away from whoever pushed it, swings forward under redstone, and returns to rest two seconds later |
| STYLE-22 | Villagers path through styles that open by hand and swing, slide, or part, opening them fully, except the vault door, which they leave alone because they would stand in its sweep, and the camouflage door, which they treat as the wall it looks like. They never lower a drawbridge, raise a portcullis or roller shutter, or open only the upper half of a Dutch door, and they route around doors they will not open |
| STYLE-23 | A door larger than one block, other than a camouflage door, is drawn as one door: its frame runs round the whole door, its handle or knocker appears once at the edge away from the hinges, and a style's motif repeats evenly across the door's width rather than being cut or crowded |
| STYLE-26 | Every style other than a camouflage door looks designed at every size it can be built at the default bounds, from one wide by two high to five by five. Its proportions, frame, and detail suit that size, and no size is a smaller door stretched, or repeated whole. A style with a fixed size meets this at that size |
| STYLE-27 | No style in the catalogue is removed. A style that falls short of STYLE-26 is redesigned |
| STYLE-24 | A camouflage door draws the blocks it copies, per 5.31, instead of a look of its own. It has no frame, handle or hinge to see. With nothing copied it is plain stone |
| STYLE-25 | Every surface made of a vanilla material draws that material's vanilla texture by reference, on every door, hatch, and block. That covers wood, brick, stone, sandstone, quartz, purpur, prismarine, tuff, deepslate, blackstone, bone, ice, glass, and iron, gold, netherite, and copper blocks. The mod ships a block texture only where vanilla has no equal: paper, mesh, the dye-tinted curtain, the pet flap face, a sensor lens, keyhole escutcheons, lead, and small hardware |

**Not supported:** an item per style and size combination; an item per style and colour combination; a style that opts out of knocking, or of locking other than the saloon door and the portcullis; styles that duplicate a vanilla door, which since 1.21 includes copper and its oxidation states; a silent door other than the sculk door; a round or arched door, since a door's texture tiles block by block and cannot draw one curve across a large door.

**Enforcement:** the server registers and places styles. The client is told which render layer each uses and holds no style knowledge of its own.

### 5.24 Use A Door That Slides, Rises, Or Parts

**Actor:** the player.

A sliding door moves along the wall rather than swinging, visibly rather than snapping between states. The shoji door slides sideways into the wall. The curtain parts from the middle to both sides. The automatic door slides apart from the middle. The portcullis rises straight up, and the roller shutter rolls up into the top of the opening.

| Requirement | Statement |
|---|---|
| SLIDE-1 | A sliding door visibly slides rather than snapping between open and closed |
| SLIDE-2 | Collision during the transition is coherent, and a player can never be trapped inside a partially open door |
| SLIDE-3 | Rapid repeated interaction never desynchronises the animation from the door's state |
| SLIDE-4 | Two clients observing the same door see the same animation |
| SLIDE-5 | Animation state is driven by the server, and the client renders it |
| SLIDE-6 | Sliding works with the mod's sizing, so a wide sliding door behaves correctly |
| SLIDE-7 | How long a slide takes comes from the door's animation and its size, not from a config option |
| SLIDE-8 | Sliding doors can be disabled, with documented behaviour for doors already placed. The toggle covers every door whose motion is slide, part, or rise: the shoji door, curtain, automatic door, portcullis, and roller shutter. With sliding disabled an automatic door does not open on approach either |
| SLIDE-9 | A sliding door moves sideways, apart from the middle, or upward, as its style's motion says. Every rule in this section applies to all three |
| SLIDE-10 | An open door that rises is stowed as a thin band at the top of its opening, has no collision, and leaves the opening's full height walkable |
| SLIDE-11 | A sliding door closing onto an entity, sideways or downward, stops and returns to open. It never damages, pushes, or traps the entity. It closes again on the next interaction, for a redstone door on the next change of signal, and for an automatic door once no player has been in range for one second, as AUTO-1 says |
| SLIDE-12 | A portcullis is drawn as a grid that can be seen and shot through when closed, and blocks movement like any closed door |
| SLIDE-13 | A panel that slides sideways is drawn only inside its doorway. The part that has slid into the wall is never drawn, so it cannot show through glass panes, bars, fences, or anything else in the wall beside the door |

**Not supported:** sliding on vanilla doors; a sliding door that swings; sliding driven by the client; a door that slides downward to open; a portcullis or shutter that damages what it lands on.

**Enforcement:** the server owns animation state and drives it to every client that can see the door.

### 5.25 Use A Dutch Door

**Actor:** the player.

A Dutch door is cut across the middle. The player opens the top half to lean over it, talk to a villager, or let air in while pets stay inside, and opens the whole door to walk through.

| Part clicked | Door state | Result |
|---|---|---|
| Upper | Closed | Upper part opens, lower stays shut |
| Upper | Upper open | Upper part closes |
| Upper | Both open | Both close |
| Lower | Closed, or upper open | Both open |
| Lower | Both open | Both close |

| Requirement | Statement |
|---|---|
| DUTCH-1 | A Dutch door is split across its height into an upper part and a lower part. The upper part is the top half, rounded down, and never less than one block |
| DUTCH-2 | A Dutch door is only ever closed, open at the top, or open fully. It is never open at the bottom with the top shut |
| DUTCH-3 | Interaction follows the table above, from whichever block of the part was clicked |
| DUTCH-4 | Redstone opens and closes both parts together |
| DUTCH-5 | A wide Dutch door splits into leaves as the SPLIT rules say, and the matching parts of both leaves move together |
| DUTCH-6 | A lock locks both parts, and a locked Dutch door rattles whichever part is clicked |

**Not supported:** a lower part that opens on its own; a split at any row other than the one DUTCH-1 defines; one leaf's upper part opening without the other's.

**Enforcement:** the server decides which part moved.

### 5.26 Walk Through A Door That Opens Itself

**Actor:** the player.

A player walks up to an automatic door and it slides open. When the last player walks away, it closes behind them.

| Requirement | Statement |
|---|---|
| AUTO-1 | An automatic door opens when a player is within a configured distance of either face of its opening, and closes once no player has been in range for one second |
| AUTO-2 | Only players open an automatic door. Mobs, items, projectiles, and spectators do not |
| AUTO-3 | A locked automatic door stays shut for every player, including one carrying its key. It is unlocked by the same right-click with its key in hand as any door. A keyholder who unlocks it while in range sees it open at once, because being in range is what opens it |
| AUTO-4 | A locked automatic door gives no rattle to a player who merely walks up to it |
| AUTO-5 | Redstone power holds an automatic door open. Removing power returns it to opening on approach |
| AUTO-6 | Right-clicking an unlocked automatic door does nothing. Right-clicking a locked one rattles as LOCK-14 says, and a right-click with its key in hand operates the lock as on any door |
| AUTO-7 | The detection distance is configurable, and automatic opening can be disabled, leaving automatic doors that open by hand |
| AUTO-8 | An automatic door closing onto a player follows SLIDE-11 |

**Not supported:** opening for mobs; opening for a named player only; opening at a distance beyond the configured maximum; an automatic door that swings.

**Enforcement:** the server detects players in range and drives the door. A client cannot report its own position to open a door.

### 5.27 Open A Heavy Door

**Actor:** the player.

A vault door takes its time. It swings open slowly, visibly, and can be seen coming.

| Requirement | Statement |
|---|---|
| VAULT-1 | A vault door takes `vaultDoorSeconds`, six by default, to open or close, animating the whole way: the wheel turns, the bolts draw, a short pause, then the leaf swings with a slow start and a heavy stop. Its sounds run the whole length. A placed vault door and a sealed one take the same time |
| VAULT-2 | Interacting with a vault door mid-swing reverses it from where it is |
| VAULT-3 | Collision during the swing matches what is drawn, a player cannot walk through until the leaf has moved far enough, and a player can never be trapped inside a vault door as it moves |
| VAULT-4 | Two clients observing the same vault door see the same swing, driven by the server |

**Not supported:** a vault door that snaps open; a swing speed set per door.

**Enforcement:** the server owns the swing and drives it to every client that can see the door.

### 5.28 Lower A Drawbridge

**Actor:** the player.

A drawbridge stands closed in its opening like a door. Opened, it falls outward on a hinge along its bottom edge and lies flat, and the player walks across it over a moat or a ravine. Closed again, it rises back into the opening.

| Requirement | Statement |
|---|---|
| BRIDGE-1 | A drawbridge hinges along the bottom edge of its opening and lowers outward, toward the side the placing player stood on |
| BRIDGE-2 | Lowered, the drawbridge lies flat in the row of blocks level with the door's bottom row, reaching outward from the doorway, as wide as the door and as long as the door is tall. Entities can walk on it |
| BRIDGE-3 | A drawbridge lowers only if every block of the space it would lie in is air or water. Otherwise it stays closed, and the acting player is told why. Only source water counts as water here, and flowing water counts as air. A deck lowered into source water is waterlogged, and the source remains when it rises |
| BRIDGE-4 | A lowered drawbridge occupies its deck as part of the door, and releases it when it rises |
| BRIDGE-5 | A drawbridge rising with an entity on its deck leaves that entity where it stood, falling if nothing is beneath it. It never carries, pushes, or traps an entity |
| BRIDGE-6 | Lowering and raising are animated and driven by the server |
| BRIDGE-7 | A locked drawbridge stays as it is, lowered or raised, until unlocked |
| BRIDGE-8 | Breaking any part of a drawbridge, including its lowered deck, removes the whole door and returns exactly one item and at most one lock |

**Not supported:** a drawbridge that lowers onto or moves blocks; a drawbridge that lowers inward over its own floor; a deck longer than the door is tall; a split drawbridge.

**Enforcement:** the server checks the deck space, moves the door, and owns the deck.

### 5.29 Raise A Portcullis

**Actor:** the player.

A portcullis takes no padlock. A Gate Lever raises and lowers it with no wire, so a builder protects the gate by where they put the lever.

| Requirement | Statement |
|---|---|
| GATE-1 | A Gate Lever is crafted from a lever, an iron ingot, and a chain, and goes on any wall or floor |
| GATE-2 | Sneak and use a portcullis with a Gate Lever in hand to link the item to that portcullis. A lever placed from a linked item is linked |
| GATE-3 | A lever must be placed within a configured range of its portcullis, 16 blocks by default, in the same dimension. Outside it, placing is refused with a message, and the item is kept |
| GATE-4 | One lever links to one portcullis. One portcullis can have many levers, so a gate can work from both sides |
| GATE-5 | Pulling a linked lever raises a lowered portcullis, or lowers a raised one |
| GATE-6 | A lever always shows whether its portcullis is raised or lowered, however it was moved |
| GATE-7 | Any player can pull a lever. A Gate Lever takes no lock and has no owner |
| GATE-8 | A lever gives no redstone signal |
| GATE-9 | Redstone still works on a portcullis. A pull holds until the signal next changes |
| GATE-10 | A portcullis closing onto an entity follows SLIDE-11 |
| GATE-11 | A lever whose portcullis is gone or not loaded does nothing, and tells the player why |
| GATE-12 | Breaking a lever returns one unlinked Gate Lever |
| GATE-13 | Villagers and other mobs never pull a lever |
| GATE-14 | Gate Levers can be turned off, and a lever then does nothing |
| GATE-15 | An unlinked Gate Lever cannot be placed, because nothing could link it afterwards. Linking a stack links every lever in it. Range is measured to the nearest cell of the portcullis |
| GATE-16 | Two pulls of one portcullis in the same tick count as one |

**Not supported:** a Gate Lever on any door but the portcullis; a padlock on a lever or a portcullis; linking a vanilla lever; a lever that links to several gates.

**Enforcement:** the server stores each link and moves the portcullis. A client cannot move a gate it has no lever for.

### 5.30 Let A Pet Through

**Actor:** the player.

A pet door has a small flap at its foot. With the door shut, the player's cat or dog walks through the flap, and nothing else can.

| Requirement | Statement |
|---|---|
| PET-1 | A pet door has one flap, whatever its size. At odd widths it sits at the bottom of the centre column. At even widths it sits at the bottom of the column just left of the centre line, as seen by the placing player, on whichever leaf holds that column |
| PET-2 | A closed, unlocked pet door lets a tamed pet no taller and no wider than one block pass through its flap. Players, hostile mobs, untamed animals, and anything larger collide with it as with any closed door |
| PET-3 | A tamed pet following its owner paths through a closed pet door as it would through open space |
| PET-4 | A locked pet door blocks pets too |
| PET-5 | A tamed pet from another mod passes exactly as a vanilla one does, when the game reports it as tamed |
| PET-6 | The flap swings visibly as a pet passes, for every client that can see it |
| PET-7 | Opened by hand, a pet door is an ordinary open door |

**Not supported:** letting untamed animals through; a flap that lets a player through; restricting the flap to one owner's pets; more than one flap.

**Enforcement:** the server decides which entities pass, through the collision it reports for each entity. A client cannot walk its player through a flap.

### 5.31 Hide A Door In A Wall

**Actor:** the player.

The player sets a camouflage door into a brick wall. Shut, it is a brick wall, with no seam or hinge to see.

| Requirement | Statement |
|---|---|
| CAMO-1 | On placement, each cell of a camouflage door takes the look of the nearest block beside it in its row, and the top row may take the look of the block above it |
| CAMO-2 | Only full, solid, opaque cube blocks can be copied. A cell with nothing to copy uses the closest allowed cell, then plain stone |
| CAMO-3 | Sneak and use with a block item in hand sets the look, and does not use up the item. This is a stated exception to DOOR-2. On a locked door it needs a matching key carried anywhere in the inventory. Without one, it acts as a normal use of a locked door and reveals nothing new. With any other item, sneak and use acts as a plain use, so a key in hand operates the lock as LOCK-15 says |
| CAMO-4 | A shut camouflage door fills its whole block, so it sits flush in the wall |
| CAMO-5 | Open, its leaf is a quarter of a block thick and shows the same look on both faces. Its edges are strips of the copied block |
| CAMO-6 | Biome colours on a copied block follow the door's position |
| CAMO-7 | A fitted lock is not drawn while the door is shut |
| CAMO-8 | A knock uses the copied block's sound, at a slightly hollow pitch |
| CAMO-9 | Breaking a camouflage door returns one door item, and the look is not kept |
| CAMO-10 | The look is drawn from whatever the active resource pack supplies for the copied block |
| CAMO-11 | Shut, a camouflage door counts as an opaque full block for light, shading and hidden faces, so nothing around it changes |
| CAMO-12 | The look is set per cell, both on placement and by hand. Sneak and use changes the cell that was clicked |
| CAMO-13 | Blocks tinted by biome are named by the `heistcraft:camouflage_tinted` block tag, which holds grass blocks and can be added to by a data pack. `camouflageCopiesTinted` off stops those blocks being copied, and looks already on a door stay |

**Not supported:** copying a block that is not a full cube, which rules out leaves, since they are see-through and not solid; a door that hides by sliding; a door that keeps its look on the item.

**Enforcement:** the server stores each cell's look. The client draws what it is told, and a client cannot change a look without a real use.

### 5.32 Get Someone's Attention

**Actor:** the player without the key, and any player at a door.

A player taps a door with an empty hand and it knocks, audibly, to everyone nearby. Where a doorbell is fitted beside the entrance, pressing it chimes for everyone in range.

| Requirement | Statement |
|---|---|
| KNOCK-1 | Knocking is a tap of an empty-handed attack on the door. Sustained holding breaks the door as normal |
| KNOCK-2 | The knock input never prevents a player from breaking a door when they intend to |
| KNOCK-3 | The knock input never interferes with opening, locking, unlocking, or picking |
| KNOCK-4 | Knocking works on every door: vanilla, the mod's own, multi-block, and locked |
| KNOCK-5 | Knocking works on a locked door, which is the case where it matters most |
| KNOCK-6 | The knock sound is chosen by the door's material |
| KNOCK-7 | The knock is audible to other players within a configured radius, not only to the knocker |
| KNOCK-8 | A doorbell is a placeable block, positioned independently of any door |
| KNOCK-9 | Pressing a doorbell chimes for every player within a configured radius |
| KNOCK-10 | A doorbell has a configurable cooldown |
| KNOCK-11 | Knocking and doorbells are each disableable independently, taking effect immediately including for doorbells already placed |
| KNOCK-12 | Radius and volume are configurable for both, independently of each other |
| KNOCK-13 | A doorbell stays pressed until it can chime again, and gives no redstone signal, so it can never open a door |
| KNOCK-14 | A doorbell on a server that turned doorbells off still presses, silently |
| KNOCK-15 | A knock is a vibration: a sculk sensor in range picks it up, on any door, the sculk door included |

**Not supported:** notifying an offline player; any message beyond sound; knocking on a block that is not a door; knocking with an item in hand; knocking in creative, where a hit breaks the door at once, or in adventure, where an honest client never sends the hit and the server refuses one that does; a doorbell that identifies who pressed it.

**Enforcement:** the server. The server decides that a knock happened and to whom it is audible, and plays it to them. Every sound the mod plays goes through the same server-side player, so reach and volume work the same way for all of them.

### 5.33 Configure The Mod As An Operator

**Actor:** the server operator.

An operator on a headless box, over SSH, with no client mod installed, changes any option the mod exposes and sees it take effect immediately on every connected client.

| Requirement | Statement |
|---|---|
| CFG-1 | Every option the mod supports is settable from the command line by an operator. Not most options, every option |
| CFG-2 | Server configuration is stored per world, as JSON, under the world save directory |
| CFG-3 | A missing configuration file yields the defaults and writes them out |
| CFG-4 | A malformed configuration file falls back to defaults, logs clearly, and preserves the broken file rather than overwriting it |
| CFG-5 | Out-of-range values are clamped on load, so a bad edit never prevents a server starting |
| CFG-6 | A minimum above its maximum is reconciled downward on load, logged, and written back |
| CFG-7 | The command path rejects an invalid value with a clear message rather than silently clamping it |
| CFG-8 | Every mutating configuration command node requires operator permission level 2. The crew commands change no configuration, and CREW-2 sets their level. The skill commands need level 2 too (TREE-18) |
| CFG-9 | A status command reports current values in readable form, and a reset command puts one option or a whole section back to its defaults |
| CFG-10 | Changes take effect without a restart |
| CFG-11 | Changes persist across restart |
| CFG-12 | Every setting reachable from a configuration screen is also reachable from the command tree, and the two share their validation rather than reimplementing it |
| CFG-13 | Configuration is validated in one place, so a hand-edited file, a command, and a screen all land on the same values |

#### The Option Surface

| Section | Option | Default | Range |
|---|---|---|---|
| `multiBlock` | `minDoorHeight`, `maxDoorHeight` | 2, 5 | 2 or more |
| `multiBlock` | `minDoorWidth`, `maxDoorWidth` | 1, 5 | 1 or more |
| `multiBlock` | `splitWideDoorsIntoDoubleDoors` | On | |
| `slidingDoors` | `slidingDoorsEnabled` | On | |
| `slidingDoors` | `automaticOpeningEnabled` | On | |
| `slidingDoors` | `automaticDetectionDistance` | 3 | 1 to 8 |
| `locks` | `locksEnabled` | On | |
| `locks` | `lockpickingEnabled` | On | |
| `locks` | `keyringCapacity` | 12 | 1 to 64 |
| `locks` | `dropLockOnBreak` | On | Off destroys the lock with its door |
| `locks` | `minigameEnabled` | On | Off uses the timer |
| `locks` | `pickDurations`, for gold, copper, iron and diamond | 40, 60, 100, 160 ticks | 1 or more, never falling from one metal to the next |
| `knocking` | `knockingEnabled` | On | |
| `knocking` | `knockRadius` | 16 | 1 to 64 |
| `knocking` | `knockVolume` | 100% | 1 to 100% |
| `knocking` | `doorbellsEnabled` | On | |
| `knocking` | `doorbellRadius` | 24 | 1 to 64 |
| `knocking` | `doorbellVolume` | 80% | 1 to 100% |
| `knocking` | `doorbellCooldown` | 40 ticks | 0 to 1200 |

#### Feature Sections

Every feature below has one settings section, following the same shape: one typed settings record, one command branch at `/heistcraft <section>`, one headed group on the configuration screen, a tooltip for every setting, and one part of the status output. Where a number stated in use cases 5.1, 5.3 to 5.12, 5.14 to 5.19, 5.27, 5.29, 5.31 and 5.35 is an option, its default is here.

| Section | Option | Default | Range |
|---|---|---|---|
| `advancements` | `advancementGoalXp` | 50 | 0 to 1000 |
| `advancements` | `advancementChallengeXp` | 100 | 0 to 1000 |
| `loot` | `worldLootEnabled` | On | |
| `loot` | `worldLootWeight` | 100% | 0 to 500% |
| `loot` | `lockLootEnabled` | On | |
| `loot` | `pickLootEnabled` | On | |
| `locksmith` | `locksmithEnabled` | On | |
| `locksmith` | `locksmithShopsEnabled` | On | |
| `locksmith` | `keyCopyEmeralds` | 1 | 1 to 16 |
| `locksmith` | `keyCopyEnabled` | On | |
| `builtInLocks` | `builtInLocksEnabled` | On | |
| `builtInLocks` | `vaultDoorMetal` | Iron | Any metal |
| `builtInLocks` | `netheriteDoorMetal` | Netherite | Any metal |
| `builtInLocks` | `vaultHatchMetal` | Iron | Any metal |
| `builtInLocks` | `builtInStartsLocked` | Off | |
| `builtInLocks` | `vaultDoorSeconds` | 6 | 2 to 20 |
| `switches` | `keyholesEnabled` | On | |
| `switches` | `keyholePulseTicks` | 100 | 20 to 1200 |
| `switches` | `keyholeLatchEnabled` | On | |
| `switches` | `keyholePickingEnabled` | On | |
| `alarms` | `alarmsEnabled` | On | |
| `alarms` | `alarmRadius` | 32 | 1 to 64 |
| `alarms` | `alarmVolume` | 100% | 1 to 100% |
| `alarms` | `alarmCooldownTicks` | 200 | 20 to 6000 |
| `alarms` | `alarmDoorbellRadius` | 8 | 0 to 32 |
| `alarms` | `alarmOnGiveUp` | On | |
| `gateLevers` | `gateLeversEnabled` | On | |
| `gateLevers` | `gateLeverRange` | 16 | 1 to 64 |
| `camouflage` | `camouflageHidesLock` | On | |
| `camouflage` | `camouflagePickByHand` | On | |
| `camouflage` | `camouflageCopiesTinted` | On | |
| `hatches` | `minHatchSize` | 1 | 1 or more |
| `hatches` | `maxHatchSize` | 5 | 1 or more |
| `hatches` | `splitWideHatches` | On | |
| `hatches` | `trapdoorLocksEnabled` | On | |
| `vaults` | `vaultsEnabled` | On | |
| `vaults` | `waystationEnabled`, `customsHouseEnabled`, `mintEnabled`, `bankEnabled`, `deepReserveEnabled`, `blackTreasuryEnabled` | On | |
| `vaults` | `vaultRarity` | 100% | 25 to 400%, of the spacing and separation in 5.1 |
| `vaults` | `waystationRarity`, `customsHouseRarity`, `mintRarity`, `bankRarity`, `deepReserveRarity`, `blackTreasuryRarity` | 100% | 25 to 400%, on top of `vaultRarity` |
| `vaults` | `heatStirring`, `heatAlarm`, `heatFailsafe` | 25, 60, 90 | 1 to 100, in that order |
| `vaults` | `heatResetMinutes` | 5 | 1 to 60 |
| `vaults` | `disconnectHoldMinutes` | 60 | 0 to 240 |
| `vaults` | `sealsPerReserve` | 1 | 1 to 3 |
| `vaults` | `heatGain` | 100% | 10 to 500% |
| `vaults` | `heatCooling` | 100% | 0 to 500% |
| `vaults` | `enemyScale` | 100% | 25 to 400% |
| `vaults` | `failsafesEnabled` | On | |
| `vaults` | `failsafeWarningSeconds` | 30 | 5 to 120 |
| `vaults` | `failsafeLavaDestroysItems` | On | |
| `vaults` | `rearmDays` | 7 | 0 to 100, where 0 never re-arms |
| `vaults` | `perPlayerLoot` | On | |
| `vaults` | `vaultLootScale` | 100% | 25 to 400% |
| `vaults` | `drillEnabled` | On | |
| `vaults` | `drillSeconds` | 180 | 30 to 600 |
| `vaults` | `sealsRequired` | 3 | 1 to 9 |
| `vaults` | `deedsEnabled` | On | |
| `vaults` | `deedChance` | 5% | 0 to 100% |
| `vaults` | `skeletonKeyEnabled` | On | |
| `fence` | `fenceEnabled` | On | |
| `fence` | `hideoutChance` | 33% | 0 to 100% |
| `fence` | `fencePriceScale` | 100% | 25 to 400% |
| `fence` | `stolenOnly` | On | |
| `heists` | `sideEntriesOpen` | 2 | 1 to 4 |
| `heists` | `suspicionGain` | 100% | 10 to 500% |
| `heists` | `noticeSpeed` | 100% | 25 to 400% |
| `heists` | `awarenessIndicators` | On | |
| `heists` | `markSeconds` | 60 | 10 to 600 |
| `heists` | `planBonus` | 15% | 0 to 100% |
| `heists` | `crewMaxSize` | 4 | 2 to 8 |
| `heists` | `crewShareScale` | 100%, 75%, 60%, 50%, 45% | Each 10 to 100%, never rising with crew size |
| `heists` | `interiorRerollEnabled` | On | |
| `heists` | `structureRepairEnabled` | On | |
| `heists` | `structureRepairMinutes` | 10 | 1 to 120 |
| `heists` | `downedEnabled` | On | |
| `wanted` | `wantedEnabled` | On | |
| `wanted` | `bountyPartiesEnabled` | On | |
| `wanted` | `wantedDecayDays` | 2 | 1 to 30 |
| `wanted` | `bountyIntervalMinutes` | 20 | 5 to 120 |
| `guns` | `gunsEnabled` | On | Off removes guns, ammo and gun mods from recipes and the Fence |
| `guns` | `gunDamage` | 100% | 10 to 500% |
| `guns` | `gunJamsEnabled` | On | |
| `guns` | `gunCleanShots` | 60 | 10 to 500 |
| `guns` | `gunJamStart` | 2% | 0 to 50% |
| `guns` | `gunJamMax` | 15% | 0 to 90%, at least `gunJamStart` |
| `guns` | `explosivesBreakBlocks` | On | |
| `guns` | `explosivesBreakBlocksInWard` | Off | |
| `gore` | `dismembermentEnabled` | On | |
| `gore` | `playersCanBeMaimed` | On | |
| `jobs` | `caravanEnabled`, `museumEnabled`, `bullionRunEnabled` | On | |
| `jobs` | `caravanIntervalDays` | 3 | 1 to 30 |
| `jobs` | `museumChance` | 10% | 0 to 100% |
| `jobs` | `bullionRarity` | 100% | 25 to 400%, of a spacing of 80 chunks and a separation of 24 |
| `jobs` | `villageChestsOwned` | On | Off leaves village chests as vanilla has them |
| `jobs` | `grudgeFadePerDay` | 20 | 1 to 200 |
| `jobs` | `contractsEnabled` | On | |
| `jobs` | `contractBonus` | 50% | 0 to 200% |
| `skills` | `skillsEnabled` | On | |
| `skills` | `skillXpScale` | 100% | 10 to 500% |

| Requirement | Statement |
|---|---|
| CFG-14 | Every on or off choice, number, chance, duration, and radius in a feature's rules is an option, with the default this document states. Structure layouts and advancement criteria are data, changed by a data pack. The heat and pay tables in 5.1, the HEIST, AWARE, REWARD, UNIQUE, WAYS, PLAN, CREW, SHARE, WANTED, ROLL, COOP, FENCE, KIT, GUN, BOOM, AMMO, MOD, BENCH, QUIET, GORE, PICK, LOOT, SMITH, JOB, VILLAGE, CONTRACT, REP, HIDE, and TREE requirements with their tables, the Fence's Shelf table and its vault box chances, and a Muscle's drill range in HEIST-24, are the exception: only the options in the `heists`, `wanted`, `guns`, `gore`, `jobs`, and `skills` sections, and the existing options they name, are settings, and every other number in them is a fixed design value. A gun's stats are the defaults in its data file, and a job's facts are in its heist definition (SCALE-1), both data a pack can change |
| CFG-15 | Each feature has one settings section, and adding a section takes no change to the command tree or the screen beyond naming it |
| CFG-16 | Every option has a label and a tooltip, shown on the screen and in the command's feedback |
| CFG-17 | An option that picks a metal is a choice from the five metal tiers, in both the command and the screen |
| CFG-18 | A setting that only applies to new world generation says so in its tooltip |
| CFG-19 | Changing a metal setting applies to doors placed afterward, and doors already standing keep their lock |
| CFG-20 | With `builtInLocksEnabled` off, new doors place with no lock and take a padlock like any door, and a lock already on one is treated as a fitted lock. With `trapdoorLocksEnabled` off, fitted trapdoor locks behave as LOCK-12 says for all locks. With `keyCopyEnabled` off, locksmiths do not offer key copying. With `perPlayerLoot` off, a deposit box holds one shared roll |

There is no option to make a vault's shell breakable, and no option that lets anyone but creative and spectator players through it.

**Not supported:** a per-player configuration override; configuring a server without operator permission; an option that exists only in the graphical screen; a client editing a server-owned value by editing its own files.

**Enforcement:** the server. It is the only writer of configuration, and it gates every configuration change behind operator permission level 2, except the one UI-10 allows.

### 5.34 Configure And Discover From The Client

**Actor:** the player, and the pack author.

A player opens the mod's configuration screen from Mod Menu and sees what the server is actually running. A player with a recipe viewer installed looks up how to craft a lock and finds the same explanation whichever viewer they use.

| Requirement | Statement |
|---|---|
| UI-1 | The configuration screen presents every server option and every client state option with its current value, with client state first |
| UI-2 | The screen shows what the server is running, not what the client's own file says |
| UI-3 | A change to a server-owned value is sent to the server rather than applied locally |
| UI-4 | A non-operator on a dedicated server sees current values, cannot change server-owned ones, and is shown why rather than having input silently discarded |
| UI-5 | Numeric inputs are constrained to the same ranges the configuration enforces, and a rejected value is reported clearly |
| UI-6 | Client state applies locally, persists per installation, and is sent nowhere. `sirenLights`, `heatHud` (HEIST-70) and `showSettingsHint` (all on by default), `goreLevel` (GORE-6), `awarenessMarkers` and `awarenessWedges` (AWARE-18), `cameraShake` (FEEL-5, 100% by default, from 0 to 100%) and `aimToggle` (AIM-1, off by default) are client state |
| UI-7 | The mod runs correctly with none of Mod Menu, EMI, or JEI installed, and with any combination of them |
| UI-8 | Recipe viewer entries are written once and shared, so EMI and JEI show identical content |
| UI-9 | The mod declares an icon, so it is identifiable in the mod list and on its distribution page |
| UI-10 | Editability follows the player's permission level, not the player count. A player who holds operator permission in the world they are connected to may edit server-owned values. In singleplayer, the world's owner may edit them on the screen with cheats off, as they may change the difficulty. A guest on a LAN world needs operator permission |
| UI-11 | Every item the mod ships has a recipe viewer info entry that says what it does: each door, hatch, lock, and key, the keyring, each lockpick, the doorbell, the alarm tumbler, the keyhole switch, the Gate Lever, the Locksmith's Bench, and every heist item, gun, mod, and piece of heist gear |

**Not supported:** a screen-only option; a client changing a server-owned value; a recipe viewer being required.

**Enforcement:** the server. The screen is a view over the server's values, and its write path is a request the server may refuse.

### 5.35 Work Through The Advancements

**Actor:** the player.

The mod has its own advancement tab, on a custom background: one large locksmith's blueprint that scrolls with the tab. It is a web of goals, not a line: most branches start at the root, so a player can begin anywhere, and a builder and a burglar each find their own path. Some advancements stay secret until earned.

| Advancement | Icon | Earned by | Follows | Kind |
|---|---|---|---|---|
| Knock Knock | Iron key | Opening a world with the mod: the root | | Root |
| Door To Door | Glass door | Crafting any door from this mod | Knock Knock | Task |
| It Fits! | Barn door | Placing a door wider than one block | Door To Door | Task |
| Go Big Or Go Home | Keep door | Placing a five by five door | It Fits! | Goal |
| Double Trouble | Windowed door | Placing a double door | It Fits! | Task |
| All The Moves | Portcullis | Opening a door of every motion | Door To Door | Goal |
| Door Hoarder | Vault door | Having held every style | All The Moves | Challenge |
| Moat-ivated | Drawbridge | Crossing a lowered drawbridge over water | Knock Knock | Task |
| Who's A Good Door? | Pet door | Seeing a tamed pet use a pet door | Knock Knock | Task |
| Now You See Me | Camouflage door | Placing a camouflage door | Knock Knock | Task |
| Hatch Me If You Can | Oak hatch | Placing a hatch of three by three or more | Knock Knock | Task |
| Anybody Home? | Saloon door | Knocking on a door | Knock Knock | Task |
| Ding Dong | Doorbell | Ringing a doorbell | Anybody Home? | Task |
| Gatekeeper | Gate Lever | Raising a portcullis with a Gate Lever | Knock Knock | Task |
| Locked And Loaded | Iron lock | Locking a door | Knock Knock | Task |
| Seeing Double | Gold key | Copying a key | Locked And Loaded | Task |
| Head Janitor | Keyring | Filling a keyring | Seeing Double | Goal |
| Turn The Key | Keyhole switch | Opening a door with a keyhole switch | Locked And Loaded | Task |
| Trip Wire | Alarm tumbler | Fitting an alarmed lock | Locked And Loaded | Task |
| Trade Secrets | Locksmith's Bench | Trading with a locksmith | Knock Knock | Task |
| Master Craftsman | Diamond lock | Trading with a master locksmith | Trade Secrets | Goal |
| Sweet Spot | Lockpick | Picking any lock | Knock Knock | Task |
| Heavy Metal | Iron lock | Picking an iron lock | Sweet Spot | Goal |
| Nerves Of Steel | Diamond lock | Picking a diamond lock | Heavy Metal | Challenge |

Hidden advancements show nothing until earned.

| Advancement | Icon | Earned by | Follows | Kind |
|---|---|---|---|---|
| Did You Try The Key? | Copper key | Trying to open a locked door while carrying its key | Locked And Loaded | Task |
| Snap Decision | Lockpick | Snapping a pick | Sweet Spot | Task |
| Nice Try | Netherite lock | Trying to pick a netherite lock | Sweet Spot | Task |
| Ding Dong Ditch | Doorbell | Being 16 blocks away within five seconds of ringing a doorbell | Ding Dong | Task |
| Nothing To See Here | Camouflage door | Locking a shut camouflage door | Now You See Me | Task |
| Mind The Gap | Iron hatch | Falling ten blocks through an open hatch | Hatch Me If You Can | Task |
| Security Theatre | Alarm tumbler | Hearing an alarm from a lock whose key you carry | Trip Wire | Task |

Vault advancements are hidden, and form their own branch from the root. Casing The Joint follows the root, and the rest follow Casing The Joint.

| Advancement | Icon | Earned by | Kind |
|---|---|---|---|
| Casing The Joint | Survey map | Entering a vault structure | Task |
| Smooth Criminal | Lockpick | Getting away from a vault after a quiet run | Goal |
| Loud And Proud | Thermal drill | Drilling through a vault door | Goal |
| Bank Job | Gold lock | Looting all three levels of a bank in one run | Challenge |
| Swim For It | Copper lock | Leaving a flooding customs house alive | Goal |
| The Floor Is Lava | Iron lock | Leaving a mint during its pour alive | Goal |
| Quiet As A Mouse | Sculk door | Robbing a Deep Reserve at quiet heat | Challenge |
| Tax Evasion | Sovereign Key | Defeating the Auditor | Challenge |
| Home Sweet Vault | Deed | Retiring a structure with a Deed | Goal |
| Tricks Of The Trade | Stethoscope | Learning a first skill | Task |
| Master Of The Craft | Whisper Pick | Learning every skill in one tree, at every rank | Challenge |

Each vault also has a hidden elite advancement, earned by meeting all three of its elite challenges in one run (COOP-11). It follows Casing The Joint.

| Requirement | Statement |
|---|---|
| ADV-1 | The mod has its own advancement tab, with the advancements in the tables above and the six elite advancements |
| ADV-2 | The tab draws one 512 by 256 painting of the mod's own at full size. It scrolls with the tab and wraps on both axes, and shows no 16 pixel repeat. Other tabs are unchanged |
| ADV-3 | The tab's icon is the iron key. Every advancement uses one of the mod's own items as its icon |
| ADV-4 | The tree is non-linear: no chain runs longer than three steps, and at least nine advancements start directly from the root |
| ADV-5 | The root is earned on opening the world, and shows no toast or chat message |
| ADV-6 | Hidden advancements show nothing in the tab until earned, and announce themselves as any other does |
| ADV-7 | Goal advancements give 50 experience and challenge advancements give 100, as configured. Tasks give none |
| ADV-8 | An advancement earned in steps shows its progress, such as styles held or motions opened |
| ADV-9 | Every advancement is granted by the server, to the player who did the thing, or who heard it for Security Theatre, and minigame and timer picks count the same |
| ADV-10 | An advancement that a setting rules out, such as a feature turned off or a smaller size limit, cannot be earned, and hides nothing else |
| ADV-11 | Seeing a pet use a pet door means being within 16 blocks with a clear line to the flap. Crossing a drawbridge means walking its deck from end to end, in either direction, with water under some part of it |

**Not supported:** advancements a client can declare; a single linear path; a hidden advancement that blocks a visible one.

**Enforcement:** the server decides every criterion.

### 5.36 Learn The Mod From The Crew's Notebook

**Actor:** the player.

A player reads the Crew's Notebook to learn how to do anything in the mod. It is a battered notebook passed from crew to crew, written as thieves would write it, and it still teaches every rule with its real numbers.

| Requirement | Statement |
|---|---|
| GUIDE-1 | The guide is one book, the Crew's Notebook, built on Patchouli through the shared `journal` module (LINK-8). Its cover, pages and fonts are in the mod's style |
| GUIDE-2 | Every player is given one the first time they join a world with the mod. It is also crafted at a crafting table from a book and an iron nugget, shapeless, and a Fence sells it at Novice (5.3) |
| GUIDE-3 | It covers every mechanic in this document: doors and their styles, locks, keys and keyrings, picking and the minigame, alarms and knocking, the Locksmith, vaults and heat, the three ways in, guards and awareness, crews and fair loot, planning, the Fence and laundering, wanted levels, contracts and reputation, skills and powers, the other jobs, stealing from villages and making up for it, gear, guns and controls, ammo, mods, the bench, explosives, stealth weapons and gore |
| GUIDE-4 | An entry about something the player has not met yet stays hidden until the advancement behind it is earned. Controls, doors, locks and guns are open from the start |
| GUIDE-5 | It is written by people who live in the world: a notebook added to by several crews, in a heist voice, with notes in the margin, warnings underlined and lines struck out. It names controls by the player's own keys and never speaks of players, settings or mods |
| GUIDE-6 | Most entries carry a pencil sketch on the page after their first, drawn from the mod's own models in a blueprint and graphite style, as Nightborn's plates are drawn from its models (its GUIDE-6) |
| GUIDE-7 | Every page is translated into every shipped language (A11Y-7) |

**Not supported:** a guide outside Patchouli; entries that need the internet.

**Enforcement:** the server gives the book and grants the advancements that open its entries. The client draws the pages.

## 6. Permissions

HeistCraft has no ownership model and no permission system for doors. Access to a locked door is proven by an item, and the only permission concept in the mod is operator permission, over configuration and the skill commands (TREE-18). The crew commands have one rule of their own: only a crew's leader invites and kicks (CREW-2).

**The adversary is a modified client.** Every rule that matters is decided on the server. Hiding a control, greying out a field, or omitting a screen is never the enforcement of a rule.

### Capability Matrix

| Capability | Any player | Keyholder | Lockpick holder | Operator |
|---|---|---|---|---|
| Open an unlocked door | Yes | Yes | Yes | Yes |
| Open a locked door | No, rattles | No, rattles | No, rattles | No, rattles |
| Lock or unlock a door | No | Yes, matching UUID | No | No, unless holding a matching key |
| Apply a lock to a door without a built-in lock | Yes, holding a lock | Yes | Yes | Yes |
| Unlock without a key | No, except a gold or copper lock with Kick It In (5.12) | n/a | Yes, unless netherite | As any player, or as a lockpick holder while holding one |
| Break a door and recover its lock or built-in id | Yes, except a sealed vault door | Yes, except a sealed vault door | Yes, except a sealed vault door | Yes, except a sealed vault door |
| Knock, and ring a doorbell | Yes | Yes | Yes | Yes |
| Operate a keyhole switch | No | Yes, matching UUID | Yes, by picking, unless netherite | No, unless holding a matching key |
| Break a sealed vault door or reinforced shell, outside creative | No | No | No | No |
| Open an automatic door by walking up to it | Yes, unlocked | Yes, unlocked | Yes, unlocked | Yes, unlocked |
| Pass through a closed pet door | No, pets only | No | No | No |
| Pull a Gate Lever | Yes | Yes | Yes | Yes |
| Create, join, leave, or list a crew | Yes | Yes | Yes | Yes |
| Invite to or kick from a crew they lead | Yes | Yes | Yes | Yes |
| Learn a skill, fill their power bar, and use a power they learned | Yes | Yes | Yes | Yes |
| Give a player skill points, or make them forget for free | No | No | No | Yes, level 2 |
| Hurt another player with a gun, stealth weapon, or explosive | Only with the server's PvP on | Only with the server's PvP on | Only with the server's PvP on | Only with the server's PvP on |
| Read configuration | Yes | Yes | Yes | Yes |
| Change configuration | No | No | No | Yes, level 2 |

Operator permission carries no authority over locks. An operator holds no master key, and opening a locked door they lack a key for means picking it or breaking the door, exactly as for any other player. A sealed vault door can never be broken, outside creative, and opens only in the ways section 5.1 lists.

| Requirement | Statement |
|---|---|
| PERM-1 | Access to a lock is proven by holding a matching key, and by nothing else. PERM-7 lists the ways past a lock without one. A sealed vault door has its own ways in: HEIST-23, HEIST-24, HEIST-26, and HEIST-36 |
| PERM-2 | There is no ownership, no trust list, and no permission model for doors |
| PERM-3 | Operator permission governs configuration and the skill commands (TREE-18) only, and grants no privileged access to any lock |
| PERM-4 | Every mutating configuration path requires operator permission level 2, whether reached from a command or from a screen. The one exception is the owner of a singleplayer world, on the screen (UI-10) |
| PERM-5 | Every access decision is made on the server against server-held state |
| PERM-6 | A client is never trusted to report which items it holds, whether it solved a pick, or what a configuration value is |
| PERM-7 | A lock on a door nobody holds a key for is administered by nobody. It is opened by picking it, by Kick It In if the lock is gold or copper (5.12), by breaking the door, or, for a fitted lock, by breaking the lock with a breaching shell (LOCK-20), except on a sealed vault door |
| PERM-8 | Any player holding a lock may apply it to any door that takes one, including one they did not place. Because there is no ownership, the mod does not distinguish the two |
| PERM-9 | The counterplay to an unwanted lock is the counterplay to any lock: the ways past it in PERM-7. Breaking the door gives the lock, or the door itself for a built-in lock. A sealed vault door cannot be broken |

## 7. Client And Server

**There is no singleplayer mode in this architecture.** A single-player world is an integrated server with one client, running the same code down the same path as a dedicated server with two hundred. Every requirement in this document is framed around which side decides, never around how many players are present, because a rule written as "check this in multiplayer" is a rule that breaks the moment somebody opens their world to LAN.

### The Boundary

| The server owns | The client does |
|---|---|
| Door state, and whether an interaction opens a door | Renders doors and their animations |
| Opening detection, refusal, and placement | Draws refusal feedback it is sent |
| Lock state, and every access check | Draws lock feedback it is sent |
| Picking attempts, their duration, and their outcome | Renders the picking progress and animation it is told about |
| Which players hear a knock or a chime | Plays the sounds it is sent |
| Configuration, and every write to it | Mirrors configuration for display and prediction |
| Animation state for doors whose motion is animated: slide, part, rise, lower, and the vault door's swing | Interpolates and draws the motion |
| Which players are in range of an automatic door | Draws the door opening |
| Which entities pass through a pet door, and whether a drawbridge may lower | Draws the flap and the deck |
| A camouflage door's look per cell | Draws the copied block |
| Heat, failsafes, and each player's vault share | Plays the sounds it is sent, draws the siren light for the heat band it is told, timed from world time so every client matches, and draws the heat panel from the reading it is sent |
| Each enemy's state, and when its attack lands | Plays that state's animation |
| Every watcher's awareness of every player, and what a watcher sees | Draws the awareness markers and wedges and plays their sounds from what it is sent |
| Each run's result, each prize chest roll, and the uniques a player has found | Draws the prize chest's light, its opening and the loot screen, and plays the success and first find moments, from what it is sent |
| Suspicion, casing, plans, crews, roles, shares, wanted levels, and each run's interior | Draws the suspicion reading, the Blueprint map, the plan screen, pings, the wanted bells, and the heist summary from what it is sent |
| Every shot, hit, jam, reload, explosion, fitted mod, and limb roll, every bench recipe, and every structure repair | Draws the gun, its pose and mods, the view kick, zoom, sway and crosshair spread, shots, smoke, muzzle flash, casings, impacts, hit marks, shake, the ammo counter, and gore at its `goreLevel`, and sends when it starts and stops aiming |
| Each job's route and heat, who owns a village's chests, every grudge, contracts, and reputation | Draws the contract board and the Fence's contacts from what it is sent |
| Skill experience, points, skills, cooldowns, and what every power does | Draws the skill screen, the power bar and each power's cues, and sends what the player asks to learn, slot or use |

| Requirement | Statement |
|---|---|
| NET-1 | The server's configuration is the configuration. The client's copy is a mirror, and nothing decides anything from it |
| NET-2 | Exactly one service on the server reads, writes, and announces configuration |
| NET-3 | Every configuration change fans out to every connected player, not only to the player who caused it |
| NET-4 | A joining player receives the current values before they can interact with a door |
| NET-5 | The mirror is cleared when the connection drops, so the next server joined is never read through the last one's values |
| NET-6 | A client that has not heard from a server reads the shipped defaults |
| NET-7 | A change that sets a value to what it already was is not broadcast |
| NET-8 | Client-only code lives in the client source set, and a dedicated server starts without loading a single client class |
| NET-9 | The mod is required on the server and on every client, because its blocks and sounds are registered and a vanilla client cannot join without them |

### Concurrency

Concurrency exists whatever the player count. A hopper and a hand-opened container race a single player, and two players at one door is the ordinary case, not the exotic one.

| Requirement | Statement |
|---|---|
| CONC-1 | Two players interacting with the same door in the same tick leave it in a coherent state |
| CONC-2 | Two players picking the same lock, or picking and unlocking it, resolve to one coherent outcome |
| CONC-3 | Rapid repeated interaction with a sliding door never leaves the animation disagreeing with the door's state |
| CONC-4 | Configuration writes are serialised, so two operators changing values in the same tick cannot interleave into a state neither asked for |
| CONC-5 | A door moved by a piston has its attachments lifted before any block moves, so a column of blocks moving into each other's positions cannot overwrite an attachment that has not moved yet |
| CONC-6 | Two players at a Dutch door, one clicking each part in the same tick, leave it in one of its three allowed states |
| CONC-7 | An automatic door approached by one player while another unlocks or locks it resolves to one coherent state |

### Per-Player State

| Requirement | Statement |
|---|---|
| PLAYER-1 | A picking attempt belongs to one player and does not survive their disconnection |
| PLAYER-2 | Client state is per installation, stored in the client's configuration directory, and never sent anywhere |
| PLAYER-3 | Refusal and rattle messages are delivered to the acting player. The rattle is a door sound, so everyone nearby hears it, as they do knocks and chimes. The sound stays private only for a refused second lock or a lock refused because locks are off |
| PLAYER-4 | A player's skill experience, points, skills, cooldowns and power bar are synced only to them. Other players see a power's clip and hear its sounds, and nothing else |

## 8. Non-Functional Requirements

### Safety

| Requirement | Statement |
|---|---|
| SAFE-1 | Placing a door consumes exactly one door item, and replaces only replaceable blocks inside the detected opening |
| SAFE-2 | Breaking a multi-block door returns exactly one door item, whichever part was broken |
| SAFE-3 | Breaking a door carrying a fitted lock yields exactly one lock, or none where configured to destroy it, and never more than one. A built-in lock yields no lock item |
| SAFE-4 | Copying a key by crafting consumes its metal bar and yields one copy. Copying through a locksmith consumes the payment. The original is never consumed |
| SAFE-5 | Total item count in the world before an operation equals the count after, for every operation that moves or grants items |
| SAFE-6 | A failed or interrupted picking attempt consumes at most the lockpick it was configured to break |
| SAFE-7 | Dyeing a door consumes one dye and yields the one door it was given |
| SAFE-8 | A lowering drawbridge never replaces or destroys a block, and breaking it from any of its blocks returns exactly one item |
| SAFE-9 | Crafting or buying a lock, however the player takes it, or placing a door with no id, gives exactly one key |
| SAFE-10 | Key copying by a locksmith returns the original and gives one copy |
| SAFE-11 | Adding a tumbler consumes one tumbler and yields the one lock it was given |

### Performance

| Requirement | Statement |
|---|---|
| PERF-1 | The mod adds no per-tick cost for a door standing closed. An open multi-block door schedules one block tick on its controller every four ticks, and stops when it closes, because a door that moves stops neighbouring the redstone that opened it. Its only other ambient cost is the per-block-change check in PERF-5. The exceptions are PERF-7 and PERF-8 |
| PERF-2 | Attachment lookup cost is independent of how many attachments the world holds, and never scans |
| PERF-3 | Opening detection is bounded by the configured maximum size, never by the size of the surrounding build |
| PERF-4 | The access check is bounded by the player's loose inventory and their keyrings, and short-circuits on the first match |
| PERF-5 | Attachment cleanup costs a type check and a comparison per block change, and does nothing until an attachment type is registered |
| PERF-6 | A configuration change costs one small packet per connected player |
| PERF-7 | An automatic door costs one player search, bounded by its detection distance, every ten ticks while it is inside a player's simulation distance, and nothing otherwise |
| PERF-8 | A door with an animated motion costs ticks only while it is moving, and nothing once it comes to rest |
| PERF-9 | Deciding whether an entity passes a pet door costs one tamed check against the colliding entity, and never a search |
| PERF-10 | A vault structure costs nothing while no player is inside its ward, apart from restoring itself (HEIST-51) and re-rolling its interior (ROLL-8) |
| PERF-11 | A camouflage door costs no more to draw than the blocks it copies |
| PERF-12 | Advancements add no per-tick cost, except one distance check per tick for the five seconds after a player rings a doorbell |
| PERF-13 | Vault lamps cost nothing to draw while their structure is quiet, and a lamp's light changes on its beat and never between. Six active lamps in a room, or thirty enemies in view, stay close to normal frame time |
| PERF-14 | Awareness is worked out every 2 ticks, and only for watcher and player pairs within sight range (AWARE-2). Outside a ward it costs nothing for a player who is not committing a crime or stealing from a village's chest. A shot or a blow is checked once, when it happens. With 4 players and 30 watchers in one ward it adds under 0.2 ms to the server tick, and drawing 8 markers and 8 wedges adds under 0.5 ms to the client frame, both read from the debug profiler |

### Persistence

Rows are what must survive; columns are the ways a world can interrupt it.

| State | Chunk unload | World reload | Server restart | Player death or disconnect |
|---|---|---|---|---|
| Door blocks and their open state | Survives, vanilla | Survives, vanilla | Survives, vanilla | Unaffected |
| Multi-block structure state | Survives | Survives | Survives | Unaffected |
| A dyed door's colour | Survives | Survives | Survives | Unaffected |
| A Dutch door's part state, and a lowered drawbridge's deck | Survives | Survives | Survives | Unaffected |
| A door partway through its motion | Settles into the state it was moving toward | Settles | Settles | Unaffected |
| Lock attachment and its UUID | Survives | Survives | Survives | Unaffected |
| A camouflage door's look | Survives | Survives | Survives | Unaffected |
| A keyhole switch's binding, and a Gate Lever's link | Survives | Survives | Survives | Unaffected |
| A vault structure's heat, who has taken their share, and whether it is retired | Survives | Survives | Survives | Unaffected |
| Rolled deposit box items and rescue box items | Survives | Survives | Survives | Unaffected |
| A keyhole switch's latched signal | Survives | Survives | Survives | Unaffected |
| A structure's run counter and its rolled interior | Survives | Survives | Survives | Unaffected |
| A crew and its committed plans | Unaffected | Survives | Survives | Survives |
| A player's wanted level | Unaffected | Survives | Survives | Survives |
| Whether a chest belongs to a village | Survives | Survives | Survives | Unaffected |
| A village's grudge against a player, and what they can still give back | Survives, and keeps counting down | Survives | Survives | Survives |
| The uniques a player has found, their unique chance for each kind of structure, and the structures they have robbed | Unaffected | Survives | Survives | Survives |
| A player's skill experience, points, skills, power bar and cooldowns | Unaffected | Survives | Survives | Survives |
| A player's reputation, contract offers and contract | Unaffected | Survives | Survives | Survives |
| A gun's rounds, wear, and fitted mods | Survives, on the item | Survives, on the item | Survives, on the item | Stays on the item wherever it goes |
| A body in a ward, until its structure re-arms | Survives | Survives | Survives | Unaffected |
| Server configuration | Unaffected | Survives, per world | Survives, per world | Unaffected |
| Client state | Unaffected | Survives, per installation | Survives | Survives |
| Picking attempt in progress | Ends cleanly | Ends cleanly | Ends cleanly | Ends cleanly, leaving no residue |
| Client configuration mirror | Unaffected | Cleared on disconnect | Cleared on disconnect | Cleared |

| Requirement | Statement |
|---|---|
| PERSIST-1 | An attachment belongs to the door standing at its position, and leaves when that door leaves |
| PERSIST-2 | A stale attachment never silently applies to a different block later placed at the same position |
| PERSIST-3 | A door swinging open is a state change on the same block and keeps everything attached to it |
| PERSIST-4 | A mover that relocates a door relocates its attachments first, and anything left behind is removed |
| PERSIST-5 | Attachment removal reports why it happened, so an attachment type can decide whether to drop an item or discard it |
| PERSIST-6 | Attachments survive a world save and reload, decoding through the world's own registries |

### Accessibility

| Requirement | Statement |
|---|---|
| A11Y-1 | No state distinction relies on colour alone. Locked, unlocked, and picking are distinguishable by sound and by shape |
| A11Y-2 | Every refusal and every rattle is accompanied by an audible cue as well as a visible one, heard by the acting player |
| A11Y-3 | No effect's readability depends on particles, since a meaningful number of players run reduced particle settings |
| A11Y-4 | Every player-facing string is a translation key with shipped English text |
| A11Y-5 | The sculk door's silence covers opening and closing only. Its rattle, its knock, and every refusal stay audible, so A11Y-2 holds for it |
| A11Y-8 | Camera shake (FEEL-5) can be turned down or off with `cameraShake` (UI-6), and no gun effect flashes the whole screen |
| A11Y-6 | Siren light never flashes faster than about three times a second, and a client state option, on by default, turns its beams and pulse off. Another, also on by default, turns the heat panel off. The awareness markers and wedges have their own client options (AWARE-18) |
| A11Y-7 | Every player-facing string ships in English, German, Spanish, French, Brazilian Portuguese, Russian and Simplified Chinese, with the same keys, placeholders and line breaks in each |
| A11Y-9 | With `aimToggle` (UI-6) on, aiming never needs a button held |

### Compatibility

| Requirement | Statement |
|---|---|
| COMPAT-1 | A vanilla door carrying a lock remains a completely vanilla block |
| COMPAT-2 | The mod never replaces a vanilla block to attach behaviour to it |
| COMPAT-3 | Uninstalling the mod leaves an ordinary world of ordinary doors. Generated vaults, shops, hideouts, museums, and bullion stations lose their mod blocks |
| COMPAT-4 | Other mods inspecting vanilla doors continue to work |
| COMPAT-5 | The mod's surface against vanilla stays minimal, so mods touching doors are not gratuitously conflicted with |
| COMPAT-6 | Mod Menu, EMI, and JEI are suggested dependencies. The mod loads and runs correctly with none installed. Patchouli is required, for the guidebook (GUIDE-1), and nested in the jar as Nightborn does |
| COMPAT-7 | No class referencing an optional integration's types loads when that integration is absent |
| COMPAT-8 | Every declared dependency is genuinely used |
| COMPAT-9 | Features that cannot apply to vanilla doors say so explicitly rather than leaving it ambiguous |
| COMPAT-10 | Every vanilla material surface follows whatever texture the active resource pack supplies for that block (STYLE-25), including the bookshelf door's bookshelf and the stained glass door's glass |
| COMPAT-11 | Pet doors and automatic doors rely on the game's own tamed and player checks, so entities from other mods are treated by what they are, not by a list. Any entity the game counts as tameable and that has an owner is tamed for a pet door |
| COMPAT-12 | A trapdoor carrying a lock remains the block it was |
| COMPAT-14 | A camouflage door draws through the Fabric renderer API only, and tells connected texture mods what it looks like through Fabric's block appearance call. A renderer without that API draws it as plain stone |
| COMPAT-13 | Mods that add items through loot tables, such as Artifacts, work with vault boxes with no integration written for them |
| COMPAT-15 | Siren light reads correctly with Sodium, and with Iris and a common shader pack. No dynamic lights mod is needed |
| COMPAT-16 | The mod adds to vanilla and leaves vanilla's own mechanics alone. Where it does change one, such as who owns a village's chests (VILLAGE-1), a server setting turns the change off |

### Compatibility With Nightborn

Guns, gore, awareness and skill trees are written once, in the shared library repo, `grabartley/minecraft-shared`, and each mod nests the modules it uses inside its own jar. No separate library mod is published.

| Requirement | Statement |
|---|---|
| LINK-1 | The shared `guns` module holds what every gun does: projectile shots, damage falloff, spread, recoil, aiming down the sights and hip fire with the controls and keys of AIM-1 to AIM-14, ammo and wear stored on the item, reloading and the reload key, the ammo counter, fitting mods in the inventory, jams, cleaning, mod slots, how a gun feels (FEEL-1 to FEEL-8) and the gun data file format. Nightborn's black-powder guns and HeistCraft's modern guns are both data files on it. Nightborn's priming, ramming and fouling are its own settings in that data, not separate code |
| LINK-2 | The shared `gore` module holds body state, hit zones, severing, bleeding, wounds, crawling, splatter and the gore client option. Nightborn's own rules (its GORE-13 to GORE-16) stay in Nightborn, on hooks the module provides |
| LINK-3 | Each mod nests the shared modules it uses with Loom's `include`. With both mods installed, Fabric loads one copy of each module |
| LINK-4 | Because both mods run on one `guns` module, ammo, carriers, cleaning tools and silver rounds work across both mods with no tags of their own. The item tags `c:ammunition`, `c:ammunition/silver`, `c:ammo_carriers`, `c:tools/gun_cleaning` and `c:tools/guns` are still shipped, so other mods can join in |
| LINK-5 | Neither mod needs the other to load, and neither mod's code refers to the other's classes |
| LINK-8 | The shared `journal` module holds the Patchouli guidebook plumbing both mods use: giving a book, hiding an entry until its advancement is earned, live pages, and the plate style. It moves out of Nightborn, which keeps its two journals as content on it. HeistCraft's notebook (5.36) is content on it too |
| LINK-9 | The shared `animation` module plays player clips in first and third person, blends them, and syncs them to other clients. It moves out of Nightborn, whose player clips become content on it. Guns, explosives and gear in both mods use it |
| LINK-10 | The shared `menus` module holds the scrolling list of items the Gunsmith's Bench shows beside its output (BENCH-3), and the output slot itself. Volley's fletching station has both too |
| LINK-11 | The shared `skills` module holds what both mods' skill trees do: experience and points, ranks and costs, needs, skills as data, the skill screen and its layout checks, the power bar and its pages, power keys, cooldowns, and a power's clip, sound and cue. It moves out of Nightborn, whose trees, saved data, default keys and balance stay as they are. Blood costs, stages, ranks, choosing bloodlines and paths, and mobs that use powers stay in Nightborn, on hooks the module provides. HeistCraft's three trees are content on it (5.12) |
| LINK-12 | The shared `config` module holds the settings file, the settings commands, the sync to players and the configuration screen, all made from one declaration of each setting. HeistCraft keeps the declarations and the records its rules read |
| LINK-7 | The shared `awareness` module holds the per-watcher, per-player awareness value and its four states, its sync to the client, the marker and wedge drawing, their sounds, and their client options. Each mod supplies its own watchers and what draws their notice, as HeistCraft does in AWARE-1 to AWARE-11 |

### Heists As Data

A new heist should be data, not code. This extends HEIST-77 to every job.

| Requirement | Statement |
|---|---|
| SCALE-1 | Every job, the six vaults and the three new jobs, is one heist definition in `heistcraft:heists/<job>.json`: its structure or spawn rule, favoured approach, side entry sockets, room pools, guard roster, loot tables and skill experience, 200 if it gives none, and for a vault its failsafe, elite challenge time and Fence level. Code reads these files and holds no per-job facts |
| SCALE-2 | A data pack can add a heist with a new definition, templates and loot tables, and no code |
| SCALE-3 | Prep jobs, contract modifiers, gear, guns and mods are data too, so a data pack or another mod can add them |

### Art, Animation And Sound

Every model and animation is authored in the bbmodel MCP, to the same bar as the doors, and judged on contact sheets before any in-game check. Every gun, tool and creature has its own sounds. Nothing the player does with the mod is unanimated: a feature is not finished until its animations ship with it.

| Requirement | Statement |
|---|---|
| ART-1 | Every gun is a 3D model with a first-person and a third-person pose, and every fitted mod is its own part on that model (5.9) |
| ART-2 | Every gun has clips for draw, hip idle, aimed idle, walking hip and aimed, sprint with the gun lowered, aim in and aim out, fire from the hip, fire aimed, reload partial, reload empty, dry click, jam and clear, inspect, bash and cleaning. A gun whose slide or bolt locks back when empty has an empty idle. With a one-handed gun in each hand (AIM-11), each hand has its own idle, fire and reload, and holding the breath (AIM-10) has a short steadying clip. Hip and aimed clips differ: from the hip the gun is held at the chest, aimed it is raised to the eye with the sights lined up. Each plays on the gun, on the arms in first person, and on the whole player body in third person, so others see a player aim, fire, kick back and reload. A two-handed gun is held in both hands |
| ART-3 | Every gun has its own realistic fire sound, recorded from or modelled on the real kind of gun, a suppressed fire sound, a dry click, and one sound per reload step. A fire sound has a near and a far version, blended by distance, and an enclosed and an open echo (FEEL-7). Impacts by material, casings, the hit confirm and the near-miss crack (FEEL-2 to FEEL-6) have their own sounds |
| ART-4 | The tax wagon, its horses' harness, the armoured bullion cart, the guard cart, the Ledger Eye, the Counting Order hound, the museum relic case whole, cut and smashed, the four relics, the contract board, the Plan Board, the Gun Rack, the Planning Table, the Safe House Bed, the combination safe and the Gunsmith's Bench are 3D models |
| ART-5 | Counting Order members get a knocked-out pose, a sleeping pose, a carried pose, a struggle clip for the fibre wire and a pickpocket reaction. The hound gets walk, sniff, bark, sleep and distracted clips. A downed player has a crawl clip |
| ART-6 | Every grenade, the sticky bomb and the detonator have a model, a burst effect, and player clips in first and third person: pulling a pin, holding a cooking grenade, throwing, planting a sticky bomb, linking a bomb to the detonator and pressing it. The smoke and gas clouds are particle effects that block sight as BOOM-3 and BOOM-4 say |
| ART-7 | Every weapon, round, part and piece of kit the player holds is a 3D model drawn from vanilla textures where a vanilla material exists. Paper, seals, worn clothes and door items keep flat sprites, which read at hotbar size. Every new screen (the plan screen, the Blueprint map, the bench, the safe dial, the heist summary) is drawn in vanilla style |
| ART-8 | The awareness marker in its three shapes, the wedge, and the up and down chevron are crisp pixel art, checked on a contact sheet at GUI scale 1 over a daytime sky and over deepslate. The tick lasts under 0.1 seconds, the tone loops, and the sting lasts 0.3 to 0.6 seconds, and each sits at least an octave from the others |
| ART-9 | Every other action the player takes with the mod has a player clip in first and third person: prying with the crowbar, cutting and smashing glass, firing and riding the grappling hook, planting a breaching charge, throwing knives, noisemakers and caltrops, swinging the cosh, the fibre wire from the attacker's side, pickpocketing, carrying a knocked-out body, oiling a gun, picking a lock, ringing a doorbell and knocking, and working at the Gunsmith's Bench |
| ART-10 | Player clips blend in and out over 2 to 4 ticks and never snap. They are drawn through the shared `animation` module (LINK-9), and every clip is data, so a resource pack can change it |
| ART-11 | The prize chest has its own model, its opening clips (UNIQUE-5), and a light for an ordinary prize and for a unique. The success sounds and visuals for each approach and result (REWARD-3, REWARD-4), the loot screen, and the first find sound and notice (UNIQUE-6) are the mod's own, made as one set |
| ART-13 | Every power has the player clip, the sounds and the cue that 5.12 lists for it. Every skill, passive or power, has its own icon. Guards have clips for looking around, taking a coin, taking an order, standing to attention at a wall, ducking, and being thrown by a door. The skill screen, its point graphic and the experience bar are the mod's own art |
| ART-12 | Every unique has its own model or sprite, and looks like something special at a glance |

## 9. Release Criteria

A release ships when these hold, whatever the schedule. The first alpha is a release.

| Requirement | Statement |
|---|---|
| REL-1 | Every option the release exposes is settable by an operator from the command line, with no client mod and no file editing |
| REL-2 | Every feature the release ships works identically on a dedicated server and in a single-player world |
| REL-3 | No client can change a server-owned value, declare a pick successful, suppress its own picking animation, or claim an item it does not hold |
| REL-4 | No operation duplicates or silently destroys an item. Failsafe lava destroys items only after its warning |
| REL-5 | The mod loads and runs correctly with none of its optional integrations installed, and with any combination of them |
| REL-6 | A dedicated server starts without loading a single client class |
| REL-7 | Every feature in the release is documented, including which features apply to vanilla doors and which do not |
| REL-8 | The lock interaction model is documented as a complete table, being the least guessable part of the mod |
| REL-9 | Every command node and configuration option is documented with its default and valid range |
| REL-10 | Every behaviour that only exists in a running world is covered by a test that runs in one |
| REL-11 | Every operation that moves or grants items is covered by a test asserting conservation |
| REL-12 | No structure template has an open fault from the structure audit in [`design/vault-heists.md`](design/vault-heists.md) |
| REL-13 | Each of the six vault structures can be found, broken into, looted, and escaped alive by a player in survival, with no command and no creative item |
| REL-14 | Every style meets STYLE-26 |

## 10. References

This document holds no status, no reasoning, and no acceptance criteria. Those live elsewhere, and this section is where to find them.

| For | Go to |
|---|---|
| What is built, in progress, or blocked | The project board |
| Acceptance criteria for a specific piece of work | The issue that owns it |
| Why the mod is built this way | [`adr/`](adr/) |
| How the code is expected to be written and tested | The [shared mod standards](https://github.com/grabartley/grabartley-plugins/blob/main/plugins/minecraft-modding/standards.md) |
| What the vaults, the Fence, and the features in 5.14 to 5.19, 5.29, 5.31 and 5.35 look like | [`design/`](design/) |
| How to build, run, and test the mod | [`../README.md`](../README.md) |
