# 0072. A Pick's Terms Come From The Gap To The Lock

## Status

Accepted. Supersedes the strain easing in [ADR 0048](0048-a-lock-is-picked-by-finding-one-sweet-spot.md).

## Context

One pick opened every lock, and with no skills or levels nothing stopped a player opening a diamond lock with it. ADR 0048 also let strain fade while the player was not turning, so a player could force a lock, let go in time, and try again for free. Issues [#192](https://github.com/grabartley/minecraft-more-doors/issues/192) and [#204](https://github.com/grabartley/minecraft-more-doors/issues/204) ask for pick tiers and for wrong tries to cost something.

## Decision

A pick item carries a rating, which is a lock tier. The server reads it from the held stack when the attempt opens. `PickFit` turns the gap between the lock's tier and the rating into changed puzzle numbers, so a lock has one table of its own numbers and one set of penalties. The cost of a slip lives on `PuzzleDifficulty` beside the other numbers, so whatever ends an attempt can price its strain even if the lock has gone.

The attempt keeps the rating it opened with. A hand change is only allowed to the same rating, so a player cannot open with a Master Pick and spend a Lockpick's condition on a Master Pick's numbers.

Strain no longer fades. Strain left at the end of an attempt becomes wear at the same rate a slip charges, rounded up. Wear for a disconnect is charged from Fabric's disconnect event, because that fires before the player's data is saved. The screen closing fires after, and a pick worn then would lose the wear.

The numbers are checked by `SimulatedPicker`, a test helper that plays the real `PuzzleAttempt` the way a person would.

## Consequences

The balance table is a test, so a change to the numbers has to face it. The test only shows the numbers fit a modelled player, so a playtest still has the last word.

Double wear at the old 2 points a slip gave a Lockpick six slips on iron against a Steel Pick's three on diamond. The table wants those two near each other, and no choice of lock numbers got there, so an iron slip now costs 3. Iron and diamond therefore cost the same per slip, and a matched Steel Pick wears faster on iron than it would have.

The timer used when the minigame is off has no strain and no rating. A server that turns the minigame off gives up the pick tiers.
