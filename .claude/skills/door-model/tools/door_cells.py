#!/usr/bin/env python3
import argparse, json, math, os, re, sys
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from door_materials import BORDERED, TURNED, panel_texture

SEGMENTS = {"bottom": 0, "middle": 16, "top": 32}
COLUMNS = {"first": 0, "inner": 16, "last": 32, "only": 64}
AXIS = {"x": 0, "y": 1, "z": 2}
FACE_AXES = {
    "north": ("x", True, "y"), "south": ("x", False, "y"),
    "east": ("z", True, "y"), "west": ("z", False, "y"),
    "up": ("x", False, "z"), "down": ("x", False, "z"),
}
FACE_NORMAL = {"north": ("z", 0), "south": ("z", 1), "west": ("x", 0), "east": ("x", 1),
               "down": ("y", 0), "up": ("y", 1)}


def load(project):
    data = json.load(open(project))
    resolution = data.get("resolution", {"width": 16, "height": 16})
    textures = []
    for t in data.get("textures", []):
        textures.append({"id": t["name"].removesuffix(".png"),
                         "w": float(t.get("uv_width") or t.get("width") or resolution["width"]),
                         "h": float(t.get("uv_height") or t.get("height") or resolution["height"])})
    return data, textures


def cut_axis(lo, hi, cell_lo, cell_hi, outer_lo, outer_hi):
    a = lo if outer_lo else max(lo, cell_lo)
    b = hi if outer_hi else min(hi, cell_hi)
    return a, b


def clip_face(name, face, frm, to, new_from, new_to):
    uv = list(face["uv"])
    u_axis, u_reversed, _ = FACE_AXES[name]
    v_axis = "y" if name not in ("up", "down") else "z"
    v_reversed = name not in ("up", "down")
    for axis, reversed_, i, j in ((u_axis, u_reversed, 0, 2), (v_axis, v_reversed, 1, 3)):
        k = AXIS[axis]
        size = to[k] - frm[k]
        if size == 0:
            continue
        s = (new_from[k] - frm[k]) / size
        e = (new_to[k] - frm[k]) / size
        if reversed_:
            s, e = 1 - e, 1 - s
        a, b = uv[i], uv[j]
        uv[i], uv[j] = a + (b - a) * s, a + (b - a) * e
    return uv


QUAD = 8
WINDOW = 4
AXIS_FACES = (("west", "east"), ("down", "up"), ("north", "south"))
V_REVERSED = {"north", "south", "east", "west", "down"}


def quad_spans(lo, hi):
    if hi - lo <= QUAD:
        return [(lo, hi)]
    cuts = [k * QUAD for k in range(math.floor(lo / QUAD) + 1, math.ceil(hi / QUAD))]
    edges = [lo, *cuts, hi]
    return list(zip(edges, edges[1:]))


def quad_window(lo, hi, reversed_):
    a, b = (16 - hi, 16 - lo) if reversed_ else (lo, hi)
    index = math.floor(a / QUAD)
    start = min(a - index * QUAD, QUAD - (b - a))
    return index, start, start + b - a


def quad_uv(name, frm, to):
    u_axis, u_reversed, _ = FACE_AXES[name]
    v_axis = "z" if name in ("up", "down") else "y"
    ui, u0, u1 = quad_window(frm[AXIS[u_axis]], to[AXIS[u_axis]], u_reversed)
    vi, v0, v1 = quad_window(frm[AXIS[v_axis]], to[AXIS[v_axis]], name in V_REVERSED)
    high = WINDOW + QUAD
    if (ui + vi) % 2:
        return [rounded(high - u0), rounded(high - v0), rounded(high - u1), rounded(high - v1)]
    return [rounded(WINDOW + u0), rounded(WINDOW + v0), rounded(WINDOW + u1), rounded(WINDOW + v1)]


def quad_faces(faces, frm, to, ends):
    out = {}
    for name, face in faces.items():
        axis, high = FACE_NORMAL[name]
        if ends[AXIS[axis]][1 if high else 0]:
            out[name] = {**{k: v for k, v in face.items() if k != "rotation"}, "uv": quad_uv(name, frm, to)}
    return out


