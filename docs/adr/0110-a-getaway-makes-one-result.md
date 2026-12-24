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

**Bonuses are offered, not looked up.** `VaultEvents.BONUSES` asks for a kind and a percentage, and the getaway works out the amount. The vault code does not need to know about plans, and no bonus can be worked out on top of another.

**The plan is judged at each member's getaway.** SHARE-9 pays the bonus with the payout, so it cannot wait for the rest of the crew. A crew member who has not been in yet means no bonus for the one leaving, because PLAN-8 asks that every member came in by the planned way.

**Taken emeralds stay counted after a death.** SHARE-9 counts what a player took up to their getaway. What they still carry is not part of it.

**Scouting does not set the approach.** REWARD-5 counts from the moment the clock started. Loud and disguised are cleared when a player leaves before their clock has started. Downs and deaths are kept, because REWARD-2 has no such limit.

**A totem counts as a down only for a player alone.** With a crewmate in the ward the player goes down anyway, and that is already counted.

## Consequences

- The crew should all go in before the first of them leaves with the prize, or the first one out gets no plan bonus.
- A plan can be broken after one member has already been paid for following it. Their bonus is not taken back.
- A player who leaves early can get a better result than a crewmate who stays and is downed.
- A structure that places no deposit boxes can never give all the loot.
- Plan bonuses that were owed but not yet paid in an older save are dropped.
