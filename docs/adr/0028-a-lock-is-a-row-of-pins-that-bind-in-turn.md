# ADR 0028: A lock is a row of pins that bind in turn

- **Status:** Superseded in its rules of play by [ADR 0048](0048-a-lock-is-picked-by-finding-one-sweet-spot.md)
- **Date:** 2026-09-29
- **Supersedes:** the rules of play in [ADR 0027](0027-the-lock-is-felt-rather-than-guessed.md). Its principles stand: the lock is read by feel, the server alone decides, and the risk is condition rather than a coin flip.

## Context

ADR 0027 made the minigame readable, and a playtest confirmed it teaches itself. The same playtest found it was a search followed by holding still. Once the wrench swung, a pin was solved by not moving, every pin played the same way, and a pick wore down silently while the player swept for the next spot. Issue [#104](https://github.com/grabartley/minecraft-more-doors/issues/104) asked for real decisions, real risk, and a skill a player visibly gets better at, with every rule still on the server.

## Decision

**The lock is modelled as a pin tumbler lock, and the player works it the way a real one is worked.**

- **Pins bind in a hidden order.** The pins sit visibly in a row and the pick moves between them. Only one pin binds at a time, the next in an order the lock keeps to itself. Every other pin is springy: it lifts freely and sets nothing. Finding the binding pin is the first decision on every pin.
- **Tension is a level, and each pin has its own sweet spot.** The wrench gives zero to seven levels of tension. A binding pin only binds inside its own band. Too little and it feels springy like the rest. Too much and it seizes: it will not lift at all. Each pin draws its own band, so on iron and diamond, with bands two levels wide, the tension that set one pin is almost never right for the whole lock.
- **A pin is lifted to its shear line, not held there.** Dragging up, or W and S, lifts the pin under the pick. Reaching the shear line sets it with a click. Going past the line by more than the lock's window oversets it. Only a rise of a pin that was already binding under the pick is judged, so a lift the player could not see, left over from a seized or springy pin, never sets or oversets one when the tension changes. An overset pin jams until the tension is dropped to zero, which drops every pin already set. Careful beats fast, and the penalty for rushing is the lock's whole progress, not the pick.
- **Closeness is felt through the pin.** A binding pin shivers as it nears its shear line and its scrape rises in pitch. A springy pin always scrapes at the same pitch. That is how a player learns where to slow down.
- **Strain is visible and can be escaped.** Forcing a seized or overset pin builds strain. The pick bends, the strain bar fills, and a creak rises. Easing off lets strain go twice as fast as it built. Only a full second of forcing slips the pick and costs the wear its metal charges. Probing springy and binding pins is free.

The metal sets three numbers together: how many pins, how wide each pin's tension band is, and how wide the set window is. Gold is 3 pins, a band of 3, and a window of 4. Diamond is 6 pins, a band of 2, and a window of 1. The keyboard lifts one step at a time, so a careful key press can never skip a window.

The client sends the pin under the pick, the tension level, and the lift. The server holds the puzzle, evaluates every control the moment it arrives, and answers each tick with the feel of the pin under the pick, how high the lock let it rise, how close it is, the strain, and which pins are set.

## Consequences

Every pin is now three reads and one motion: find the pin that binds, find the tension it wants, and lift it without overshooting. A player gets faster at all three, which is the skill #104 asked for, and the lock still never tells anybody the answer.

The drawbacks accepted:

- **Lift is judged per packet, so a fast flick can skip the window.** That is the design, since the skill is a steady hand near the line, but a client that sends fewer packets overshoots more. The screen sends every change, and a lagging connection delays feedback but never the verdict: each control is judged in the order it arrives, so latency never turns a careful lift into an overset.
- **A modified client can creep the lift one step at a time and never overset.** That is what a careful player does anyway, just slower. The binding order and every tension band still have to be found by probing, and the set points never leave the server.
- **The feel reveals more than three bands did.** Binding, seized, springy, and closeness are all exact readings of one pin. That is the point: the old bands hid the lock behind noise and the result was a sweep. The lock as a whole, which pin binds next and what it wants, stays hidden.
- **Dropping the tension is an all or nothing reset.** A real lock can sometimes be eased without losing every pin. Modelling partial drops would add a rule the screen cannot show clearly, and the reset is what makes an overset matter.
- **Soft metals often share a tension.** Gold and copper bands are three levels wide, so about half of gold locks and a third of copper locks have one level that binds every pin. That keeps the easy tiers easy while a player learns the lock. The band width is the tier's tension difficulty, and it is what makes iron and diamond ask for a new tension on almost every pin.
- **Set, overset, and dropped pins are heard by everyone nearby.** The lock already scraped publicly as it was worked, and a bystander hearing a pin set learns nothing the server would act on. Only the closeness scrape and the strain creak are played to the picker alone, on their screen.
- **No new art or audio.** The existing sprites and pick sound carry the new feedback: pins rise and shiver, the pick bends, the pick sound is pitched by closeness and strain. Dedicated click, scrape, and creak sounds belong to [#43](https://github.com/grabartley/minecraft-more-doors/issues/43).
