from lib import *
from decor import *
from world import *
SHELL = MD + 'reinforced_cut_copper'
ROOF = 'waxed_oxidized_cut_copper_stairs'
ROOFS = 'waxed_oxidized_cut_copper_slab'
PAL = {'temperate': dict(base='stone_bricks', basew='stone_brick_wall', bases='stone_brick_stairs', wall='bricks', wood='oak_planks', log='oak_log', stairs='oak_stairs', slab='oak_slab', fence='oak_fence', door='oak_door', trap='oak_trapdoor'), 'cold': dict(base='deepslate_bricks', basew='deepslate_brick_wall', bases='deepslate_brick_stairs', wall='spruce_planks', wood='spruce_planks', log='spruce_log', stairs='spruce_stairs', slab='spruce_slab', fence='spruce_fence', door='spruce_door', trap='spruce_trapdoor')}
PLINTH = 14
PILINGS = 16
APPROACH = 6
LOW_TIDE_STEPS = 5
STAIR_ROWS = 44
TAX = written_book('Tide Book', 'The Counting Order', [f'book.more-doors.ledger.customs.page{i}' for i in (1, 2)])

def hall(group, variant):
    p = PAL[group]
    (W, H, D) = (31, 22, 21)
    t = Tpl(f'vault/customs_house/{group}/hall_{variant}', W, H, D)
    (x0, x1, z0, z1) = (3, 27, 3, 17)
    t.fill(x0, 0, z0, x1, 1, z1, p['base'])
    t.fill(x0 + 1, 2, z0 + 1, x1 - 1, 2, z1 - 1, p['wood'])
    wall = p['wall'] if variant == 'a' else p['wood']
    t.fill(x0, 2, z0, x1, 9, z1, wall)
    t.air(x0 + 1, 3, z0 + 1, x1 - 1, 9, z1 - 1)
    t.fill(x0 + 1, 2, z0 + 1, x1 - 1, 2, z1 - 1, p['wood'])
    t.fill(x0, 2, z0, x1, 2, z0, p['base'])
    t.fill(x0, 2, z1, x1, 2, z1, p['base'])
    t.fill(x0, 2, z0, x0, 2, z1, p['base'])
    t.fill(x1, 2, z0, x1, 2, z1, p['base'])
    t.fill(x0, 9, z0, x1, 9, z0, p['base'])
    t.fill(x0, 9, z1, x1, 9, z1, p['base'])
    t.fill(x0, 9, z0, x0, 9, z1, p['base'])
    t.fill(x1, 9, z0, x1, 9, z1, p['base'])
    for x in range(x0, x1 + 1, 6):
        t.fill(x, 3, z0, x, 8, z0, st(p['log'], axis='y') if variant == 'b' else p['base'])
        t.fill(x, 3, z1, x, 8, z1, st(p['log'], axis='y') if variant == 'b' else p['base'])
    for z in (z0, z1):
        for x in range(x0 + 3, x1, 6):
            if abs(x - 15) > 0:
                t.fill(x - 1, 5, z, x + 1, 7, z, st('glass_pane'))
    gable_x(t, x0, x1, z0, z1, 10, ROOF, ROOFS, p['base'] if variant == 'a' else p['wood'], over=1)
    for x in range(x0 + 3, x1, 6):
        t.fill(x, 10, z0 + 1, x, 10, z1 - 1, st(p['log'], axis='z'))
        t.set(x, 9, 10, st('chain', axis='y'))
        t.set(x, 8, 10, st('lantern', hanging='true'))
    t.fill(13, 3, z1, 18, 6, z1, p['base'])
    t.air(15, 3, z1, 16, 4, z1)
    door_pair(t, 15, 3, z1, p['door'], 'north')
    for x in (15, 16):
        t.exempt(x, 3, z1, 'DOOR_SAME_SPACE', 'the front doors share one space with the inside by design: the pier shutters and the stair tunnel are two more ways in')
    t.fill(13, 1, z1 + 1, 18, 2, z1 + 1, p['base'])
    t.fill(13, 1, z1 + 2, 18, 1, z1 + 2, p['base'])
    t.fill(13, 2, z1 + 2, 18, 2, z1 + 2, st(p['bases'], facing='north', half='bottom'))
    t.fill(13, 0, z1 + 3, 18, 0, z1 + 3, p['base'])
    t.fill(13, 1, z1 + 3, 18, 1, z1 + 3, st(p['bases'], facing='north', half='bottom'))
    t.air(13, 3, z0, 17, 6, z0)
    t.fill(12, 3, z0, 12, 7, z0, p['base'])
    t.fill(18, 3, z0, 18, 7, z0, p['base'])
    t.fill(12, 7, z0, 18, 7, z0, p['base'])
    for x in range(13, 18):
        for y in range(3, 7):
            t.shutter(x, y, z0, 'north')
    inspection_floor(t, p, variant)
    t.fill(10, 3, 9, 18, 3, 9, st(p['slab'], type='top'))
    t.fill(10, 4, 9, 13, 5, 9, 'iron_bars')
    t.fill(16, 4, 9, 18, 5, 9, 'iron_bars')
    t.air(14, 3, 9, 15, 3, 9)
    lectern(t, 17, 3, 11, 'north', TAX)
    t.fill(9, 3, z0 + 1, 9, 8, z1 - 1, p['wood'])
    t.air(9, 3, 11, 9, 4, 11)
    door(t, 9, 3, 11, p['door'], 'east', 'left')
    t.marker(6, 3, 10, 'barracks')
    net_store(t, p)
    harbour_office(t, p, variant)
    t.fill(19, 3, z0 + 1, 19, 8, z1 - 1, p['wood'])
    t.air(19, 3, 5, 19, 5, 6)
    t.air(19, 3, 14, 19, 5, 15)
    bonded_store(t, p, variant)
    seized_cage(t, p)
    t.fill(13, 2, 0, 17, 2, 2, p['base'])
    t.fill(13, 0, 0, 17, 1, 2, p['base'])
    t.air(20, 0, 7, 26, 2, 13)
    spiral(t, 20, 7, 2, 1, 'stone_brick_stairs', p['base'])
    t.fill(13, 15, 9, 17, 15, 11, p['base'])
    t.air(14, 16, 10, 14, 16, 10)
    for (x, z) in ((13, 9), (17, 9), (13, 11), (17, 11)):
        t.fill(x, 16, z, x, 18, z, st(p['log'], axis='y'))
    t.fill(13, 19, 9, 17, 19, 11, ROOFS)
    t.fill(14, 19, 10, 16, 19, 10, 'waxed_oxidized_cut_copper')
    t.set(15, 20, 10, 'lightning_rod')
    t.bell(15, 18, 10, 'north')
    t.fill(15, 3, 11, 15, 14, 11, p['base'])
    t.bell_pull((15, 18, 10), 15, 4, 12, 'south', top=17)
    for (x, y, z) in ((12, 11, 6), (18, 11, 6), (24, 11, 6), (6, 11, 6)):
        t.exempt(x, y, z, 'ROOM', 'a void in the roof between two beams, never meant to be entered')
    for x in (2, 28):
        t.exempt(x, 17, 10, 'OVERHANG', 'the ridge end of the roof overhangs like an eave')
    t.marker(15, 3, 12, 'turnkey_post')
    t.marker(24, 3, 5, 'turnkey_post')
    t.marker(12, 3, 6, 'bellringer_post')
    t.marker(15, 3, 6, 'route')
    t.marker(25, 3, 5, 'route')
    t.marker(11, 3, 13, 'route')
    t.marker(18, 3, 6, 'route')
    t.lamp(12, 8, 5)
    t.set(12, 9, 5, st('chain', axis='y'))
    t.lamp(18, 8, 15)
    t.set(18, 9, 15, st('chain', axis='y'))
    t.marker(15, 3, 15, 'entrance')
    only_air(t, 13, 3, 12, 17, 3, 15, 'cyan_carpet')
    t.jigsaw(15, 2, 0, 'north', 'customs_pier', 'customs_pier', pool=MD + 'vault/customs_house/pier', final=p['base'])
    t.fill(22, 0, 9, 24, 2, 11, p['base'])
    return on_plinth(t, p)

