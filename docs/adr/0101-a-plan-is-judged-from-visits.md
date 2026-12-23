# ADR 0101: A plan is judged from each member's visit

- **Status:** Accepted
- **Date:** 2026-12-23

## Context

[Issue #301](https://github.com/grabartley/minecraft-heistcraft/issues/301) builds the Plan Board and the plan bonus from the PRD (PLAN-7 and PLAN-8). A crew commits a plan, and a run that follows it pays each member a share of their take.

The PRD leaves four things open: how the game knows which way a player came in, when a run is over, what counts as a take, and what happens to a member who is offline when the bonus is due. A vault has no single event for any of these. A player can walk in by the front door, drop through a hatch, log out inside or come back twice.

## Decision

**A way in is a marker in the structure.** `VaultWay` lists the ways: the main door, the roof hatch, the coal cellar, the sea door and the vent. Each is a fixture the structure generator places. A player came in by the first marker they were within 4 blocks of, in clear sight. The structure's entrance is the main door, and a structure with two gates marks the second as another main door.

**The structure audit proves no way is missed.** The `WAY_IN` rule walks every shipped template from outside and fails if a box or locker can be reached without passing within sight of a marker. The bonus rests on every route being seen, so this is checked for every template rather than trusted.

**Each member has a visit, and a run is judged from the visits.** A `PlanVisit` keeps the way in, the emeralds taken, and whether an alarm or a blown cover was seen while inside. Once every member has a visit, all of them are out and the crew took something, `PlanVerdict` judges the visits together and clears them. A trip where the crew all left with nothing is scouting, so it is forgotten and does not count for or against the plan.

**A take is counted as it is taken.** Boxes, lockers and the getaway payout fire `VaultEvents.EMERALDS_TAKEN`. Counting the inventory at the end would miss emeralds passed to a crewmate, and would count ones brought from home. Items that are not emeralds have no price in the PRD, so they are not part of the sum.

**The bonus is owed, then paid.** The judge writes what each member is owed into saved data, and a once a second check pays players who are online and alive. A member who logged out gets it when they come back.

**A plan is fixed while anyone is inside.** The board refuses a commit while a crew member is in the vault, and a new plan clears the crew's old visits. A crew cannot do the run first and write the plan to match.

## Consequences

- A member who never goes in holds up the bonus for the whole crew, because the PRD asks that every member came in by the planned way. Leaving that player out of the crew before committing is the fix.
- A new vault, or a new way into an old one, must place its marker or the audit fails.
- Alarm and cover are read while a member is inside. An alarm that starts after the whole crew is out does not break a Ghost plan.
- A way in is offered only once the room it opens into is cased, so casing more of a vault opens more plans.
- A plan names the run it was made for. When the vault re-arms, the plan no longer shows and has to be made again.
- The way out and the gear list help the crew agree. Nothing checks them.
