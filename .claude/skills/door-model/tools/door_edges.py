#!/usr/bin/env python3
"""Keep the ends of a door leaf clean where they meet a wall.

A quad flush with the cell edge takes its light from the next block, which is
black inside a wall. On an open door it also lies in the wall's own face and
z-fights with it, and two parts ending on the same edge z-fight with each other.
So each part that ends on an outer edge is pulled in a hair, widest part first.
Run this after any slicer. It is safe to run twice.
"""
import argparse, glob, json, os, re

STEP = 0.04
NEAR = 0.3
CELL = re.compile(
    r"_(bottom|middle|top|flap)(?:_(?:none|above|below))?"
    r"_(first|inner|last|only)_(left|right)(?:_(?:back|forward))?\.json$"
)
END_FACE = {(1, False): "down", (1, True): "up", (2, False): "north", (2, True): "south"}


def overlaps(a, b, axis):
    other = 1 if axis == 2 else 2
    return all(a["from"][k] < b["to"][k] and b["from"][k] < a["to"][k] for k in (0, other))


def rests_on(element, axis, high):
    if "rotation" in element or END_FACE[axis, high] not in element["faces"]:
        return False
    end = element["to"][axis] if high else element["from"][axis]
    return abs(end - (16 if high else 0)) < NEAR


def width(element):
    return element["to"][0] - element["from"][0]


def stagger(elements, axis, high):
    placed = []
    changed = False
    resting = [e for e in elements if rests_on(e, axis, high)]
    for element in sorted(resting, key=width, reverse=True):
        depth = 1 + max((d for e, d in placed if overlaps(e, element, axis)), default=0)
        proud = element["from"][0] < 0
        placed.append((element, depth))
        inset = round(depth * STEP, 2) if proud or depth > 1 else 0
        end = 16 - inset if high else inset
        if inset == 0:
            end = 16 if high else 0
        current = element["to" if high else "from"]
        if current[axis] != end:
            current[axis] = end
            changed = True
    return changed


def outer_edges(seg, col, side):
    low_end, high_end = ("first", "last") if side == "left" else ("last", "first")
    edges = []
    if col in (low_end, "only"):
        edges.append((2, False))
    if col in (high_end, "only"):
        edges.append((2, True))
    if seg in ("bottom", "flap"):
        edges.append((1, False))
    if seg == "top":
        edges.append((1, True))
    return edges


def run(assets):
    written = 0
    for path in sorted(glob.glob(os.path.join(assets, "models/block/*.json"))):
        match = CELL.search(path)
        if not match:
            continue
        with open(path) as f:
            doc = json.load(f)
        elements = doc.get("elements", [])
        results = [stagger(elements, axis, high) for axis, high in outer_edges(*match.groups())]
        if any(results):
            with open(path, "w") as f:
                json.dump(doc, f, separators=(",", ":"))
                f.write("\n")
            written += 1
    print(f"changed {written} models")


if __name__ == "__main__":
    p = argparse.ArgumentParser()
    p.add_argument("--assets", required=True)
    run(p.parse_args().assets)
