from lib import *
from decor import *
from world import *
SHELL = MD + 'reinforced_quartz'
GILT = 'waxed_cut_copper'
PAL = {'plains': dict(wall='quartz_bricks', pillar='quartz_pillar', smooth='smooth_quartz', trim='yellow_terracotta', stairs='quartz_stairs', slab='quartz_slab', base='polished_diorite', roof='yellow_terracotta', floor2='polished_andesite', door='dark_oak_door', yard='stone_bricks', staff='spruce', rug='green_carpet'), 'desert': dict(wall='smooth_sandstone', pillar='quartz_pillar', smooth='cut_sandstone', trim='orange_terracotta', stairs='smooth_sandstone_stairs', slab='smooth_sandstone_slab', base='chiseled_sandstone', roof='orange_terracotta', floor2='smooth_quartz', door='acacia_door', yard='cut_sandstone', staff='birch', rug='blue_carpet'), 'savanna': dict(wall='white_terracotta', pillar='quartz_pillar', smooth='smooth_quartz', trim='orange_terracotta', stairs='quartz_stairs', slab='quartz_slab', base='polished_granite', roof='orange_terracotta', floor2='polished_granite', door='acacia_door', yard='polished_granite', staff='acacia', rug='brown_carpet')}
(LX, LZ) = (6, 3)
(OX, OZ) = (20, 5)
(SX, SZ) = (8, 6)
RING = 12
LEDGER = written_book('Bank Rules', 'The Counting Order', [f'book.more-doors.ledger.bank.page{i}' for i in (1, 2)])

FORECOURT_Z = 24
APPROACH_CUT = 6
APPROACH_TOP = 11
def shaft_well(t, ox, oz, y0, y1):
    t.fill(ox, y0, oz, ox + 4, y1, oz + 4, 'smooth_stone')
    t.air(ox + 1, y0, oz + 1, ox + 3, y1, oz + 3)
    for y in range(y0, y1 + 1):
        t.set(ox + 1, y, oz + 2, st('ladder', facing='east'))
        t.set(ox + 3, y, oz + 2, st('chain', axis='y'))
        t.set(ox + 2, y, oz + 3, st('chain', axis='y'))

def cage_row(t, x, y0, z0, z1):
    for z in range(z0, z1 + 1):
        for y in range(y0, y0 + 3):
            t.marker(x, y, z, 'cage')

def in_shaft(x, z):
    return SX <= x <= SX + 4 and SZ <= z <= SZ + 4

def staff_deck(t, y, block, beam=None):
    for x in range(5, 30):
        for z in range(5, 14):
            if not in_shaft(x, z):
                t.set(x, y, z, beam if beam and x % 4 == 1 else block)

def queue_rails(t, p):
    for x in (9, 14, 20, 25):
        for z in (15, 17, 19):
            t.set(x, 3, z, 'dark_oak_fence')
            t.set(x, 3, z + 1, p['pillar'])

def teller_desks(t, p):
    for (x, ware) in ((8, 'coin_tray'), (13, 'ledger_stack'), (23, 'coin_tray'), (26, 'coin_tray')):
        t.set(x, 3, 13, st(p['slab'], type='top'))
        t.decor(x, 4, 13, ware, 'north')

def table(t, x0, y, z0, x1, z1, wood):
    t.fill(x0, y, z0, x1, y, z1, st(f'{wood}_slab', type='top'))

def kitchen(t, p, variant):
    wood = p['staff']
    t.fill(5, 3, 11, 7, 7, 11, f'{wood}_planks')
    t.air(6, 3, 11, 6, 4, 11)
    t.set(5, 3, 5, st('smoker', facing='south', lit='false'))
    t.set(6, 3, 5, 'barrel')
    t.set(7, 3, 5, st('smoker', facing='south', lit='false') if variant == 'b' else 'cauldron')
    for x in range(8, 12):
        t.set(x, 3, 5, 'barrel' if x % 2 else 'composter')
    t.set(9, 4, 5, 'barrel')
    table(t, 5, 3, 8, 5, 9, wood)
    t.set(5, 4, 8, st('cake', bites='3' if variant == 'a' else '5'))
    t.set(5, 4, 9, 'decorated_pot')
    t.set(6, 3, 8, st(f'{wood}_stairs', facing='east', half='bottom'))
    t.set(6, 3, 10, st(f'{wood}_stairs', facing='north', half='bottom'))
    t.set(6, 7, 7, st('lantern', hanging='true'))