def split_quads(e, bordered):
    if any(f.get("sampled") for f in e["faces"].values()):
        faces = {n: {k: v for k, v in f.items() if k != "sampled"} for n, f in e["faces"].items()}
        return [{**e, "faces": faces}]
    drawn = {f["texture"] in bordered for f in e["faces"].values()}
    if True not in drawn:
        return [e]
    if False in drawn:
        sys.exit("a cube mixes a bordered texture with another, so it cannot be split into quads")
    spans = [quad_spans(a, b) for a, b in zip(e["from"], e["to"])]
    out = []
    for i, x in enumerate(spans[0]):
        for j, y in enumerate(spans[1]):
            for k, z in enumerate(spans[2]):
                frm, to = [x[0], y[0], z[0]], [x[1], y[1], z[1]]
                ends = [(n == 0, n == len(s) - 1) for n, s in zip((i, j, k), spans)]
                faces = quad_faces(e["faces"], frm, to, ends)
                if faces:
                    out.append({**e, "from": [rounded(v) for v in frm], "to": [rounded(v) for v in to], "faces": faces})
    return out


SWATCHES = ["iron", "darkiron", "gold", "copper", "brass", "bronze", "netherite"]
KINDS = ["bevel", "flat", "stud", "rough"]
HARDWARE = "more-doors:block/door_hardware"
FACE_SIZE = {"north": (0, 1), "south": (0, 1), "east": (2, 1), "west": (2, 1), "up": (0, 2), "down": (0, 2)}


def named_material(name):
    if not name.startswith("@"):
        return None
    tag = name[1:].split("#")[0].strip()
    window = re.fullmatch(r"(.*)\[([\d.]+),([\d.]+),([\d.]+),([\d.]+)\](\^?)", tag)
    if window:
        tag = window[1]
        area = [float(window[i]) for i in range(2, 6)]
        namespace = "minecraft:" if tag.startswith("v:") else "more-doors:"
        return ("window", namespace + tag[2:], area, window[6] == "^")
    turned = tag.endswith("~")
    tag = tag.removesuffix("~")
    if tag.startswith("v:"):
        return ("whole", "minecraft:" + tag[2:], turned)
    if tag.startswith("m:"):
        return ("whole", "more-doors:" + tag[2:], turned)
    material, kind = tag.split(".")
    return ("swatch", SWATCHES.index(material), KINDS.index(kind))


def span(start, size):
    if 4 <= size < 8:
        return start, start + 2
    return start + 0.75, start + 1.25


def sampled_uv(name, area):
    u0, v0, u1, v1 = area
    if FACE_AXES[name][1]:
        u0, u1 = u1, u0
    if name == "down":
        v0, v1 = v1, v0
    return [u0, v0, u1, v1]


GLINT_LONG = "@v:block/glass[2,2,5,5]^"
GLINT_SHORT = "@v:block/glass[12,12,14,14]^"


def glint_group(long=4, short=3, thick=True):
    for k in range(long):
        yield GLINT_LONG, 3 * k, 3 * k, 3
        if thick:
            yield GLINT_LONG, 3 * k + 1, 3 * k, 3
    for k in range(short):
        yield GLINT_SHORT, 5 + 2 * k, 2 * k, 2


def material_faces(material, frm, to, keep, slots, shift, tint=None):
    faces = {}
    sizes = [b - a for a, b in zip(frm, to)]
    for name in FACE_SIZE:
        if name not in keep:
            continue
        if material[0] == "window" and material[3] and AXIS[FACE_NORMAL[name][0]] != sizes.index(min(sizes)):
            continue
        a, b = FACE_SIZE[name]
        w, h = to[a] - frm[a], to[b] - frm[b]
        if w <= 0 or h <= 0:
            continue
        if material[0] == "swatch":
            slot = slots.setdefault(HARDWARE, f"t{len(slots)}")
            ox, oy = material[2] * 2, material[1] * 2
            uv = [*span(ox, w), *span(oy, h)]
            uv = [uv[0], uv[2], uv[1], uv[3]]
        elif material[0] == "window":
            slot = slots.setdefault(material[1], f"t{len(slots)}")
            uv = sampled_uv(name, material[2]) if material[3] else material[2]
        else:
            slot = slots.setdefault(material[1], f"t{len(slots)}")
            u0 = (frm[a] - shift[a]) % 16
            v0 = 16 - ((to[b] - shift[b]) % 16 or 16) if b == 1 else (frm[b] - shift[b]) % 16
            uv = [u0, v0, min(u0 + w, 16), min(v0 + h, 16)]
            if material[2]:
                uv = [v0, u0, min(v0 + h, 16), min(u0 + w, 16)]
        faces[name] = {"uv": [rounded(x) for x in uv], "texture": "#" + slot}
        if material[0] == "window" and material[3]:
            faces[name]["sampled"] = True
        if material[0] == "whole" and material[2]:
            faces[name]["rotation"] = 90
    return faces


