import gzip
import io
import os
import re
import struct
DATA_VERSION = 3955
MC = 'minecraft:'
MD = 'more-doors:'
AIR = MC + 'air'

class L:

    def __init__(s, kind, items):
        (s.kind, s.items) = (kind, items)

class D(float):
    pass

class I(int):
    pass

class S(int):
    pass

class B(int):
    pass

def _name(w, n):
    b = n.encode('utf8')
    w.write(struct.pack('>H', len(b)))
    w.write(b)

def _tagid(v):
    if isinstance(v, dict):
        return 10
    if isinstance(v, L):
        return 9
    if isinstance(v, str):
        return 8
    if isinstance(v, D):
        return 6
    if isinstance(v, B):
        return 1
    if isinstance(v, bool):
        return 1
    if isinstance(v, int):
        return 3
    raise TypeError(v)

def _pay(w, v):
    t = _tagid(v)
    if t == 10:
        for (k, x) in v.items():
            w.write(bytes([_tagid(x)]))
            _name(w, k)
            _pay(w, x)
        w.write(b'\x00')
    elif t == 9:
        w.write(bytes([v.kind]))
        w.write(struct.pack('>i', len(v.items)))
        for x in v.items:
            _pay(w, x)
    elif t == 8:
        _name(w, v)
    elif t == 6:
        w.write(struct.pack('>d', float(v)))
    elif t == 1:
        w.write(struct.pack('>b', int(v)))
    else:
        w.write(struct.pack('>i', int(v)))

def read_nbt(path):
    f = gzip.open(path)

    def name():
        n = struct.unpack('>H', f.read(2))[0]
        return f.read(n).decode('utf8')

    def pay(t):
        if t == 1:
            return B(struct.unpack('>b', f.read(1))[0])
        if t == 3:
            return I(struct.unpack('>i', f.read(4))[0])
        if t == 8:
            return name()
        if t == 9:
            k = f.read(1)[0]
            n = struct.unpack('>i', f.read(4))[0]
            return L(k, [pay(k) for _ in range(n)])
        if t == 10:
            d = {}
            while True:
                tt = f.read(1)[0]
                if tt == 0:
                    return d
                key = name()
                d[key] = pay(tt)
        raise ValueError(f'{path}: unsupported tag {t}')
    f.read(1)
    name()
    return pay(10)

def write_nbt(path, root):
    os.makedirs(os.path.dirname(path), exist_ok=True)
    with open(path, 'wb') as f:
        with gzip.GzipFile(fileobj=f, mode='wb', mtime=0, filename='') as g:
            g.write(nbt_bytes(root))

def nbt_bytes(root):
    o = io.BytesIO()
    o.write(bytes([10]))
    _name(o, '')
    _pay(o, root)
    return o.getvalue()

def st(block, **props):
    b = block if ':' in block else MC + block
    if not props:
        return b
    return b + '[' + ','.join((f'{k}={str(v).lower()}' for (k, v) in sorted(props.items()))) + ']'

def parse_state(state):
    m = re.match('([^\\[]+)(?:\\[(.*)\\])?$', state)
    props = {}
    if m.group(2):
        for p in m.group(2).split(','):
            (k, v) = p.split('=')
            props[k] = v
    return (m.group(1), props)

def with_props(state, **kw):
    (b, p) = parse_state(state)
    p.update({k: str(v).lower() for (k, v) in kw.items()})
    return st(b, **p)
OPP = {'north': 'south', 'south': 'north', 'east': 'west', 'west': 'east', 'up': 'down', 'down': 'up'}
DIR = {'north': (0, 0, -1), 'south': (0, 0, 1), 'east': (1, 0, 0), 'west': (-1, 0, 0), 'up': (0, 1, 0), 'down': (0, -1, 0)}
CW = {'north': 'east', 'east': 'south', 'south': 'west', 'west': 'north'}
CONNECT = re.compile('(_fence$|_pane$|^minecraft:iron_bars$|_wall$)')
GATEISH = ('_door', '_fence_gate', 'trapdoor')

