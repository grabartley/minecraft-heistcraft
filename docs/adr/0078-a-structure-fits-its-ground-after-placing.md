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

**Each pass reads and writes only the chunk being generated.** A chunk's neighbours may or may not exist yet, so a pass that looked at them built different blocks from one run to the next. The cap takes its surface from its own chunk, an approach lays only its own columns, and light wells are worked out from the window positions in the templates, not from panes already in the world.

**A structure with a `ground` rule meets the ground at its door.** Before any piece is placed, `VaultGround` moves the whole layout up or down so the entrance floor is level with the ground one step outside it, then refuses the site if the ground under the entrance piece is under water or rises more than `max_rise`. The Bank and the Deep Reserve use this in place of an approach, because a stair cut to a door that sat well below a hillside looked wrong. This is the second case where a site is refused.

**A structure keeps clear of others.** The `avoids` setting lists the structures it must not overlap, such as fortresses, outposts and villages. This is the one case where a site is refused, because no ground change can fix two structures in one place.

`VaultSiteRules` holds these settings beside `footing`, `wards` and `openings`, so the structure JSON stays flat.

## Consequences

- Vault rooms stop showing above ground wherever the cap runs.
- Vaults are a little rarer, because `avoids` refuses some sites. The size of that change has not been measured.
- Ground laid by a structure is ordinary blocks. A player can dig it, and it is not part of any ward.
- A new vault type must set `cover` if it has a room near the surface.
- A `ground` rule costs height lookups at every candidate site, so `VaultStructure` checks the settings, `avoids`, `footing` and `shuns` first. They are cheap and refuse most sites.
- The Bank and Deep Reserve sit at whatever height their door ground is. Their vault rooms move with them, so `cover` still matters on a slope.
