# ADR 0106: Heavy loot is a rule of the vault, not of the item

- **Status:** Accepted
- **Date:** 2026-12-23

## Context

SHARE-5 says heavy loot can be carried only in a loot bag, and names gold blocks and top prizes as heavy. Those are ordinary Minecraft items. Players build with gold blocks and carry stacks of them at home.

Nightborn's coin pouch already stores items the way a bundle does.

## Decision

**The rule holds only inside an active vault.** It is checked where loot changes hands: taking from a box, picking up a dropped item, and emptying a bag. Checking the inventory every tick would have thrown a player's own gold blocks on the floor as they walked in. Outside a vault, and in one a player has retired, items behave as they always do. Creative players are not held to it.

**Weights are a synced data pack registry.** A data pack or another mod can list its own items. An item nobody lists weighs 64 divided by its stack size, from 1 to 8, so it is never heavy by accident.

**The store itself is shared code.** `ItemStore` in the shared `menus` module holds items in the vanilla bundle component and asks each mod how much fits. Nightborn's pouch has the same behaviour, so there is one copy.

**A thrown bag is a prop, like a throwing knife.** It extends `RecoverablePropEntity`, so it saves, lands and is picked up by the same code. It passes through mobs, and any player but the thrower can take it out of the air. The harpoon knows only the `Reelable` interface, so gadgets do not depend on vaults.

## Consequences

- A player can carry their own gold blocks into a vault and out again. If they drop one inside, it takes a bag to pick it back up.
- The slowdown reads every bag in the inventory four times a second.
- The bag is a bundle to other mods that read the vanilla component. The weight limit is this mod's, so a mod that writes the component directly can overfill it.