def inspection_floor(t, p, variant):
    wood = p['slab'].removesuffix('_slab')
    for (x, z) in ((13, 4), (14, 5), (15, 4), (16, 6), (17, 5), (14, 7), (11, 7)):
        t.set(x, 2, z, 'calcite')
    t.fill(10, 3, 5, 11, 3, 6, st(p['slab'], type='top'))
    t.set(10, 4, 5, st('barrel', facing='up', open='true'))
    t.decor(11, 4, 5, 'coin_tray' if variant == 'a' else 'ledger_stack', 'east')
    t.decor(10, 4, 6, 'ledger_stack' if variant == 'a' else 'coin_tray', 'east')
    t.fill(18, 3, 4, 18, 4, 4, 'barrel')
    t.set(18, 3, 5, 'barrel')
    notice(t, 17, 3, 5, 'west', wood, 'customs', 'tagged', 3)
    t.fill(10, 3, 13, 10, 3, 15, st(p['stairs'], facing='west', half='bottom'))
    notice(t, 18, 5, 12, 'west', wood, 'customs', 'tide_morning', 4)
    notice(t, 18, 5, 11, 'west', wood, 'customs', 'tide_evening', 4)

def net_store(t, p):
    t.fill(4, 3, 8, 8, 8, 8, p['wood'])
    t.air(7, 3, 8, 7, 4, 8)
    door(t, 7, 3, 8, p['door'], 'south')
    wall_rack(t, 4, 8, 3, 4, 'south', ('barrel', None, 'decorated_pot'), post=p['log'], shelf=p['slab'])
    t.fill(4, 5, 5, 4, 7, 7, 'cobweb')
    t.fill(4, 7, 6, 8, 7, 6, st(p['log'], axis='x'))
    for x in (5, 7):
        t.set(x, 6, 6, st('chain', axis='y'))
        t.set(x, 5, 6, st('dried_kelp_block'))

