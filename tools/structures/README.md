# Structure generators

These Python scripts write every vault heist template and its worldgen data under `src/main/resources/data/more-doors`. A template is never edited by hand. Change the script for its structure and run the generator again.

Python 3 with no extra packages is enough.

	python3 tools/structures/generate.py
	python3 tools/structures/generate.py --check

The first command writes the files. The second builds them in a temporary folder and fails if anything differs from what is in the repo. CI runs the second one, so a template and its script stay in step.

| File | What it builds |
|---|---|
| `generate.py` | The entry point |
| `lib.py` | The template class and the NBT writer |
| `decor.py` | Shared parts: doors, stairs, roofs, books |
| `world.py` | The jacket around a vault room, and the template pools |
| `data.py` | Structures, structure sets, biome tags and processors |
| `s_*.py` | One file for each of the six structures |

## Lore books

Call `lore_lectern(t, x, y, z, facing, place, slug, title, pages=2)` from `decor.py` to place a book on a lectern. Its text comes from `book.more-doors.lore.<place>.<slug>.title` and `.page1` onward in `en_us.json`. The generator fails if one of those keys is missing. Use `lore_book` alone for a book in a chest or other container.

## Exemptions from the structure audit

A template can be excused from one audit rule at one position, with a reason, by calling `t.exempt(x, y, z, 'RULE', 'reason')`. The reason is stored in the template as `audit_exemptions`. Use it only when a rule is wrong for that spot, and fix the structure in every other case. See [`docs/design/vault-heists.md`](../../docs/design/vault-heists.md) for the rules.