class Tpl:

    def __init__(s, path, sx, sy, sz):
        (s.path, s.size, s.cells, s.nbt) = (path, (sx, sy, sz), {}, {})
        (s.jigsaws, s.fixtures, s.projection) = ([], [], 'rigid')
        s.processors = 'minecraft:empty'
        s.exemptions = []
        s.entities = []

    def inside(s, x, y, z):
        return 0 <= x < s.size[0] and 0 <= y < s.size[1] and (0 <= z < s.size[2])

    def set(s, x, y, z, state, nbt=None):
        if not s.inside(x, y, z):
            raise ValueError(f'{s.path}: {x},{y},{z} outside {s.size}')
        s.cells[x, y, z] = state if ':' in state else MC + state
        if nbt:
            s.nbt[x, y, z] = nbt
        else:
            s.nbt.pop((x, y, z), None)

    def jfinal(s, block, p):
        return st(block) if isinstance(block, str) else block(*p)

    def get(s, x, y, z):
        return s.cells.get((x, y, z))

    def fill(s, x0, y0, z0, x1, y1, z1, state):
        for x in range(min(x0, x1), max(x0, x1) + 1):
            for y in range(min(y0, y1), max(y0, y1) + 1):
                for z in range(min(z0, z1), max(z0, z1) + 1):
                    s.set(x, y, z, state)

    def replace(s, x0, y0, z0, x1, y1, z1, old, state):
        for x in range(x0, x1 + 1):
            for y in range(y0, y1 + 1):
                for z in range(z0, z1 + 1):
                    if s.get(x, y, z) == old:
                        s.set(x, y, z, state)

    def air(s, x0, y0, z0, x1, y1, z1):
        s.fill(x0, y0, z0, x1, y1, z1, AIR)

    def clear_from(s, y0):
        for x in range(s.size[0]):
            for z in range(s.size[2]):
                built = [y for y in range(s.size[1]) if s.cells.get((x, y, z), AIR) != AIR]
                for y in range(max(y0, max(built, default=0) + 1), s.size[1]):
                    s.cells.setdefault((x, y, z), AIR)

    def shell(s, x0, y0, z0, x1, y1, z1, wall, floor=None, ceil=None, hollow=True):
        s.fill(x0, y0, z0, x1, y1, z1, wall)
        if hollow:
            s.air(x0 + 1, y0 + 1, z0 + 1, x1 - 1, y1 - 1, z1 - 1)
        if floor:
            s.fill(x0 + 1, y0, z0 + 1, x1 - 1, y0, z1 - 1, floor)
        if ceil:
            s.fill(x0 + 1, y1, z0 + 1, x1 - 1, y1, z1 - 1, ceil)

    def jigsaw(s, x, y, z, facing, name, target, pool='minecraft:empty', final=AIR, joint='aligned', top='north', prio=0):
        ori = f'{facing}_{top}' if facing in ('up', 'down') else f'{facing}_up'
        s.set(x, y, z, st('jigsaw', orientation=ori), {'id': MC + 'jigsaw', 'name': MD + name, 'target': MD + target, 'pool': pool, 'joint': joint, 'final_state': final, 'placement_priority': prio, 'selection_priority': prio})
        s.jigsaws.append(dict(pos=(x, y, z), facing=facing, name=name, target=target, pool=pool, final=final))

    def entity(s, x, y, z, nbt):
        pos = L(6, [D(x + 0.5), D(y), D(z + 0.5)])
        s.entities.append({'pos': pos, 'blockPos': L(3, [I(x), I(y), I(z)]), 'nbt': nbt})

    def exempt(s, x, y, z, rule, reason):
        s.exemptions.append((x, y, z, rule, reason))

    def marker(s, x, y, z, kind):
        s.set(x, y, z, st(MD + 'vault_marker', kind=kind))
        s.fixtures.append((kind, (x, y, z)))

    def seed(s, x, y, z, facing, metal, w, h):
        s.set(x, y, z, st(MD + 'sealed_door_seed', facing=facing, metal=metal, width=w, height=h))
        s.fixtures.append(('door_seed', (x, y, z), facing, metal, w, h))

    def side_door(s, x, y, z, facing):
        s.set(x, y, z, st(MD + 'side_door_seed', facing=facing))
        s.fixtures.append(('side_door', (x, y, z), facing))

    def box(s, x, y, z, facing, kind='ordinary'):
        s.set(x, y, z, st(MD + 'deposit_box', facing=facing, kind=kind))
        s.fixtures.append(('box_' + kind, (x, y, z)))

    def bell(s, x, y, z, facing='north', attachment='ceiling'):
        s.set(x, y, z, st('bell', facing=facing, attachment=attachment))
        s.fixtures.append(('bell', (x, y, z)))

    def lamp(s, x, y, z, high=False):
        s.set(x, y, z, MD + 'vault_lamp')
        s.fixtures.append(('lamp', (x, y, z)))
        if high:
            s.exempt(x, y, z, 'REACH', 'an alarm lamp hangs from the ceiling out of hand reach so its beams clear heads, and no player action touches it')

    def decor(s, x, y, z, name, facing='north'):
        s.set(x, y, z, st(MD + name, facing=facing))

    def bell_pull(s, bell, px, py, pz, side, top=None):
        (bx, by, bz) = bell
        step = DIR[side]
        s.set(px, py, pz, st(MD + 'vault_bell_pull', facing=side, cut='false'))
        s.fixtures.append(('bell_pull', (px, py, pz)))
        rope_top = by + 1 if top is None else top
        for y in range(py + 1, rope_top):
            s.set(px, y, pz, st(MD + 'vault_bell_rope', facing=side))
        axis = 'x' if pz == bz else 'z'
        (ax, az) = (1 if bx > px else -1, 1 if bz > pz else -1)
        if axis == 'x':
            for x in range(px, bx, ax):
                s.set(x, rope_top, pz, st('chain', axis='x'))
        else:
            for z in range(pz, bz, az):
                s.set(px, rope_top, z, st('chain', axis='z'))

    def shutter(s, x, y, z, facing):
        s.set(x, y, z, st(MD + 'vault_shutter', facing=facing))
        s.fixtures.append(('shutter', (x, y, z)))

    def connect(s):
        for ((x, y, z), state) in list(s.cells.items()):
            (b, p) = parse_state(state)
            if not CONNECT.search(b):
                continue
            q = dict(p)
            for (name, (dx, dy, dz)) in list(DIR.items())[:4]:
                n = s.cells.get((x + dx, y, z + dz))
                on = connects(b, n, name)
                if b.endswith('_wall'):
                    q[name] = 'low' if on else 'none'
                else:
                    q[name] = 'true' if on else 'false'
            if b.endswith('_wall'):
                q['up'] = 'true'
            s.cells[x, y, z] = st(b, **q)

    def save(s, root):
        s.connect()
        want = {'door_seed': 'sealed_door_seed', 'side_door': 'side_door_seed', 'bell': 'minecraft:bell', 'bell_pull': 'vault_bell_pull', 'lamp': 'vault_lamp', 'shutter': 'vault_shutter'}
        for f in s.fixtures:
            cell = s.cells.get(f[1], '')
            need = want.get(f[0], 'deposit_box' if f[0].startswith('box_') else 'vault_marker')
            if need not in cell:
                raise SystemExit(f'{s.path}: fixture {f[0]} at {f[1]} overwritten by {cell}')
        for j in s.jigsaws:
            if 'jigsaw' not in s.cells.get(j['pos'], ''):
                raise SystemExit(f"{s.path}: jigsaw {j['name']} overwritten by {s.cells[j['pos']]}")
        (palette, ids, blocks) = ([], {}, [])
        for pos in sorted(s.cells, key=lambda c: (c[1], c[0], c[2])):
            state = s.cells[pos]
            if state not in ids:
                ids[state] = len(palette)
                (b, p) = parse_state(state)
                e = {'Name': b}
                if p:
                    e['Properties'] = dict(p)
                palette.append(e)
            b = {'pos': L(3, [I(c) for c in pos]), 'state': I(ids[state])}
            if pos in s.nbt:
                b['nbt'] = s.nbt[pos]
            blocks.append(b)
        root_tag = {'DataVersion': I(DATA_VERSION), 'size': L(3, [I(c) for c in s.size]), 'palette': L(10, palette), 'blocks': L(10, blocks), 'entities': L(10, s.entities)}
        if s.exemptions:
            root_tag['audit_exemptions'] = L(10, [{'pos': L(3, [I(x), I(y), I(z)]), 'rule': rule, 'reason': reason} for (x, y, z, rule, reason) in s.exemptions])
        path = os.path.join(root, s.path + '.nbt')
        os.makedirs(os.path.dirname(path), exist_ok=True)
        with open(path, 'wb') as f:
            with gzip.GzipFile(fileobj=f, mode='wb', mtime=0, filename='') as g:
                g.write(nbt_bytes(root_tag))
        return path

