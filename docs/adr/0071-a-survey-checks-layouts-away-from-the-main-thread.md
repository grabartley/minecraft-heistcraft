# ADR 0071: A survey checks layouts away from the main thread

- **Status:** Accepted
- **Date:** 2026-11-01

## Context

A survey map walks the structure grid with a 2 ms budget each tick. The budget was only checked between probes. One probe asks vanilla's `StructureLocator` about each route, and for a vault that can lay out up to eight jigsaw attempts, so a single probe could take many times the budget. Each job also ran at least one probe a tick, so several maps added up.

## Decision

**The layout check runs on the worker pool.** `Structure.getValidStructurePosition` is what chunk generation itself runs on worker threads, so it is safe there. A job sends one grid region at a time, polls for the answer, and does nothing else while it waits.

**The main thread only confirms a hit.** `StructureLocator` is not thread safe, so it stays on the main thread. It is asked only for a start that passed, to rule out a chunk that already generated without one.

**All jobs share one deadline each tick**, and the check comes before the work.

## Consequences

A confirmed hit still runs the layouts once on the main thread, because the locator has no way to take the worker's answer. That can pass the budget, but it happens only when a vault has been found, a few times a search at most.

A search covers one region a tick for each job, so the worst case is about 15 seconds for a map that finds nothing.

This has no automated proof of timing. The gametests prove that a survey still finds the right vault.
