# ADR 0068: A vault that reaches an older chunk is retired

- **Status:** Accepted
- **Date:** 2026-11-01
- **Amended by [ADR 0091](0091-world-features-never-write-into-a-vault.md):** a layout must now stay within seven chunks of its start, one inside vanilla's reach, so features beside it can find its start.

## Context

HEIST-1 says vaults only affect new chunks. A start is decided in a new chunk, but its pieces can reach chunks that generated before vaults were turned on. Those chunks get none of the pieces, so a ward could cover ground with no shell around it, which breaks HEIST-2 and leaves a way round the door.

`VaultStructure` cannot see this. Asking whether a neighbouring chunk already exists during generation would mean loading chunks from a worker, and the answer would change with the order chunks generate in.

## Decision

**Adoption checks, because it visits every chunk of a site anyway.** A chunk that generates after a start has a structure reference to it. So a chunk that a ward reaches and that has no reference to the site is older than the vault.

**That site is retired on the spot, with no owner.** Its heat and any running failsafe are cleared and a restore is queued, because a retired site no longer ticks. It then goes through the same walk as a Deed: shell turns plain, sealed doors become ordinary doors, and unlooted boxes go. Nobody gets a key, so those doors are left unlocked. Seeds and markers in chunks not yet scanned are cleared and do not grow.

**A layout must fit the chunks that can reference it.** Vanilla only adds references within 8 chunks of a start, so a piece past that would look like an old chunk and retire a healthy vault. `max_distance_from_center` cannot promise this: it is measured from the middle of the start piece, not the start chunk, and the piece's size is not known when the structure's JSON is decoded. So `VaultStructure` checks each finished layout through `VaultReach` and refuses one that does not fit. Across 540 layouts of the shipped pools, the farthest reached 6 chunks, so none is refused today.

We rejected repairing the shell, because that writes vault blocks into old chunks, which HEIST-1 forbids, and a room with half its pieces missing is not worth sealing. We rejected only lifting the ward, because a sealed door and unbreakable walls would be left around boxes anyone could walk up to through the gap.

## Consequences

A player can find the plain ruin of a vault at the edge of old terrain. That is rarer than it sounds: it needs a ward, not just some piece, to cross the line.

Only wards are checked. A hall that lost a corner to an old chunk stays armed, because its vault room is still whole.

A site can stand armed for the second or so before adoption reaches the old chunk.
