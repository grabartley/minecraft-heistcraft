# ADR 0066: Enemies out of reach stand down by generation

- **Status:** Accepted
- **Date:** 2026-11-01

## Context

A re-arm usually happens with nobody near, so most of the structure is unloaded. `getEntitiesByClass` only sees entities in loaded chunks, so a guard, a drowned or a warden in an unloaded chunk could not be dismissed. The site then went back to not garrisoned, the next entry spawned a new garrison, and the old one came back when its chunk loaded. Guards multiplied with each re-arm.

`CountingOrderEntity` already discarded itself when its site retired. That only covered retiring, and it did nothing for vanilla mobs.

## Decision

**A site keeps a shift, two counters in `VaultShift`.** `armed` moves on at each re-arm. `alarm` moves on each time the site falls quiet. A mob takes a copy when it is posted, as a `VaultPosting`.

**A mob compares its copy once a second and discards itself if it is stale.** A change to `armed` stands down everyone. A change to `alarm` stands down only those called out for that alarm, which are squads, tide drowned and wardens. The rule lives in `VaultPosting`, with no Minecraft dependency, so it is unit tested.

**Counting Order guards keep the stamp in their own NBT. Vanilla wardens and drowned carry it as a persistent Fabric attachment**, and a small mixin on `MobEntity.mobTick` checks it. Dismissing the mobs we can reach still happens at once, so a player in the room does not see a one second lag.

The shift lives on `VaultSite` and not `VaultRun`, because `VaultRun` is already at the 16 fields `RecordCodecBuilder.group` can take.

We rejected a list of mobs per site, which goes stale when a mob dies in an unloaded chunk, and forcing the site's chunks to load at re-arm, which is the cost this work removes. We also preferred a tick check to `ServerEntityEvents.ENTITY_LOAD`, because a load event misses a mob that wandered out of the site and stayed loaded.

## Consequences

The mixin runs for every mob. It costs one modulo and, one tick in twenty, one attachment lookup, and that lookup finds nothing on a mob the mod did not post.

A stale mob is visible for up to a second after its chunk starts ticking. A mob in a chunk that is loaded but not ticking stays until it ticks, which is harmless because nothing moves there.

A tide drowned goes at quiet, as before. A patrol drowned now stays until the re-arm, where before the restore removed it too.

`station` still loads a post's chunk on the spot when a garrison is posted. That is one load per post, once per run, with a player at the site, and it was left as it was.