def stair_to_offices(t, p):
    wood = p['staff']
    t.fill(27, 3, 5, 27, 7, 10, f'{wood}_planks')
    t.air(28, 3, 5, 29, 7, 13)
    t.set(28, 3, 13, 'barrel')
    t.set(28, 4, 13, st('lantern', hanging='false'))
    for k in range(6):
        if k:
            t.fill(28, 3, 11 - k, 29, 2 + k, 11 - k, f'{wood}_planks')
        t.fill(28, 3 + k, 11 - k, 29, 3 + k, 11 - k, st(f'{wood}_stairs', facing='north', half='bottom', shape='straight'))
    t.fill(28, 3, 5, 29, 7, 5, f'{wood}_planks')
    t.air(28, 8, 7, 29, 12, 10)
    t.air(28, 9, 6, 29, 12, 6)

def counting_room(t, p, variant):
    wood = p['staff']
    table(t, 22, 9, 9, 25, 10, wood)
    for (x, z, name) in ((22, 9, 'coin_tray'), (23, 10, 'coin_tray'), (25, 9, 'ledger_stack')):
        t.decor(x, 10, z, name, 'south')
    t.set(25, 9, 11, st(f'{wood}_stairs', facing='west' if variant == 'a' else 'north', half='bottom'))
    t.decor(26, 11, 9, 'key_rack', 'west')
    t.set(23, 12, 9, st('lantern', hanging='true'))

def managers_office(t, p, variant):
    wood = p['staff']
    t.fill(16, 7, 14, 18, 8, 14, p['trim'])
    t.fill(16, 9, 14, 18, 11, 14, st('glass_pane'))
    only_air(t, 15, 9, 8, 18, 9, 12, p['rug'])
    table(t, 15, 9, 10, 17, 10, 'dark_oak')
    t.decor(15, 10, 10, 'ledger_stack', 'north')
    t.decor(17, 10, 10, 'coin_tray', 'north')
    t.set(16, 9, 11, st('dark_oak_stairs', facing='north', half='bottom'))
    t.set(14, 9, 5, 'bookshelf')
    t.set(15, 9, 5, 'bookshelf')
    t.set(19, 9, 13, 'flower_pot')
    t.set(18, 9, 7 if variant == 'a' else 8, st('dark_oak_stairs', facing='west', half='bottom'))
    t.set(16, 12, 8, st('lantern', hanging='true'))
    lore_lectern(t, 19, 9, 11, 'west', 'bank', 'manager', "Manager's Memo")

def records_room(t, p, variant):
    t.fill(8, 9, 11, 12, 11, 11, 'bookshelf')
    t.fill(5, 9, 5, 5, 11, 10, 'bookshelf')
    t.set(10, 10, 11, 'chiseled_bookshelf')
    t.set(5, 10, 7, 'chiseled_bookshelf')
    for (x, z) in ((5, 12), (9, 13)):
        t.set(x, 9, z, 'barrel')
        t.decor(x, 10, z, 'ledger_stack', 'south')
    t.set(7, 12, 12, st('lantern', hanging='true'))
    lore_lectern(t, 7, 9, 5, 'south', 'bank', 'register', 'Transfer Register')

def back_of_house(t, p, variant):
    wood = p['staff']
    (planks, log) = (f'{wood}_planks', st(f'stripped_{wood}_log', axis='z'))
    for x in range(5, 30):
        for z in range(5, 14):
            if t.get(x, 2, z) in (MC + p['smooth'], MC + p['floor2']):
                t.set(x, 2, z, planks)
    staff_deck(t, 8, planks, log)
    staff_deck(t, 13, planks)
    t.fill(13, 9, 5, 13, 12, 13, planks)
    t.air(13, 9, 12, 13, 10, 12)
    t.fill(20, 9, 5, 20, 12, 13, planks)
    t.air(20, 9, 6, 20, 10, 6)
    t.fill(27, 9, 5, 27, 12, 13, planks)
    t.air(27, 9, 5, 27, 10, 5)
    t.fill(28, 9, 11, 29, 12, 13, planks)
    kitchen(t, p, variant)
    stair_to_offices(t, p)
    counting_room(t, p, variant)
    managers_office(t, p, variant)
    records_room(t, p, variant)
    for (x, z) in ((14, 11), (22, 11), (17, 10)):
        t.set(x, 7, z, st('lantern', hanging='true'))

