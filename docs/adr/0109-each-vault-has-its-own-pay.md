# ADR 0109: Each vault has its own pay

- **Status:** Accepted
- **Date:** 2026-12-23
- **Amends:** [ADR 0080](0080-a-held-key-turns-the-lock-and-a-vault-locks-its-own-boxes.md) and [ADR 0108](0108-the-heist-clock-judges-the-run.md)
- **Superseded in part by [ADR 0110](0110-a-getaway-makes-one-result.md):** the extra roll is given for a clean run with all the loot.

## Context

[Issue #410](https://github.com/grabartley/minecraft-heistcraft/issues/410) gives each vault the pay the PRD lists under HEIST-76. Before this, every vault shared one getaway table, the bonus was part of each metal's box table, and a Deep Reserve box rolled as often as a Bank box. The bonus box had a lock one metal harder than its vault, and a death cancelled the payout.

## Decision

**Bonus and getaway tables are named after the vault, as prize tables are.** A data pack that adds a vault adds its own tables under the same names, in its own namespace. The eight extra rolls are the same everywhere, so all six getaway tables point at one shared table.

**The run remembers who had the bonus.** The bonus box and a locker opened at alarm make the same call, and it pays only if the run has not paid that player yet. It is marked when the box first rolls, because the box then keeps those items for them. With `perPlayerLoot` off there is one shared roll, so the bonus is paid once for the vault.

**Lockers follow the crew share like any other box.** The PRD scales lockers and the bonus pool by crew size, so both use the player's share. A crewmate has to spend a minute inside before a locker opens, as with a deposit box. Without that wait, a crew that raised the alarm at once would count as one player each and all be paid in full.

**A vault can set how many times its boxes roll.** The Deep Reserve and the Bank's lowest level share the diamond table. The Deep Reserve needs 8 to 11 rolls and the Bank 4 to 7. A second diamond table would be a copy to keep in step, so the vault type has an optional `box_rolls`, and the box tables read it.

**The extra roll for a clean run is an argument.** A run with all the loot earns one more roll. The code that judges that belongs to the results screen, so the getaway roll takes the number of extra rolls and is given none for now. The old luck bonus for a quiet run is gone.

**A death keeps the payout owed.** The visit already ends at the moment of death, and a visit that ends in death pays nothing. So nothing needs to cancel the payout: the next visit the player leaves alive pays it, and a re-arm clears it.

**The payout is seeded by the vault, the run and the player.** Boxes already work this way. It also lets the pay test use fixed seeds.

**Two box tables changed to reach the PRD's averages.** The netherite table held emerald blocks, which lost the stolen mark. They are now 6 to 12 loose emeralds at the same weight. A gold ingot roll in the gold table gives 3 to 5, not 2 to 5, which brings the Waystation from 5% under its listed value to 1%.

**Guards drop stolen emeralds.** They come from the same vault, so the drop tables mark them as the boxes do.

## Consequences

- A data pack that replaced `gameplay/vault_getaway` or the bonus part of a box table must move its changes to the new tables.
- A vault from a data pack with no bonus or getaway table pays nothing there.
- Boxes in vaults scanned before this keep the lock they had until the vault re-arms.
- Emeralds from guards no longer buy from ordinary villagers while the stolen money rule is on. They go to a Fence.
- A change to any box, prize or getaway table can fail the pay test. The table and the PRD then have to be changed together.
