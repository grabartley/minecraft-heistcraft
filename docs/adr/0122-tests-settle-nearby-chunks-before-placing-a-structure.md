# ADR 0122: Tests settle nearby chunks before placing a structure

- **Status:** Accepted
- **Date:** 2026-12-25

## Context

Some gametests place a village or a vault in the running world by writing a structure start to a loaded chunk. While a chunk generates, its `structure_references` step walks the structure starts of every chunk within 8 of it, on a worker thread. The starts are a plain `HashMap`. If a test changes that map during the walk, the server crashes with a `ConcurrentModificationException`, and every test in the run fails with it.

Vanilla writes starts before any chunk nearby can read them. The mod never writes one to a loaded chunk, so only tests can cause this.

## Decision

**`StructureStarts` is the one place a test writes a structure start to a loaded chunk.** It first brings every chunk that could walk the map to `structure_references`, then makes the change. A chunk runs that step once, even if it is unloaded and loaded again, so nothing is left to walk the map while it changes.

**The reach comes from the game's own table of generation steps**, so it cannot disagree with what the step reads.

**Chunks that have not started generating are settled too.** Leaving them out would load fewer chunks, but one could start while the test waits for another.

## Consequences

- Placing a structure loads up to 33 by 33 chunks as far as their structure starts, which is the lightest step. A test that places several structures should spread them over ticks.
- A chunk that a test makes for itself, and that the world never sees, can be written to directly.