def cut_approach(t):
    (W, H, D) = t.size
    t.size = (W, H, D + APPROACH_CUT)
    for z in range(FORECOURT_Z, D + APPROACH_CUT):
        floor = 3 if z < D - 3 else 2 if z == D - 2 else 1 if z == D - 1 else 1 + z - D
        for x in range(4, 31):
            for y in range(floor, APPROACH_TOP):
                t.cells.setdefault((x, y, z), AIR)

def hall(biome, variant):
    p = PAL[biome]
    (W, H, D) = (35, 26, 31)
    t = Tpl(f'vault/bank/{biome}/hall_{variant}', W, H, D)
    (x0, x1, z0, z1) = (4, 30, 4, 23)
    t.fill(x0 - 1, 0, z0 - 1, x1 + 1, 1, z1 + 1, p['base'])
    t.fill(x0, 2, z0, x1, 14, z1, p['wall'])
    t.air(x0 + 1, 3, z0 + 1, x1 - 1, 14, z1 - 1)
    for x in range(x0 + 1, x1):
        for z in range(z0 + 1, z1):
            t.set(x, 2, z, p['smooth'] if (x + z) % 2 else p['floor2'])
    t.fill(x0, 8, z0, x1, 8, z0, p['trim'])
    t.fill(x0, 8, z1, x1, 8, z1, p['trim'])
    t.fill(x0, 8, z0, x0, 8, z1, p['trim'])
    t.fill(x1, 8, z0, x1, 8, z1, p['trim'])
    t.fill(x0, 14, z0, x1, 14, z1, p['smooth'])
    t.fill(x0 - 1, 15, z0 - 1, x1 + 1, 15, z1 + 1, p['roof'])
    t.fill(x0 - 1, 15, z0 - 1, x1 + 1, 15, z0 - 1, p['smooth'])
    t.fill(x0 - 1, 15, z1 + 1, x1 + 1, 15, z1 + 1, p['smooth'])
    t.fill(x0 - 1, 15, z0 - 1, x0 - 1, 15, z1 + 1, p['smooth'])
    t.fill(x1 + 1, 15, z0 - 1, x1 + 1, 15, z1 + 1, p['smooth'])
    t.air(x0 + 1, 3, z0 + 1, x1 - 1, 13, z1 - 1)
    t.fill(x0 + 1, 14, z0 + 1, x1 - 1, 14, z1 - 1, p['roof'])
    for x in range(x0, x1 + 1, 4):
        t.fill(x, 2, z0, x, 13, z0, p['pillar'])
        t.fill(x, 2, z1, x, 13, z1, p['pillar'])
    for x in range(x0 + 2, x1, 4):
        t.fill(x, 4, z0, x, 11, z0, st('glass_pane'))
        t.fill(x, 4, z1, x, 11, z1, st('glass_pane'))
    for z in range(z0 + 2, z1, 4):
        t.fill(x0, 4, z, x0, 7, z, st('glass_pane'))
        t.fill(x1, 4, z, x1, 7, z, st('glass_pane'))
    t.fill(x0, 0, z1 + 1, x1, 1, z1 + 5, p['base'])
    t.fill(x0, 2, z1 + 1, x1, 2, z1 + 4, p['smooth'])
    t.fill(x0, 0, z1 + 6, x1, 0, z1 + 6, p['base'])
    for (rise, z) in enumerate((z1 + 7, z1 + 6, z1 + 5)):
        t.fill(x0, rise, z, x1, rise, z, st(p['stairs'], facing='north', half='bottom'))
        for x in range(x0, x1 + 1, 4):
            t.fill(x, 0, z, x, rise, z, p['base'])
    for x in range(x0, x1 + 1, 4):
        t.fill(x, 3, z1 + 4, x, 13, z1 + 4, p['pillar'])
        t.set(x, 14, z1 + 4, p['base'])
    t.fill(x0, 14, z1 + 1, x1, 14, z1 + 3, p['smooth'])
    t.fill(x0, 15, z1 + 1, x1, 15, z1 + 4, p['smooth'])
    t.fill(x0, 14, z1 + 4, x1, 14, z1 + 4, p['trim'])
    if variant == 'a':
        cx = 17
        top = 21
        for k in range(0, 14):
            (xa, xb) = (x0 - 1 + k, x1 + 1 - k)
            if xa > xb:
                break
            y = 16 + k // 2
            t.fill(xa, y, z1 + 4, xb, y, z1 + 4, p['smooth'])
            t.set(xa, y + 1, z1 + 4, st(p['stairs'], facing='east', half='bottom'))
            t.set(xb, y + 1, z1 + 4, st(p['stairs'], facing='west', half='bottom'))
        t.set(cx, 20, z1 + 5, st('black_wall_banner', facing='south'))
        t.nbt.pop((cx, 20, z1 + 5), None)
    else:
        for x in range(x0 - 1, x1 + 2):
            for z in (z0 - 1, z1 + 4):
                t.set(x, 16, z, p['smooth'] if x % 2 else p['trim'])
        for z in range(z0, z1 + 4):
            t.set(x0 - 1, 16, z, p['smooth'] if z % 2 else p['trim'])
            t.set(x1 + 1, 16, z, p['smooth'] if z % 2 else p['trim'])
        t.fill(14, 16, 8, 20, 18, 18, p['wall'])
        t.fill(15, 16, 9, 19, 18, 17, st('glass'))
        t.fill(14, 19, 8, 20, 19, 18, p['smooth'])
    for x in range(x0 + 1, x1 - 1, 6):
        if variant == 'a':
            t.set(x, 16, z0 - 1, st(p['stairs'], facing='south', half='bottom'))
    t.air(17, 3, z1, 18, 7, z1)
    t.fill(16, 3, z1, 16, 8, z1, p['pillar'])
    t.fill(19, 3, z1, 19, 8, z1, p['pillar'])
    t.fill(16, 8, z1, 19, 8, z1, p['trim'])
    t.fill(17, 5, z1, 18, 5, z1, p['trim'])
    t.fill(17, 6, z1, 18, 7, z1, st('glass_pane'))
    door_pair(t, 17, 3, z1, p['door'], 'north')
    for x in (17, 18):
        t.exempt(x, 3, z1, 'DOOR_SAME_SPACE', 'the front doors share one space with the inside by design: the roof hatch and the coal route are two more ways in')
    z = 14
    t.fill(x0 + 1, 3, z, x1 - 1, 3, z, st(p['slab'], type='top'))
    t.fill(x0 + 1, 4, z, x1 - 1, 5, z, 'iron_bars')
    t.fill(x0 + 1, 6, z, x1 - 1, 6, z, p['trim'])
    t.fill(x0 + 1, 7, z, x1 - 1, 7, z, p['wall'])
    t.air(16, 3, z, 18, 6, z)
    for x in (9, 14, 20, 25):
        t.fill(x, 3, z, x, 5, z, p['pillar'])
        t.fill(x, 3, z - 1, x, 5, z - 1, 'iron_bars')
    for x in (7, 12, 22, 27):
        t.set(x, 4, z, AIR)
        t.set(x, 3, z - 1, st('dark_oak_stairs', facing='north', half='bottom'))
        t.set(x, 3, z + 1, st('dark_oak_stairs', facing='south', half='bottom'))
    for x in (7, 12, 22, 27):
        t.decor(x, 4, z, 'teller_grille', 'south')
    teller_desks(t, p)
    t.marker(7, 3, 12, 'clerk_post')
    t.marker(12, 3, 12, 'clerk_post')
    t.marker(22, 3, 12, 'clerk_post')
    t.marker(27, 3, 12, 'clerk_post')
    t.fill(x0 + 1, 8, z, x1 - 1, 13, z, p['wall'])
    t.air(16, 7, z, 18, 11, z)
    t.fill(15, 7, z, 15, 12, z, p['pillar'])
    t.fill(19, 7, z, 19, 12, z, p['pillar'])
    t.fill(16, 12, z, 18, 12, z, p['trim'])
    for (x, side) in ((9, 'south'), (25, 'south')):
        t.fill(x, 11, 18, x, 13, 18, st('chain', axis='y'))
        t.bell(x, 10, 18, 'east')
        t.bell_pull((x, 10, 18), x, 4, 15, side)
    for (x, z2) in ((10, 21), (24, 21), (17, 18)):
        t.fill(x, 12, z2, x, 13, z2, st('chain', axis='y'))
        t.set(x, 11, z2, st('lantern', hanging='true'))
    t.lamp(20, 13, 17, high=True)
    t.lamp(7, 13, 18, high=True)
    t.lamp(26, 13, 18, high=True)
    shaft_well(t, SX, SZ, 0, 13)
    t.fill(SX, 0, SZ, SX + 4, 1, SZ, 'smooth_stone')
    t.air(SX + 4, 3, SZ + 1, SX + 4, 5, SZ + 2)
    cage_row(t, SX + 4, 3, SZ + 1, SZ + 2)
    t.fill(SX + 3, 2, SZ + 1, SX + 3, 2, SZ + 2, 'smooth_stone_slab')
    t.air(OX + 2, 0, OZ, OX + 6, 2, OZ + 1)
    t.air(OX, 0, OZ, OX + 1, 2, OZ + 1)
    t.air(OX + 5, 0, OZ + 2, OX + 6, 2, OZ + 4)
    spiral(t, OX, OZ, 2, 1, 'stone_brick_stairs', 'polished_andesite')
    t.fill(OX + 2, 3, OZ + 2, OX + 4, 3, OZ + 2, 'iron_bars')
    t.fill(OX + 4, 3, OZ + 2, OX + 4, 3, OZ + 5, 'iron_bars')
    t.fill(OX + 4, 3, OZ + 5, OX + 6, 3, OZ + 5, 'iron_bars')
    t.marker(OX - 3, 3, OZ + 1, 'way_out')
    t.marker(27, 3, 11, 'barracks')
    t.marker(13, 3, 12, 'turnkey_post')
    t.marker(19, 3, 18, 'turnkey_post')
    t.marker(10, 3, 17, 'turnkey_post')
    t.marker(17, 3, 11, 'bellringer_post')
    t.marker(17, 3, 9, 'bailiff_post')
    t.marker(17, 3, 21, 'route')
    t.marker(7, 3, 18, 'route')
    t.marker(26, 3, 16, 'route')
    t.marker(17, 3, 7, 'route')
    t.marker(24, 3, 12, 'route')
    t.marker(17, 3, 22, 'entrance')
    lectern(t, 19, 3, 11, 'south', LEDGER)
    only_air(t, 16, 3, 15, 18, 3, 22, 'red_carpet')
    t.fill(6, 3, 20, 6, 3, 21, st('dark_oak_stairs', facing='east', half='bottom'))
    for (x, z) in ((6, 19), (25, 21)):
        t.set(x, 3, z, 'flower_pot')
    queue_rails(t, p)
    t.fill(27, 3, 19, 27, 8, 22, p['wall'])
    t.fill(28, 3, 18, 29, 8, 18, p['wall'])
    t.air(27, 3, 20, 27, 5, 21)
    for z in (20, 21):
        for y in (3, 4, 5):
            t.shutter(27, y, z, 'east')
    for y in range(3, 16):
        t.set(29, y, 21, st('ladder', facing='west'))
    t.set(29, 16, 21, st('iron_trapdoor', facing='east', half='bottom', open='false'))
    t.fill(28, 9, 19, 29, 9, 22, p['wall'])
    t.set(29, 9, 21, st('ladder', facing='west'))
    back_of_house(t, p, variant)
    t.jigsaw(10, 0, 7, 'down', 'bank_hall', 'bank_level_top', pool=MD + 'vault/bank/level_gold', final='minecraft:smooth_stone')
    cut_approach(t)
    return t

