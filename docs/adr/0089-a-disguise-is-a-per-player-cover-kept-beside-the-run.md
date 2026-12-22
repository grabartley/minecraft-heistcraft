# ADR 0089: A disguise is a per player cover kept beside the run

- **Status:** Accepted
- **Superseded in part by [ADR 0096](0096-per-watcher-awareness-replaces-instant-sight.md):** suspicion is no longer its own value checked by `CoverWatch` and `SuspicionRules`. It is the highest awareness of the vault's guards, and the ledger keeps only whether a cover is burned.
- **Date:** 2026-12-18

## Context

[Issue #298](https://github.com/grabartley/minecraft-heistcraft/issues/298) builds the Ghost, Con and Loud approaches from the PRD (WAYS-1 and WAYS-4 to WAYS-9). Ghost already works: heat only rises when a guard sees a crime. Con needs the Counting Order uniform to fool guards, with a suspicion value per player that can blow the disguise. Loud needs a reward that a quiet run cannot reach, which the PRD sets as barracks lockers that open at Alarm.

`VaultRun` already holds sixteen fields, the most a single `RecordCodecBuilder` group can take. Nightborn has a `VillageSuspicion` that fades a village's suspicion of vampires each night.

## Decision

**Cover lives in its own saved data, not in the run.** `CoverLedger` keeps a `PlayerCover` (suspicion in tenths, and whether it is burned) for each player at each site. Adding it to `VaultRun` would need a codec split for a value that only disguised players ever have. The ledger drops clear entries, and forgets a site when it is armed or retired, which is what "burned until the structure re-arms" means.

**Suspicion is checked once a second by the guards that can already see crimes.** `CoverWatch` uses the same sight test as crime witnesses (`VaultWitnesses`), so a guard who would report a trespass is the guard who grows suspicious. Rates and the fall come from `SuspicionRules`, a pure class, and `suspicionGain` scales the rise. Weapons are read from the `heistcraft:draws_suspicion` item tag, so a data pack or a later gun can join it. Loot bags are read from `heistcraft:loot_bags`, which ships empty until loot bags exist ([#302](https://github.com/grabartley/minecraft-heistcraft/issues/302)).

**A seen crime blows cover at once, through the existing crime paths.** `GuardSight` and `VaultWitnesses.caught` call `CoverBlowing`, so every crime that already has a witness also burns a disguise. Blowing cover raises heat to Alarm with its own heat source, so the heat panel names the cause. The trespass crime is simply not a crime while covered. Looting the first box stays free, as it is for everyone.

**Guards hold off a covered player on alert.** A Turnkey or Bailiff at Stirring or Alarm does not pick a covered player as a target, because a crewmate may have raised the alarm while this player is still taken for staff. Only a burned uniform, or a crime the guard sees, gives the player away. The Auditor is a boss fight and ignores disguises.

**Lockers are a deposit box kind.** A footlocker is `DepositBoxKind.LOCKER` with its own `LOCKER` fixture. It reuses the per player shares, the stolen stamp and the box screens, and only adds one rule: it refuses to open below Alarm. It rolls `gameplay/vault_locker`. Each barracks has two, placed by the structure generator. A barracks that shutters close at Alarm keeps them in the hall outside its door, because a locker that only opens at Alarm must not sit where Alarm seals the player in. The structure audit's way out rule now ignores a standing spot on the far side of a wall, which is how it catches that, and the structure gametest gives each locker to its nearest barracks and checks every barracks holds 2 to 4. It uses vanilla textures on the deposit box model, like the other kinds.

**Nightborn's village suspicion stays separate.** It is a whole village's view of one kind of player, fading over nights. Cover is one player's standing with the guards who can see them right now, rising and falling each second. Sharing a class would join two rules that only share a word, so nothing moves to minecraft-shared.

## Consequences

- A player always knows where they stand: the suspicion panel under the heat panel shows the bar, then "Cover blown".
- Forged papers halving suspicion (REP-2) waits for the Forger's prep work. Loot bag suspicion waits for loot bags, through the empty tag.
- Being burned is per site. A blown player is still disguised at another vault.
- Suspicion is one value per player per vault for now. Per-guard awareness (AWARE-1 to AWARE-11, #333) replaces it with each guard's own awareness, and suspicion becomes the highest of those. The cover ledger, the blown state and the panel stay.
- WAYS-9 asks that emeralds per minute for the three ways land within 15% of each other in playtests. That is a release check, so it is tracked in #317 rather than claimed here.
- The locker table pays less per roll than a vault box. If playtests show Loud underpays, the table is the one place to tune.
