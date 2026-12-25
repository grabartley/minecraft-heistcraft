# ADR 0125: Ammo is data, and the breaching shell acts on the block it hits

- **Status:** Accepted
- **Date:** 2026-12-25

## Context

HeistCraft has seven kinds of ammo beside standard rounds and shells. Most change a number, such as damage or how far the shot is heard. Two reach into HeistCraft's own rules: a breaching shell opens a locked door, and a tracer gives the shooter away to a guard.

The shared guns library fires the shot, holds the wear and jams on the gun, and owns the reload key, the ammo counter, the tooltip and the cleaning. Operators can turn guns off, or change how soon and how often they jam.

## Decision

**A round is a `gun_ammo` file.** Its stat changes and effects apply to whatever gun it is loaded in, so no code asks which gun fired it. Pistol, rifle and shell versions are separate items, because the library matches a round to a gun by item.

**The breaching shell and the tracer listen to the library's events.** `BreachingShells` acts when a slug strikes a block, not when the trigger is pulled, so a shot that misses the door does nothing. `GunBeams` treats a tracer's path as it treats a laser sight's beam, with the same test for whether a guard sees it.

**A tag names the doors a breaching shell opens.** `heistcraft:breachable_doors` holds wooden and iron doors. The sealed vault doors are other blocks and are not in it.

**A lock built into a door is undone, never broken.** The lock is part of the block, so it stays on the door and can be locked again. A fitted lock is destroyed whatever `dropLockOnBreak` says, since the shell broke it on purpose.

**Jam settings are stats.** `GunSettings` writes them over the stats of HeistCraft's own guns as each shot reads them, on the server and the client. A change applies to the next shot, and other mods' guns keep their own numbers.

**`gunsEnabled` filters what can be made or bought.** The bench, the recipe viewers and the Fence each ask whether an item belongs to guns before they offer it. The recipes stay loaded, so turning guns back on needs no reload. A player at the bench when it changes has the screen closed, because its list would be out of date.

## Consequences

- With `gunsEnabled` off, guns that players already own still fire, and so do the rounds they hold.
- The Gunsmith's Bench itself can still be crafted with guns off, and gun oil goes with the guns.
- Nothing is in `c:ammo_carriers` yet, so rounds come from the inventory only.
- A breaching shell fired from past 4 blocks still hits a player or a mob, but does nothing to a door.
- A door a data pack adds to `heistcraft:breachable_doors` opens too, even one that guards a vault.