def harbour_office(t, p, variant):
    wood = p['slab'].removesuffix('_slab')
    t.decor(4, 5, 10, 'key_rack', 'east')
    only_air(t, 5, 3, 10, 7, 3, 12, 'cyan_carpet')
    t.fill(5, 3, 14, 7, 3, 14, st(p['slab'], type='top'))
    t.set(6, 3, 15, st(p['stairs'], facing='south', half='bottom'))
    t.decor(5, 4, 14, 'ledger_stack', 'south')
    t.set(7, 4, 14, st('candle', candles=2, lit='true'))
    lore_lectern(t, 8, 3, 15, 'west', 'customs', 'harbour', "Harbour Master's Log")
    t.fill(4, 3, 15, 4, 3, 16, 'barrel')
    t.set(4, 4, 16, 'barrel')
    notice(t, 4, 5, 12, 'east', wood, 'customs', 'tide_chart', 4)
    banner(t, 8 if variant == 'a' else 4, 6, 16, 'north', 'black', [('rhombus', 'yellow'), ('border', 'gray')])
    coat_stand(t, 8, 3, 9)

def bonded_store(t, p, variant):
    wares = ('barrel', 'ledger_stack', 'barrel') if variant == 'a' else ('ledger_stack', 'barrel', 'barrel')
    wall_rack(t, 21, 26, 3, 4, 'south', wares, post=p['log'], shelf=p['slab'])

def seized_cage(t, p):
    wood = p['slab'].removesuffix('_slab')
    t.fill(22, 3, 14, 22, 7, 16, 'iron_bars')
    t.fill(23, 3, 14, 26, 7, 14, 'iron_bars')
    t.air(22, 3, 15, 22, 4, 15)
    door(t, 22, 3, 15, p['door'], 'east')
    t.fill(23, 3, 16, 26, 3, 16, 'barrel')
    t.fill(25, 3, 15, 26, 3, 15, 'barrel')
    t.set(26, 4, 16, 'barrel')
    t.set(25, 4, 16, 'barrel')
    notice(t, 24, 3, 15, 'north', wood, 'customs', 'seized', 3)
    lore_lectern(t, 21, 3, 16, 'east', 'customs', 'seizures', 'Seizure Register')

