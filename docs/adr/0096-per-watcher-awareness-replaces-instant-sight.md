# ADR 0096: Per-watcher awareness replaces instant sight

- **Status:** Accepted
- **Date:** 2026-12-22
- **Superseded in part by [ADR 0118](0118-only-the-counting-order-minds-a-robbery.md):** villagers and iron golems no longer watch a vault, and hurting one alerts nobody. The scan can still take them when asked.

## Context

[Issue #333](https://github.com/grabartley/minecraft-heistcraft/issues/333) asks for AWARE-1 to AWARE-19 from the PRD. Rows 12 to 19, the marker, wedge, sounds and sync, come from the shared module. Until now a guard reacted the moment he saw a crime: `GuardSight` and `VaultWitnesses` added heat at once, and `CoverWatch` kept one suspicion value per player per vault for disguises ([ADR 0089](0089-a-disguise-is-a-per-player-cover-kept-beside-the-run.md)). Villagers and iron golems saw nothing. Each watcher now needs its own awareness of each player, shown to that player as a marker and a screen wedge, with sounds as it rises.

Other mods of ours will want the same thing: a mob that notices a player over time and shows it. Nightborn's village suspicion is a different rule (a whole village, fading over nights) and stays where it is.

## Decision

**The awareness itself lives in the shared library.** The `gb_awareness` module of minecraft-shared 0.15.1 holds the value per watcher and player, its fall, holds, states and events, the sight cone and range, the notice rate from distance, angle and light, the sync to the client, the marker and wedge, coloured by awareness level, their sounds and the per-player switches for them. A search goal that walks to the last sighting and home again is there too, along with alerting a watcher, asking whether it is searching for anyone, and turning a searching watcher to the last sighting. HeistCraft registers one channel, `heistcraft:watchers`, and passes its own see-through tag, its smoke clouds and its `awarenessIndicators` setting. Every sight check in HeistCraft goes through that channel's line: watchers, casing a room, marking a guard with the spyglass and flashbangs. So the line uses each block's collision shape, not the camera's. Glass and panes let sight through only because the see-through tag names them, and tinted glass, powder snow and the top half of a fence now block the planning tools and flashbangs as they already blocked guards. When a watcher is removed for good, the shared removal event clears its crime log.

**HeistCraft keeps only what is about heists.** `NoticeRules` decides what draws notice: a crime, being undisguised in the structure at Stirring, being undisguised in front of a Bailiff, and a disguise's tells. `CrimeLog` remembers each act for three seconds so a watcher who turns round in time still catches it. `CrimeReports` turns an alerted watcher's acts into heat and noise, and lets a clerk call out. `Provocations` alerts a watcher who is hit, and those who see a gun fired or an explosive thrown inside a ward. A bullet that hits a villager or iron golem alerts everyone who sees the shooter. A bullet that misses alerts nobody beyond the gunshot itself, which is noticed like any other crime. An explosive that hurts a villager or iron golem outside a vault does the same ([ADR 0097](0097-wanted-levels-are-a-record-per-player-fed-by-witnesses.md)).

**Heat waits for the alert.** A crime adds heat once, when the first watcher is alerted to it. A discrete act is seen once. A crime that goes on, trespass or picking, is seen once by each watcher each time he is alerted, so standing in a staff room does not add heat every check. A seen gunshot uses the fighting heat source, since there is no gunfire source and adding one would change the heat panel for no gain.

**Suspicion is the highest awareness.** The cover ledger now keeps only whether a cover is burned. The suspicion panel shows the highest awareness of that vault's guards. A guard of the Counting Order alerted to a covered player blows the cover, which covers both tells and any crime he sees, including being struck. This replaces the `CoverWatch` and `SuspicionRules` part of ADR 0089. The ledger, the blown state and the panel stay as that record describes.

**A Bailiff holds his awareness while he chases.** His pursuit goal holds it until released, so he keeps after a player who ducks out of sight, and goes to the last sighting. He only notices and chases a player inside his own structure, and lets go of one who leaves it, so he never wanders off his post across the countryside.

## Consequences

- Villagers and iron golems now notice crimes and add heat. A village near a vault is a witness.
- Guards no longer react on the first frame. A player who is quick, sneaks or keeps to the dark can get away with more than before, which is the point.
- Old saves keep blown covers. The old suspicion number is dropped on load, and it builds again from awareness.
- Features the awareness feeds but that are not built yet stay with their own issues: the Ledger Eye's lens, wanted levels, crew callouts, and the guns and tools that read awareness.
- Any other mod of ours that wants noticing mobs registers its own channel and gets the marker, wedge and sounds for free.
