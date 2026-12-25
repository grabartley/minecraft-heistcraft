# ADR 0125: Ammo is data, and the breaching shell acts on the block it hits

- **Status:** Accepted
- **Date:** 2026-12-25

## Context

HeistCraft has seven kinds of ammo beside standard rounds and shells. Most change a number, such as damage or how far the shot is heard. Two reach into HeistCraft's own rules: a breaching shell opens a locked door, and a tracer gives the shooter away to a guard.

The shared guns library fires the shot, holds the wear and jams on the gun, and owns the reload key, the ammo counter, the tooltip and the cleaning. Operators can turn guns off, or change how soon and how often they jam.

## Decision

**A round is a `gun_ammo` file.** Its stat changes and effects apply to whatever gun it is loaded in, so no code asks which gun fired it. Pistol, rifle and shell versions are separate items, because the library matches a round to a gun by item.

**A suppressed subsonic shot is heard at 4 blocks, set in code.** The library sets a stat before it multiplies it, whatever order the round and mods are in, so half of what each suppressor sets would be 2, 3, 4 or 6 blocks. `SubsonicHush` listens to `GunEvents.STATS` and runs before `RainCover`, so rain shortens the 4 blocks too.

**The breaching shell and the tracer listen to the library's events.** `BreachingShells` acts when a slug strikes a block, not when the trigger is pulled, so a shot that misses the door does nothing. `GunBeams` treats a tracer's path as it treats a laser sight's beam, with the same test for whether a guard sees it. A guard who sees a tracer goes to the shooter, not to the piece of the path he saw.

**A tag names the doors a breaching shell opens.** `heistcraft:breachable_doors` holds wooden and iron doors. The sealed vault doors are other blocks and are not in it.

**A lock built into a door is undone, never broken.** The lock is part of the block, so it stays on the door and can be locked again. A fitted lock is destroyed whatever `dropLockOnBreak` says, since the shell broke it on purpose.

**A door with no room to swing still loses its lock.** It stays shut and the shooter is told why, by the same rule and message as opening it by hand.

**Protected ground stays protected.** A player breaches a door only where they could break its blocks. `BreakRights` checks spawn protection and the player's game mode, then asks other mods through the event that fires before a block is broken, so a land claim protects a door too. It then tells them the block was not broken, since the door stays. The player needs no key and no right to the lock.

**The Bailiff's shield asks the library whether a shot goes through shields.** He blocks with his own shield rules, not the vanilla ones the library handles. `BailiffEntity` names no round, so any round, gun mod or enchantment that goes through a vanilla shield goes through his.

**Jam settings are stats.** `GunSettings` writes them over the stats of HeistCraft's own guns as each shot reads them, on the server and the client. A change applies to the next shot, and other mods' guns keep their own numbers.

**`gunsEnabled` filters what can be made or bought.** The bench, the recipe viewers and the Fence each ask whether an item belongs to guns before they offer it. EMI and JEI also drop the items from their item lists. The recipes stay loaded on the server, which sends them to every client again when the setting changes, because that is what makes the recipe viewers refresh. A player at the bench when it changes has the screen closed, because its list would be out of date.

## Consequences

- With `gunsEnabled` off, guns that players already own still fire, and so do the rounds they hold.
- The Gunsmith's Bench itself can still be crafted with guns off, and gun oil goes with the guns.
- Nothing is in `c:ammo_carriers` yet, so rounds come from the inventory only.
- A breaching shell fired from past 4 blocks still hits a player or a mob, but does nothing to a door.
- A door a data pack adds to `heistcraft:breachable_doors` opens too, even one that guards a vault.