def on_plinth(t, p):
    (W, H, D) = t.size
    base = st(p['base'])
    n = Tpl(t.path, W, H + PLINTH, D + APPROACH - 1)
    n.cells = {(x, y + PLINTH, z): s for ((x, y, z), s) in t.cells.items()}
    n.nbt = {(x, y + PLINTH, z): v for ((x, y, z), v) in t.nbt.items()}
    n.fixtures = [(f[0], (f[1][0], f[1][1] + PLINTH, f[1][2])) + tuple(f[2:]) for f in t.fixtures]
    n.exemptions = [(x, y + PLINTH, z, rule, reason) for (x, y, z, rule, reason) in t.exemptions]
    for e in t.entities:
        q = e['blockPos'].items
        n.entity(int(q[0]), int(q[1]) + PLINTH, int(q[2]), e['nbt'])
    for j in t.jigsaws:
        q = j['pos']
        n.jigsaws.append(dict(j, pos=(q[0], q[1] + PLINTH, q[2])))
    for (x, z0, z1) in [(x, 2, 18) for x in range(2, 29)] + [(x, 19, 19) for x in range(12, 19)] + [(x, 0, 1) for x in range(12, 19)]:
        for z in range(z0, z1 + 1):
            for y in range(PLINTH + 1):
                if (x, y, z) not in n.cells:
                    n.cells[x, y, z] = base
    (shaft, _, _) = stairwell('a', STAIR_ROWS)
    for ((x, y, z), s) in shaft.cells.items():
        row = y - (STAIR_ROWS - PLINTH)
        if row >= 0:
            n.cells[x + 19, row, z + 6] = base if s == st('stone_bricks') else s
    for step in range(1, LOW_TIDE_STEPS + 1):
        for x in range(13, 19):
            n.set(x, PLINTH + 1 - step, 20 + step, st(p['bases'], facing='north', half='bottom'))
            n.fill(x, 0, 20 + step, x, PLINTH - step, 20 + step, p['base'])
    door_row = PLINTH + 3
    for z in range(18, 20 + APPROACH):
        floor = door_row + max(0, z - 19)
        for x in range(12, 19):
            for y in range(floor, door_row + 12):
                n.cells.setdefault((x, y, z), AIR)
    n.jigsaw(23, 0, 10, 'down', 'customs_stairs', 'customs_stair_top', pool=MD + 'vault/customs_house/stairwell', final=p['base'])
    return n

def pier(variant):
    (W, H, D) = (11, 22 + PILINGS, 26)
    t = Tpl(f'vault/customs_house/pier_{variant}', W, H, D)
    deck = 12 + PILINGS
    t.fill(1, deck, 0, 9, deck, D - 1, 'spruce_planks')
    for z in range(0, D, 5):
        for x in (1, 9):
            t.fill(x, 0, z, x, deck + 2, z, st('spruce_log', axis='y'))
        t.fill(1, deck - 1, z, 9, deck - 1, z, st('spruce_log', axis='x'))
    t.fill(1, deck + 1, 0, 1, deck + 1, D - 1, 'spruce_fence')
    t.fill(9, deck + 1, 0, 9, deck + 1, D - 1, 'spruce_fence')
    t.air(2, deck + 1, 0, 8, deck + 4, D - 2)
    for z in range(0, D, 5):
        t.set(1, deck + 2, z, st('spruce_log', axis='y'))
        t.set(9, deck + 2, z, st('spruce_log', axis='y'))
        t.set(1, deck + 3, z, st('lantern', hanging='false'))
        t.set(9, deck + 3, z, st('lantern', hanging='false'))
    t.air(4, deck + 1, 0, 6, deck + 1, 0)
    t.set(1, deck + 1, 0, 'spruce_fence')
    t.set(9, deck + 1, 0, 'spruce_fence')
    if variant == 'a':
        t.fill(2, deck + 1, 2, 3, deck + 1, 4, 'barrel')
        t.set(2, deck + 2, 3, 'barrel')
        t.fill(7, deck + 1, 3, 7, deck + 5, 3, st('spruce_log', axis='y'))
        t.fill(7, deck + 5, 3, 7, deck + 5, 9, st('spruce_log', axis='z'))
        t.fill(7, deck + 3, 9, 7, deck + 4, 9, st('chain', axis='y'))
    else:
        t.fill(6, deck + 1, 9, 7, deck + 1, 11, 'barrel')
    for x in range(2, 9):
        for z in range(19, 25):
            if x in (2, 8) or z in (19, 24):
                for y in range(deck + 1, deck + 7):
                    t.set(x, y, z, 'waxed_oxidized_cut_copper' if (y + x + z) % 5 else 'waxed_oxidized_copper')
    t.air(4, deck + 1, 24, 6, deck + 3, 24)
    t.fill(3, deck + 1, 20, 7, deck + 1, 23, AIR)
    t.air(4, deck + 1, 19, 6, deck + 3, 19)
    t.fill(1, deck + 7, 18, 9, deck + 7, 25, 'waxed_oxidized_cut_copper_slab')
    t.fill(3, deck + 8, 20, 7, deck + 8, 23, 'waxed_oxidized_cut_copper_slab')
    t.set(5, deck + 9, 21, 'lightning_rod')
    t.fill(4, deck + 4, 19, 6, deck + 5, 19, 'glass')
    t.fill(4, deck + 4, 24, 6, deck + 5, 24, 'glass')
    t.set(5, deck + 6, 21, st('lantern', hanging='true'))
    for z in (7, 13, 18):
        t.marker(5, deck - 1, z, 'drowned_post')
    t.marker(5, deck + 1, 21, 'route')
    t.marker(5, deck + 1, 10, 'route')
    t.marker(4, deck + 1, 6, 'turnkey_post')
    t.jigsaw(5, deck, D - 1, 'south', 'customs_pier', 'customs_pier', final='minecraft:spruce_planks')
    return t

