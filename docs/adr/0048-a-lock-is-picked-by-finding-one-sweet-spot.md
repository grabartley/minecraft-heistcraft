# ADR 0048: A lock is picked by finding one sweet spot

- **Status:** Accepted
- **Date:** 2026-10-31
- **Supersedes:** the rules of play in [ADR 0028](0028-a-lock-is-a-row-of-pins-that-bind-in-turn.md). The principles from [ADR 0026](0026-the-server-decides-picking-and-the-client-only-draws-it.md) and [ADR 0027](0027-the-lock-is-felt-rather-than-guessed.md) stand: the server alone decides, the lock is read by feel, and the risk is condition rather than a coin flip.

## Context

The pin game from ADR 0028 worked, but it was slow to learn and most of it was a search. Finding a pin meant trying each tension level on each pin, and a slow lift could never go wrong. Issue [#151](https://github.com/grabartley/minecraft-more-doors/issues/151) asked for a game that is easy to pick up, hard to master, and looks like vanilla Minecraft.

A faster pin game with a live tension gauge was prototyped first. It was rejected at design review for not looking vanilla, and the brief became a single pick feeling for one hidden sweet spot.

## Decision

**A lock hides one sweet spot. The player aims the pick around the lock and turns it to test the aim.**

- The pick sweeps the top half of the lock, from 0 to 180 degrees. The sweet spot is drawn when the attempt starts and stays on the server.
- Turning moves the lock six degrees a tick, up to a limit set by how far the pick was from the sweet spot. Inside the sweet spot the limit is 90 degrees, and reaching it opens the lock. A miss within the lock's reach stops short, further the closer the miss. Beyond the reach the lock barely moves.
- The angle is held from the moment the lock starts to turn until it springs back to rest. A pick moved mid turn counts for nothing.
- Holding a stuck lock builds strain. Full strain slips the pick, charges its metal's wear, and drops the lock back to rest. Letting go first saves the pick, but strain fades slowly, so repeated forcing still adds up.

The metal sets three numbers, and each is strictly harder than the metal before it.

| Metal | Degrees either side of the spot | Reach in degrees | Ticks to slip | Wear per slip |
|---|---|---|---|---|
| Gold | 14 | 40 | 30 | 1 |
| Copper | 9 | 30 | 24 | 1 |
| Iron | 3 | 18 | 16 | 2 |
| Diamond | 1 | 11 | 10 | 3 |

The client sends the pick's angle and whether it is turning. The server runs the lock once a tick and answers with the turn, the strain, whether the lock is stuck, and how the attempt finished.

**The client closes a finished screen.** The server ends the attempt the moment the lock opens or the pick snaps, and it tells the client which. The client holds the result on screen for just over a second, then closes. Closing then finds no attempt, so it is not treated as giving up.

**The screen is a vanilla panel.** It reuses the pick, snapped pick, wrench, metal frame, and strain bar sprites from `lockpicking.png`. The lock face and plug are a new greyscale sheet. The face is tinted per metal in the screen, so a metal needs a colour rather than a texture, and the plug stays steel on every lock.

## Consequences

Every attempt is now one read and one motion, and the only hidden thing is an angle. Diamond's three degree spot still takes care. The numbers were tuned with simulated players in the design prototype, which is not part of this repository. They still need checking against real players.

The drawbacks accepted:

- **The turn tells a modified client how close it is.** A client can sweep the lock and read the limit faster than a person. The sweet spot still never leaves the server, every probe costs real ticks, and that reading is what a careful player does anyway.
- **Metals differ in numbers, not rules.** The first prototype gave each metal its own pin types. One rule is simpler to read and is what the brief asked for.
- **A client can leave a finished screen open.** It harms nothing, since the attempt has ended and the handler holds no state the server reads.
- **Bystanders hear less.** A set pin and an overset pin are gone. Others now hear the lock stick, the pick slip, and the lock open.
- **Rotated sprites do not sit on the pixel grid.** The pick and plug turn smoothly, which a vanilla screen rarely does. It was judged worth it, since the turn is the whole game.
