# ADR 0026: The server decides picking, and the client only draws it

- **Status:** Accepted
- **Date:** 2026-09-19
- **Amended by [ADR 0027](0027-the-lock-is-felt-rather-than-guessed.md):** the client no longer submits a pin and a clicked position, and there is no submission cooldown. It streams where the pick sits and whether tension is held, and the server answers each tick with a coarse feel. The server still owns the puzzle and is still the only thing that sets a pin.
- **Amended by [ADR 0028](0028-a-lock-is-a-row-of-pins-that-bind-in-turn.md):** the client streams the pin under the pick, a tension level, and a lift, and the server judges each one as it arrives.
- **Amended by [ADR 0048](0048-a-lock-is-picked-by-finding-one-sweet-spot.md):** the client streams the pick's angle and whether it is turning, the server runs the lock each tick, and the client closes a finished screen.
- **Refined by [ADR 0029](0029-the-client-withholds-its-prediction-at-a-locked-door.md):** the client runs the server's own use decision, only to decide whether vanilla may predict the door opening.

## Context

Two pieces of lockpicking land together, and both are the kind of feature that is trivial to build wrong.

The first is the interactive minigame from issue [#54](https://github.com/grabartley/minecraft-more-doors/issues/54). A pin-and-tension puzzle is a screen, and a screen is client code. The obvious shape is for the client to generate a puzzle, let the player solve it, and tell the server it succeeded. On any server worth locking a door on, that is a packet a modified client sends without opening the screen at all.

The second is the picking animation from issue [#53](https://github.com/grabartley/minecraft-more-doors/issues/53). The point of the animation is that burglary is visible: someone working a door across a courtyard can be caught doing it. If each client decides whether to play its own picking pose, a modified client picks invisibly and the feature protects nobody.

Both have the same shape. The interesting state belongs to whoever is trusted, and the client is not trusted.

## Decision

**The server owns both the puzzle and the roster of who is picking. The client renders them and sends nothing but input.**

For the puzzle: when an attempt starts, the server generates the set points and tolerance for the lock's metal and keeps them in `PuzzleAttempts`, keyed by player. The screen is opened with only what it needs to draw itself, the metal and the pin count, never the tolerance and never the set points. The client sends one message, the pin it believes it is on and the position it clicked. The server judges that against its own puzzle and its own count of pins already set, so a submission naming the last pin first is a bind rather than a win, and a success exists only when the server itself has set every pin. Submissions carry a short cooldown, so the puzzle cannot be swept by flooding positions.

For the animation: the server keeps the set of players currently picking, by either route, and broadcasts it to every player whenever it changes. A client renders the pose for every player named in that set. The only thing a modified client can suppress is the pose on its own screen, which tells its user nothing they did not already know.

## Consequences

A client that never solved a lock cannot open it, and a client that picks a lock cannot hide that it is doing so. Both guarantees hold against a client the server has no control over, which is the only threat model that matters here.

The drawbacks accepted:

- **Every submission is a round trip.** The screen cannot show a pin setting until the server says it set, so a player on a poor connection feels the lag in the puzzle rather than only in the door. Optimistically drawing the set and rolling it back would hide that, and would also be the first step back toward the client deciding.
- **The minigame costs a packet channel per direction and a screen handler.** Timed picking needed neither. That is the price of an interactive surface, and the timed path stays available through `minigameEnabled` for servers that would rather not pay it.
- **The picking roster is broadcast to everyone on the server, not to players in range.** It is a list of the handful of players currently working a lock, so the traffic is negligible, but it does tell a client that somebody somewhere is picking. Culling it by distance means recomputing per player per change for a set that is almost always empty.
- **The pose is applied to the vanilla player model rather than composed with vanilla's own animation.** A player who picks while swimming or riding gets the picking pose regardless, because the angles are written last. In practice picking requires standing at a door, and [ADR 0025](0025-the-picking-pose-is-keyframe-data-on-the-vanilla-model.md) already accepts this as the price of not owning a second player model.
- **The broken-pick art on the sheet is drawn by nothing.** A snapped pick closes the screen in the same tick, so the state the sheet ships art for is never on screen long enough to see. Showing it means holding the screen open on a failure, which is worse than leaving the art unused until there is a reason for it.
- **The cooldown is a fixed number of ticks rather than a rate limit tuned to the puzzle.** It stops a flood without stopping a fast player, but a server that wants picking to be slower tunes the durations, not the cooldown, which is not obvious from the option list.