def stairwell(variant, H=STAIR_ROWS - PLINTH):
    (W, D) = (10, 10)
    t = Tpl(f'vault/customs_house/stairwell_{variant}', W, H, D)
    base = 'stone_bricks'
    t.fill(0, 0, 0, W - 1, H - 1, D - 1, base)
    t.air(1, 1, 1, 8, H - 1, 8)
    t.fill(4 - 1 + 0, 0, 3 + 0, 5, H - 1, 5, 'stone_bricks' if variant == 'a' else 'prismarine_bricks')
    t.fill(1, 0, 1, 8, 0, 8, 'smooth_stone')
    (corner, y) = spiral(t, 1, 1, 2, 15, 'stone_brick_stairs', 'smooth_stone', dy=STAIR_ROWS)
    return (t, corner, y)

def tunnel(variant):
    (W, H, D) = (16, 6, 5)
    t = Tpl(f'vault/customs_house/tunnel_{variant}', W, H, D)
    t.fill(0, 0, 0, W - 1, H - 1, D - 1, 'stone_bricks')
    t.air(0, 1, 1, W - 1, 3, 3)
    t.fill(0, 1, 1, W - 1, 1, 3, 'smooth_stone')
    t.air(0, 2, 1, W - 1, 3, 3)
    for x in range(1, W, 4):
        t.fill(x, 2, 1, x, 3, 1, 'waxed_copper_grate') if variant == 'b' else None
        t.set(x, 4, 2, st('lantern', hanging='true')) if x % 8 == 5 else None
        t.fill(x, 4, 1, x, 4, 3, 'waxed_cut_copper')
    t.fill(0, 4, 2, W - 1, 4, 2, 'waxed_cut_copper')
    t.lamp(9, 4, 2)
    t.set(5, 3, 2, st('lantern', hanging='true'))
    t.marker(7, 2, 2, 'route')
    t.marker(11, 2, 2, 'way_out')
    t.jigsaw(0, 1, 2, 'west', 'customs_tunnel_in', 'customs_tunnel_out', final='minecraft:smooth_stone')
    t.jigsaw(W - 1, 1, 2, 'east', 'customs_tunnel_end', 'customs_room', pool=MD + 'vault/customs_house/vault_room', final='minecraft:smooth_stone')
    return t

