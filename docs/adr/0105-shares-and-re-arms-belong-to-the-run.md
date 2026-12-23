# ADR 0105: Crew shares and re-arms belong to the run

- **Status:** Accepted
- **Date:** 2026-12-23

## Context

[Issue #302](https://github.com/grabartley/minecraft-heistcraft/issues/302) builds SHARE-1 to SHARE-4 and SHARE-7. A bigger crew must not take a full roll each, a player must be able to rob a vault again after it re-arms, and a crew that works together needs something to make up the difference. Before this, a player's share of a box stayed spent for ever.

`VaultRun` already counts the seconds each player spends in the ward, and a re-arm already starts a new run.

## Decision

**The share is worked out when a box is first opened.** `CrewTake` counts the crew members with 60 seconds in the ward and looks up the percent. Nothing is stored, so a member who earns their minute later makes the share smaller for boxes opened after that, not for boxes already rolled. A crew member with less than a minute is refused with the seconds left. Letting them open the box at no share would have spent it.

**The percent travels as a loot context value.** Boxes and the getaway pass `heistcraft:crew_share`, and the mod's own number providers read it. Pools another mod adds use vanilla numbers, so they are never cut (HEIST-45). The odds of the extra roll come from the table's seeded random, so a box still shows the same items every time.

**Emeralds in a box are cut once.** Cutting both the rolls and the stack size would pay a crew of four a quarter of the emeralds, not half. The getaway's emerald pool always rolls once, so there the stack size is scaled instead.

**The re-arm resets boxes, not the next opening.** `FixtureReset` runs as the vault arms. It empties each box, sends what a player left in a box they had started to their rescue box, and lets each block set itself up as it does when a site is first found. Resetting on the next opening would have left the lids and locks looking robbed until then.

**The crew box holds every roll from its first opening.** That is the moment SHARE-4 names. Someone who arrives later is told there is nothing for them, which also stops a crew from cycling members through it.

**Two hands means two players.** One player can reach both keyholes within 20 ticks with an ender pearl or a well placed door, so a turn remembers who made it.

## Consequences

- Every vault template carries a crew box and two keyholes, so a data pack that replaces a vault room must add its own or go without.
- With `perPlayerLoot` off there is one shared roll at full share, and the minute inside is not asked for.
- Leaving a crew before opening a box pays a full share. The others in the ward still count each other, and `/heistcraft crew leave` gives up the plan bonus, the crew box and the crew's marks.
