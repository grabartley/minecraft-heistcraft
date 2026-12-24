# ADR 0113: A pocket is settled by the run

- **Status:** Accepted
- **Date:** 2026-12-24

## Context

[Issue #305](https://github.com/grabartley/minecraft-heistcraft/issues/305) lets a player take one thing from a guard who has not noticed them. The staff key it can turn up opens staff doors, which are not built yet, and the wax tablet it must respect belongs to a later issue. Two guard habits also stood in the way: a Clerk hid from any player near him, seen or not, and a Turnkey or Bellringer turned his head to any player within 8 blocks.

## Decision

**What a guard carries comes from a seed, not from a saved roll.** The seed is the vault, the run, the guard and the thief. Nothing has to be stored when guards spawn, and a second try gives the same answer. Only what was taken is saved with the run: who robbed whom, and whose key is gone.

**There is one key in the pocket.** The first thief gets it, and a crewmate who robs the same Turnkey rolls the table instead.

**The staff key is an ordinary key with a worked out lock id.** The id is made from the dimension, the vault and the run. A staff door only has to carry the same id for every lock rule to work, and the key stops fitting when the run number changes. Nothing has to find and destroy old keys.

**Noticed means the victim's own awareness.** Another guard who sees the hand is a witness to a crime, and does not stop it. Only the victim noticing does.

**Facing matters only at the start.** A guard who turns while the hand is in his pocket sees the thief if there is something to see, and his awareness ends it. A second check on his heading would end holds that he had not noticed.

**A guard only looks at or hides from a player he has seen or noticed.** Without this a thief who came from behind was given away by habits that never asked whether the guard knew they were there.

**The client asks and the server decides.** The client says who it is holding on to and draws the ring. The server checks reach, sneaking and awareness on every tick, and hands over the goods.

## Consequences

- A staff key has no door to open until staff doors are built. Its page in game says so.
- A wax tablet in the other hand stops the theft and leaves the pocket full. The issue that adds impressions has one place to hook into.
- Players can get closer to Clerks, Turnkeys and Bellringers than before, whether or not they mean to rob them.
- A fibre wire, manacles, a sticky bomb or a throwing knife in either hand turns pickpocketing off, because each is used on a guard with the same button from the same place. They are listed in the `used_on_guards` item tag.
- A staff key cannot be copied at a crafting table or by the Locksmith. One pocket gives one key, and a second one needs an impression.
- A press of use that began on something else never turns into a theft. The player has to press again.
- Sneaking and using a guard who is out picks him up, so robbing him is done standing.