def level(metal, k, variant, door_w, door_h, next_pool):
    (W, H, D) = (23, 12, 11)
    t = Tpl(f'vault/bank/level_{metal}_{variant}', W, H, D)
    wall = 'smooth_quartz' if metal != 'diamond' else 'polished_deepslate'
    t.fill(0, 0, 0, W - 1, H - 1, D - 1, 'stone_bricks')
    t.fill(0, 2, 0, W - 1, H - 1, D - 1, wall)
    t.air(1, 3, 1, W - 2, 8, D - 2)
    t.fill(1, 2, 1, W - 2, 2, D - 2, 'polished_andesite' if metal != 'diamond' else 'deepslate_tiles')
    t.fill(1, 2, 9, W - 2, 2, 9, 'smooth_stone')
    (ox, oz) = (OX - LX, OZ - LZ)
    (wx, wz) = (SX - LX, SZ - LZ)
    shaft_well(t, wx, wz, 0, H - 1)
    t.air(wx + 4, 3, wz + 1, wx + 4, 5, wz + 2)
    cage_row(t, wx + 4, 3, wz + 1, wz + 2)
    t.fill(wx + 3, 2, wz + 1, wx + 3, 2, wz + 2, 'smooth_stone_slab')
    if metal == 'diamond':
        t.fill(wx + 1, 0, wz + 1, wx + 3, 1, wz + 3, 'stone_bricks')
        t.fill(wx + 1, 2, wz + 1, wx + 3, 2, wz + 3, 'smooth_stone')
    t.air(ox, 0, oz, ox + 6, H - 1, oz + 6)
    t.fill(ox + 2, 0, oz + 2, ox + 4, H - 1, oz + 4, wall)
    spiral(t, ox, oz, 2 - RING * (k - 1), 4, 'stone_brick_stairs', 'polished_andesite', dy=RING * k)
    if metal != 'diamond':
        spiral(t, ox, oz, 2 - RING * k, 1, 'stone_brick_stairs', 'polished_andesite', dy=RING * k)
    for x in (9, 12):
        t.set(x, 8, 5, st('lantern', hanging='true'))
    t.lamp(10, 8, 8, high=True)
    t.fill(7, 3, 1, 8, 3, 1, 'polished_andesite')
    for x in (7, 13):
        t.fill(x, 3, 1, x, 7, 1, 'quartz_pillar')
    t.marker(10, 3, 3, 'route')
    t.marker(ox - 3, 3, oz + 1, 'way_out')
    (a, b) = (10 - (door_w - 1) // 2 - (0 if door_w % 2 else 0), None)
    t.air(10 - (door_w - 1) // 2 + (1 if door_w % 2 == 0 else 0) - 1 + 0, 3, D - 1, 10 + door_w // 2 + (0 if door_w % 2 else 0), 2 + door_h, D - 1)
    t.jigsaw(10, 2, D - 1, 'south', f'bank_{metal}_door', f'bank_{metal}_room', pool=MD + f'vault/bank/vault_room_{metal}', final='minecraft:smooth_stone')
    t.jigsaw(4, H - 1, 4, 'up', 'bank_level_top', 'bank_hall', final='minecraft:smooth_stone')
    if next_pool:
        t.jigsaw(4, 0, 4, 'down', 'bank_hall', 'bank_level_top', pool=MD + next_pool, final='minecraft:smooth_stone')
    if k == 1:
        t.air(W - 1, 3, 9, W - 1, 5, 9)
        for y in (3, 4, 5):
            t.shutter(W - 1, y, 9, 'east')
        t.jigsaw(W - 1, 2, 9, 'east', 'bank_coal_door', 'bank_coal', pool=MD + 'vault/bank/coal_cellar', final='minecraft:smooth_stone')
    return t

def coal_cellar(variant):
    (W, H, D) = (8, 11, 7)
    t = Tpl(f'vault/bank/coal_cellar_{variant}', W, H, D)
    t.fill(0, 0, 0, W - 1, H - 1, D - 1, 'stone_bricks')
    t.air(0, 3, 1, W - 1, 7, 5)
    t.fill(0, 2, 1, W - 1, 2, 5, 'cobblestone')
    t.fill(0, 3, 1, 0, 7, 5, 'stone_bricks')
    t.air(0, 3, 3, 0, 5, 3)
    t.fill(W - 1, 3, 1, W - 1, 7, 5, 'stone_bricks')
    t.air(W - 1, 3, 2, W - 1, 6, 4)
    t.fill(2, 3, 5, 5, 3, 5, st('smooth_stone_slab', type='bottom'))
    t.fill(3, 3, 1, 5, 4, 1, 'barrel')
    if variant == 'b':
        t.fill(2, 3, 1, 2, 3, 1, 'coal_block')
    t.set(4, 7, 3, st('lantern', hanging='true'))
    t.marker(3, 3, 3, 'route')
    t.jigsaw(0, 2, 3, 'west', 'bank_coal', 'bank_coal_door', final='minecraft:smooth_stone')
    t.jigsaw(W - 1, 2, 3, 'east', 'bank_coal_ramp', 'bank_ramp', pool=MD + 'vault/bank/coal_ramp', final='minecraft:smooth_stone')
    return t

def coal_ramp(variant):
    (W, H, D) = (17, 17, 9)
    top = 12
    last = 11
    end = W - 1
    (zl, zr, zc) = (2, 6, 4)
    t = Tpl(f'vault/bank/coal_ramp_{variant}', W, H, D)
    t.fill(0, 2, zl, 1, 7, zr, 'stone_bricks')
    t.air(0, 3, zl + 1, 1, 6, zr - 1)
    t.fill(0, 2, zl + 1, 1, 2, zr - 1, 'cobblestone')
    for k in range(top - 2):
        (x, y) = (2 + k, 3 + k)
        t.fill(x, 2, zl, x, y - 1, zr, 'stone_bricks')
        for z in range(zl + 1, zr):
            t.set(x, y, z, st('stone_brick_stairs', facing='east', half='bottom', shape='straight'))
        roofed = k < 4
        for z in (zl, zr):
            t.fill(x, y, z, x, y + 5 if roofed else top + 3, z, 'stone_bricks')
        t.air(x, y + 1, zl + 1, x, y + 4, zr - 1)
        if roofed:
            t.fill(x, y + 5, zl + 1, x, y + 5, zr - 1, 'stone_bricks')
    yard = last + 1
    t.fill(yard, 2, 0, end, top - 1, D - 1, 'stone_bricks')
    t.fill(yard, top, 1, end, top, D - 2, 'cobblestone')
    for x in range(yard + 1, end + 1):
        for z in range(1, D - 1):
            if (x * 3 + z * 5 + (variant == 'b')) % 7 == 0:
                t.set(x, top, z, 'coal_block')
            elif (x + z) % 4 == 0:
                t.set(x, top, z, 'gravel')
    t.fill(yard, top, 0, yard, top + 2, zl, 'stone_bricks')
    t.fill(yard, top, zr, yard, top + 2, D - 1, 'stone_bricks')
    t.fill(yard, top + 1, 0, end, top + 2, 0, 'stone_bricks')
    t.fill(yard, top + 1, D - 1, end, top + 2, D - 1, 'stone_bricks')
    t.fill(end, top + 1, 1, end, top + 2, 2, 'stone_bricks')
    t.fill(end, top + 1, D - 3, end, top + 2, D - 2, 'stone_bricks')
    t.air(yard, top + 1, zl + 1, yard, top + 3, zr - 1)
    t.air(end, top + 1, 3, end, top + 3, 5)
    t.fill(end, top + 3, 1, end, top + 3, D - 2, 'stone_bricks')
    t.fill(end, top, 3, end, top, 5, 'dirt_path')
    for z in (0, D - 1):
        t.set(end - 4, top + 3, z, 'stone_brick_wall')
        t.set(end - 2, top + 3, z, 'stone_brick_wall')
    t.set(end - 4, top + 4, 0, 'lantern')
    heap_z = 1 if variant == 'a' else D - 3
    t.fill(end - 4, top + 1, heap_z, end - 3, top + 1, heap_z + 1, 'coal_block')
    t.set(end - 4, top + 2, heap_z, 'coal_block')
    t.set(end - 3, top + 1, 2 if variant == 'b' else 6, 'barrel')
    t.set(end, top + 1, 4, st('rail', shape='east_west'))
    t.set(end - 4, top + 1, 4, st('rail', shape='east_west'))
    t.set(end - 3, top + 1, 4, 'hopper')
    t.jigsaw(0, 2, zc, 'west', 'bank_ramp', 'bank_coal_ramp', final='minecraft:smooth_stone')
    return t

def room(metal, variant, w, h, tops):
    (W, H, D) = (23, 10, 19)
    t = Tpl(f'vault/bank/vault_room_{metal}_{variant}', W, H, D)
    t.fill(0, 0, 0, W - 1, H - 1, D - 1, SHELL)
    t.air(1, 1, 1, W - 2, H - 2, D - 2)
    floor = {'gold': 'smooth_quartz', 'iron': 'polished_andesite', 'diamond': 'polished_deepslate'}[metal]
    t.fill(1, 1, 1, W - 2, 1, D - 2, floor)
    t.fill(10, 1, 1, 12, 1, D - 2, 'chiseled_quartz_block' if metal == 'gold' else 'smooth_stone')
    s = 11 + w // 2 if w % 2 == 0 else 11 + (w - 1) // 2
    t.seed(s, 2, 0, 'south', metal, w, h)
    for x in range(s - w + 1, s + 1):
        for y in range(2, 2 + h):
            if (x, y) != (s, 2):
                t.set(x, y, 0, AIR)
    t.air(s - w + 2, 2, 1, s, 1 + h, 1)
    for x in (4, 18):
        for z in (4, 9, 14):
            t.fill(x, 2, z, x, H - 2, z, 'quartz_pillar' if metal != 'diamond' else 'polished_deepslate')
    for (x, z) in ((7, 6), (15, 6), (7, 13), (15, 13)):
        t.set(x, H - 2, z, st('lantern', hanging='true'))
    t.lamp(11, H - 2, 9, high=True)
    n = 0
    for z in (6, 11):
        t.box(2, 2, z, 'east')
        t.box(20, 2, z, 'west')
    if metal == 'gold':
        t.box(2, 2, 15, 'east')
        t.box(20, 2, 15, 'west', 'bonus')
    elif metal == 'iron':
        t.box(2, 2, 15, 'east')
        t.box(20, 2, 15, 'west')
    else:
        t.fill(6, 2, 15, 9, 4, 15, 'iron_bars')
        t.fill(13, 2, 15, 16, 4, 15, 'iron_bars')
        t.fill(9, 1, 16, 13, 1, 17, 'chiseled_deepslate')
        t.box(11, 2, 17, 'north', 'top')
        for (x, z) in ((8, 12), (14, 12)):
            t.fill(x, 2, z, x, 7, z, 'polished_deepslate')
        for (x, z) in ((3, 16), (19, 16), (6, 17), (16, 17)):
            t.set(x, 1, z, 'waxed_copper_grate')
            t.marker(x, 2, z, 'fluid_source')
        t.jigsaw(11, 0, 9, 'down', 'bank_room_floor', 'bank_cistern_top', pool=MD + 'vault/bank/cistern', final=SHELL)
    lockers(t, 1, 3, 2, 1, 7, D - 3, 'east')
    lockers(t, W - 2, 3, 2, W - 2, 7, D - 3, 'west')
    lockers(t, 3, 2, D - 2, W - 4, 6, D - 2, 'north')
    t.jigsaw(11, 1, 0, 'north', f'bank_{metal}_room', f'bank_{metal}_door', final=SHELL)
    return t

def cistern(variant):
    (W, H, D) = (25, 8, 21)
    t = Tpl(f'vault/bank/cistern_{variant}', W, H, D)
    t.fill(0, 0, 0, W - 1, H - 1, D - 1, 'prismarine_bricks')
    t.fill(1, 1, 1, W - 2, 5, D - 2, 'water')
    t.air(1, 6, 1, W - 2, 6, D - 2)
    for x in (5, 11, 17):
        for z in (5, 13):
            t.fill(x, 1, z, x, 6, z, 'dark_prismarine' if variant == 'b' else 'prismarine_bricks')
    t.jigsaw(12, H - 1, 10, 'up', 'bank_cistern_top', 'bank_room_floor', final='minecraft:prismarine_bricks')
    return t

def build():
    P = Pools()
    w = MD + 'vault/weathered_masonry'
    starts = {}
    specs = [('gold', 1, 2, 3, 'vault/bank/level_iron'), ('iron', 2, 3, 4, 'vault/bank/level_diamond'), ('diamond', 3, 5, 5, None)]
    for v in 'ab':
        for (metal, k, dw, dh, nxt) in specs:
            P.add(MD + f'vault/bank/level_{metal}', level(metal, k, v, dw, dh, nxt), 1, w)
            P.add(MD + f'vault/bank/vault_room_{metal}', jacket(room(metal, v, dw, dh, 1), 'stone_bricks'), 1, w)
        P.add(MD + 'vault/bank/coal_cellar', coal_cellar(v), 1, w)
        P.add(MD + 'vault/bank/coal_ramp', coal_ramp(v), 1, w)
        P.add(MD + 'vault/bank/cistern', cistern(v), 1)
    for b in PAL:
        for v in 'ab':
            t = hall(b, v)
            P.add(MD + f'vault/bank/{b}/hall', t, 1)
            starts[b, v] = t
    return (P, starts)
