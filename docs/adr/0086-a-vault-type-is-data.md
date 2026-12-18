# ADR 0086: A vault type is data

- **Status:** Accepted
- **Date:** 2026-12-17

## Context

Each vault's facts lived in the `VaultType` enum and in `switch` and `==` checks spread through the code: its lock metals, survey map prices, the Fence's survey stock, which vault drops Seals, which failsafe runs, which advancements it pays, and whether lit furnaces hide footsteps. Adding a vault meant editing about a dozen classes. [Issue #252](https://github.com/grabartley/minecraft-heistcraft/issues/252) asks that a new vault be data only, as Nightborn's structures are.

## Decision

**A vault type is an entry in the server data registry `heistcraft:vault_type`. Clients never read it, so it is not synced.** Each file under `data/<namespace>/heistcraft/vault_type/` holds one vault's facts: `metals`, `survey` (the kit price, whether the kit sells it beside a Fence, and the Fence's level and price), `seals`, `failsafe`, `milestones`, `switches` and `furnaces_mask_footsteps`. The structure generator writes the six shipped files from the same place as each vault's placement, so a vault's data has one source.

**Saves and items hold a registry key, not the entry.** `VaultSite`, `DeedRecord` and `SurveyTarget` store the key, and code looks the facts up through the world's registries when it needs them. A key read without a namespace is taken as this mod's, so saves and survey maps written before this change still load.

**Worldgen holds the entry.** The structure and its placement name the vault type with a registry reference, so the toggle and the rarity are read from the data as chunks generate. Their `vault` field takes a full id, such as `heistcraft:bank`, as any registry reference does.

**Options stay in code.** Config options are typed sections with fixed keys and a screen, see [ADR 0030](0030-options-are-typed-sections-and-an-edit-is-settled.md). A vault type names its options with `switches`, one value of the `VaultSwitches` enum, the way a Nightborn structure names its rarity setting. A vault with no `switches` follows only `vaultsEnabled` and `vaultRarity`. The rule that the Black Treasury needs the Bank or the Deep Reserve on is an option rule, so it stays in `VaultSwitches`.

**Behaviour stays in code, named by data.** A failsafe is Java. The data names it by id, for example `heistcraft:tidewatch`, and a file naming a failsafe the mod does not have fails to load with the world. A vault with no failsafe only rings its bell. Drowned stand at any `drowned_post` fixture, whatever the vault, so a data pack vault with posts gets them too.

## Consequences

- A data pack can add a vault from its structure, placement, pools and one vault type file. It gets no options of its own and can only use the failsafes the mod ships.
- A site whose vault type the data no longer has is dropped when the world loads, with an error naming the type, as a site that could not be read always was. Its blocks stay in the world as plain blocks.
- A vault from another namespace is named by `heistcraft.deed.structure.<namespace>.<path>`.
- Kit maps are listed cheapest first, ties by id. The Fence's shelf is sorted by level, with goods before maps and maps cheapest first within a level, so the level 5 Signet now comes before the Black Treasury map.
- A survey map naming a vault type no data defines still loads, and finds nothing.
