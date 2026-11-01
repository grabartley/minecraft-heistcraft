from lib import *
from decor import *
from world import *
SHELL = MD + 'reinforced_blackstone'
B = 'polished_blackstone_bricks'
CH = st('chain', axis='y')
LINK = 'deepslate_tile_wall'
START_Y = 40
Y_OFFICE = 22
Y_TOP = 27
CEILING = 122
ORDER = written_book('The Standing Order', 'The Auditor', [f'book.more-doors.ledger.treasury.page{i}' for i in (1, 2)])

def stone(x, y, z):
    h = (x * 73856093 ^ y * 19349663 ^ z * 83492791) % 100
    if h < 12:
        return MC + 'cracked_polished_blackstone_bricks'
    if h < 24:
        return MC + 'blackstone'
    if h < 34:
        return MC + 'polished_blackstone'
    if h < 37:
        return MC + 'gilded_blackstone'
    return MC + B

def paint(t, cells):
    for (x, y, z) in cells:
        t.set(x, y, z, stone(x, y, z))

def octagon(cx, cz, r):
    out = []
    for dx in range(-r, r + 1):
        for dz in range(-r, r + 1):
            if abs(dx) + abs(dz) <= r + r // 2:
                out.append((cx + dx, cz + dz))
    return out

def put(t, x, y, z, s):
    if t.inside(x, y, z):
        t.set(x, y, z, s)

def tower(t, cx, cz, r, y0, y1, spire=True):
    for k in range(4):
        for (x, z) in octagon(cx, cz, max(r - 3 + k, 1)):
            if t.inside(x, y0 - 4 + k, z):
                put(t, x, y0 - 4 + k, z, stone(x, y0 - 4 + k, z))
    for y in range(y0, y1 + 1):
        trim = (y - y0) % 9 == 8
        for (x, z) in octagon(cx, cz, r):
            if t.inside(x, y, z):
                t.set(x, y, z, st('polished_basalt', axis='y') if trim else stone(x, y, z))
    for (dx, dz) in ((r, 0), (-r, 0), (0, r), (0, -r)):
        for y in range(y0 + 3, y1 - 2, 9):
            for k in range(3):
                put(t, cx + dx, y + k, cz + dz, 'iron_bars')
            put(t, cx + dx, y + 3, cz + dz, 'shroomlight')
    for (x, z) in octagon(cx, cz, r + 1):
        put(t, x, y1 + 1, z, st('polished_blackstone_slab', type='bottom'))
    if not spire:
        return
    y = y1 + 2
    for rr in range(r, 0, -1):
        for (x, z) in octagon(cx, cz, rr):
            put(t, x, y, z, 'blackstone' if rr % 2 else 'polished_blackstone_bricks')
            put(t, x, y + 1, z, 'gilded_blackstone' if rr == 1 else 'blackstone')
        y += 2
    for k in range(3):
        put(t, cx, y + k, cz, 'gilded_blackstone' if k == 0 else 'polished_blackstone_wall')

