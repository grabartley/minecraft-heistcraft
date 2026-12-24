# ADR 0119: A village holds its own grudge

- **Status:** Accepted
- **Date:** 2026-12-24

## Context

[Issue #432](https://github.com/grabartley/minecraft-heistcraft/issues/432) makes the loot in a village's chests belong to the village. A player who is caught taking it pays for it, and one who is not pays nothing. Vanilla keeps a player's reputation in each villager's own gossip. It spreads by chance, fades on its own schedule, and is lost when the villager dies, so it cannot hold a number the design promises to the player.

## Decision

**The grudge is saved for the village, not in its villagers.** Each world saves one record per village, keyed by the chunk its structure started in, with a number for each player. `VillagerEntity.getReputation` returns the vanilla answer less the grudge of whichever village the villager stands in. Prices and golems already read that method, so they need no rules of their own. Vanilla gossip is never written.

**A village is its structure's pieces and 32 blocks around them.** The bounds are worked out from the pieces themselves and saved in the record, so the fade and the reputation never look up a structure or load a chunk.

**A chest is marked when its loot is rolled.** Until then a loot table still waiting inside a village's bounds is enough to know whose it is, which covers villages that existed before the mod. When the loot is rolled, the chest gets an attachment with its own position. A chest another mod picks up and puts down elsewhere no longer matches, and is nobody's. A player's own chest never has a loot table, so it is never marked.

**Theft is judged by what left the chest.** Every click on a screen compares what the village's chests held before and after. Listing the ways to take an item, such as shift, drag, drop, hotbar swap and offhand swap, would miss the ones other mods add. Breaking is judged the same way: the chest was there before the player acted and is gone after.

**Villagers watch through the scan guards use.** A theft is a crime that only the village group minds. The scan looks for villagers and golems near a player only while that player is stealing or is already noticed, so honest players in a village cost nothing. Wanted levels and vault heat leave out any crime the Order does not mind.

**One theft is remembered for a minute after the last item.** It is blamed once however many witnesses there are. A mask is judged at the moment of being caught, so a thief who takes it off in front of a witness is then recognised.

**Time comes from the world's clock.** The fade uses whichever moved further since the last look, the world's age or the time of day, so sleeping counts. Wanted levels already worked this way, and both now share `WorldStopwatch`.

**A masked chase is not saved.** It lasts a minute, and a restart ends it.

## Consequences

- A grudge survives the death of every villager who saw the theft, and new villagers hold it too.
- A villager led more than 32 blocks from the village forgets the grudge, and one brought in from elsewhere takes it up.
- Turning `villageChestsOwned` off stops new thefts. Grudges already held go on fading.
- Something taken by a hopper, or by a machine from another mod, is not theft. A chest a hopper empties and refills before a player next touches it still counts as the village's.
- Every slot click on a village's chest counts its contents twice. A click on any other screen costs only the check that no village chest is behind it.
- Villages from other mods count only if their structure is in the `minecraft:village` tag.
