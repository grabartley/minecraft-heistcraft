from lib import *

def door(t, x, y, z, block, facing, hinge='left'):
    t.set(x, y, z, st(block, facing=facing, half='lower', hinge=hinge, open='false', powered='false'))
    t.set(x, y + 1, z, st(block, facing=facing, half='upper', hinge=hinge, open='false', powered='false'))

def door_pair(t, x, y, z, block, facing):
    low_left = facing in ('north', 'east')
    (dx, dz) = (1, 0) if facing in ('north', 'south') else (0, 1)
    door(t, x, y, z, block, facing, 'left' if low_left else 'right')
    door(t, x + dx, y, z + dz, block, facing, 'right' if low_left else 'left')

ROOF_SLOPE = 'a roof slope, not a stair anyone is meant to climb'

def roof_tread(t, x, y, z, facing, stairs):
    t.set(x, y, z, st(stairs, facing=facing, half='bottom', shape='straight'))
    for rule in ('STAIR_RISE', 'STAIR_DEAD_END', 'STAIR_HEADROOM'):
        t.exempt(x, y, z, rule, ROOF_SLOPE)

def gable_x(t, x0, x1, z0, z1, y, stairs, slab, fill, fill_end=None, over=1):
    h = 0
    (a, b) = (z0, z1)
    while a < b:
        for x in range(x0 - over, x1 + over + 1):
            roof_tread(t, x, y + h, a, 'south', stairs)
            roof_tread(t, x, y + h, b, 'north', stairs)
        if a + 1 < b - 1 or a + 1 == b - 1:
            for z in range(a + 1, b):
                t.set(x0, y + h, z, fill_end or fill)
                t.set(x1, y + h, z, fill_end or fill)
                for x in range(x0 + 1, x1):
                    t.set(x, y + h, z, AIR)
        a += 1
        b -= 1
        h += 1
    if a == b:
        for x in range(x0 - over, x1 + over + 1):
            t.set(x, y + h, a, st(slab, type='bottom'))
    return y + h

def gable_z(t, x0, x1, z0, z1, y, stairs, slab, fill, fill_end=None, over=1):
    h = 0
    (a, b) = (x0, x1)
    while a < b:
        for z in range(z0 - over, z1 + over + 1):
            roof_tread(t, a, y + h, z, 'east', stairs)
            roof_tread(t, b, y + h, z, 'west', stairs)
        for x in range(a + 1, b):
            t.set(x, y + h, z0, fill_end or fill)
            t.set(x, y + h, z1, fill_end or fill)
            for z in range(z0 + 1, z1):
                t.set(x, y + h, z, AIR)
        a += 1
        b -= 1
        h += 1
    if a == b:
        for z in range(z0 - over, z1 + over + 1):
            t.set(a, y + h, z, st(slab, type='bottom'))
    return y + h

def hanging_lantern(t, x, y, z, soul=False, chain=1):
    t.set(x, y, z, st('soul_lantern' if soul else 'lantern', hanging='true'))
    for k in range(chain):
        t.set(x, y + 1 + k, z, st('chain', axis='y'))

def stair_flight(t, x, y, z, dx, dz, n, block, width=1, wx=0, wz=1, facing=None, clear=3, fill=None):
    fc = facing or {(1, 0): 'west', (-1, 0): 'east', (0, 1): 'north', (0, -1): 'south'}[dx, dz]
    for k in range(n):
        for w in range(width):
            (cx, cy, cz) = (x + dx * k + wx * w, y - k, z + dz * k + wz * w)
            if t.inside(cx, cy, cz):
                t.set(cx, cy, cz, st(block, facing=fc, half='bottom', shape='straight'))
                for up in range(1, clear + 1):
                    if t.inside(cx, cy + up, cz):
                        t.set(cx, cy + up, cz, AIR)
                if fill and t.inside(cx, cy - 1, cz):
                    t.set(cx, cy - 1, cz, fill)

def written_book(title, author, page_keys):
    pages = L(10, [{'raw': '{"translate":"' + k + '"}'} for k in page_keys])
    return {'id': MC + 'written_book', 'count': I(1), 'components': {MC + 'written_book_content': {'title': {'raw': title}, 'author': author, 'pages': pages, 'resolved': B(1)}}}

def lectern(t, x, y, z, facing, book):
    t.set(x, y, z, st('lectern', facing=facing, has_book='true', powered='false'), {'id': MC + 'lectern', 'Book': book, 'Page': I(0)})

LORE_AUTHOR = 'The Counting Order'
LORE_KEYS = set()

def lore_book(place, slug, title, pages=2):
    root = f'book.more-doors.lore.{place}.{slug}'
    keys = [f'{root}.page{i}' for i in range(1, pages + 1)]
    LORE_KEYS.update(keys + [f'{root}.title'])
    book = written_book(title, LORE_AUTHOR, keys)
    book['components'][MC + 'custom_name'] = '{"translate":"' + root + '.title","italic":false}'
    return book

def lore_lectern(t, x, y, z, facing, place, slug, title, pages=2):
    lectern(t, x, y, z, facing, lore_book(place, slug, title, pages))

