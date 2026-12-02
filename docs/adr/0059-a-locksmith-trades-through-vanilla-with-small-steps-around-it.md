# ADR 0059: A locksmith trades through vanilla, with small steps around it

- **Status:** Accepted
- **Date:** 2026-10-31

## Context

[Issue #162](https://github.com/grabartley/minecraft-heistcraft/issues/162) adds a villager who sells locks and copies keys. Five things in vanilla do not fit that, checked against the 1.21.1 source:

- A villager takes two random offers from a level's pool. PRD 5.18 lists every offer a level has.
- `TradeOffer` has a fixed result, and each buy slot takes one exact item. A key can be any of five metals.
- `TradeOutputSlot` does call `onCraftByPlayer` on the stack, on the click path. A shift click calls it on a copy, after the real stack has moved, so a lock would go in with no id and the key would match nothing.
- A shift click repeats while the result is the same item.
- `GoToWorkTask` gives the job through `heldWorkstation`, the same predicate a locksmith needs to keep its bench. It cannot be gated without taking benches from locksmiths who already have one.

## Decision

**Offers come from `TradeOfferHelper`, and a locksmith offers the whole pool.** `LocksmithVillagerMixin` raises the count passed to `fillRecipesFromPool` for this profession only. Other mods can still add to the pool. Row order within a level stays random.

**Key cutting is one row, and it is not in the pool.** `KeyCuttingOffers.settle` adds, removes, or reprices it each time a trade opens, so `keyCopyEnabled` and `keyCopyEmeralds` apply to existing villagers without a migration. The row keeps its uses when repriced. `KeyCuttingPlan` is the decision, on plain values.

**A cutting offer is one that sells an uncut key for a key.** Nothing else in the game has that shape, so it needs no new component, and the shape survives saving and the network as ordinary offer data. `KeyCutting` holds the rules, and the mixins only call it. `TradeOffer` accepts any cut key, charges only the emeralds, and leaves the key in its slot. `MerchantInventory` replaces the result with a copy of that key, in its metal, with its id. The row shows an iron key because an offer must show one item.

**Picking the row fetches a key.** Vanilla's autofill only finds iron keys for that row, so `switchTo` also fetches the first cut key of any metal.

**A shift click buys one.** The lock is minted before `quickMove` copies the stack, and the key is handed over only after the move succeeds, using the id on the returned copy. `LockItem.onCraftByPlayer` then sees an id and gives no second key. A shift click on a lock or a cut key stops after one, unlike vanilla, so one click is always one key. A full inventory refuses the lock, as a crafting table does.

**The job is gated at the search, not at the grant.** `LocksmithProfessionMixin` wraps what an unemployed villager seeks. With `locksmithEnabled` off a bench is no longer a site to walk to. `heldWorkstation` never changes, so a locksmith with a bench keeps it and keeps restocking.

**`VillagerProfession` is built with its constructor.** Fabric marks `VillagerProfessionBuilder` deprecated.

**The master's kit is settled when a trade opens.** The first version of this record left the master empty until the heist kit existed. The kit is now added by `HeistKitOffers` when a trade opens, as key copying is, because vaults are a per-world setting and a villager's level-up trades are fixed once rolled. Master Craftsman asks for any trade with a level five locksmith, read from `VillagerData` on the vanilla `villager_trade` trigger, so that sale earns it and the advancement will not change when the kit ships. The level has to be reached first: the trade that levels a villager up does not count.

## Consequences

Five mixins are added. Each is a line or two, and the rules are in `locksmith`.

Accepted drawback: a locksmith's offers are rewritten when a trade opens, so a command that reads them from a closed villager can see an old row or none. Nothing in the mod does.

Accepted drawback: the row shows an iron key whichever key the player brings, and a player with an empty inventory cannot tell it takes other metals. The bench's recipe viewer page says so.

Accepted drawback: the shift click rule is not vanilla's. A player buying ten locks clicks ten times. Each lock has its own id and key, so this seemed the honest reading of one click.

Accepted drawback: `isCuttingOffer` would match another mod's villager selling an uncut key of ours for a key. No such villager is known.
