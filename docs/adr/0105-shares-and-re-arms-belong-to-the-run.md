# ADR 0105: Crew shares and re-arms belong to the run

- **Status:** Accepted
- **Date:** 2026-12-23
- **Superseded in part by [ADR 0108](0108-the-heist-clock-judges-the-run.md):** a re-arm ends the visit of a player who logged off inside, so no getaway is owed across a re-arm and no crew is kept for one.

## Context

[Issue #302](https://github.com/grabartley/minecraft-heistcraft/issues/302) builds SHARE-1 to SHARE-4 and SHARE-7. A bigger crew must not take a full roll each, a player must be able to rob a vault again after it re-arms, and a crew that works together needs something to make up the difference. Before this, a player's share of a box stayed spent for ever.

`VaultRun` already counts the seconds each player spends in the ward, and a re-arm already starts a new run.

## Decision

**The share is worked out when a box is first opened.** `CrewTake` counts the crew members with 60 seconds in the ward and looks up the percent. A member who earns their minute later makes the share smaller for boxes opened after that, not for boxes already rolled. A crew member with less than a minute is refused with the seconds left. Letting them open the box at no share would have spent it.

**The run remembers who worked together.** Each second a player spends in the ward, `VaultRun` records everyone in their crew at that moment, wherever those crewmates are. Only the ones with their own minute inside count. They stay on that player's record until the next re-arm, even after someone leaves the crew. Counting only the crew as it stands would have paid a full share to anyone who left it just before opening a box.

**A getaway keeps the crew that earned it.** A player can log off inside with the top prize and come back after the vault has armed again. The re-arm clears the ward times, so it first writes down the crew size of every getaway still owed. Without that the late payout would be a full share.

**The percent travels as a loot context value.** Boxes and the getaway pass `heistcraft:crew_share`, and the mod's own number providers read it. Pools another mod adds use vanilla numbers, so they are never cut (HEIST-45). The odds of the extra roll come from the table's seeded random, so a box still shows the same items every time.

**Emeralds in a box are cut once.** Cutting both the rolls and the stack size would pay a crew of four a quarter of the emeralds, not half. The getaway's emerald pool always rolls once, so there the stack size is scaled instead.

**The re-arm resets boxes, not the next opening.** `FixtureReset` runs as the vault arms. It empties each box, sends what a player left in a box they had started to their rescue box, and lets each block set itself up as it does when a site is first found. With `perPlayerLoot` off nobody owns the roll, so what is left goes to whoever took from the box last. Resetting on the next opening would have left the lids and locks looking robbed until then.

**The crew box belongs to whoever opened its lock.** It remembers who turned the keyholes or picked one. The first opening rolls for them, their crews and anyone they worked with this run, if they are inside the ward. That is the moment SHARE-4 names, and someone who arrives later is told there is nothing for them. A stranger gets the same answer and does not start the rolls, so nobody can walk in and spend another crew's box. A player in creative mode always gets a roll of their own, and it never counts as the crew's. Two players without a crew who turn the keyholes together count as a crew for the rest of the run, or working together without one would pay more.

**Two hands means two players.** One player can reach both keyholes within 20 ticks with an ender pearl or a well placed door, so a turn remembers who made it.

## Consequences

- Every vault template carries a crew box and two keyholes, so a data pack that replaces a vault room must add its own or go without.
- With `perPlayerLoot` off there is one shared roll at full share, and the minute inside is not asked for.
- With `locksEnabled` or `lockpickingEnabled` off, a re-arm takes every box lock away, as does first finding a site. No box is left showing a padlock that nobody has to pick, and boxes lock again at the first re-arm after locks are turned back on.
- A vault nobody robbed never re-arms, so its crew records would last for ever. They are cleared once it has stood empty for `rearmDays`.
- A vault generated before this change has no crew box. The Waystation gains one when a re-arm rebuilds its vault room, but the other vaults have no room pools to rebuild from.
- A world saved before this change can hold shares that were spent under the old rule in a vault that was never marked as robbed. Such a vault arms again the next time a re-arm is due, so those shares are not lost for ever.
