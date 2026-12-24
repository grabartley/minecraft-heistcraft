# ADR 0101: A plan is judged from each member's visit

- **Status:** Accepted
- **Date:** 2026-12-23
- **Superseded in part by [ADR 0108](0108-the-heist-clock-judges-the-run.md):** a plan is judged from the visit in which the heist clock started. An alarm or a blown cover comes from the clock, not from the visit.
- **Superseded in part by [ADR 0110](0110-a-getaway-makes-one-result.md):** a plan is judged at each member's own getaway, not once the whole crew is out. The bonus is paid there and rounded to the nearest emerald, so nothing is owed or saved for later, `PlanTally` is gone, and a new plan has no waiting bonus to give up. Emeralds taken before a death still count.

## Context

[Issue #301](https://github.com/grabartley/minecraft-heistcraft/issues/301) builds the Plan Board and the plan bonus from the PRD (PLAN-7 and PLAN-8). A crew commits a plan, and a run that follows it pays each member a share of their take.

The PRD leaves four things open: how the game knows which way a player came in, when a run is over, what counts as a take, and what happens to a member who is offline when the bonus is due. A vault has no single event for any of these. A player can walk in by the front door, drop through a hatch, log out inside or come back twice.

## Decision

**A way in is a marker in the structure.** `VaultWay` lists the ways: the main door, the roof hatch, the coal cellar, the sea door and the vent. Each is a fixture the structure generator places. The structure's entrance is the main door, and a structure with two gates marks the second as another main door.

**A player came in by the last marker they passed on the way in.** Passing means being within 4 blocks of it, in clear sight. Only markers passed after being out of doors count. Out of doors means outside every room of the structure, or under the open sky. So looking in at the front door and then using the vent counts as the vent. The way in is fixed once the player reaches the vault room or takes loot. Leaving and coming back in by another way adds that way too, and the plan is then broken.

**A player who was never seen outside has no way in.** Someone who joins the crew while already in the building did not come in by the planned way.

**The structure audit proves the markers work.** The `WAY_IN` rule walks every shipped template from outside, and down from the roof where there is a hatch. It fails if a box or locker can be reached without passing within sight of a marker. It also fails if a side way can only be reached by passing another way first.

**Each member has a visit, and a run is judged from the visits.** A `PlanVisit` keeps the way in, the emeralds taken, and whether an alarm or a blown cover was seen. A visit belongs to a player and a crew. A member has been in once they walk on indoors past a marker, reach the vault room or take loot. Standing beside the building does not count, because the site's bounds reach well past its walls. The run is judged once every current member has been in, every current member is out and the crew took something. A player who left the crew or was removed is still judged on what they did before the run ends, so nobody can drop a member to save the bonus. They are not waited for, even if they are still inside, and not paid. When the crew comes out with a take but someone has not been in yet, the crew is told who. A trip where the crew all left with nothing is scouting, so it is forgotten and does not count for or against the plan.

**Logging out is not leaving.** A member who logs out inside is waited for until the disconnect hold runs out. After that the run can be judged without them. Their way in is kept, so when they log back in they carry on from where they were.

**A take is counted as it is taken.** Boxes, lockers and the getaway payout fire `VaultEvents.EMERALDS_TAKEN`. Counting the inventory at the end would miss emeralds passed to a crewmate, and would count ones brought from home. Items that are not emeralds have no price in the PRD, so they are not part of the sum. Emeralds are carried until the player leaves, and a death loses only what is carried, unless `keepInventory` is on.

**An alarm is noted when it starts.** The change to the alarm band marks everyone inside at that moment, so a short alarm cannot slip between two checks.

**Rounding happens once.** `PlanTally` adds up what a player has earned at a vault since it last armed and rounds up the total. Many small trips pay the same as one big one.

**The bonus is owed, then paid.** The judge writes what each member is owed into saved data, and a check that runs once a second pays players who are online and alive. A member who logged out gets it when they come back.

**A plan is fixed while anyone is at the vault.** The board refuses a commit while a crew member is inside the site's bounds, and a new plan clears the crew's old visits. A crew cannot do the run first and write the plan to match. A new plan also gives up a bonus that has not been judged yet, and the screen says so before the leader commits.

**A board belongs to the crew that pinned the Blueprint.** Only that crew can read it. The player who pinned the Blueprint can always take it back. If the crew no longer exists, the board passes to that player's crew when they next use it.

## Consequences

- A member who never goes in holds up the bonus for the whole crew, because the PRD asks that every member came in by the planned way. Leaving that player out of the crew before the run is the fix.
- A new vault, or a new way into an old one, must place its marker or the audit fails.
- An alarm that starts after the whole crew is out does not break a Ghost plan.
- A cover stays blown until the vault arms again, so a Con plan is refused if a member's cover is already blown there.
- A way in is offered only once the room it opens into is cased, so casing more of a vault opens more plans.
- When the vault arms again, its plans, visits and tallies are dropped, and a new plan has to be made.
- The way out and the gear list help the crew agree. Nothing checks them.
