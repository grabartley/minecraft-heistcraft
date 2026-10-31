#!/usr/bin/env python3
import argparse, json, os, sys
sys.path.insert(0, os.path.dirname(__file__))
from door_cells import element, load, model, rounded, write

CELLS = {"first": 0, "inner": 16, "last": 32, "only": 64}
FACINGS = {"east": 0, "south": 90, "west": 180, "north": 270}
SEAM_FACES = {0: ("west", "east"), 2: ("north", "south")}


def cell_elements(data, textures, col, row, slots):
    x0, z0 = CELLS[col], CELLS[row]
    out = []
    in_only_col, in_only_row = col == "only", row == "only"
    for cube in data["elements"]:
        if cube.get("type", "cube") != "cube" or cube.get("visibility") is False:
            continue
        frm, to = list(cube["from"]), list(cube["to"])
        if frm[0] >= 96:
            continue
        if (frm[0] >= 56) != in_only_col or (frm[2] >= 56) != in_only_row:
            continue
        shift = [x0, 0, z0]
        if cube.get("rotation") and any(cube["rotation"]):
            o = cube["origin"]
            if x0 <= o[0] < x0 + 16 and z0 <= o[2] < z0 + 16:
                e = element(cube, textures, frm, to, {"north", "south", "west", "east", "up", "down"}, slots, shift)
                if e:
                    out.append(e)
            continue
        new_from, new_to = list(frm), list(to)
        keep = {"north", "south", "west", "east", "up", "down"}
        skip = False
        for axis, lo, is_first, is_last in ((0, x0, col in ("first", "only"), col in ("last", "only")),
                                            (2, z0, row in ("first", "only"), row in ("last", "only"))):
            a = frm[axis] if is_first else max(frm[axis], lo)
            b = to[axis] if is_last else min(to[axis], lo + 16)
            if a >= b:
                skip = True
                break
            new_from[axis], new_to[axis] = a, b
            low, high = SEAM_FACES[axis]
            if a > frm[axis]:
                keep.discard(low)
            if b < to[axis]:
                keep.discard(high)
        if skip:
            continue
        e = element(cube, textures, new_from, new_to, keep, slots, shift)
        if e:
            out.append(e)
    return out


def run(args):
    data, textures = load(args.project)
    out = os.path.join(args.assets, "models/block")
    particle = args.particle
    for col in CELLS:
        for row in CELLS:
            slots = {}
            elements = cell_elements(data, textures, col, row, slots)
            write(f"{out}/{args.style}_{col}_{row}.json", model(elements, slots, particle))
    write_rail(args, data, textures, out)
    write_blockstate(args)
    print(f"{args.style}: wrote {len(CELLS) ** 2 + 1} models")


def write_rail(args, data, textures, out):
    slots = {}
    keep = {"north", "south", "west", "east", "up", "down"}
    elements = []
    for cube in data["elements"]:
        if "#rail" in cube.get("name", ""):
            f, t = list(cube["from"]), list(cube["to"])
            e = element(cube, textures, f, t, keep, slots, [96, 0, 0])
            if e:
                elements.append(e)
    write(f"{out}/{args.style}_hinge.json", model(elements, slots, args.particle))


def write_blockstate(args):
    variants = {}
    for facing, y in FACINGS.items():
        for col in CELLS:
            for row in CELLS:
                shut = {"model": f"more-doors:block/{args.style}_{col}_{row}"}
                rail = {"model": f"more-doors:block/{args.style}_hinge"}
                if y:
                    shut["y"] = y
                    rail["y"] = y
                variants[f"column={col},facing={facing},open=false,row={row}"] = shut
                variants[f"column={col},facing={facing},open=true,row={row}"] = rail
    with open(os.path.join(args.assets, "blockstates", args.style + ".json"), "w") as f:
        json.dump({"variants": variants}, f, indent=2)
        f.write("\n")


if __name__ == "__main__":
    p = argparse.ArgumentParser()
    p.add_argument("style")
    p.add_argument("--project")
    p.add_argument("--assets", required=True)
    p.add_argument("--particle", required=True)
    a = p.parse_args()
    a.project = a.project or os.path.expanduser(f"~/blockbench/more_doors/{a.style}/{a.style}.bbmodel")
    run(a)
