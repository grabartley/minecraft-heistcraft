#!/usr/bin/env python3
import argparse, base64, json, os, uuid

VANILLA = os.path.expanduser("~/blockbench/more_doors/vanilla/assets")
FACE_Y = {"north": "east", "east": "south", "south": "west", "west": "north", "up": "up", "down": "down"}


def resolve(ref, assets):
    ns, path = ref.split(":") if ":" in ref else ("minecraft", ref)
    root = os.path.join(assets, "models", path + ".json") if ns == "more-doors" else \
        os.path.join(VANILLA, "minecraft/models", path + ".json")
    d = json.load(open(root))
    if "parent" in d:
        p = resolve(d["parent"], assets)
        t = dict(p.get("textures", {}))
        t.update(d.get("textures", {}))
        d = {**p, **d, "textures": t}
        if "elements" not in d:
            d["elements"] = p.get("elements", [])
    return d


def tex_path(tid, assets):
    ns, path = tid.split(":") if ":" in tid else ("minecraft", tid)
    if ns == "more-doors":
        return os.path.join(assets, "textures", path + ".png")
    return os.path.join(VANILLA, "minecraft/textures", path + ".png")


def turn_y(e, quarter):
    for _ in range(quarter):
        x0, y0, z0 = e["from"]
        x1, y1, z1 = e["to"]
        e = {**e, "from": [16 - z1, y0, x0], "to": [16 - z0, y1, x1],
             "faces": {FACE_Y[k]: dict(v, rotation=(v.get("rotation", 0) + (90 if k in ("up",) else 270 if k == "down" else 0)) % 360)
                       for k, v in e["faces"].items()}}
        if "rotation" in e:
            r = dict(e["rotation"])
            ox, oy, oz = r["origin"]
            r["origin"] = [16 - oz, oy, ox]
            if r["axis"] == "x":
                r["axis"] = "z"
            elif r["axis"] == "z":
                r["axis"], r["angle"] = "x", -r["angle"]
            e["rotation"] = r
    return e


def column_name(local, width):
    if width == 1:
        return "only"
    return "first" if local == 0 else "last" if local == width - 1 else "inner"


def seg_name(row, height):
    return "bottom" if row == 0 else "top" if row == height - 1 else "middle"


