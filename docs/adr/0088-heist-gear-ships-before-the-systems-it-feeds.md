# ADR 0088: Heist gear ships before the systems it feeds

- **Status:** Accepted
- **Date:** 2026-12-18

## Context

[Issue #284](https://github.com/grabartley/minecraft-heistcraft/issues/284) adds the PRD's heist gear: a noisemaker, a heist mask, a crowbar, a grappling hook, a chest rig, saddlebags, a wax tablet, breaching charges, caltrops, a wire kit and the counting order uniform. Several of them exist to serve systems that later issues build: weak walls and sewer grates ([#299](https://github.com/grabartley/minecraft-heistcraft/issues/299)), disguises ([#298](https://github.com/grabartley/minecraft-heistcraft/issues/298)), wanted levels ([#303](https://github.com/grabartley/minecraft-heistcraft/issues/303)), loot bags ([#302](https://github.com/grabartley/minecraft-heistcraft/issues/302)), prep jobs ([#312](https://github.com/grabartley/minecraft-heistcraft/issues/312)) and the Engineer's perk ([#324](https://github.com/grabartley/minecraft-heistcraft/issues/324)). Seven issues wait on these items existing.

## Decision

**Every item ships now, with its target as an item, block or entity tag.** The crowbar pries blocks in `crowbar_pries/*`, the breaching charge opens walls in `weak_walls`, the chest rig holds `chest_rig_holds`, and saddlebags hold `loot_bags`. These tags ship empty. The issue that builds a target fills its tag, so it does not have to touch the gear. This follows [ADR 0087](0087-crews-are-a-server-roster-and-roles-belong-to-a-plan.md), where role kits are tags and unbuilt kits ship empty.

**A noisemaker lures guards through its own record, not through heat.** `GuardLures` keeps, per guard, the last noisemaker it heard within 16 blocks. `GuardDuty` sends a lured guard to check the spot at any heat band, including Calm, and the lure ends when the guard gets there or after 30 seconds. Raising heat to Stirring would have reused the existing walk-to-noise path, but it would punish the player for using a tool meant to keep heat down.

**A breaching charge is the loud way through a side wall.** It raises heat straight to Alarm through a new `BREACHING_CHARGE` heat source and only breaks blocks in `weak_walls`, so it never opens a Reinforced Shell.

**The heist mask is dyeable leather armour that hides the name tag.** It uses the vanilla `dyeable` tag and dyed colour component, so vanilla dyeing works. The client hides a masked player's name tag unless the viewer is a crewmate.

**Saddlebags are a component on the mount, not a new entity.** A mixin gives horses, donkeys and mules (the `saddlebag_mounts` entity tag) a saddlebag slot saved with the mount, and a feature renderer draws them on any horse renderer.

**The Fence sells the gear by level, and the uniform is a drop.** A deal can sell a pack of more than one item, so noisemakers and caltrops come in packs. The counting order uniform is never sold: Turnkeys and Clerks drop one a quarter of the time.

## Consequences

- The seven waiting issues can start. Each fills a tag rather than editing gear code.
- Until then the crowbar, breaching charge, chest rig and saddlebags do little in survival, and the wax tablet, wire kit and uniform do nothing. A data pack can fill the tags sooner. The README only claims what works today.
- Inventory sprites are placeholders until [#283](https://github.com/grabartley/minecraft-heistcraft/issues/283) replaces them. The worn uniform and mask textures and the saddlebag model are final.
- All gear uses vanilla sounds. New sounds belong with the gear sounds art issue.
- Two of our other mods have something with the same name, checked before building. Volley's grapple tows a player toward where an arrow hit and stops short of it; this hook lifts a player onto the top of a ledge in a fixed time. Dogs Unleashed's saddlebags are a dog equipment slot. Neither shares logic with this gear, so nothing moves to minecraft-shared. Horses Unbridled has no horse mixins or renderers, so the saddlebag mixin and feature renderer do not clash with it.
