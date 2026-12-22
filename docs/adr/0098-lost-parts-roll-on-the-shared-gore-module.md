# ADR 0098: Lost parts roll by HeistCraft's own chances on the shared gore module

- **Status:** Accepted
- **Date:** 2026-12-22

## Context

[Issue #296](https://github.com/grabartley/minecraft-heistcraft/issues/296) asks for GORE-1 to GORE-6 from the PRD. The shared `gore` module, which Nightborn also uses, already keeps each body, works out where a hit landed, takes parts off, bleeds, draws blood and holds the client's gore level. What it does not have is HeistCraft's chances: they depend on the gun, the round, the distance and how many pellets landed. The module bars every bullet from cutting, so that a mod with guns can decide this for itself.

## Decision

**HeistCraft rolls, and the module cuts.** `GunWound` works out the chances for one hit as plain numbers, with no world. `Dismemberment` puts them on the bullet when the guns module reports the hit, then rolls once the damage has been dealt. The module says which part was aimed at, whether the victim may lose it, and takes it off.

**A limb comes off a survivor and a head comes off a kill.** The limb roll runs after damage and the head roll runs at death, which is how the module treats every other cut. Only a marksman rifle can take a head with a bullet, and only on the killing shot. A shot that hits the body takes nothing, because the body is not a part.

**A hollow point is 40% from any gun,** including one from another mod, because GORE-1 says so. It replaces the gun's own chance and does not add to it.

**Shrapnel is told apart by its damage type.** It has no point of impact on one limb, so it picks an arm or a leg at random. The type is in the module's `never_severs` tag, so the module does not roll for it a second time. The blast of the grenade itself stays under the module's usual rules for explosions.

**Both sides have to agree.** A part comes off only when HeistCraft's two options and the module's own settings allow it. HeistCraft's options also bar the cuts the module makes by itself, such as an axe's, so `dismembermentEnabled` means no lost parts from anything on that world.

**The gore level has one home.** The module already saves it and has the `/gorelevel` command. HeistCraft's settings screen reads and writes that same value, with the module's own words, so two of our mods in one game never disagree about it.

**Which mobs can lose parts is a body rule each,** in the module's own data folder. Zombies, skeletons, piglins, villagers, illagers and witches are in it. The Auditor, the Warden, the Wither and the Ender Dragon are listed as never losing any, so that a data pack author can see it was a choice.

## Consequences

- The other Counting Order guards only bleed. GORE-3 names vanilla mobs, and their models have no severed look.
- With Nightborn installed as well, turning off `dismembermentEnabled` here stops its lost parts too.
- An addon's mob only bleeds until someone adds a body rule for it.
- A mob that dies to a limb shot keeps the limb.
- Each hit carries one small record on a bullet that is about to be removed. It is never saved or sent to a client.
