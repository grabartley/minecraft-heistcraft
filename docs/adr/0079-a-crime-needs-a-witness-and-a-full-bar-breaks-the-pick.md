# ADR 0079: A crime needs a witness, and a full bar breaks the pick

- **Status:** Accepted
- **Date:** 2026-11-02
- **Amends:** [ADR 0058](0058-a-failed-pick-is-an-event-and-the-alarm-only-listens.md) and [ADR 0072](0072-a-picks-terms-come-from-the-gap-to-the-lock.md)

## Context

Playtesters could not finish a clean run, because any guard that saw them raised heat. A slip cost a little wear and let the player keep forcing the lock, so strain carried little risk. Picks also could not stack, because the game refuses items that are both damageable and stackable.

## Decision

Heat from an NPC needs a crime that NPC sees. Being seen is not a crime. Guards attack on sight only at stirring or above, or when hurt. The tamper event carries the player so that listeners can ask who saw them.

A full strain bar breaks the pick, and slips no longer exist. The bar's length follows the durability the pick has left, and strain left at the end spends the same share of that durability.

The game refuses items that are both damageable and stackable, so a pick keeps wear in its own component rather than vanilla damage. Only unworn picks stack. A pick that takes wear leaves its stack and becomes a single item, so a slot never shows a count and a durability bar together.

## Consequences

An unseen player can take a top prize at quiet heat, so failsafes run less often. Picks worn before this change lose that wear and do not stack with fresh ones.
