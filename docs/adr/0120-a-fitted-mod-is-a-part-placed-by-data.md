# ADR 0120: A fitted mod is a part placed by data

- **Status:** Accepted
- **Date:** 2026-12-24

## Context

[Issue #292](https://github.com/grabartley/minecraft-heistcraft/issues/292) adds 25 weapon mods, and the worn suppressor that a spent one turns into. Each one fits some guns and not others, changes the gun's stats, and shows on the gun in first and third person. A model for every gun with every mix of mods would run to thousands. [ADR 0094](0094-wielded-items-are-3d-models-of-vanilla-textures-and-arms-tiles.md) expected fitted parts to need a rig and a renderer in code.

Three of the mods also reach into the awareness rules. A laser gives its holder away, a flashlight blinds, and a folding stock hides the gun.

## Decision

**A fitted mod is a small model placed by data.** The shared `guns` module draws it. `gun_models/<gun>.json` says where each slot sits on a gun, and `gun_mod_models/<mod>.json` says which model the mod adds there. Guns stay plain item models, so this needs no rig and no renderer here. Another mod's gun gets the same drawing from the same two files.

**The part a mod replaces is a part too.** A gun's own barrel, magazine and stock, and the marksman rifle's own scope, are split from its body and named as the standard part of their slot. Fitting a mod there takes the standard part away, so a drum magazine never sits inside the magazine it replaces.

**A finish swaps the gun's textures.** A finish names the texture to draw in place of each metal. One finish covers all 15 guns, and the Gilding Kit works the same way. Each gun has one model, and gilding and finishes both draw on it.

**Stats and fits are data, and only the awareness rules are code.** The Java side registers the items and listens to the module's events.

**A laser uses HeistCraft's own sight rules.** The module offers a list of mobs near the beam. HeistCraft checks the guard's own view of the beam instead, so a guard facing away, blinded or asleep does not notice it, as with a player.

**Which mods conceal a gun is an item tag, `heistcraft:conceals_gun`.** Once the gun is fired or aimed it stays in the open until it is put away. This is kept per gun held and never saved, so putting it away for a moment is enough to hide it again.

**A gun with no muzzle flash is not placed from afar.** A Counting Order member more than 16 blocks away, which is as far as any of them can see, does nothing about the shot. The vault still hears it and still heats up, but its guards are not sent anywhere. The rule reads the gun's `flash` stat rather than the mod, so any gun with no flash gets it. A suppressed gun never reaches this rule, since nothing reacts to its sound at all.

**A worn suppressor is an item of its own.** It still fits, so a gun does not lose its suppressor in the middle of a fight, but it changes nothing.

## Consequences

- A new mod is an item, a stats file, a model and a drawing file. A new gun also needs its slots placed.
- A part placed badly is a wrong number in a data file, and no test can see that it looks wrong. Tests check that every slot of every gun has a place and that the muzzle point sits on the end of the barrel. The look has to be judged in the game.
- Every gun but the pocket pistol has an optic slot, so a new gun needs a place for a red dot in its `gun_models` file.
- Gold wins over a finish on every part. The Gilding Kit's file names each texture that any finish swaps, even one it leaves as it is, and a test holds it to that. A finish fitted to a gilded gun shows again once the Gilding Kit comes off.
- The Fence does not sell mods yet, so the ones he will sell can only be had with commands until [#316](https://github.com/grabartley/minecraft-heistcraft/issues/316).
- A resource pack changes how gilding looks through `gun_mod_models/gilding_kit.json`.
