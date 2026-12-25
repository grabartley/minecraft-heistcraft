# ADR 0112: Uniques belong to the vault, and the prize to the player

- **Status:** Accepted
- **Date:** 2026-12-24
- **Amends:** [ADR 0080](0080-a-held-key-turns-the-lock-and-a-vault-locks-its-own-boxes.md) and [ADR 0109](0109-each-vault-has-its-own-pay.md)

## Context

[Issue #415](https://github.com/grabartley/minecraft-heistcraft/issues/415) puts a chance of a unique in every prize chest, and adds the first five new ones. Before this, the Black Treasury's prize table held its three uniques, and one prize was rolled for the whole vault and run, so a crew all got the same one.

## Decision

**Uniques are in the vault type, not in the prize table.** A loot table cannot read a chance that grows for one player, and a missing item in it breaks the whole table. The vault type lists each unique with its rarity, and may name the setting that rules it out. The rarity sets the weight, so the 60, 30 and 10 split is written once.

**The prize is rolled and saved apart from the box's share.** It has to exist before the chest is opened, so that the chest can show what is waiting. The share still rolls on opening, because it depends on the crew and on the minute a crewmate must spend inside. Rolling the prize early gives nobody anything they have not earned.

**The seed is the run, the chest and the player.** The ordinary prize and the unique use different salts, so one never predicts the other.

**The extra chance changes when the prize is taken, not when it is rolled.** A player who walks past an open chest and leaves has not had a prize.

**The Gilding Kit has a slot of its own.** Every gun lists a `gilding` slot that only the kit fits. The bench and the drop already work on any slot a gun lists, so this needs no new code there, and it uses none of the slots real mods use. The gold is drawn as a finish, see [ADR 0120](0120-a-fitted-mod-is-a-part-placed-by-data.md).

**Worn uniques are not in the vanilla armour tags.** Those tags allow trims, which their models would not draw. They are not in the enchanting tags either, and a cauldron does not wash the dye off them. The Heist Mask works the same way.

## Consequences

- With `perPlayerLoot` off the vault has one prize. The first player to come near rolls it with their own extra chance, and the first player to take from it has theirs changed. The chest remembers whose prize has been counted, so one prize never counts twice.
- A data pack that put uniques in a prize table must move them to the vault type. A unique left in a prize table would be handed out on top of the new roll.
- The loot condition `heistcraft:skeleton_key_enabled` is gone, because the vault type names the setting now. A data pack with its own copy of the old Black Treasury table must drop that condition.
- A new gun needs the `gilding` slot, or the kit will not fit it.
- A prize chest that was opened before this keeps the items it already rolled. One that was not opened rolls the new way.