def vault_room(variant):
    (W, H, D) = (25, 10, 17)
    t = Tpl(f'vault/customs_house/vault_room_{variant}', W, H, D)
    t.fill(0, 0, 0, W - 1, H - 1, D - 1, SHELL)
    t.air(1, 1, 1, W - 2, H - 2, D - 2)
    t.fill(1, 1, 1, W - 2, 1, D - 2, 'waxed_cut_copper')
    t.fill(1, 1, 7, W - 2, 1, 9, 'smooth_stone')
    t.seed(0, 2, 8, 'east', 'copper', 2, 3)
    t.air(0, 3, 8, 0, 4, 9)
    t.air(0, 2, 9, 0, 2, 9)
    for x in range(4, W - 2, 5):
        for z in (1, D - 2):
            t.fill(x, 2, z, x, H - 2, z, 'waxed_copper_block' if variant == 'a' else 'waxed_exposed_copper')
        t.fill(x, H - 2, 1, x, H - 2, D - 2, 'waxed_cut_copper')
    for x in (9, 14, 19):
        t.set(x, H - 2, 8, 'waxed_copper_grate')
        t.fill(x - 1, H - 2, 8, x - 1, H - 2, 8, 'waxed_copper_grate')
        t.set(x + 1, H - 2, 8, 'waxed_copper_grate')
        t.marker(x, H - 3, 8, 'fluid_source')
    rows = [(5, 'a'), (10, 'a'), (15, 'b')] if variant == 'a' else [(6, 'a'), (11, 'a'), (16, 'b')]
    for (rx, _) in rows:
        for z in (3, 4, 12, 13):
            t.fill(rx, 2, z, rx + 1, 3, z, 'waxed_chiseled_copper')
    t.box(rows[0][0], 2, 5, 'south')
    t.box(rows[0][0], 2, 11, 'north')
    t.box(rows[1][0], 2, 5, 'south')
    t.box(rows[1][0], 2, 11, 'north')
    t.box(rows[2][0], 2, 5, 'south', 'bonus')
    t.fill(20, 2, 5, 20, 4, 7, 'iron_bars')
    t.fill(20, 2, 9, 20, 4, 11, 'iron_bars')
    t.fill(21, 1, 6, 23, 1, 10, 'waxed_oxidized_cut_copper')
    t.box(23, 2, 8, 'west', 'top')
    for (x, z) in ((3, 3), (3, 13), (12, 8), (22, 3), (22, 13)):
        t.set(x, H - 2, z, st('soul_lantern', hanging='true'))
    t.lamp(7, H - 2, 8, high=True)
    lockers(t, 2, 2, 1, W - 3, 5, 1, 'south')
    lockers(t, 2, 2, D - 2, W - 3, 5, D - 2, 'north')
    for (rx, _) in rows:
        t.fill(rx, 4, 3, rx, 4, 4, 'waxed_cut_copper_slab')
        t.fill(rx + 1, 4, 12, rx + 1, 4, 13, 'waxed_cut_copper_slab')
    t.jigsaw(0, 1, 8, 'west', 'customs_room', 'customs_tunnel_end', final=SHELL)
    return t

def build():
    P = Pools()
    tide = MD + 'vault/tidewashed'
    starts = {}
    for v in 'ab':
        P.add(MD + 'vault/customs_house/pier', pier(v), 1, MD + 'vault/salt_worn_timber')
        (t, corner, y) = stairwell(v)
        fix_stair(t, corner, y)
        P.add(MD + 'vault/customs_house/stairwell', t, 1, tide)
        P.add(MD + 'vault/customs_house/tunnel', tunnel(v), 1, tide)
        P.add(MD + 'vault/customs_house/vault_room', jacket(vault_room(v), 'stone_bricks'), 1, tide)
    for g in PAL:
        for v in 'ab':
            t = hall(g, v)
            P.add(MD + f'vault/customs_house/{g}/hall', t, 1, tide)
            starts[g, v] = t
    return (P, starts)

def fix_stair(t, corner, y):
    H = t.size[1]
    yy = y + STAIR_ROWS
    t.fill(1, yy, 1, 8, yy, 8, 'smooth_stone')
    t.fill(3, yy, 3, 5, yy, 5, 'stone_bricks')
    t.jigsaw(8 + 1, yy, 1 + corner[1], 'east', 'customs_tunnel_out', 'customs_tunnel_in', pool=MD + 'vault/customs_house/tunnel', final='minecraft:stone_bricks')
    t.air(9, yy + 1, 1 + corner[1] - 1, 9, yy + 3, 1 + corner[1] + 1)
    t.marker(7, yy + 1, 1 + corner[1], 'route')
    t.marker(7, yy + 1, 1 + corner[1] + 1, 'way_out')
    t.jigsaw(1 + 3 + 0, H - 1, 1 + 0 + 3, 'up', 'customs_stair_top', 'customs_stairs', final='minecraft:stone_bricks')
