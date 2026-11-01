# ADR 0076: A Fence trades with no job site

- **Status:** Accepted
- **Date:** 2026-11-01

## Context

A Fence lives in a hideout and PRD 5.26 rules out any villager taking the job elsewhere. Stolen money must be refused by every other villager, on the trade screen and through autofill, and a Fence must take only stolen money.

## Decision

**The profession has no job site.** Both of its point of interest predicates are false, so no villager can seek it. The Fence's Ledger is furniture. A Fence is spawned with one point of experience, because vanilla takes the job from a villager with none and no site. With no job site he cannot restock at work, so `FenceOffers` calls `restock` when a day has passed.

**Offers are built when a player interacts, not at spawn.** A villager with no offers refuses the interaction before `beginTradeWith`, so the settle runs at the head of `interactMob`. Offers follow the current settings on every visit, as the Locksmith's kit does.

**Stolen is a price, not a check.** A Fence's price is a `TradedItem` asking for the stolen component, so matching and autofill use vanilla's own code. `StolenTradeMixin` refuses a stamped stack on any `TradedItem` that does not ask for it.

## Consequences

- A Fence never works at a block or sleeps by schedule, and stands in his room.
- Prices come from measured payouts: about 10 stolen emeralds from a Waystation run, 18 from a Customs House, 16 from a Mint, and 30 from a Bank or Deep Reserve. Changing a loot table's emeralds means re-reading `FencePlan`.
