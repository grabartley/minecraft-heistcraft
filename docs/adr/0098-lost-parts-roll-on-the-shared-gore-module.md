# ADR 0098: Lost parts roll by HeistCraft's own chances on the shared gore module

- **Status:** Accepted
- **Date:** 2026-12-22

## Context

[Issue #296](https://github.com/grabartley/minecraft-heistcraft/issues/296) asks for GORE-1 to GORE-6 from the PRD. The shared `gore` module already keeps each body, works out where a hit landed, rolls and takes parts off, bleeds, draws blood and holds the client's gore level. What it does not have is HeistCraft's chances: they depend on the gun, the round, the distance and how many pellets landed. The module bars every bullet from cutting, so that a mod with guns can decide this for itself.

## Decision

**HeistCraft gives the chance, and the module does the rest.** `GunWound` works out the chances for one hit as plain numbers, with no world. Once the damage has been dealt, `Dismemberment` reads the hit back with `GunShooting.hit`, asks `Blows.aimed` for the part and hands both to `Blows.cut`. The module checks that the victim may lose the part, rolls, and takes it off. No more than one part comes off a body in 10 seconds, however it is hurt, because that is the module's rule for every cut.

**A limb comes off a survivor and a head comes off a kill.** The limb roll runs after damage and the head roll runs at death, which is how the module treats every other cut. Only a marksman rifle can take a head with a bullet, and only on the killing shot. A shot that hits the body takes nothing, because the body is not a part.

**A hollow point is 40% from any gun,** including one from another mod, because GORE-1 says so. It replaces the gun's own chance and does not add to it. The rule lives in `GunWound`, so a hollow point's round data leaves the guns module's `limb_chance` at 1. A data pack that changes `limb_chance` still multiplies the result.

**A rubber shell counts as a shotgun shell.** GORE-1 names the shotgun and not its rounds, so a rubber shell at 5 blocks or closer takes a limb as often as any other shell.

**Shrapnel is told apart by its damage type.** It counts as an explosion, so the module picks an arm or a leg at random. The type is in the module's `never_severs` tag, so the module does not roll for it a second time. The blast of the grenade itself stays under the module's usual rules for explosions.

**Both sides have to agree.** A part comes off only when HeistCraft's two options and the module's own settings allow it. HeistCraft's options are a `MAY_LOSE_PART` listener, which the module asks before every hit that could take a part. That covers the cuts it makes by itself, such as an axe's, so with `dismembermentEnabled` off no hit takes a part from anyone. It does not cover the operator command `/gore body cut`, or a mod that calls `Bodies.sever` and so skips every rule on purpose.

**The gore level has one home.** The module already saves it and has the `/gorelevel` command. HeistCraft's settings screen reads and writes that same value, with the module's own words, so two of our mods in one game never disagree about it.

**Which mobs can lose parts is a body rule each,** in the module's own data folder. Zombies, skeletons, piglins, villagers, illagers and witches are in it. The Auditor, the Warden, the Wither and the Ender Dragon are listed as never losing any, so that a data pack author can see it was a choice.

## Consequences

- The other Counting Order guards only bleed. GORE-3 names vanilla mobs, and their models have no severed look.
- Any other mod whose hits take parts through the module's rules is held to HeistCraft's two options as well.
- Nightborn still has its own gore, so with both mods installed each runs its own. Its move to the module is [Nightborn issue #624](https://github.com/grabartley/minecraft-nightborn/issues/624).
- An enderman only bleeds. Its long thin body does not match the module's humanoid zones, so a shot at its leg would be read as another part.
- An addon's mob only bleeds until someone adds a body rule for it.
- A mob that dies to a limb shot keeps the limb.
