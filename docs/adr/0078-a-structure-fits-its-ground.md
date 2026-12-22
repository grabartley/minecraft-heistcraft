# ADR 0078: A structure fits its ground

- **Status:** Accepted, revised
- **Date:** 2026-11-01, revised 2026-12-18

## Context

The site audit in ADR 0077 walks vaults on real terrain. It showed vault shells above ground, doors no one could walk to, and windows against rock. Templates cannot fix these, because each one depends on the ground at that site.

The first answer changed the ground after placing, in `postPlace`: a cap over shallow rooms, a cut-and-fill approach to the door, and light wells beside windows. Each pass could only read its own chunk, so the result depended on which chunks existed, and the passes fought the terrain instead of choosing it. Nightborn picks its ground before it places anything, and that is the model this ADR now follows.

## Decision

**A vault picks its ground before any block is placed.** `VaultSiting` reads the noise heightmaps and column samples the chunk generator gives for any position, whether or not that chunk exists. Two generations of one seed see the same ground, so they build the same blocks. Nothing changes the ground after placing.

The `siting` settings are:

- `entrance`: the layout moves up or down so the entrance floor meets the ground one step outside it. The site is refused if the ground under the entrance piece is under water or rises more than `max_rise`.
- `doors`: each named door gets a `VaultSteps` piece, planned before placing. The steps run down from a tread flush with the door's floor to the ground, three wide, or are cut up into a hillside. A door whose steps never meet ground, as over a lava sea, refuses the site.
- `cover`: every vault room needs this much ground over it and two blocks past its walls, and no window may face ground higher than itself. Otherwise the site is refused.
- `clear`: a named piece needs open air from a set height to its top, such as the Customs House hall over its floor.

**A footing can carry the whole body.** `footing` names a block at a height, sampled at the start and at `reach` around it. With a `body`, every piece except the named `shore` pieces must have that block at that height under every sampled column. The Black Treasury uses this: its body stands over open lava, and only its landings touch the shore. Rock that hangs over the sea is not checked, because the Nether's lava seas are almost all under overhangs. The bridges and the gatehouse clear rock out of their own boxes up to where players walk, so an overhang cannot crowd a rail or a rampart.

**The body can shape its own sea.** A body's `basin` adds a `VaultBasin` piece, placed before the others, that lays the footing block from a shallow bed up to the footing height and clears `headroom` blocks above it. It reaches `margin` blocks past the body plus up to `spread` more, shaped by noise, and stays `shore_gap` blocks from the shore pieces. The lava is `depth` blocks deep under the body and one block deep at the edge. Each column is planned from the generator's column sample, like siting, so the seed fixes which cells the basin holds:

- A column with rock at the top of the headroom is left whole, so the basin flows round it and never cuts the rock out from under anything above.
- Above the headroom, the basin holds the open air up to the rock overhead and clears anything a feature put there. ADR 0091 keeps later features out of those cells, so a basalt column or fungus cut off by the basin never floats, in either decoration order.
- Rock under and beside the new lava is left as it generated. Only where a carver cave or a feature left a gap does the basin fill it, with a solid, non-falling block from the ground next to it, so a cave cannot drain the lava and the shore keeps its soul sand, basalt or gravel.

The Black Treasury's basin fills the rock islands between the sampled columns and gives the sea under it a ragged, natural shore.

The basin is ground, not building, so it is left out of the site's bounds. The guards, witnesses and restoration cover the same area they did before the basin. The basin is still a piece of the start, so the Treasury's `piece` spawn override covers it too: no ghast or magma cube spawns in the basin, from just under the lava to the top of its headroom.

**A structure keeps clear of others.** The `avoids` setting lists the structures it must not overlap, such as fortresses, outposts and villages.

`VaultSiteRules` holds these settings beside `wards` and `openings`, so the structure JSON stays flat.

**Bury adaptation is used only where it fits.** The Mint and the Deep Reserve use no terrain adaptation. `bury` encased their surface buildings in sand and stone, and siting already seats them on their ground.

**World features stay out of a placed vault.** See ADR 0091.

**The site check proves it.** `SiteCheckGameTest` runs in `./gradlew runGametest` and in CI, on seed 0. It finds the nearest real site of every vault type and of the hideout and locksmith shop in each village style, without generating chunks, loads them, checks the world built the start the search planned, and runs the audit from ADR 0077 on the real blocks. It compares the starts piece by piece, by type and, for jigsaw pieces, by pool element, position and rotation, both as built and after a save and load. It does not compare bounding boxes, because Minecraft recomputes a jigsaw piece's box when its chunk loads, so a village street grown while generating comes back smaller. It must find zero faults, with no list of known faults. Blocks that grew into a structure's air after placing, such as leaves and vines, are not the template's fault and are not reported.

## Consequences

- A vault is rarer than before, because siting refuses sites instead of changing them. The Black Treasury is the rarest, since few lava seas are wide enough for its body.
- A new vault type must declare its `siting`, or its door and rooms will not be checked against the ground.
- Siting costs column samples at each candidate site, so `VaultStructure` checks `avoids`, `footing` and `shuns` first. They are cheap and refuse most sites.
- The Bank and Deep Reserve sit at whatever height their door ground is, and their vault rooms move with them, so `cover` still matters on a slope.
