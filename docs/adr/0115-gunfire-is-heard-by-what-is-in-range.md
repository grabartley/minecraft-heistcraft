# ADR 0115: Gunfire is heard by what is in range

- **Status:** Accepted
- **Date:** 2026-12-24

## Context

[Issue #425](https://github.com/grabartley/minecraft-heistcraft/issues/425) asks for a gunshot to matter only to what can hear it. Before this, any loud shot fired in a vault added heat even in an empty hall, only Turnkeys walked to it, a suppressed shot still drew guards, and nothing outside a vault noticed gunfire at all.

## Decision

**One listener, one search.** `Gunfire` listens to the shared `guns` module's fired event, so any gun built on that module is covered, from this mod or another. It looks for hearers once per shooter per tick, and later shots in that tick reuse the answer. A player can fire a gun from each hand in one tick, so the search reaches as far as the louder of the two, and each shot then keeps only those inside its own range.

**Whether a shot is suppressed comes from the gun's stats at the moment it fired.** A worn suppressor stops setting that stat, so its shots are loud without a special case here.

**A vault hears through its guards or its sculk.** The search gives a list of sites that heard the shot: each site with a guard in range inside it, and each Deep Reserve with a sculk sensor in range. The heat rules only see that list and do not care which it was. The sensors are asked directly, not through the game's own vibrations, because those stop at 8 or 16 blocks and a rifle carries 80.

**A heard breaching shell raises the alarm wherever it was fired from.** It is heard at 80 blocks whatever gun fires it, and the requirements give it no other limit. Any other shot from outside only stirs a vault, and heat is added only for shots fired inside it.

**Mobs react through what they already do.** Animals run with their own panic goal, which is told they are in danger for two seconds. The few with no way to panic, such as ocelots and axolotls, are given a goal that only answers gunfire, so being hurt still does to them what it always did. Slimes have no way to walk to a place, so the part of them that picks a direction to hop is pointed at the shot. Villagers use the same memory a raid bell sets. Goats, frogs and others that think with a brain get its panic memory. Monsters walk over with one goal. Piglins, hoglins, wardens and others that think with a brain drop where they are going each time a path ends, so the goal tells their brain again until they get there. Nothing is faked as damage, because hurting a villager also angers golems and lowers prices.

**Nobody keeps walking at a shot they cannot reach.** When a guard or a monster stops short twice without getting a block nearer, it gives up. Slimes hop and have no path that ends, so they are checked every five seconds instead. Without this a shot from a ledge would hold a Turnkey against a wall while the robber walked off.

**A shot a Turnkey heard comes before a search, and any other noise comes after.** Running to a shot and walking to a noise are two goals, with the search between them. Only a Turnkey in range of the shot runs. The rest walk to it as the last noise in a stirred vault. The run covers 1.3 times the ground his walk does. The game moves a mob by the square of the speed its path is given, so the run is set to the square root of 1.3 times the walk.

**Guards forget a shot after 30 seconds and everything else after two minutes.** Monsters can hear a rifle from 80 blocks, and a zombie needs longer than 30 seconds to walk that far.

**A villager who is hurt or meets a monster flees instead of hiding.** The game lets hiding win, which left a villager who was shot standing still until the bell wore off. So a panic clears what the gunshot made him remember, and a shot does not reach a villager who is already panicking. A real raid bell works as it always did.

**Guards stop at the edge of their vault.** A shot from outside sends a Turnkey to the nearest place inside. Guards are pulled back when they leave, so sending them past the edge would have them walk back and forth across it.

**This stays in the mod.** How far a shot carries and whether it is suppressed are the shared module's. Who answers it, and how, is a rule of this game, so it is not shared.

## Consequences

- A shot in an empty part of a vault adds no heat. Clearing the guards first is now a way to be loud.
- One loud shot takes a quiet vault to Stirring and adds its own heat on top, so the first shot costs more than it used to.
- A guard in an unloaded chunk hears nothing, and neither does sculk in one.
- Villagers with no bed nearby get a hiding place set for them. Without one the game would leave them hiding forever.
- A new kind of mob from another mod is sorted by what it extends: a monster that walks or hops comes to look, any other monster does nothing, a mob that holds a grudge does nothing, and anything else bolts if it can panic. An animal that cannot is given the same goal as an ocelot.
- The game's own goals are changed in five places: the panic goal, the villager's panic, how a slime picks its direction, and the goals that hostile mobs, animals and iron golems start with. An update to the game has to be checked against all of them.
