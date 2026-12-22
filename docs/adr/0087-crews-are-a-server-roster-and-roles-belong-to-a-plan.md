# ADR 0087: Crews are a server roster and roles belong to a plan

- **Status:** Accepted
- **Date:** 2026-12-18

## Context

[Issue #286](https://github.com/grabartley/minecraft-heistcraft/issues/286) adds crews: a few players who run heists together, see each other through walls inside a structure, and take roles with small perks. The PRD's CREW requirements leave open where a crew lives, how long it lasts, and when a role counts. Later builds lean on the answers: the Plan Board ([#301](https://github.com/grabartley/minecraft-heistcraft/issues/301)) commits roles, shared marks ([#300](https://github.com/grabartley/minecraft-heistcraft/issues/300)) go to the crew, and downed players ([#304](https://github.com/grabartley/minecraft-heistcraft/issues/304)) show in the crew list.

## Decision

**The server owns one roster of crews, saved with the overworld.** `Crews` is saved data on the overworld, so a crew is shared by every dimension and lasts across restarts and logouts. The roster logic lives in `CrewRoster`, which knows nothing about Minecraft beyond UUIDs, so its rules are unit tested. A player is in at most one crew. The first member is the leader. When the leader leaves, the next member who joined takes over, and a crew whose last member leaves is gone. Invites stay on the crew until they are used or the crew ends. A player who joins or founds a crew loses every other invite. A player joins by naming any member of the crew that invited them.

**The crew size limit is a world setting.** `crewMaxSize` in a new `heists` config section, from 2 to 8 with a default of 4. Invites and joins check it. Lowering it removes nobody.

**A role belongs to a committed plan for one structure.** A crew holds one `CrewPlan` per structure, keyed by the structure's `DimensionKey`. Committing replaces the plan for that structure. `CrewRoster.commit` is the only way in, and only the leader can commit, only to members. A role's perk applies only while its player is inside that structure and carries the role's kit, so a Locksmith role at the Bank gives nothing at the Mint. Inside means what the vault tick already counts: `VaultOccupants` records who stands in each structure that is not retired once a second, leaving out creative and spectator players. Perks, crew states and the heat panel all read that one record.

**A kit is an item tag.** Each role names its kit as tags under `heistcraft:role_kit/`: carried tags that must all be in the inventory, or a worn tag with a count of armour pieces. A data pack or another mod can add items to a kit without code. Roles whose tools do not exist yet ship an empty tag, so the role can be planned but its perk cannot apply.

**Crewmate name tags use vanilla's own rules.** Vanilla hides a player's name tag through walls and cuts its range from 64 to 32 blocks when the player sneaks. The client treats a crewmate the server marks fine as not sneaking for those two checks only, so a crewmate in the same structure shows through walls within 64 blocks. Nothing else about sneaking changes. The client learns its crewmates from `CrewSyncPayload`, which the server sends when the list or a mate's state changes, checked once a second.

## Consequences

- A crew needs no setup: `/heistcraft crew` runs for every player with no permission.
- The Plan Board only needs to call `CrewRoster.commit`. Until it lands, nothing in play commits a plan, so perks only show once it does.
- Perks for roles whose systems are not built yet (Mastermind, Lookout, Engineer, Wheelman, and the Muscle's longer downed time) are left to the issues that build those systems.
- A crew state is fine or out. Out means offline, dead, or not in the viewer's structure. Downed joins it with #304.