def rounded(v):
    r = round(v, 4)
    return int(r) if r == int(r) else r


def element(cube, textures, frm, to, keep, slots, shift):
    orig_from, orig_to = cube["from"], cube["to"]
    material = named_material(cube.get("name", ""))
    if material:
        faces = material_faces(material, frm, to, keep, slots, shift)
        if not faces:
            return None
        return finish(cube, faces, frm, to, shift)
    cut_any = list(frm) != list(orig_from) or list(to) != list(orig_to)
    if cut_any and any(f.get("rotation") for f in cube["faces"].values() if f.get("texture") is not None):
        sys.exit(f"cube {cube['name']} has rotated faces and is cut at a seam")
    faces = {}
    for name, face in cube["faces"].items():
        if face.get("texture") is None or name not in keep:
            continue
        t = textures[face["texture"]]
        uv = clip_face(name, face, orig_from, orig_to, frm, to)
        slot = slots.setdefault(t["id"], f"t{len(slots)}")
        out = {"uv": [rounded(uv[0] * 16 / t["w"]), rounded(uv[1] * 16 / t["h"]),
                      rounded(uv[2] * 16 / t["w"]), rounded(uv[3] * 16 / t["h"])],
               "texture": "#" + slot}
        if face.get("rotation"):
            out["rotation"] = face["rotation"]
        if face.get("tint", -1) is not None and face.get("tint", -1) >= 0:
            out["tintindex"] = face["tint"]
        faces[name] = out
    if not faces:
        return None
    return finish(cube, faces, frm, to, shift)


def finish(cube, faces, frm, to, shift):
    e = {"from": [rounded(a - b) for a, b in zip(frm, shift)],
         "to": [rounded(a - b) for a, b in zip(to, shift)],
         "faces": faces}
    rotation = cube.get("rotation") or [0, 0, 0]
    turned = [(a, r) for a, r in zip("xyz", rotation) if r]
    if len(turned) > 1:
        sys.exit(f"cube {cube['name']}: block models turn about one axis only")
    if turned:
        axis, angle = turned[0]
        if angle not in (-45, -22.5, 22.5, 45):
            sys.exit(f"cube {cube['name']}: block models turn only by 22.5 or 45 degrees")
        e["rotation"] = {"origin": [rounded(a - b) for a, b in zip(cube["origin"], shift)],
                         "axis": axis, "angle": angle, "rescale": bool(cube.get("rescale"))}
    return e


def cell_elements(data, textures, seg, col, along, slots):
    long_axis = AXIS[along]
    c0 = COLUMNS[col]
    s0 = SEGMENTS[seg]
    out = []
    only = col == "only"
    for cube in data["elements"]:
        if cube.get("type", "cube") != "cube" or cube.get("visibility") is False:
            continue
        frm, to = list(cube["from"]), list(cube["to"])
        in_only = frm[long_axis] >= 56
        if in_only != only:
            continue
        if cube.get("rotation") and any(cube["rotation"]):
            o = cube["origin"]
            if not (c0 <= o[long_axis] <= c0 + 16 and s0 <= o[1] <= s0 + 16):
                continue
            shift = [0, s0, 0]
            shift[long_axis] = c0
            e = element(cube, textures, frm, to, set(FACE_NORMAL), slots, shift)
            if e:
                out.append(e)
            continue
        a, b = cut_axis(frm[long_axis], to[long_axis], c0, c0 + 16,
                        col in ("first", "only"), col in ("last", "only"))
        c, d = cut_axis(frm[1], to[1], s0, s0 + 16, seg == "bottom", seg == "top")
        if a > b or c > d or (a == b and frm[long_axis] != to[long_axis]) or (c == d and frm[1] != to[1]):
            continue
        if b <= c0 and frm[long_axis] != to[long_axis] and col not in ("first", "only"):
            continue
        new_from, new_to = list(frm), list(to)
        new_from[long_axis], new_to[long_axis] = a, b
        new_from[1], new_to[1] = c, d
        keep = set(FACE_NORMAL)
        for name in list(keep):
            axis, high = FACE_NORMAL[name]
            k = AXIS[axis]
            if k in (long_axis, 1):
                seam = (high and new_to[k] < to[k]) or (not high and new_from[k] > frm[k])
                if seam:
                    keep.discard(name)
        shift = [0, s0, 0]
        shift[long_axis] = c0
        e = element(cube, textures, new_from, new_to, keep, slots, shift)
        if e:
            out.append(e)
    return out


