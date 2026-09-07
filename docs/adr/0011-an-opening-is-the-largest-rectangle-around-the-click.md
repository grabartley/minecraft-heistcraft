# ADR 0011: An opening is the largest rectangle around the click

- **Status:** Accepted
- **Date:** 2026-09-07

## Context

[ADR 0002](0002-doors-detect-their-opening.md) decided that a door detects the opening it is placed into rather than shipping an item per size. It did not say what an opening *is*, and real builds are not tidy rectangles. Players place doors into arches, into gaps with a step in the floor, into holes with a recess beside them, and into walls that are still half built.

The decision that matters is not the algorithm, it is the rule the player holds in their head. A player who cannot predict the shape they are about to get will place, break, and place again until they give up on the feature. Any rule that is correct but hard to explain is the wrong rule.

Refusing irregular openings was the alternative. It is easy to implement and easy to describe, but it fails exactly when someone is building something interesting, which is when this mod is supposed to be at its best.

## Decision

An opening is **the largest rectangle of walkable space that contains the column you clicked, standing on the floor beneath it.**

Four rules follow from that sentence, and they are the whole mechanic:

| Rule | Consequence for the player |
|---|---|
| The floor is found by looking down from where you clicked | Clicking anywhere up the doorway gives the same door |
| Only columns you could walk into, and stand on ground in, can join the opening | A one block gap at floor level, or a column over a drop, is a hole in the wall rather than part of the doorway |
| Of every rectangle that covers your column, the biggest wins | A recess beside a doorway never costs you the height of the door |
| Ties go to the wider rectangle, then to the one sitting most centrally on your click | A door fills the gap rather than climbing it |

An arch gives a rectangle as wide as the arch and as tall as its lowest point, because that is the biggest rectangle inside it. A tall doorway with a two block recess beside it gives the tall doorway, because a narrow tall rectangle beats a wide short one. A gap shorter than two blocks is not a doorway at all, and nothing is detected.

Detection reads block states and nothing else. A block a door could grow through is part of the opening, which means air, grass, snow, and also water, matching the blocks vanilla lets a door replace. Anything else, including glass and a door already standing there, is the wall.

## Consequences

The rule fits in one sentence, which was the point. "The biggest door that fits in the hole" is something a player learns once, from one placement, without reading anything, and choosing the largest rectangle rather than the widest run means the mechanic never punishes a player for building a recess.

The search looks a full door's width to either side of the click rather than stopping once it has collected enough columns, because a recess beside a doorway would otherwise use up the budget the doorway itself needed. Only the rectangle is capped at the maximum width, never the ground the search covers.

The search is bounded by construction rather than by a cutoff. It never looks more than the maximum door width to either side, nor more than the maximum height up or down, so the cost of a click does not depend on the size of the building it lands on. An opening larger than the configured maximum is not a special case to detect, it is simply the search running out of budget, which lands on the centred maximum-size door that ADR 0002 already asked for.

Because detection is a pure function of a position, a facing, and a question about blocks, the whole rule is unit tested across every supported size and every approach angle without a running game, and gametests are left to prove that real block states answer that question correctly.

Accepted drawback: the floor has to be within a door's height of where you clicked, or nothing is detected. In an opening taller than the largest door, clicking near the top finds no floor it can stand a door on, and refusing is the only honest answer, because the alternative is a door hanging in mid air. Clicking anywhere in the bottom of such an opening works normally, so the cost is a click that does nothing rather than a door in the wrong place.

Accepted drawback: a doorway with a step in its floor is two openings rather than one, and which one you get depends on which side of the step you clicked. Requiring ground under every column is what makes that true in both directions, and it is what keeps a detected opening one a door can actually be built in, rather than one whose end column hangs over a drop. The alternative, picking one floor for a run of columns that do not share one, produces a door part-buried in the step.

Accepted drawback: the largest rectangle is not always the prettiest one. A five wide arch with a curved top gives a door as tall as its lowest edge, wasting the height in the middle. Filling the curve properly needs a door that is not rectangular, and that is a much larger change than this one.

Accepted drawback: a partly built wall is indistinguishable from a wide opening, and open ground under open sky is the same case taken to its limit. Every column is walkable, nothing bounds the search, and a click on a hillside detects a full maximum-size opening where vanilla would have given a single door. Detection reporting that is correct, because there genuinely is that much room; whether a door should be built in it is a question for the issues that own placement and oversized handling, not settled here.