def notice(t, x, y, z, facing, wood, place, slug, lines):
    root = f'sign.more-doors.notice.{place}.{slug}'
    keys = [f'{root}.line{i}' for i in range(1, lines + 1)]
    LORE_KEYS.update(keys)
    messages = ['{"translate":"' + k + '"}' for k in keys] + ['""'] * (4 - lines)
    face = {'messages': L(8, messages), 'color': 'black', 'has_glowing_text': B(0)}
    blank = {'messages': L(8, ['""'] * 4), 'color': 'black', 'has_glowing_text': B(0)}
    t.set(x, y, z, st(f'{wood}_wall_sign', facing=facing, waterlogged='false'), {'id': MC + 'sign', 'front_text': face, 'back_text': blank, 'is_waxed': B(1)})

def coat_stand(t, x, y, z):
    worn = [{}, {}, {'id': MC + 'leather_chestplate', 'count': I(1)}, {'id': MC + 'leather_helmet', 'count': I(1)}]
    t.entity(x, y, z, {'id': MC + 'armor_stand', 'ArmorItems': L(10, worn), 'HandItems': L(10, [{}, {}])})

def missing_lore_keys(lang):
    return sorted(LORE_KEYS - lang.keys())

def banner(t, x, y, z, facing, base='black', patterns=()):
    nbt = {'id': MC + 'banner', 'patterns': L(10, [{'pattern': MC + p, 'color': c} for (p, c) in patterns])}
    t.set(x, y, z, st(f'{base}_wall_banner', facing=facing), nbt)

def ore_cart(t, x, y, z, ore):
    t.entity(x, y, z, {'id': MC + 'minecart', 'CustomDisplayTile': B(1), 'DisplayState': {'Name': MC + ore}, 'DisplayOffset': I(6)})

def wall_rack(t, a0, a1, y, fixed, facing, wares, post='polished_basalt', shelf='polished_blackstone_slab'):
    along_x = facing in ('north', 'south')

    def cell(a):
        return (a, fixed) if along_x else (fixed, a)
    for a in (a0, a1):
        (x, z) = cell(a)
        t.fill(x, y, z, x, y + 3, z, st(post, axis='y'))
    for level in (1, 3):
        for a in range(a0 + 1, a1):
            (x, z) = cell(a)
            t.set(x, y + level, z, st(shelf, type='top'))
    for (i, a) in enumerate(range(a0 + 1, a1)):
        (x, z) = cell(a)
        for (row, level) in enumerate((0, 2)):
            ware = wares[(i + row) % len(wares)]
            if ware in ('barrel', 'decorated_pot'):
                t.set(x, y + level, z, ware)
            elif ware:
                t.decor(x, y + level, z, ware, facing)

def spiral(t, ox, oz, y, sides, stairs, landing, dy=0):
    runs = [((2, 0), (1, 0), 'west', (5, 0)), ((5, 2), (0, 1), 'north', (5, 5)), ((4, 5), (-1, 0), 'east', (0, 5)), ((0, 4), (0, -1), 'south', (0, 0))]

    def put(x, yy, z, s2):
        if t.inside(x, yy + dy, z):
            t.set(x, yy + dy, z, s2)

    def land(cx, cz, yy):
        for a in range(2):
            for b in range(2):
                put(ox + cx + a, yy, oz + cz + b, landing)
    corner = (0, 0)
    land(0, 0, y)
    for i in range(sides):
        ((sx, sz), (dx, dz), fc, nxt) = runs[i % 4]
        for k in range(3):
            (wx, wz) = (0, 1) if dx else (1, 0)
            for w in range(2):
                put(ox + sx + dx * k + wx * w, y - k, oz + sz + dz * k + wz * w, st(stairs, facing=fc, half='bottom', shape='straight'))
        y -= 3
        land(nxt[0], nxt[1], y)
        corner = nxt
    return (corner, y)

def rail(t, x0, y, z0, x1, z1, block):
    t.fill(x0, y, z0, x1, y, z1, block)

def crate(t, x, y, z, a='barrel', b=None):
    t.set(x, y, z, a)
    if b:
        t.set(x, y + 1, z, b)

def lockers(t, x0, y0, z0, x1, y1, z1, out):
    for x in range(x0, x1 + 1):
        for y in range(y0, y1 + 1):
            for z in range(z0, z1 + 1):
                if t.get(x, y, z) == AIR:
                    t.set(x, y, z, st('iron_trapdoor', facing=out, half='bottom', open='true', powered='false', waterlogged='false'))

def only_air(t, x0, y0, z0, x1, y1, z1, state):
    for x in range(x0, x1 + 1):
        for y in range(y0, y1 + 1):
            for z in range(z0, z1 + 1):
                if t.get(x, y, z) == AIR:
                    t.set(x, y, z, state)

def heap(t, x, y, z, r, block, top):
    for dx in range(-r, r + 1):
        for dz in range(-r, r + 1):
            d = abs(dx) + abs(dz)
            if d <= r:
                t.set(x + dx, y, z + dz, block)
                if d <= r - 2:
                    t.set(x + dx, y + 1, z + dz, top)
