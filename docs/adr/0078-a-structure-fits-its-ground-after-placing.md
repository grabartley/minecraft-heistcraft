# ADR 0078: A structure fits its ground after placing

- **Status:** Accepted
- **Date:** 2026-11-01

## Context

The site audit in ADR 0077 walks vaults on real terrain. It showed vault shells above ground, doors no one could walk to, and windows against rock. Templates cannot fix these, because each one depends on the ground at that site.

Refusing bad sites did not work. A site refused for shallow ground moved the structure somewhere else, and the new site brought its own faults. The count went up.

## Decision

**A vault structure changes the ground around itself in `postPlace`.** The generator does this for every chunk of a structure, so it works on any terrain and needs no refused site.

- `VaultGroundCap` lays ground over a shallow vault room and two blocks past its walls, up to the structure's `cover` height.
- `VaultApproach` builds a walkable way from the ground to the entrance, by cutting and filling.
- `VaultLightWell` clears terrain standing against a window.

**A structure keeps clear of others.** The `avoids` setting lists the structures it must not overlap, such as fortresses, outposts and villages. This is the one case where a site is refused, because no ground change can fix two structures in one place.

`VaultSiteRules` holds these settings beside `footing`, `wards` and `openings`, so the structure JSON stays flat.

## Consequences

- Vault rooms stop showing above ground wherever the cap runs.
- Vaults are a little rarer, because `avoids` refuses some sites. The size of that change has not been measured.
- Ground laid by a structure is ordinary blocks. A player can dig it, and it is not part of any ward.
- A new vault type must set `cover` if it has a room near the surface.
