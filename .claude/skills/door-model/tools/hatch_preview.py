#!/usr/bin/env python3
import argparse, json, math, os, sys
sys.path.insert(0, os.path.dirname(__file__))
from door_preview import Stage, resolve, FACE_Y

CUBE = {"from": [0, 0, 0], "to": [16, 16, 16]}


def cell_name(local, size):
    return "only" if size == 1 else "first" if local == 0 else "last" if local == size - 1 else "inner"


def block_doc(texture):
    return {"textures": {"all": texture}, "elements": [dict(CUBE, faces={
        k: {"uv": [0, 0, 16, 16], "texture": "#all"} for k in FACE_Y})]}


def stage_floor(stage, texture, wall, x0, width, depth, ring, shaft):
    top = block_doc(texture)
    side = block_doc(wall)
    for x in range(-ring, width + ring):
        for z in range(-ring, depth + ring):
            inside = 0 <= x < width and 0 <= z < depth
            if not inside:
                stage.add(top, 0, [x0 + x * 16, 0, z * 16])
    for x in range(-1, width + 1):
        for z in range(-1, depth + 1):
            if 0 <= x < width and 0 <= z < depth:
                continue
            for y in range(1, shaft + 1):
                stage.add(side, 0, [x0 + x * 16, -y * 16, z * 16])


def add_leaf(stage, style, leaf_w, rows, x0, z0, hinge_x, turn, degrees):
    assets = stage.assets
    for col in range(leaf_w):
        for row in range(rows):
            name = f"{style}_{cell_name(col, leaf_w)}_{cell_name(rows - 1 - row if turn else row, rows)}"
            doc = resolve(f"more-doors:block/{name}", assets)
            before = len(stage.elements)
            if turn:
                stage.add(doc, 180, [hinge_x - col * 16 - 16, 0, z0 + row * 16])
            else:
                stage.add(doc, 0, [hinge_x + col * 16, 0, z0 + row * 16])
            for cube in stage.elements[before:]:
                if degrees and not any(cube.get("rotation") or [0, 0, 0]):
                    cube["origin"] = [hinge_x, 16, cube["from"][2]]
                    cube["rotation"] = [0, 0, -degrees if turn else degrees]


def add_rails(stage, style, rows, hinge_x, z0, turn):
    doc = resolve(f"more-doors:block/{style}_hinge", stage.assets)
    for row in range(rows):
        stage.add(doc, 180 if turn else 0, [hinge_x - 16 if turn else hinge_x, 0, z0 + row * 16])


def stage_hatch(stage, style, width, rows, x0, degrees, split):
    double = split and width % 2 == 0
    if double:
        add_leaf(stage, style, width // 2, rows, x0, 0, x0, False, degrees)
        add_leaf(stage, style, width // 2, rows, x0, 0, x0 + width * 16, True, degrees)
    else:
        add_leaf(stage, style, width, rows, x0, 0, x0, False, degrees)
    if degrees:
        add_rails(stage, style, rows, x0, 0, False)
        if double:
            add_rails(stage, style, rows, x0 + width * 16, 0, True)


def flip_all(stage, centre):
    for cube in stage.elements:
        if any(cube.get("rotation") or [0, 0, 0]):
            continue
        cube["origin"] = centre
        cube["rotation"] = [180, 0, 0]


def main():
    p = argparse.ArgumentParser()
    p.add_argument("style")
    p.add_argument("--assets", required=True)
    p.add_argument("--sizes", default="1x1,2x2,3x3,4x4,5x5")
    p.add_argument("--degrees", type=float, default=0.0)
    p.add_argument("--no-split", action="store_true")
    p.add_argument("--floor", default="block/oak_planks")
    p.add_argument("--wall", default="block/stone_bricks")
    p.add_argument("--ring", type=int, default=2)
    p.add_argument("--shaft", type=int, default=2)
    p.add_argument("--underside", action="store_true")
    p.add_argument("--out")
    a = p.parse_args()
    stage = Stage(a.assets)
    x = 0
    for size in a.sizes.split(","):
        w, h = map(int, size.split("x"))
        stage_hatch(stage, a.style, w, h, x, a.degrees, not a.no_split)
        stage_floor(stage, a.floor, a.wall, x, w, h, a.ring, 0 if a.underside else a.shaft)
        x += (w + 2 * a.ring + 1) * 16
    if a.underside:
        flip_all(stage, [x / 2, 8, 24])
    stage.save(a.out or os.path.expanduser(f"~/blockbench/more_doors/previews/{a.style}.bbmodel"))


if __name__ == "__main__":
    main()
