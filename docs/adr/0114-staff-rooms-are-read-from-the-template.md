# ADR 0114: Staff rooms are read from the template

- **Status:** Accepted
- **Date:** 2026-12-24

## Context

[Issue #420](https://github.com/grabartley/minecraft-heistcraft/issues/420) says a player trespasses only when they are really inside a vault room or barracks. The old test used the ward's box and a distance from the barracks marker, so a player in the corridor against the wall could be caught, and so could one in the doorway. The same issue says that at Alarm only a tripwire and seen looting add heat.

## Decision

**The space is filled from inside the room, in the template.** The fill starts at each barracks marker and one block inside each sealed door. It stops at any full face and at anything that shuts a doorway, open or not. A trapdoor, gate, fence, wall or pane stops the fill too, because it can shut a gap. If it only touches the one room it is furniture, and it joins the room afterwards. If it leads anywhere else it is a way in or a window, and it stays out, like a doorway. So a player stood on the sill of a window counts as outside, from either side. Reading the template instead of the world means a broken wall or an open door can't change where the room is.

**The cells are saved with the site.** A box would take in the corridor beside an L-shaped room, so each room is a box and a set of cells. They are worked out when the site is adopted and when its rooms roll again. A site from an older save is filled in on the first visit. If it re-arms before anyone visits, the re-arm leaves its staff rooms empty, so the first visit still finds all of them.

**Rooms that did not close were fixed in the build, not in the code.** The Waystation bunk room and the Customs House office had no ceiling of their own, so both got one. The Bank's barracks was the foot of a stair that is open to the floor above. Its marker and footlockers moved to the staff kitchen beside it, which has doors.

**A deposit box does not make a vault room.** The Waystation's second room can hold boxes, but it is not behind the vault door.

**The heat rule sits where heat is raised.** `HeatRules.counts` answers for a source and a band, so no caller has to know the current band. It reads the latest saved run, because two sources can land in the same tick.

**The Auditor's fight is left alone.** He starts the Black Treasury's failsafe by setting the band as part of his fight. That is not an act that adds heat, so the rule does not touch it. Checks that ask whether a player is in the vault's grounds, such as those for shots and shares, still use the ward.

## Consequences

- A vault room or barracks in a data pack must close off. One that does not is left out, so nobody trespasses there, and the log says where.
- Vaults that already exist in a world keep their old blocks. Their rooms are read from the new template, so in an old Bank the kitchen is staff only while the lockers still stand by the stair.
- Each site saves a few thousand more bits.
- The gametest that checks the rooms does not use the fill. It walks a player's body through the placed world with the doors shut, from both sides, in all six structures and all four rotations. Another reads every shipped template and checks that each barracks and vault room closes off.
- A kicked in door has its heat source before any skill can kick one.
