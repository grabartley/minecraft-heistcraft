# ADR 0038: A Dutch door opens its rows on their own

- **Status:** Accepted
- **Date:** 2026-10-01

## Context

[Issue #126](https://github.com/grabartley/minecraft-more-doors/issues/126) adds the Dutch door. Its upper part opens on its own, so part of the door can stand open while the rest stays shut. Every multi-block door so far opened all its cells together, and DOOR-4 now names the Dutch door as the one exception.

[ADR 0018](0018-a-leaf-is-one-door-and-it-swings-by-moving.md) records that a leaf swings by moving: an open door's cells are at different positions from a closed door's. `DoorStructureToggle` only knew two arrangements, every cell at its closed position or every cell at its open position, and several callers relied on that through `positionsWhen(open)`.

There is also a vanilla behaviour in the way. `DoorBlock.getStateForNeighborUpdate` copies the whole state of the half above or below, including `open`, so the two halves of a vanilla door always agree. In a Dutch door with its top open, the hinge column's top cell stays where it was, because the hinge column does not move when a leaf swings. The cell below it is shut. A neighbour update would copy `open` across the split and open the lower part.

## Decision

**A door structure is arranged row by row. A Dutch door chooses which rows are open, and each of its cells keeps its own state through neighbour updates.**

- `DoorStructureToggle.arrange` takes a predicate saying which rows are open. It checks room to swing for the rows that will open, reclaims the doorway for the rows that will close, moves each cell to its open or closed position by row, and reattaches the structure at the new positions. `swing` is now `arrange` with every row the same, so every other door goes through the same code.
- The hinge column's cell in each row is at the same position open or shut, so reading it tells you whether that row is open. `DutchDoorToggle` reads the bottom row and the top row to get one of three states: closed, open at the top, or open.
- `DutchDoorState` holds the click table from DUTCH-3 as a pure function. `DutchDoorHandler` works out which part was clicked from the row, moves the door to the next state, and reports no room to swing when the opening part is blocked.
- Redstone, villagers, and anything else that opens a door as a whole go through `setStructureOpen`, which the Dutch door maps to open or closed. A villager therefore never opens only the top. The structure counts as open only when the lower part is, so a door open at the top is shut to redstone, locks, and pathfinding.
- Inside a structure, a Dutch door cell ignores what a neighbour update would copy onto it. The structure is the only thing that changes its state. A loose Dutch door outside a structure, such as one set by a command, still follows vanilla so its two halves stay together.
- A `split` block state property marks the row just below the split and the row just above it, so the textures can draw a rail on each side of the split at any height. Every other row draws no rail.

## Consequences

Any door can now stand in a mixed arrangement without new movement code, which is what the drawbridge's deck will need. Two clicks on different parts in the same tick each read the current state and move to the next one, so the door always ends in one of its three states (CONC-6).

The drawbacks accepted:

- **The split rails cost block states.** The `split` property triples the Dutch door's states to 2,304, about 4 MB. A per-row texture choice has to be in the state for a plain JSON model to see it, and three values is the least that draws both rails.
- **A Dutch door looks up its structure on every neighbour update** to decide whether to keep its own state. That is one hash lookup, the same cost as the attachment cleanup in PERF-5.
- **Callers that still ask `positionsWhen(open)` see only the two whole-door arrangements.** The one left is the redstone check, which marks cells powered at `positionsWhen(open)` before it moves the door, so with the top open it misses the open top cells. It then moves the door, and every move rewrites each cell's powered flag from the origin, so the door settles consistent. Breaking and locking already go through the structure's reserved positions.
