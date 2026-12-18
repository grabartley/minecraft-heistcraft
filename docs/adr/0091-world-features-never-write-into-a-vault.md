# ADR 0091: World features never write into a vault

- **Status:** Accepted
- **Date:** 2026-12-18

## Context

The site check in ADR 0078 found basalt columns standing in the Black Treasury's gatehouse, and a brown mushroom on one of its buttresses ([issue #343](https://github.com/grabartley/minecraft-heistcraft/issues/343)). The Treasury places in `top_layer_modification`, after every other step, so its own chunk's features run first and the Treasury overwrites them.

The blocks came from the chunk next door. A chunk's features may write one chunk past its edge, and vanilla decorates chunks in whatever order they are asked for. When the neighbour is decorated after the vault's chunk, its basalt columns and mushrooms land on top of the finished vault. When it is decorated first, the vault overwrites them. So one seed could build two different vaults, depending on where the player walked.

## Decision

**A feature may not change a block a vault placed, unless vanilla's own order in one chunk would let it.** `VaultFeatureGuardMixin` sets up one guard for each chunk that `ChunkGenerator.generateFeatures` decorates and tells it the step of each feature it places. `ChunkRegionVaultGuardMixin` refuses that feature's writes into a vault's cells. Structures placed in the same call are not features, so the vault itself still places. A write is refused when either:

- it lands in a chunk other than the one being decorated, or
- the feature's step comes before the vault's step.

Once a feature is refused a cell, it is refused the rest of that column too. A basalt column that meets a vault's lava from the chunk next door stops there, instead of carrying on above and floating.

A feature of the vault's own step or later, writing into its own chunk, still runs after the vault, as vanilla would order it. That keeps snow on a roof and vines on a wall in the vault's own chunk, and makes the vault's own blocks the same in any decoration order.

**A vault's cells are what its pieces place.** For a template piece, `VaultPieceCells` takes every block in the template, air included, and leaves out structure voids, so ground around a building still gets its grass and flowers. `VaultSteps` and `VaultBasin` hold the cells they write.

**Every vault start can be found from any chunk next to it.** Vanilla lets a chunk being decorated read structure starts up to eight chunks away. A feature writes one chunk past its own, so `VaultReach.isGuarded` refuses a layout that reaches more than seven chunks from its start. The Treasury's basin counts as part of its layout. No shipped layout reaches more than six.

## Consequences

- A guard check runs for each block a feature writes. It is a hash lookup for a chunk with no vault in it. The vault pieces near a chunk are found once per chunk decorated, and the cells of a template are worked out once and cached.
- `VaultFeatureGuardGameTest` builds a real chunk region round a Treasury gatehouse and proves both orders: a neighbour's feature never writes into the gatehouse, and the gatehouse's own chunk lets in only features of its step or later.
- Blocks outside a vault can still differ with decoration order. A feature reads the world before it writes, so a neighbour's basalt column decorated before the vault grows as if the vault were not there, and the part of it the vault does not overwrite stays, while one decorated after stops where it meets the vault. Guarding every cell a feature might reach is not possible without knowing each feature's shape.
- A template's cells are every position in any of its palettes, and processors that drop blocks are not taken into account. A few cells that never get a vault block still keep features out. That errs on the safe side.
- Only `SiteCheckGameTest` runs the guard through vanilla's own `generateFeatures`. `VaultFeatureGuardGameTest` drives the guard directly. If a game update moves the step counter the mixin reads, the site check is what fails.
- Ores write straight into chunk sections, not through the region, so an ore vein can still replace stone in a vault wall. That changes no shape the audit checks.
- A huge fungus beside the Treasury would now be cut off at the wall instead of growing into a room. The Treasury still shuns the Nether forests so that never shows.
