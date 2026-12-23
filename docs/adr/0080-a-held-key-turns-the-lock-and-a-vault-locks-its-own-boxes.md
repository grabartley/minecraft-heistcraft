# ADR 0080: A held key turns the lock, and a vault locks its own boxes

- **Status:** Accepted
- **Date:** 2026-11-03
- **Amends:** [ADR 0005](0005-unlocking-and-opening-are-separate.md), [ADR 0034](0034-a-sliding-door-is-drawn-by-one-block-entity-and-felt-in-quarters.md) and [ADR 0079](0079-a-crime-needs-a-witness-and-a-full-bar-breaks-the-pick.md)
- **Superseded in part by [ADR 0109](0109-each-vault-has-its-own-pay.md):** each vault has its own getaway table, and dying inside no longer loses the getaway.

## Context

A lockpick already worked on a plain use, but a key still needed sneaking. Players had two gestures to learn, and the messages still said to sneak. Deposit boxes opened on a use, so the top prize asked nothing of a player who reached it. A worn pick's bar started empty and was shorter, which players read as a fresh pick filling fast. A sliding panel relied on the wall to hide the part that had slid into it, and a pane or fence beside the door showed it.

## Decision

The tool in hand decides the lock action. A key, or a keyring holding the matching key, locks and unlocks on a plain use. A lockpick picks. Sneaking plays no part. A key carried but not held still counts for checks that turn nothing, such as a keyhole switch, so a player can open their own unlocked door with an empty hand.

A deposit box is a pick target, as a keyhole switch is. Its lock tier lives in the block state, so the blockstate can draw a padlock in that metal with no renderer. The tier is rolled once, when the vault's fixtures are first scanned, from the box kind and the vault's metals. The lock id is derived from the box position, so it needs no saved data.

A worn pick shows its spent share on the bar from the first frame. Only the shown value changes. The snap point and the wear charged are the same as before.

A sliding panel is cut at the edge of its doorway, as a parting door already was, so it never relies on the wall to hide it.

Taking the top prize marks the player as owed a getaway. Leaving the structure alive pays it once, from its own loot table, and clears the mark.

## Consequences

Boxes in vaults scanned before this change have no locks. The owed getaway is saved in the field that used to record top prizes, so a player who took a top prize before this change is paid a getaway the next time they leave that vault alive. Dying inside a vault loses the getaway. Holding a key at a door now turns its lock instead of opening the door, so a player who wants to walk through switches to another item first.