class Stage:
    def __init__(self, assets):
        self.assets, self.elements, self.textures, self.index = assets, [], [], {}

    def texture(self, tid):
        if tid not in self.index:
            self.index[tid] = len(self.textures)
            src = base64.b64encode(open(tex_path(tid, self.assets), "rb").read()).decode()
            import struct
            raw = open(tex_path(tid, self.assets), "rb").read()
            w, h = struct.unpack(">II", raw[16:24])
            self.textures.append({"uuid": str(uuid.uuid4()), "name": tid.split("/")[-1], "id": str(len(self.textures)),
                                  "source": "data:image/png;base64," + src, "width": w, "height": h,
                                  "uv_width": 16, "uv_height": 16 * h // w, "render_mode": "default",
                                  "render_sides": "auto", "particle": False, "visible": True, "internal": True,
                                  "saved": False, "path": "", "folder": "", "namespace": "", "relative_path": "",
                                  "frame_time": 1, "frame_order_type": "loop", "frame_order": "", "frame_interpolate": False,
                                  "use_as_default": False, "layers_enabled": False, "sync_to_project": ""})
        return self.index[tid]

    def add(self, doc, y_rot, at):
        textures = doc.get("textures", {})
        def real(ref):
            seen = 0
            while ref.startswith("#") and seen < 8:
                ref = textures.get(ref[1:], ref)
                seen += 1
            return ref
        for raw in doc.get("elements", []):
            e = turn_y(json.loads(json.dumps(raw)), (y_rot // 90) % 4)
            faces = {}
            for k, f in e["faces"].items():
                ref = real(f["texture"])
                if ref.startswith("#"):
                    continue
                faces[k] = {"uv": f.get("uv", [0, 0, 16, 16]), "texture": self.texture(ref)}
                if f.get("rotation"):
                    faces[k]["rotation"] = f["rotation"]
            for k in FACE_Y:
                faces.setdefault(k, {"uv": [0, 0, 0, 0], "texture": None})
            cube = {"uuid": str(uuid.uuid4()), "name": "c", "type": "cube", "box_uv": False, "rescale": False,
                    "locked": False, "autouv": 0, "color": 0, "render_order": "default",
                    "from": [a + b for a, b in zip(e["from"], at)], "to": [a + b for a, b in zip(e["to"], at)],
                    "origin": [a + 8 for a in at], "faces": faces}
            if "rotation" in e:
                r = e["rotation"]
                cube["origin"] = [a + b for a, b in zip(r["origin"], at)]
                cube["rotation"] = [r["angle"] if r["axis"] == a else 0 for a in "xyz"]
            self.elements.append(cube)

    def save(self, path):
        doc = {"meta": {"format_version": "5.0", "model_format": "free", "box_uv": False}, "name": "preview",
               "model_identifier": "", "visible_box": [1, 1, 0], "resolution": {"width": 16, "height": 16},
               "elements": self.elements, "groups": [], "outliner": [e["uuid"] for e in self.elements],
               "textures": self.textures}
        os.makedirs(os.path.dirname(path), exist_ok=True)
        json.dump(doc, open(path, "w"))
        print(path, len(self.elements), "cubes")


def lookup(variants, **want):
    for key, v in variants.items():
        parts = dict(p.split("=") for p in key.split(","))
        if all(parts.get(k, val) == val for k, val in want.items()):
            return v
    raise SystemExit(f"no variant for {want}")


def stage_wall(stage, block, width, height, at_x):
    doc = {"textures": {"all": block}, "elements": [{"from": [0, 0, 0], "to": [16, 16, 16], "faces": {
        k: {"uv": [0, 0, 16, 16], "texture": "#all"} for k in FACE_Y}}]}
    for column in range(-1, width + 1):
        for row in range(-1, height + 1):
            if not (0 <= column < width and 0 <= row < height):
                stage.add(doc, 0, [at_x + column * 16, row * 16, 0])


def bounds(doc, y_rot):
    boxes = [turn_y(json.loads(json.dumps(e)), (y_rot // 90) % 4) for e in doc.get("elements", [])]
    return ([min(e["from"][i] for e in boxes) for i in range(3)],
            [max(e["to"][i] for e in boxes) for i in range(3)])


def hinge_turn(states, stage, want, leaf_x):
    closed = lookup(states, **want, open="false")
    swung = lookup(states, **want, open="true")
    closed = closed[0] if isinstance(closed, list) else closed
    swung = swung[0] if isinstance(swung, list) else swung
    (c0, c1) = bounds(resolve(closed["model"], stage.assets), closed.get("y", 0))
    (o0, o1) = bounds(resolve(swung["model"], stage.assets), swung.get("y", 0))
    pivot = [(max(c0[i], o0[i]) + min(c1[i], o1[i])) / 2 for i in (0, 2)]
    shut = [(c0[i] + c1[i]) / 2 - pivot[k] for k, i in enumerate((0, 2))]
    gone = [(o0[i] + o1[i]) / 2 - pivot[k] for k, i in enumerate((0, 2))]
    cross = shut[0] * gone[1] - shut[1] * gone[0]
    return [leaf_x + pivot[0], pivot[1]], (1 if cross < 0 else -1)


def swing_cubes(cubes, pivot, sign, degrees):
    for cube in cubes:
        if any(cube.get("rotation") or [0, 0, 0]):
            cube["hidden"] = True
            continue
        cube["origin"] = [pivot[0], cube["from"][1], pivot[1]]
        cube["rotation"] = [0, sign * degrees, 0]


def stage_door(stage, style, width, height, at_x, opened, split=True, degrees=0.0):
    states = json.load(open(os.path.join(stage.assets, "blockstates", style + ".json")))["variants"]
    swings = any("hinge=" in k for k in states)
    double = swings and split and width % 2 == 0
    left = width // 2 if double else width
    for column in range(width):
        leaf = 0 if column < left else 1
        leaf_w = left if leaf == 0 else width - left
        local = column if leaf == 0 else width - 1 - column
        for row in range(height):
            want = {"facing": "south", "segment": seg_name(row, height), "column": column_name(local, leaf_w)}
            if swings:
                want.update(hinge="right" if leaf == 0 else "left", open=str(opened).lower())
            v = lookup(states, **want)
            variant = v[0] if isinstance(v, list) else v
            doc = resolve(variant["model"], stage.assets)
            if swings and degrees and not opened:
                hinge = 0 if leaf == 0 else width - 1
                pivot, sign = hinge_turn(
                    states, stage, {k: val for k, val in want.items() if k != "open"} | {
                        "column": column_name(0, leaf_w)}, at_x + hinge * 16)
                start = len(stage.elements)
                stage.add(doc, variant.get("y", 0), [at_x + column * 16, row * 16, 0])
                swing_cubes(stage.elements[start:], pivot, sign, degrees)
            elif swings and opened:
                hinge = 0 if leaf == 0 else width - 1
                stage.add(doc, variant.get("y", 0), [at_x + hinge * 16, row * 16, local * 16])
            else:
                stage.add(doc, variant.get("y", 0), [at_x + column * 16, row * 16, 0])


def main():
    p = argparse.ArgumentParser()
    p.add_argument("style")
    p.add_argument("--assets", required=True)
    p.add_argument("--sizes", default="1x2,2x3,3x3,4x4,5x5")
    p.add_argument("--open", action="store_true")
    p.add_argument("--no-split", action="store_true")
    p.add_argument("--degrees", type=float, default=0.0, help="draw each leaf turned part way open")
    p.add_argument("--wall", help="a vanilla texture to set the door into, such as block/sandstone")
    p.add_argument("--out")
    a = p.parse_args()
    stage = Stage(a.assets)
    x = 0
    for size in a.sizes.split(","):
        w, h = map(int, size.split("x"))
        stage_door(stage, a.style, w, h, x, a.open, not a.no_split, a.degrees)
        if a.wall:
            stage_wall(stage, a.wall, w, h, x)
        x += (w + 3) * 16 if a.wall else (w + 1) * 16
    stage.save(a.out or os.path.expanduser(f"~/blockbench/more_doors/previews/{a.style}.bbmodel"))


if __name__ == "__main__":
    main()
