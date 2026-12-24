# ADR 0110: A getaway makes one result

- **Status:** Accepted
- **Date:** 2026-12-24
- **Amends:** [ADR 0101](0101-a-plan-is-judged-from-visits.md) and [ADR 0109](0109-each-vault-has-its-own-pay.md)

## Context

[Issue #411](https://github.com/grabartley/minecraft-heistcraft/issues/411) needs one record of how a heist went, from REWARD-1, REWARD-2, REWARD-5 and SHARE-9 in the PRD. The getaway banner, the heist summary, elite challenges and skill experience will all read it. Before this, nothing remembered downs, deaths or a player's approach, and the plan bonus was worked out by its own ledger once the whole crew was out, often long after the getaway.

## Decision

**`VaultRun` keeps each player's deeds beside their clock.** `HeistDeeds` holds facts only: boxes, uniques, emeralds, downs, deaths, loud and disguised. It is saved with the site and goes when the structure re-arms, so loot and shots from an earlier visit count with no extra work.

**The result is worked out once, at the getaway.** `HeistResult` is built from the run, and nothing changes it later. Each player gets their own, so crew members who leave at different times do not wait for each other. A crewmate who goes down after a player has left does not change that player's result.

**The getaway event carries the result.** `GOT_AWAY` already fired once at this moment. A second event beside it would leave two things to keep in step.

**Bonuses are offered, not looked up.** `VaultEvents.BONUSES` shows each listener the result before any bonus and collects what they add. The vault code does not need to know about plans, and no bonus can be worked out on top of another.

**The plan is judged at each member's getaway.** SHARE-9 pays the bonus with the payout, so it cannot wait for the rest of the crew. A crew member who has not been in yet means no bonus for the one leaving, because PLAN-8 asks that every member came in by the planned way.

**A plan pays only for what was taken under it.** Each `PlanVisit` counts the emeralds its player took, and a new plan clears the crew's visits. So a crew that breaks its plan and commits another earns no plan bonus on the first take. The screen warns the leader first. `HeistDeeds` keeps the full count, which the result shows and the other bonuses use.

**An alarm makes a player Loud only if they were inside.** The clock marks an alarm for the whole crew, because a Ghost plan is the crew's promise. A player's approach is their own, so an alarm rung while they were at home does not change it.

**Taken emeralds stay counted after a death.** SHARE-9 counts what a player took up to their getaway. What they still carry is not part of it.

**Scouting does not set the approach.** REWARD-5 counts from the moment the clock started. Loud and disguised are cleared when a player leaves before their clock has started. Downs and deaths are kept, because REWARD-2 has no such limit.

**A totem counts as a down only for a player alone.** REWARD-2 counts downs, and a player alone can never go down. Beside a crewmate a totem saves them before they would go down, so nothing is counted.

## Consequences

- The crew should all go in before the first of them leaves with the prize, or the first one out gets no plan bonus.
- A plan can be broken after one member has already been paid for following it. Their bonus is not taken back.
- A player who leaves early can get a better result than a crewmate who stays and is downed.
- A structure that places no deposit boxes can never give all the loot.
- Plan bonuses that were owed but not yet paid in an older save are dropped. No release has had the Plan Board yet, so this only touches test worlds.
