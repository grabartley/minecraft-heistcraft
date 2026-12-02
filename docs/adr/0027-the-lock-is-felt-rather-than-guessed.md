# ADR 0027: The lock is felt rather than guessed

- **Status:** Superseded in its rules of play by [ADR 0028](0028-a-lock-is-a-row-of-pins-that-bind-in-turn.md)
- **Date:** 2026-09-26
- **Amends:** [ADR 0024](0024-abandoning-an-attempt-is-the-failure-that-breaks-a-pick.md) on how a pick is lost, and [ADR 0026](0026-the-server-decides-picking-and-the-client-only-draws-it.md) on what the client sends

## Context

The first cut of the minigame from issue [#54](https://github.com/grabartley/minecraft-heistcraft/issues/54) hid a set point behind every pin and asked the player to click positions until one landed inside the tolerance. It was server-authoritative, it was solvable, and a playtest of it reported the only thing that matters: "I have no idea what I am doing, I was spam clicking until it opened."

That is what a hidden number with no feedback always plays like. The player has no reading to act on, so there is no decision to make between clicks, and the optimal strategy is to sweep the track. Risk did not help either: the flat break chance fired on a roll the player never saw coming, and in creative it never fired at all, so nothing about the screen taught anyone how the lock worked.

Real lockpicking games solve this with feel. The lock answers continuously while the player applies tension, and the skill is reading that answer.

## Decision

**The lock reports how it feels, and the player commits by holding rather than by clicking.**

The screen sends two things: where the pick sits, and whether tension is held. Each tick the server reads the distance between the pick and the pin it is on, and answers with one of three coarse bands: cold, warm, binding. The client draws that as the tension wrench barely turning, turning noticeably, or swung hard over, and it draws the pin rising as the hold builds.

Holding steady on a binding pin for half a second sets it. Sliding the pick or releasing tension starts the hold again. Three quarters of a second of tension anywhere but the pin, whether the pick is still or sliding, is a slip that strains the pick. Only letting go clears the strain, so a search made under tension is never free, and easing off is how a player saves a pick at the cost of losing the feel while it is slack.

**The risk is condition, not a coin flip.** A lockpick is a damageable tool with twenty four points. A slip costs one to three depending on the metal, abandoning an attempt costs four whether it was timed or played on the screen, and at zero the pick snaps. The bar is on the item and on the screen, so the player watches the cost accumulate and decides whether to keep going. `pickBreakChance` is gone, and with it the invisible roll.

## Consequences

The screen now teaches itself. A player who slides the pick with tension held can find a pin in a few seconds without ever being told the answer, and the reason a pick was lost is visible in the bar before it happens rather than announced afterwards.

The drawbacks accepted:

- **Three bands are three bands of information a cheat client also gets.** A modified client can binary search a pin in a handful of probes rather than sweeping the track. The alternative, a silent lock, is the one that just failed a playtest; the set points still never leave the server, so the worst case is a faster search that still costs condition.
- **A tick of latency is a tick of feel.** The band arrives one round trip after the pick moves, so a player on a poor connection reads the lock slightly behind where their pick is. Predicting it client side would mean shipping the set points, which is the one thing that cannot happen.
- **Picks no longer stack.** Durability makes the lockpick a tool, so a burglar carrying spares now carries slots rather than a stack, and the recipe drops from two picks to one.
- **Creative still wears nothing.** Vanilla does not damage a creative player's tools and this does not fight that, so the risk half of the design is invisible in creative. Anyone evaluating the feel of the minigame has to do it in survival.
- **Two numbers now decide difficulty rather than one.** Tolerance sets how wide the binding band is and wear sets what a slip costs, so a tier that reads as fair on one axis can be brutal on the other. They are tuned together per metal and both live in `PuzzleDifficulty` and `PickWear`.
- **It is readable, not yet fun.** A live playtest confirmed the loop works and teaches itself, and also that it is a search followed by holding still, with no decision in between. Making it a skill worth playing is tracked in [#104](https://github.com/grabartley/minecraft-heistcraft/issues/104) and will amend this record.
