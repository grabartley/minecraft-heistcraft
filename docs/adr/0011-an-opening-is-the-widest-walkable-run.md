# ADR 0011: An opening is the widest walkable run, cut to its shortest column

- **Status:** Accepted
- **Date:** 2026-09-07

## Context

[ADR 0002](0002-doors-detect-their-opening.md) decided that a door detects the opening it is placed into rather than shipping an item per size. It did not say what an opening *is*, and real builds are not tidy rectangles. Players place doors into arches, into gaps with a step in the floor, into holes with a torch bracket sticking into one corner, and into walls that are still half built.

The decision that matters is not the algorithm, it is the rule the player holds in their head. A player who cannot predict the shape they are about to get will place, break, and place again until they give up on the feature. Any rule that is correct but hard to explain is the wrong rule.

Refusing irregular openings was the alternative. It is easy to implement and easy to describe, but it fails exactly when someone is building something interesting, which is when this mod is supposed to be at its best.

## Decision

An opening is **the widest run of walkable columns beside the clicked one, cut down to the height of its shortest column.**

The rules that follow from that sentence are the whole mechanic:

| Rule | Consequence for the player |
|---|---|
| The floor is found by looking down from where you clicked | Clicking anywhere up the doorway gives the same door |
| Width grows outward from your column, a column at a time, in both directions | The door is centred on where you clicked when the gap is bigger than the maximum |
| A column joins the opening only if you could walk into it | A one block gap at floor level is a hole in the wall, not part of the doorway |
| Height is the shortest column in the run | The door always fits inside the hole, never through it |

An arch therefore gives a rectangle as wide as the arch and as tall as its lowest point. A doorway with a one block nook beside it gives a door across the doorway, with the nook left alone. A gap shorter than two blocks is not a doorway at all, and nothing is detected.

Detection reads block states and nothing else. A block a door could grow through, such as air, grass, or snow, is part of the opening. Anything else, including glass and a door already standing there, is the wall.

## Consequences

The rule fits in one sentence, which was the point. "As wide as the gap, as tall as its shortest part" is something a player learns once, from one placement, without reading anything.

The search is bounded by construction rather than by a cutoff. It never looks more than the maximum door width to either side, nor more than the maximum height up or down, so the cost of a click does not depend on the size of the building it lands on. An opening larger than the configured maximum is not a special case to detect, it is simply the search running out of budget, which lands on the centred maximum-size door that ADR 0002 already asked for.

Because detection is a pure function of a position, a facing, and a question about blocks, the whole rule is unit tested across every supported size and every approach angle without a running game, and gametests are left to prove that real block states answer that question correctly.

Accepted drawback: cutting to the shortest column is the conservative reading of an arch. A five wide arch with a curved top gives a door as tall as its lowest edge, which wastes the height in the middle. Filling the curve properly needs a door that is not rectangular, and that is a much larger change than this one.

Accepted drawback: the outward growth is even but not perfectly symmetric. When the maximum width is even, the extra column goes on the side the search reaches first, so a four wide maximum in a wide gap sits one block off centre from the click. The alternative is refusing even maximum widths, which is worse.

Accepted drawback: a partly built wall is indistinguishable from a wide opening. A player who clicks into a wall they have not finished gets a maximum-size door rather than a warning. Whether that deserves feedback is left to the issue that owns oversized handling, not settled here.