def connects(block, n, name):
    if n is None or n == AIR:
        return False
    (nb, np) = parse_state(n)
    if block.endswith('_wall'):
        return nb.endswith('_wall') or solid_full(n)
    if nb == block:
        return True
    if block.endswith('_fence'):
        return nb.endswith('_fence') or solid_full(n) or nb.endswith('_fence_gate')
    return CONNECT.search(nb) is not None and (not nb.endswith('_fence')) or solid_full(n)
NOT_FULL = re.compile('(slab|stairs|fence|wall|pane|iron_bars|door|trapdoor|lantern|torch|chain|sign|banner|carpet|ladder|bell|button|lever|pressure|rail|campfire|anvil|cauldron|grindstone|lectern|flower|sapling|snow$|grass$|fern|vine|_bed$|_rod$|candle|cobweb|hopper|skull|head|scaffolding|path|marker|seed|deposit_box|shutter|jigsaw|^minecraft:air|water|lava|sculk_vein|sculk_sensor|sculk_shrieker|composter|brewing|end_rod|cake|bamboo|dripstone|amethyst_cluster|comparator|repeater|redstone_wire|tripwire|moss_carpet|turtle_egg|sea_pickle|decorated_pot|flower_pot)')

def solid_full(state):
    if state is None:
        return False
    (b, _) = parse_state(state)
    return not NOT_FULL.search(b)
