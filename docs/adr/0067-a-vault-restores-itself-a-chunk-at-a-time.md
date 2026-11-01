# ADR 0067: A vault restores itself a chunk at a time

- **Status:** Accepted
- **Date:** 2026-11-01

## Context

HEIST-51 says a structure restores itself when heat falls to quiet. That usually happens through the heat reset, with nobody there and the chunks unloaded. Doing it in one call read every ward block on the main thread, loading each chunk as it went, and a crash halfway lost the memory of what had stood there.

Failsafes had the same fault in a smaller form: `VaultTicker` ran them every second for every site, whether or not anyone was there.

## Decision

**A failsafe, and its warning, only run with a player at the site.** The clock moves on by a second for each second it waits, so a player who comes back gets the warning that was left. While someone is there, tickets hold the site's chunks. Lamps in unloaded chunks are skipped and set by the restore.

**A restore is a saved job, as retiring is.** `RestoreJob` is a list of chunks in `VaultRestores`, and `VaultRestoration` does one chunk a tick, asking for it with a ticket when it is not ready. It carries on after a restart. A chunk counts as ready only when the chunks around it are loaded, so a write at its edge cannot load a neighbour.

**The walk goes over the site twice.** Water in a chunk not yet drained can flow back into one that is, and two sources at a corner can make a new source. The second pass clears that.

**What stood before the flood is forgotten last.** `FailsafeCells` keeps it until the walk ends, so a stopped walk can start again and `rememberWhatStood` cannot record flood water as part of the building.

**A restore waits out an alarm.** If heat climbs back to alarm mid walk, the job stops moving, so it does not lift a cage that has just dropped. A retired site is exempt, because it can never fall quiet. When the site next falls quiet the walk starts again, keeping any work it had. A re-arm waits for any open job, which is why a player walking into a half restored room cannot break it. The floors a re-arm puts back, sculk creep among them, go through the same job.

## Consequences

A room can be partly drained for a moment. A site several chunks across takes about twice its chunk count in ticks, and more while chunks load.

Every fall to quiet starts a walk, even one from stirring, because lamps need resetting. It is cheap with the chunks loaded. With them unloaded it loads the site once.

`VaultEvents.RESTORED` is gone. Nothing happens at one moment any more: entities leave at once through `VaultFailsafe.onQuiet`, and blocks follow as the walk reaches them.
