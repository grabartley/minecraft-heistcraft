import json
import os

from lib import *

REPO = os.path.abspath(os.path.join(os.path.dirname(__file__), '..', '..'))
ROOT = os.path.join(REPO, 'src', 'main', 'resources', 'data', 'more-doors')


def jacket(t, block):
    sx, sy, sz = t.size
    n = Tpl(t.path, sx + 2, sy + 2, sz + 2)
    n.processors, n.projection = t.processors, t.projection
    n.exemptions = [(x + 1, y + 1, z + 1, rule, reason) for (x, y, z, rule, reason) in t.exemptions]
    for (x, y, z), state in t.cells.items():
        n.cells[(x + 1, y + 1, z + 1)] = state
    for p, v in t.nbt.items():
        n.nbt[(p[0] + 1, p[1] + 1, p[2] + 1)] = v
    for f in t.fixtures:
        p = f[1]
        n.fixtures.append((f[0], (p[0] + 1, p[1] + 1, p[2] + 1)) + tuple(f[2:]))
    for x in range(sx + 2):
        for y in range(sy + 2):
            for z in range(sz + 2):
                if x in (0, sx + 1) or y in (0, sy + 1) or z in (0, sz + 1):
                    n.cells[(x, y, z)] = st(block) if isinstance(block, str) else block(x, y, z)
    for f in n.fixtures:
        if f[0] == 'door_seed':
            pos, facing, w, h = f[1], f[2], f[4], f[5]
            span = DIR[CW[facing]]
            out = DIR[OPP[facing]]
            for c in range(w):
                for r in range(h):
                    n.cells[(pos[0] + span[0] * c + out[0], pos[1] + r, pos[2] + span[2] * c + out[2])] = AIR
    for j in t.jigsaws:
        step = DIR[j['facing']]
        p = (j['pos'][0] + 1 + step[0], j['pos'][1] + 1 + step[1], j['pos'][2] + 1 + step[2])
        old = t.nbt[j['pos']]
        n.set(p[0], p[1], p[2], t.cells[j['pos']], dict(old))
        n.cells[(j['pos'][0] + 1, j['pos'][1] + 1, j['pos'][2] + 1)] = j['final']
        n.nbt.pop((j['pos'][0] + 1, j['pos'][1] + 1, j['pos'][2] + 1), None)
        n.jigsaws.append(dict(j, pos=p, final=n.jfinal(block, p)))
    return n


class Pools:

    def __init__(s):
        s.p = {}
        s.tpls = []

    def add(s, pool, tpl, weight=1, processors='minecraft:empty', projection='rigid'):
        tpl.processors, tpl.projection = processors, projection
        s.p.setdefault(pool, []).append((tpl, weight, processors, projection))
        if tpl not in s.tpls:
            s.tpls.append(tpl)

    def write(s):
        for pool, els in s.p.items():
            path = os.path.join(ROOT, 'worldgen', 'template_pool', pool.split(':')[1] + '.json')
            os.makedirs(os.path.dirname(path), exist_ok=True)
            with open(path, 'w') as f:
                json.dump({'fallback': 'minecraft:empty', 'elements': [
                    {'weight': w, 'element': {'element_type': 'minecraft:single_pool_element', 'location': MD + t.path,
                     'processors': pr, 'projection': pj}} for t, w, pr, pj in els]}, f, indent=2)
        for t in s.tpls:
            t.save(os.path.join(ROOT, 'structure'))
