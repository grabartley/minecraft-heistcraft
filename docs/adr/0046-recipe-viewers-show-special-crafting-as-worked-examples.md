# ADR 0046: Recipe viewers show special crafting as worked examples

- **Status:** Accepted
- **Date:** 2026-10-17

## Context

The mod has two crafting recipes whose result depends on what goes in. Dyeing a stained glass door or a curtain keeps the door and sets its colour. Copying a key makes a key that opens the same lock as the original. Neither shows up properly in a recipe viewer by default. Door dyeing is a special recipe, which both EMI and JEI skip. Key copying is drawn as a generic crafting recipe with a blank key as the result, which tells a player nothing about the lock.

## Decision

Both viewers show worked examples built once in shared code, the same way the info entries are ([issue #60](https://github.com/grabartley/minecraft-more-doors/issues/60)).

- `DoorDyeingExamples` makes one example per dyeable door and dye: the plain door and the dye in, the door in that colour out.
- `KeyCopyingExamples` makes one example per key copying recipe: any key cut to a sample lock and the recipe's metal in, a key of the recipe's metal cut to the same lock out.
- `ExampleStacks` builds the item stacks. Unit tests cannot build a real `ItemStack`, because that touches vanilla `Items`, which fails to load after the bootstrap `VerifyError`. The tests pass a fake and check which stacks each example asks for.

EMI gets the examples as shapeless crafting recipes. For key copying it also removes the generic recipe it would otherwise show. JEI draws key copying through a crafting category extension, so the real recipe is shown with the example in its grid, and gets the dyeing examples as shapeless recipes. EMI recipes are built through `EmiRecipeBuilder`, since the EMI API jar alone cannot build them in a unit test.

Every id the mod gives EMI for a recipe that is not in the game's recipe manager, the info pages included, starts with a slash. EMI reads that as a synthetic recipe. Without it, EMI logs an error for each one as a recipe it cannot find.

## Consequences

A player sees sixteen dyeing recipes per dyeable door, and a key copy that visibly opens the same lock as the key that went in.

Accepted drawbacks: the sample lock is made up, so the lock shown on the keys in the viewer matches no real lock. `MinecraftExampleStacks` and `StandardEmiRecipeBuilder` have no unit tests of their own, since they only build real stacks and EMI recipes. They are checked in the game with both viewers installed.
