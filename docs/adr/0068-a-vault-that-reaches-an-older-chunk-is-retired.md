# ADR 0068: A vault that reaches an older chunk is retired

- **Status:** Accepted
- **Date:** 2026-11-01

## Context

HEIST-1 says vaults only affect new chunks. A start is decided in a new chunk, but its pieces can reach chunks that generated before vaults were turned on. Those chunks get none of the pieces, so a ward could cover ground with no shell around it, which breaks HEIST-2 and leaves a way round the door.

`VaultStructure` cannot see this. Asking whether a neighbouring chunk already exists during generation would mean loading chunks from a worker, and the answer would change with the order chunks generate in.

## Decision

**Adoption checks, because it visits every chunk of a site anyway.** A chunk that generates after a start has a structure reference to it. So a chunk that a ward reaches and that has no reference to the site is older than the vault.

**That site is retired on the spot, with no owner.** It goes through the same walk as a Deed: shell turns plain, sealed doors become ordinary doors, and unlooted boxes go. Nobody gets a key. Seeds and markers in chunks not yet scanned are cleared and do not grow.

We rejected repairing the shell, because that writes vault blocks into old chunks, which HEIST-1 forbids, and a room with half its pieces missing is not worth sealing. We rejected only lifting the ward, because a sealed door and unbreakable walls would be left around boxes anyone could walk up to through the gap.

## Consequences

A player can find the plain ruin of a vault at the edge of old terrain. That is rarer than it sounds: it needs a ward, not just some piece, to cross the line.

Only wards are checked. A hall that lost a corner to an old chunk stays armed, because its vault room is still whole.

A site can stand armed for the second or so before adoption reaches the old chunk.
