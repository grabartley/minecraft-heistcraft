# ADR 0095: Vault interiors roll from room sockets

- **Status:** Accepted
- **Date:** 2026-12-19

## Context

Every vault of one type and biome had the same rooms in the same places, so a player who had robbed one knew every other ([issue #288](https://github.com/grabartley/minecraft-heistcraft/issues/288), PRD ROLL-1 to ROLL-10). Jigsaw pools already pick between variants, but only once, when the structure generates, and their picks cannot agree with each other: two sockets could both take the vault room, or neither.

## Decision

**A room socket is a pool at `vault_rooms/<vault>/<socket>`.** Its rooms share one doorway, one size and the same blocks on every outside face, so any of them fits and meets the ground the same way. The structure generator refuses a socket that breaks this. The pools under one vault form a group, and the roll puts the vault room in exactly one socket of the group.

**The structure assembles first and rolls after.** `VaultStructure` lets the jigsaw assemble as usual, finds the socket pieces, and swaps in the rolled rooms. The roll reads each room's spots from its template: ordinary boxes, guard posts and patrol routes. It keeps boxes within two of the type's `deposit_boxes`, never fewer than two, fills six in ten posts rounded up, and keeps one route per patrol. A `heistcraft:rolled_spots` processor turns the dropped spots to air, so the shipped templates stay whole for data packs.

**One seed per run.** The roll's seed mixes the world seed, the site and its run count. The same run always builds the same blocks, box locks and prizes, and a re-arm builds a new layout. Each top box mixes its own place into the prize roll, so a vault with several top boxes, like the Bank, pays a different prize from each.

**A re-arm rebuilds through the restore walk, and the new run starts with it.** The site saves each socket's place, rotation and rolled room. When a site is due to re-arm, the restore walk puts everything else back first. Then it waits until no player is inside the site or within 32 blocks of it, checking again every 30 seconds, and the wait is saved with the walk so it carries on after a restart. In one tick it then starts the new run, rolls from that run's seed when `interiorRerollEnabled` is on, clears and rebuilds every socket room, and only then re-arms the guards, bells and doors. Nobody sees the rooms change, nobody can walk into a half built layout, and nobody can rob the old layout under the new run. If a data pack has removed a socket's pool, the roll fails, the rooms stay as they are and the site still re-arms. The same holds when the structure first generates: it keeps its authored rooms rather than failing the chunk. Dropped items go to their owner's rescue box when a known player dropped them. An item a mob threw, or one with no known player owner, and anything stashed in a container in a rebuilt room, moves to the entrance for anyone, because a rescue box only opens for its owner and no player is nearby to own it. Items left at the entrance never despawn. Minecraft can load a chunk's blocks before its entities, so when a room is rebuilt in a chunk whose items have not loaded yet, the site remembers that chunk, saved across a restart, and moves each item as it loads. The walk never waits for entities, because the game gives no promise of when they arrive. A re-arm dismisses every guard, as it always has, and the new posts get guards when the next crew arrives, as every post does. A site retired before its re-arm comes round stays retired: the walk ends without a new run or a roll. The site's wards, sealed doors, door locks and room names follow the new layout.

**The audit walks rolls, not only templates.** Each variant in each socket is walked beside the other sockets' first fit, once with every spot kept and once with every box, every post and all but one route of each patrol dropped. Of 256 whole rolls per vault type, each distinct choice of rooms is walked, and every other arrangement of the vault's own pieces is walked once with a rolled interior. Walking all 256 rolls in every arrangement took longer than the unit test job's time limit, and because every room in a socket shows the same outside face, a room cannot change anything the walk sees outside it. The site check on real terrain rolls each site's runs until the vault room has stood in every socket its pools allow, walks one roll for each, and fails if any socket is never reached, since that is what moves the ward and the Reinforced Shell. Because every room in a socket shows the same outside face, the other rooms change nothing the terrain can touch, and walking every roll on open ground would take several minutes per site.

## Consequences

- A vault built before this change has no sockets and never re-rolls. A new one does.
- The Waystation's old `vault_room_a` and `vault_room_b` templates are gone. A Waystation whose structure start was saved before this change, but whose chunks were not all generated yet, leaves those parts of its old vault room unbuilt, because a missing template places nothing.
- A data pack can add a room to a socket by adding a template of the same size, doorway and outside face to its pool. The audit walks it with the rest.
- The Waystation is the first vault built from sockets. Each other vault needs its rooms split into sockets of one size before it can roll.
- Each roll is a whole layout walk, so the audit's run time grows with the number of vault types that roll.