def buttress(t, fx, fz, ox, oz, lx, lz, y0, y1):
    for y in range(y0, y1 + 1):
        depth = 1 + min(3, (y1 - y) // 4)
        for lat in (-1, 0, 1):
            for k in range(1, depth + (0 if lat else 1)):
                (x, z) = (fx + ox * k + lx * lat, fz + oz * k + lz * lat)
                put(t, x, y, z, stone(x, y, z))
    for k in range(1, 5):
        (x, z) = (fx + ox * k, fz + oz * k)
        y = y0 - k
        put(t, x, y, z, stone(x, y, z))
    facing = {(1, 0): 'west', (-1, 0): 'east', (0, 1): 'north', (0, -1): 'south'}[ox, oz]
    put(t, fx + ox, y1 + 1, fz + oz, st('polished_blackstone_brick_stairs', facing=facing, half='bottom'))

def heavy_chain(t, cx, cz, y0, y1):
    y = y0
    flip = 0
    while y <= y1:
        for row in range(5):
            for a in (-1, 0, 1):
                if row in (0, 4) or a != 0:
                    (x, z) = (cx + a, cz) if flip == 0 else (cx, cz + a)
                    if t.inside(x, y + row, z) and y + row <= y1 and (t.get(x, y + row, z) in (None, AIR)):
                        t.set(x, y + row, z, LINK)
        y += 3
        flip ^= 1

def anchor(t, cx, cz, y):
    for dx in range(-3, 4):
        for dz in range(-3, 4):
            for dy in range(0, 5):
                if abs(dx) + abs(dz) <= 4 + dy // 2:
                    put(t, cx + dx, y + dy, cz + dz, stone(cx + dx, y + dy, cz + dz))
    for dx in range(-2, 3):
        put(t, cx + dx, y - 1, cz, 'gilded_blackstone')
        put(t, cx, y - 1, cz + dx, 'gilded_blackstone')

def beam(t, x0, x1, z, y):
    for x in range(x0, x1 + 1):
        for dz in range(-2, 3):
            for dy in range(0, 4):
                cell = (x, y + dy, z + dz)
                put(t, *cell, 'shroomlight' if x % 9 == 0 and abs(dz) == 2 and (dy == 1) else stone(*cell))

def battlements(t, x0, x1, z0, z1, y):
    for x in range(x0, x1 + 1):
        for z in (z0, z1):
            if (x - x0) % 2 == 0:
                put(t, x, y, z, 'polished_blackstone_brick_wall')
    for z in range(z0, z1 + 1):
        for x in (x0, x1):
            if (z - z0) % 2 == 0:
                put(t, x, y, z, 'polished_blackstone_brick_wall')

def hull_keel(t, x0, x1, z0, z1, ytop, rows):
    inset = 0
    for i in range(rows):
        y = ytop - i
        if x0 + inset > x1 - inset or z0 + inset > z1 - inset:
            break
        for x in range(x0 + inset, x1 - inset + 1):
            for z in range(z0 + inset, z1 - inset + 1):
                edge = x in (x0 + inset, x1 - inset) or z in (z0 + inset, z1 - inset)
                b = st('polished_basalt', axis='y') if edge and (x + z) % 6 == 0 else stone(x, y, z)
                t.set(x, y, z, b)
        inset += 2 if i % 3 == 1 else 1
    (cx, cz) = ((x0 + x1) // 2, (z0 + z1) // 2)
    for y in range(ytop - rows - 2, ytop - rows + 3):
        for k in range(max(0, y - (ytop - rows - 2))):
            for (a, b) in ((k, 0), (-k, 0), (0, k), (0, -k)):
                put(t, cx + a, y, cz + b, 'gilded_blackstone' if k == 0 else 'blackstone')
        put(t, cx, y, cz, 'gilded_blackstone')

def order_banner(t, x, y, z, facing):
    banner(t, x, y, z, facing, 'black', (('border', 'yellow'), ('rhombus', 'yellow')))

def chain_of_office(t, x, z, y0, roof):
    t.fill(x, y0 + 1, z, x, roof - 1, z, CH)
    t.set(x, y0, z, 'gilded_blackstone')
    for (dx, dz) in ((1, 0), (-1, 0)):
        t.set(x + dx, y0, z + dz, 'polished_blackstone_wall')
        t.set(x + dx, y0 - 1, z + dz, st('soul_lantern', hanging='true'))

def audit_desk(t, x0, x1, y, z, stool_z, wares):
    t.fill(x0, y, z, x1, y, z, st('polished_blackstone_slab', type='top'))
    for (i, x) in enumerate(range(x0, x1 + 1)):
        ware = wares[i % len(wares)]
        if ware:
            t.decor(x, y + 1, z, ware, 'south' if stool_z > z else 'north')
        if i % 2 == 0:
            t.set(x + (i % 4 == 2), y, stool_z, st('polished_blackstone_stairs', facing='south' if stool_z > z else 'north', half='bottom'))

def audit_hall(t, X, Z, deck, roof, variant):
    for x in range(X(3), X(26)):
        for z in (Z(11), Z(15)):
            t.set(x, deck, z, 'gilded_blackstone' if x % 3 == 0 else st('polished_basalt', axis='x'))
    only_air(t, X(3), deck + 1, Z(12), X(25), deck + 1, Z(14), 'black_carpet')
    for x in (10, 16):
        for z in (8, 18):
            t.fill(X(x), deck + 1, Z(z), X(x), roof - 1, Z(z), st('polished_basalt', axis='y'))
    for x in (5, 22):
        order_banner(t, X(x), deck + 7, Z(8), 'south')
        order_banner(t, X(x), deck + 7, Z(18), 'north')
    audit_desk(t, X(8), X(9), deck + 1, Z(8), Z(9), ('ledger_stack', 'coin_tray'))
    audit_desk(t, X(11), X(12), deck + 1, Z(8), Z(9), ('coin_tray', 'ledger_stack'))
    audit_desk(t, X(14), X(15), deck + 1, Z(8), Z(9), ('ledger_stack', None))
    audit_desk(t, X(17), X(18), deck + 1, Z(8), Z(9), ('coin_tray', 'ledger_stack'))
    audit_desk(t, X(8), X(9), deck + 1, Z(18), Z(17), ('ledger_stack', 'ledger_stack'))
    audit_desk(t, X(17), X(18), deck + 1, Z(18), Z(17), ('coin_tray', None))
    chain_of_office(t, X(7) if variant == 'a' else X(19), Z(13), Y_OFFICE, roof)
    chain_of_office(t, X(19) if variant == 'a' else X(7), Z(13), Y_OFFICE + 2, roof)
    lore_lectern(t, X(22), deck + 1, Z(9), 'west', 'treasury', 'hall', 'Rules of the Hall')

def garrison(t, X, Z, deck, variant):
    for x in range(X(9), X(13)):
        t.set(x, deck + 1, Z(6), st('polished_blackstone_stairs', facing='south', half='bottom'))
    for x in range(X(15), X(19)):
        t.set(x, deck + 1, Z(6), st('polished_blackstone_stairs', facing='south', half='bottom'))
    t.decor(X(14), deck + 3, Z(6), 'key_rack', 'north')
    t.set(X(9), deck + 1, Z(3), 'barrel')
    t.set(X(9), deck + 1, Z(4), 'grindstone')
    t.set(X(19), deck + 1, Z(3), 'barrel')
    t.set(X(19) if variant == 'a' else X(18), deck + 1, Z(4), st('anvil', facing='east'))
    t.set(X(14), deck + 4, Z(4), st('soul_lantern', hanging='true'))
    t.fill(X(14), deck + 5, Z(4), X(14), Y_TOP, Z(4), CH)

def tribute_hall(t, X, Z, deck, variant):
    wares = ('coin_tray', 'barrel', 'ledger_stack', 'coin_tray', 'decorated_pot')
    wall_rack(t, X(8), X(12), deck + 1, Z(24), 'north', wares)
    wall_rack(t, X(16), X(20), deck + 1, Z(24), 'north', wares[1:])
    wall_rack(t, X(7), X(11), deck + 1, Z(20), 'south', wares[2:] + wares[:2])
    wall_rack(t, X(17), X(21), deck + 1, Z(20), 'south', wares[::-1])
    order_banner(t, X(10), deck + 7, Z(20), 'south')
    order_banner(t, X(18), deck + 7, Z(20), 'south')
    t.set(X(14), deck + 5, Z(23), st('soul_lantern', hanging='true'))
    t.fill(X(14), deck + 6, Z(23), X(14), Y_TOP, Z(23), CH)
    t.set(X(11) if variant == 'a' else X(17), deck + 1, Z(23), 'barrel')
    lore_lectern(t, X(21), deck + 1, Z(22), 'west', 'treasury', 'tribute', 'Tribute Roll')

CORBELS = (
    (((15, 3, 16), (18, 3, 13), (18, 3, 19), (21, 3, 16)), 'a keel fin tapers to a point under the hull'),
    (((15, 13, 3), (21, 13, 3)), 'the foot of a buttress steps out from the hull like a corbel'),
    (((3, 12, 26), (33, 12, 26), (2, 11, 8), (34, 11, 8), (27, 11, 1), (9, 11, 1)), 'the underside of a tower base steps in like a corbel'),
)


def gatehouse(variant):
    (W, H, D) = (37, CEILING - START_Y, 31)
    t = Tpl(f'vault/black_treasury/gatehouse_{variant}', W, H, D)
    (DX, DY, DZ) = (4, 6, 4)

    def X(x):
        return x + DX

    def Y(y):
        return y + DY

    def Z(z):
        return z + DZ
    (hx0, hx1, hz0, hz1) = (X(2), X(26), Z(1), Z(25))
    (deck, roof) = (Y(8), Y(22))
    hull_keel(t, hx0 - 1, hx1 + 1, hz0 - 1, hz1, deck - 1, 12)
    t.fill(hx0, deck, hz0, hx1, deck, hz1, 'polished_blackstone')
    paint(t, [(x, y, z) for x in range(hx0, hx1 + 1) for y in range(deck + 1, roof + 1) for z in (hz0, hz1)])
    paint(t, [(x, y, z) for z in range(hz0, hz1 + 1) for y in range(deck + 1, roof + 1) for x in (hx0, hx1)])
    t.air(hx0 + 1, deck + 1, hz0 + 1, hx1 - 1, roof - 1, hz1 - 1)
    t.fill(hx0 + 1, roof, hz0 + 1, hx1 - 1, roof, hz1 - 1, 'polished_blackstone')
    for x in range(hx0, hx1 + 1):
        t.set(x, roof - 3, hz0, st('polished_basalt', axis='x'))
        t.set(x, roof - 3, hz1, st('polished_basalt', axis='x'))
        t.set(x, roof, hz0 - 1, st('polished_blackstone_brick_stairs', facing='south', half='top'))
    for z in range(hz0, hz1 + 1):
        t.set(hx0, roof - 3, z, st('polished_basalt', axis='z'))
        t.set(hx1, roof - 3, z, st('polished_basalt', axis='z'))
        t.set(hx0 - 1, roof, z, st('polished_blackstone_brick_stairs', facing='east', half='top'))
        t.set(hx1 + 1, roof, z, st('polished_blackstone_brick_stairs', facing='west', half='top'))
    battlements(t, hx0 - 1, hx1 + 1, hz0 - 1, hz1, roof + 1)
    for x in range(hx0 + 3, hx1, 6):
        buttress(t, x, hz0, 0, -1, 1, 0, deck + 1, roof - 2)
        for dx in (3,):
            sx = x + dx
            if sx < hx1:
                t.set(sx, deck + 9, hz0, 'shroomlight')
                t.fill(sx, deck + 6, hz0, sx, deck + 8, hz0, 'iron_bars')
    for z in range(hz0 + 3, hz1, 6):
        if abs(z - Z(13)) > 3:
            buttress(t, hx0, z, -1, 0, 0, 1, deck + 1, roof - 2)
            buttress(t, hx1, z, 1, 0, 0, 1, deck + 1, roof - 2)
        if abs(z + 3 - Z(13)) > 2:
            for fx in (hx0, hx1):
                t.set(fx, deck + 9, z + 3, 'shroomlight')
                t.fill(fx, deck + 6, z + 3, fx, deck + 8, z + 3, 'iron_bars')
    for x in (hx0, hx1):
        t.air(x, deck + 1, Z(12), x, deck + 4, Z(14))
        t.fill(x, deck + 5, Z(11), x, deck + 5, Z(15), 'gilded_blackstone')
    t.fill(0, deck, Z(11), hx0, deck, Z(15), 'polished_blackstone')
    t.fill(hx1, deck, Z(11), W - 1, deck, Z(15), 'polished_blackstone')
    for x in (0, 2, 4, W - 1, W - 3, W - 5):
        put(t, x, deck + 1, Z(11), 'blackstone_wall')
        put(t, x, deck + 1, Z(15), 'blackstone_wall')
    for x in (7, 13, 19):
        for z in (8, 18):
            t.fill(X(x), deck + 1, Z(z), X(x), roof - 1, Z(z), 'chiseled_polished_blackstone' if variant == 'a' else B)
    t.fill(X(3), deck + 1, Z(7), X(25), roof - 1, Z(7), B)
    t.fill(X(3), deck + 1, Z(19), X(25), roof - 1, Z(19), B)
    for z in (7, 19):
        for x in (5, 21):
            t.air(X(x), deck + 1, Z(z), X(x + 1), deck + 3, Z(z))
    t.fill(X(5), deck + 4, Z(7), X(6), deck + 4, Z(7), 'gilded_blackstone')
    t.fill(X(21), deck + 4, Z(19), X(22), deck + 4, Z(19), 'gilded_blackstone')
    t.air(X(13), deck + 1, Z(19), X(15), deck + 5, Z(19))
    for x in (5, 6, 21, 22):
        for y in range(deck + 1, deck + 4):
            t.shutter(X(x), y, Z(7), 'north')
    t.marker(X(8), deck + 1, Z(4), 'barracks')
    t.marker(X(20), deck + 1, Z(4), 'barracks')
    t.fill(X(10), deck + 1, Z(2), X(18), deck + 1, Z(2), st('polished_blackstone_slab', type='top'))
    lectern(t, X(14), deck + 1, Z(3), 'south', ORDER)
    t.decor(X(11), deck + 2, Z(2), 'ledger_stack', 'south')
    t.decor(X(17), deck + 2, Z(2), 'ledger_stack', 'south')
    audit_hall(t, X, Z, deck, roof, variant)
    garrison(t, X, Z, deck, variant)
    tribute_hall(t, X, Z, deck, variant)
    for (x, z) in ((10, 13), (16, 13)):
        t.fill(X(x), Y(18), Z(z), X(x), roof - 1, Z(z), CH)
        t.set(X(x), Y(17), Z(z), st('soul_lantern', hanging='true'))
    for x in (4, 24):
        t.lamp(X(x), Y(14), Z(13))
        t.fill(X(x), Y(15), Z(13), X(x), roof - 1, Z(13), CH)
    t.lamp(X(13), roof - 1, Z(13), high=True)
    t.bell(X(13), Y(17), Z(13), 'east')
    t.fill(X(13), Y(18), Z(13), X(13), Y(20), Z(13), CH)
    t.bell_pull((X(13), Y(17), Z(13)), X(13), deck + 2, Z(8) + 1, 'south')
    t.marker(X(8), deck + 1, Z(12), 'turnkey_post')
    t.marker(X(20), deck + 1, Z(14), 'turnkey_post')
    t.marker(X(14), deck + 1, Z(10), 'turnkey_post')
    t.marker(X(14), deck + 1, Z(16), 'bailiff_post')
    t.marker(X(10), deck + 1, Z(16), 'bailiff_post')
    t.marker(X(14), deck + 1, Z(12), 'bellringer_post')
    t.marker(X(4), deck + 1, Z(13), 'route')
    t.marker(X(24), deck + 1, Z(13), 'route')
    t.marker(X(10), deck + 1, Z(22), 'route')
    t.marker(X(18), deck + 1, Z(22), 'route')
    t.marker(X(4), deck + 1, Z(12), 'entrance')
    t.box(X(3), deck + 1, Z(15), 'east', 'rescue')
    t.marker(X(14), deck + 1, Z(22), 'way_out')
    t.air(X(13), deck + 1, hz1, X(15), deck + 4, hz1)
    t.fill(X(12), deck + 5, hz1, X(16), deck + 5, hz1, 'gilded_blackstone')
    for (cx, cz) in ((hx0 + 1, hz0 + 1), (hx1 - 1, hz0 + 1)):
        tower(t, cx, cz, 3 if variant == 'a' else 4, deck - 2, roof + 8)
    for (cx, cz) in ((hx0 + 1, hz1 - 2), (hx1 - 1, hz1 - 2)):
        tower(t, cx, cz, 3, deck - 2, roof + 5, spire=variant == 'a')
    for (cx, cz) in ((X(9), Z(7)), (X(19), Z(7)), (X(9), Z(20)), (X(19), Z(20))):
        for dx in range(-2, 3):
            for dz in range(-2, 3):
                t.set(cx + dx, roof + 1, cz + dz, 'gilded_blackstone' if abs(dx) + abs(dz) == 4 else 'polished_blackstone')
        heavy_chain(t, cx, cz, roof + 2, H - 7)
        t.marker(cx, roof + 3, cz, 'chain')
        anchor(t, cx, cz, H - 6)
    beam(t, X(9), X(19), Z(7), H - 5)
    beam(t, X(9), X(19), Z(20), H - 5)
    for (cells, reason) in CORBELS:
        for (x, y, z) in cells:
            t.exempt(x, y, z, 'OVERHANG', reason)
    t.jigsaw(X(14), deck, D - 1, 'south', 'treasury_door', 'treasury_room', pool=MD + 'vault/black_treasury/vault_room', final='minecraft:polished_blackstone')
    t.jigsaw(0, deck, Z(13), 'west', 'treasury_gate', 'treasury_bridge', pool=MD + 'vault/black_treasury/bridge', final='minecraft:polished_blackstone')
    t.jigsaw(W - 1, deck, Z(13), 'east', 'treasury_gate', 'treasury_bridge', pool=MD + 'vault/black_treasury/bridge', final='minecraft:polished_blackstone')
    return t

def bridge(variant):
    (W, H, D) = (48, 18, 9)
    t = Tpl(f'vault/black_treasury/bridge_{variant}', W, H, D)
    deck = 10
    ash = ['smooth_basalt', 'basalt', 'blackstone', 'smooth_basalt', 'polished_basalt']
    for x in range(W):
        for z in range(2, 7):
            b = ash[(x * 3 + z * 5) % 5]
            if b == 'basalt' or b == 'polished_basalt':
                b = st(b, axis='y')
            t.set(x, deck, z, b)
        t.set(x, deck + 1, 2, 'blackstone_wall')
        t.set(x, deck + 1, 6, 'blackstone_wall')
        t.air(x, deck + 1, 3, x, deck + 4, 5)
    for x in range(0, W, 12):
        for dz in (2, 6):
            t.fill(x, deck - 10, dz, x + 1, deck + 3, dz, B)
            t.set(x, deck + 4, dz, st('soul_lantern', hanging='false'))
        for dx in range(2, 12):
            rise = 5 - min(dx - 2, 11 - dx)
            if x + dx < W:
                t.fill(x + dx, deck - max(rise, 1), 3, x + dx, deck - 1, 5, 'blackstone')
    if variant == 'b':
        for x in (17, 18, 33):
            t.set(x, deck, 3, AIR)
            t.set(x, deck, 6, AIR)
            t.set(x, deck + 1, 6, AIR)
    t.jigsaw(0, deck, 4, 'west', 'treasury_bridge', 'treasury_gate', final='minecraft:smooth_basalt')
    t.jigsaw(W - 1, deck, 4, 'east', 'treasury_bridge_far', 'treasury_landing', pool=MD + 'vault/black_treasury/landing', final='minecraft:smooth_basalt')
    return t

def landing(variant):
    (W, H, D) = (12, 16, 11)
    t = Tpl(f'vault/black_treasury/landing_{variant}', W, H, D)
    deck = 10
    t.fill(0, deck, 3, 2, deck, 7, 'smooth_basalt')
    t.air(0, deck + 1, 3, 1, deck + 4, 7)
    for k in range(5):
        t.fill(2 + k, deck - k, 3, 2 + k, deck - k, 7, st('blackstone_stairs', facing='west', half='bottom'))
        t.air(2 + k, deck - k + 1, 3, 2 + k, deck + 3, 7)
    t.fill(7, 5, 2, W - 1, 5, 8, 'blackstone')
    t.air(7, 6, 3, W - 1, 10, 7)
    t.set(8, 6, 2, 'blackstone_wall')
    t.fill(9, 6, 8, 9, 8, 8, st('polished_basalt', axis='y'))
    t.jigsaw(0, deck, 5, 'west', 'treasury_landing', 'treasury_bridge_far', final='minecraft:smooth_basalt')
    return t

def throne_of_ledgers(t):
    for x in (12, 20):
        t.fill(x, 10, 30, x, 12, 30, st('polished_basalt', axis='y'))
        t.set(x, 13, 30, 'gilded_blackstone')
    for x in (15, 17):
        t.fill(x, 10, 30, x, 12, 31, 'bookshelf')
    for x in (14, 18):
        t.fill(x, 10, 29, x, 11, 31, 'bookshelf')
        for z in (29, 30, 31):
            t.decor(x, 12, z, 'ledger_stack', 'north')
    t.set(16, 12, 30, st('polished_blackstone_stairs', facing='south', half='bottom'))
    t.fill(16, 11, 31, 16, 16, 31, 'chiseled_bookshelf')
    t.fill(15, 13, 31, 15, 15, 31, 'bookshelf')
    t.fill(17, 13, 31, 17, 15, 31, 'bookshelf')
    t.fill(15, 16, 31, 17, 16, 31, 'gilded_blackstone')
    t.set(16, 17, 31, 'gilded_blackstone')
    t.decor(15, 13, 30, 'ledger_stack', 'north')
    t.decor(17, 13, 30, 'ledger_stack', 'north')
    t.decor(19, 10, 31, 'coin_tray', 'north')
    t.decor(13, 10, 31, 'ledger_stack', 'north')
    lore_lectern(t, 13, 10, 29, 'north', 'treasury', 'throne', 'The Last Page')

def boss_hall_walls(t, W, H):
    for x in (1, W - 2):
        facing = 'east' if x == 1 else 'west'
        for z in range(7, 26, 6):
            t.fill(x, 9, z, x, H - 3, z, st('polished_basalt', axis='y'))
            t.set(x, H - 2, z, 'gilded_blackstone')
        for z in (10, 16, 22):
            order_banner(t, x, 16, z, facing)
        wall_rack(t, 8, 12, 9, x, facing, ('coin_tray', 'ledger_stack', 'barrel'))
        wall_rack(t, 20, 24, 9, x, facing, ('ledger_stack', 'coin_tray'))

def audit_benches(t):
    for (x0, x1) in ((6, 12), (20, 26)):
        t.fill(x0, 9, 1, x1, 9, 1, st('polished_blackstone_slab', type='top'))
        for x in range(x0, x1 + 1):
            t.decor(x, 10, 1, 'ledger_stack' if x % 3 else 'coin_tray', 'south')
            if x % 2 == 0:
                t.set(x, 9, 2, st('polished_blackstone_stairs', facing='south', half='bottom'))

def vault_room(variant):
    (W, H, D) = (33, 22, 33)
    t = Tpl(f'vault/black_treasury/vault_room_{variant}', W, H, D)
    t.fill(0, 0, 0, W - 1, H - 1, D - 1, SHELL)
    t.air(1, 1, 1, W - 2, H - 2, D - 2)
    t.fill(1, 1, 1, W - 2, 3, D - 2, 'lava')
    t.fill(1, 8, 1, W - 2, 8, D - 2, 'polished_blackstone')
    t.fill(1, 1, 1, W - 2, 8, 4, 'polished_blackstone_bricks')
    t.fill(1, 1, 28, W - 2, 8, D - 2, 'polished_blackstone_bricks')
    t.fill(1, 8, 1, W - 2, 8, 4, 'polished_blackstone')
    t.fill(1, 8, 28, W - 2, 8, D - 2, 'chiseled_polished_blackstone')
    for z in range(5, 28):
        for x in (1, 2, 3, 29, 30, 31):
            t.set(x, 8, z, 'gilded_blackstone' if (x + z) % 7 == 0 else 'polished_blackstone')
    for (i, cx) in enumerate(range(5, 28, 3)):
        for (j, cz) in enumerate(range(6, 27, 3)):
            b = 'polished_blackstone' if (i + j) % 2 else 'blackstone'
            t.fill(cx - 1, 8, cz - 1, cx + 1, 8, cz + 1, b)
            t.marker(cx, 9, cz, 'drop_floor')
    t.seed(17, 9, 0, 'south', 'netherite', 3, 4)
    for x in range(15, 18):
        for y in range(9, 13):
            if (x, y) != (17, 9):
                t.set(x, y, 0, AIR)
    for x in range(4, W - 2, 4):
        t.fill(x, H - 2, 1, x, H - 2, D - 2, 'polished_blackstone_bricks')
    for (x, z) in ((10, 16), (22, 16), (16, 10), (16, 22)):
        t.fill(x, H - 6, z, x, H - 2, z, st('chain', axis='y'))
        t.set(x, H - 7, z, st('soul_lantern', hanging='true'))
    t.lamp(16, H - 2, 16, high=True)
    t.lamp(8, H - 2, 30, high=True)
    t.lamp(24, H - 2, 30, high=True)
    t.fill(9, 9, 28, 23, 9, 31, st('polished_blackstone_slab', type='bottom'))
    t.fill(13, 9, 29, 19, 9, 31, 'polished_blackstone')
    t.set(10, 9, 30, 'polished_blackstone')
    throne_of_ledgers(t)
    t.box(8, 9, 29, 'north')
    t.box(24, 9, 29, 'north')
    t.box(6, 9, 28, 'east')
    t.box(26, 9, 28, 'west')
    t.box(10, 10, 30, 'north', 'bonus')
    t.box(16, 10, 31, 'north', 'top')
    t.marker(16, 9, 16, 'boss_post')
    lockers(t, 2, 10, D - 2, W - 3, 13, D - 2, 'north')
    boss_hall_walls(t, W, H)
    audit_benches(t)
    for (x, z) in ((4, 4), (28, 4), (4, 28), (28, 28)):
        heavy_chain(t, x, z, 9, H - 3)
        t.marker(x, 10, z, 'chain')
    t.jigsaw(16, 8, 0, 'north', 'treasury_room', 'treasury_door', final=SHELL)
    t.jigsaw(W - 1, 11, 16, 'east', 'treasury_room_side', 'treasury_skin', pool=MD + 'vault/black_treasury/skin_side', final=SHELL)
    t.jigsaw(0, 11, 16, 'west', 'treasury_room_side', 'treasury_skin', pool=MD + 'vault/black_treasury/skin_side', final=SHELL)
    t.jigsaw(16, 11, D - 1, 'south', 'treasury_room_side', 'treasury_skin_end', pool=MD + 'vault/black_treasury/skin_end', final=SHELL)
    t.jigsaw(16, 0, 16, 'down', 'treasury_room_bottom', 'treasury_keel', pool=MD + 'vault/black_treasury/vault_keel', final=SHELL)
    t.jigsaw(16, H - 1, 16, 'up', 'treasury_room_top', 'treasury_roof', pool=MD + 'vault/black_treasury/vault_roof', final=SHELL)
    return t
SKIN_DROP = 8

def wall_face(t, L, B, top):
    for x in range(L):
        for y in range(B - 2, top + 1):
            for z in (0, 1):
                t.set(x, y, z, stone(x, y, z))
    for k in range(1, SKIN_DROP - 2):
        for x in range(L):
            if k % 2 == 1 or x % 3 == 0:
                t.set(x, B - 2 - k, 0, stone(x, B - 2 - k, 0))
    for x in range(L):
        for y in (B + 7, B + 16):
            t.set(x, y, 1, st('polished_basalt', axis='x'))
        t.set(x, top, 2, st('polished_blackstone_brick_stairs', facing='north', half='top'))
    battlements(t, 0, L - 1, 2, 2, top + 1)
    for x in range(0, L):
        for z in (0, 1):
            if x % 2 == 0:
                t.set(x, top + 1, z, 'polished_blackstone_brick_wall')

def bay_slits(t, x, B, z=1):
    for y0 in (B + 3, B + 10):
        t.fill(x, y0, z, x, y0 + 3, z, 'iron_bars')
        t.set(x, y0 + 4, z, 'shroomlight')
        t.set(x, y0 + 3, 0, 'shroomlight')

def skin_side(variant):
    (L, H, D) = (35, 24 + SKIN_DROP + 4, 8)
    t = Tpl(f'vault/black_treasury/skin_side_{variant}', L, H, D)
    B = SKIN_DROP
    top = B + 23
    wall_face(t, L, B, top)
    for x in range(4, L - 1, 9):
        buttress(t, x, 1, 0, 1, 1, 0, B + 1, top - 2)
    for x in range(8, L - 3, 9):
        bay_slits(t, x, B)
    if variant == 'b':
        tower(t, 17, 5, 3, B + 8, top + 6)
    for y in (1, 3):
        t.exempt(34, y, 0, 'OVERHANG', 'the end course of the wall face steps out like a corbel')
    t.jigsaw(17, B + 12, 0, 'north', 'treasury_skin', 'treasury_room_side', final='minecraft:polished_blackstone_bricks')
    return t

def skin_end(variant):
    (L, H, D) = (49, 24 + SKIN_DROP + 16, 12)
    t = Tpl(f'vault/black_treasury/skin_end_{variant}', L, H, D)
    B = SKIN_DROP
    top = B + 23
    wall_face(t, L, B, top)
    for x in range(9, L - 8, 8):
        buttress(t, x, 1, 0, 1, 1, 0, B + 1, top - 2)
    for x in range(13, L - 10, 8):
        bay_slits(t, x, B)
    for cx in (5, L - 6):
        tower(t, cx, 5, 5 if variant == 'a' else 4, B - 2, top + 8)
    t.jigsaw(24, B + 12, 0, 'north', 'treasury_skin_end', 'treasury_room_side', final='minecraft:polished_blackstone_bricks')
    return t

def roof(variant):
    (W, H, D) = (35, CEILING - (START_Y + 5 + 24), 35)
    t = Tpl(f'vault/black_treasury/vault_roof_{variant}', W, H, D)
    for x in range(W):
        for z in range(D):
            t.set(x, 0, z, stone(x, 0, z))
    battlements(t, 0, W - 1, 0, D - 1, 1)
    for (i, (a, b)) in enumerate(((9, 25), (11, 23), (13, 21))):
        for y in range(1 + i * 4, 5 + i * 4):
            for x in range(a, b + 1):
                for z in range(a, b + 1):
                    t.set(x, y, z, stone(x, y, z))
        battlements(t, a, b, a, b, 5 + i * 4)
        for x in range(a + 2, b - 1, 4):
            t.fill(x, 2 + i * 4, a, x, 3 + i * 4, a, 'iron_bars')
            t.fill(x, 2 + i * 4, b, x, 3 + i * 4, b, 'iron_bars')
            t.set(x, 4 + i * 4, a, 'shroomlight')
            t.set(x, 4 + i * 4, b, 'shroomlight')
    tower(t, 17, 17, 3, 13, 18)
    for (x, z) in ((5, 5), (29, 5), (5, 29), (29, 29)):
        heavy_chain(t, x, z, 1, H - 7)
        anchor(t, x, z, H - 6)
    beam(t, 5, 29, 5, H - 5)
    beam(t, 5, 29, 29, H - 5)
    t.jigsaw(17, 0, 17, 'down', 'treasury_roof', 'treasury_room_top', final='minecraft:polished_blackstone_bricks')
    return t

def under(variant):
    (W, H, D) = (35, 16, 35)
    t = Tpl(f'vault/black_treasury/vault_keel_{variant}', W, H, D)
    hull_keel(t, 0, W - 1, 0, D - 1, H - 1, 12)
    t.jigsaw(17, H - 1, 17, 'up', 'treasury_keel', 'treasury_room_bottom', final='minecraft:blackstone')
    return t

def railed(t):
    for ((x, y, z), state) in t.cells.items():
        if state.split('[')[0].endswith('_wall'):
            t.exempt(x, y, z, 'BARRIER_NO_REASON', 'a battlement or deck rail over the lava sea, which Nether terrain can rise to meet on a real site')
    return t

def build():
    P = Pools()
    ruin = MD + 'vault/scorched_blackstone'
    starts = {}
    for v in 'ab':
        P.add(MD + 'vault/black_treasury/bridge', railed(bridge(v)), 1, ruin)
        P.add(MD + 'vault/black_treasury/landing', railed(landing(v)), 1, ruin)
        P.add(MD + 'vault/black_treasury/vault_room', jacket(vault_room(v), stone), 1)
        P.add(MD + 'vault/black_treasury/vault_keel', under(v), 1, ruin)
        P.add(MD + 'vault/black_treasury/vault_roof', railed(roof(v)), 1, ruin)
        P.add(MD + 'vault/black_treasury/skin_side', railed(skin_side(v)), 1, ruin)
        P.add(MD + 'vault/black_treasury/skin_end', railed(skin_end(v)), 1, ruin)
        t = railed(gatehouse(v))
        P.add(MD + 'vault/black_treasury/gatehouse', t, 1, ruin)
        starts[v] = t
    return (P, starts)