def mirror_z(e):
    frm, to = e["from"], e["to"]
    m = {"from": [frm[0], frm[1], rounded(16 - to[2])], "to": [to[0], to[1], rounded(16 - frm[2])]}
    faces = {}
    swap = {"north": "south", "south": "north"}
    for name, face in e["faces"].items():
        f = dict(face)
        u1, v1, u2, v2 = f["uv"]
        f["uv"] = [u1, v2, u2, v1] if name in ("up", "down") else [u2, v1, u1, v2]
        faces[swap.get(name, name)] = f
    m["faces"] = faces
    if "rotation" in e:
        r = dict(e["rotation"])
        o = r["origin"]
        r["origin"] = [o[0], o[1], rounded(16 - o[2])]
        if r["axis"] != "z":
            r["angle"] = -r["angle"]
        m["rotation"] = r
    return m


def swing_panel(seg, slot, turned=False, framed=False):
    tex = "#" + slot
    faces = {"west": {"uv": [0, 0, 16, 16], "texture": tex}, "east": {"uv": [16, 0, 0, 16], "texture": tex}}
    if turned:
        faces["west"]["rotation"] = faces["east"]["rotation"] = 90
    if framed:
        return {"from": [0, 0, 0], "to": [3, 16, 16], "faces": faces}
    faces["north"] = {"uv": [3, 0, 0, 16], "texture": tex}
    faces["south"] = {"uv": [0, 0, 3, 16], "texture": tex}
    if seg == "bottom":
        faces["down"] = {"uv": [16, 13, 0, 16], "texture": tex, "cullface": "down"}
    if seg == "top":
        faces["up"] = {"uv": [16, 13, 0, 16], "texture": tex, "cullface": "up"}
    return {"from": [0, 0, 0], "to": [3, 16, 16], "faces": faces}


def model(elements, slots, particle, bordered=()):
    textures = {slot: tid for tid, slot in slots.items()}
    textures["particle"] = particle
    refs = {"#" + slot for tid, slot in slots.items() if tid in BORDERED} | set(bordered)
    quads = [q for e in elements for q in split_quads(e, refs)]
    return {"ambientocclusion": False, "textures": textures, "elements": quads}


def write(path, doc):
    with open(path, "w") as f:
        json.dump(doc, f, separators=(",", ":"))
        f.write("\n")


def run(args):
    data, textures = load(args.project)
    out = os.path.join(args.assets, "models/block")
    written = 0
    along = "z" if args.profile == "swing" else "x"
    for seg in SEGMENTS:
        for col in COLUMNS:
            slots = {}
            cell = panel_texture(args.style, seg, col)
            elements = cell_elements(data, textures, seg, col, along, slots)
            base = f"{args.style}_{seg}_{col}"
            if args.profile == "swing":
                if not args.no_panel:
                    panel = swing_panel(seg, slots.setdefault(cell, "panel"), args.style in TURNED, args.framed)
                    elements.insert(0, panel)
                left = model(elements, slots, cell)
                right = model([mirror_z(e) for e in elements], slots, cell)
                write(f"{out}/{base}_left.json", left)
                write(f"{out}/{base}_right.json", right)
                write(f"{out}/{base}_left_open.json", {"parent": f"more-doors:block/{base}_right"})
                write(f"{out}/{base}_right_open.json", {"parent": f"more-doors:block/{base}_left"})
                written += 4
            else:
                write(f"{out}/{base}.json", model(elements, slots, cell))
                written += 1
    print(f"{args.style}: wrote {written} models")


if __name__ == "__main__":
    p = argparse.ArgumentParser()
    p.add_argument("style")
    p.add_argument("--project")
    p.add_argument("--assets", required=True)
    p.add_argument("--profile", default="swing", choices=["swing", "panel"])
    p.add_argument("--no-panel", action="store_true")
    p.add_argument("--framed", action="store_true")
    a = p.parse_args()
    a.project = a.project or os.path.expanduser(f"~/blockbench/more_doors/{a.style}/{a.style}.bbmodel")
    run(a)
