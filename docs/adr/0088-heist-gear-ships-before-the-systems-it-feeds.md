# ADR 0088: Heist gear ships before the systems it feeds

- **Status:** Accepted
- **Date:** 2026-12-18

## Context

[Issue #284](https://github.com/grabartley/minecraft-heistcraft/issues/284) adds the PRD's heist gear. Several items exist to serve systems that later issues build: weak walls and sewer grates ([#299](https://github.com/grabartley/minecraft-heistcraft/issues/299)), disguises ([#298](https://github.com/grabartley/minecraft-heistcraft/issues/298)), wanted levels ([#303](https://github.com/grabartley/minecraft-heistcraft/issues/303)), loot bags ([#302](https://github.com/grabartley/minecraft-heistcraft/issues/302)), prep jobs ([#312](https://github.com/grabartley/minecraft-heistcraft/issues/312)) and the Engineer's perk ([#324](https://github.com/grabartley/minecraft-heistcraft/issues/324)). Those issues wait on the items existing.

Three items overlap with our other mods. Volley has a grapple that pulls a player toward a point. Nightborn has a bundle-style store for accessories, which a chest rig and saddlebags would repeat. Horses Unbridled's PRD plans its own horse saddlebags, opened only by the owner.

## Decision

**The noisemaker, heist mask, crowbar, breaching charge, caltrops, wax tablet, wire kit and counting order uniform ship now.** Each item's target is a block tag: the crowbar pries blocks in `crowbar_pries/*` and the breaching charge opens walls in `weak_walls`. A crowbar's right click on a block in those tags is handled before the block's own use, so a crate that is a barrel is pried rather than opened. A pried grate opens with the same vibration as one opened by hand, so vault sculk hears it. These tags ship empty. The issue that builds a target fills its tag, so it does not touch the gear. This follows [ADR 0087](0087-crews-are-a-server-roster-and-roles-belong-to-a-plan.md), where role kits are tags and unbuilt kits ship empty.

**The grappling hook, chest rig and saddlebags wait for shared code.** Building them here would write a second copy of Volley's pull and Nightborn's store, and give a horse two saddlebag systems with different rules once Horses Unbridled builds its own. They are built once that code lives in minecraft-shared and one mod owns horse saddlebags.

**A noisemaker lures guards through its own record, not through heat.** `HeardNoises` keeps, per guard, the last noisemaker it heard within 16 blocks. `GuardDuty` sends a lured guard to check the spot at any heat band, including Calm, and the lure ends when the guard gets there or after 30 seconds. Raising heat to Stirring would have reused the walk-to-noise path, but it would punish a tool meant to keep heat down. For the same reason a noisemaker gives off no vibration, in flight or when it lands, so vault sculk does not hear it.

**A breaching charge is the loud way through a side wall.** It raises heat straight to Alarm through a new `BREACHING_CHARGE` heat source and only breaks blocks in `weak_walls`, so it never opens a Reinforced Shell. It opens the weak blocks joined to the one it is stuck to, up to 32, so one charge opens a doorway but not a whole wall of a large building. The heat goes to the vault that holds the wall, not the spot where the charge sits, because a side entry is placed from outside.

**The heist mask is dyeable leather armour that hides the name tag on the client.** It uses the vanilla `dyeable` tag and dyed colour component, so vanilla dyeing works. A viewer's client skips the name tag of a masked player outside the viewer's crew. The server still sends the name, so a modified client can show it, and the tab list and chat still name the player. The mask is a disguise for honest play, not a secret.

**The Fence sells the gear by level, and the uniform is a drop.** A deal can sell a pack of more than one item, so noisemakers and caltrops come in packs. With `fenceEnabled` off the master locksmith sells the same gear, read from the same price list. The uniform is never sold: a killed Turnkey or Clerk drops one a quarter of the time. KIT-2 also has one drop every time a guard is knocked out, which waits on the first way to knock a guard out.

## Consequences

- The waiting issues can start. Each fills a tag or reads an item rather than editing gear code.
- Until then the crowbar and breaching charge do little in survival, and the wax tablet, wire kit and uniform do nothing beyond being worn or carried. The in-game text says which tags a data pack can fill, and the README only claims what works today.
- KIT-5 was built on the shared grapple in [#328](https://github.com/grabartley/minecraft-heistcraft/issues/328), as [ADR 0117](0117-the-grappling-hook-rides-on-the-shared-grapple.md) records. KIT-8 and KIT-9 stay open until the shared store exists, in [#451](https://github.com/grabartley/minecraft-heistcraft/issues/451) and [#452](https://github.com/grabartley/minecraft-heistcraft/issues/452).
- The knock-out uniform drop in KIT-2 lands with knock-outs, in [#329](https://github.com/grabartley/minecraft-heistcraft/issues/329).
- The mask and uniform sprites are placeholders until [#283](https://github.com/grabartley/minecraft-heistcraft/issues/283) replaces them. The worn uniform and mask textures are final. Every other piece of gear is a 3D model, as [ADR 0094](0094-wielded-items-are-3d-models-of-vanilla-textures-and-arms-tiles.md) records.
- All gear uses vanilla sounds, played through `SoundPlayer` as [ADR 0032](0032-every-sound-goes-through-one-player-that-decides-who-hears-it.md) requires. The noisemaker reaches 16 blocks, the same as the guards who hear it.
