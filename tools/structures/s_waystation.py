from lib import *
from decor import *
from world import *
SHELL_BLOCK = MD + 'reinforced_stone_bricks'
SHELL_DEEP = MD + 'reinforced_deepslate_bricks'
PAL = {'plains': dict(log='oak_log', planks='oak_planks', stairs='oak_stairs', slab='oak_slab', fence='oak_fence', door='oak_door', trap='oak_trapdoor', roof='spruce_stairs', roofslab='spruce_slab', roofill='spruce_planks', base='cobblestone', basestair='cobblestone_stairs', path='dirt_path', yard='coarse_dirt'), 'taiga': dict(log='spruce_log', planks='spruce_planks', stairs='spruce_stairs', slab='spruce_slab', fence='spruce_fence', door='spruce_door', trap='spruce_trapdoor', roof='dark_oak_stairs', roofslab='dark_oak_slab', roofill='dark_oak_planks', base='mossy_cobblestone', basestair='mossy_cobblestone_stairs', path='dirt_path', yard='podzol'), 'meadow': dict(log='spruce_log', planks='birch_planks', stairs='birch_stairs', slab='birch_slab', fence='spruce_fence', door='birch_door', trap='birch_trapdoor', roof='spruce_stairs', roofslab='spruce_slab', roofill='spruce_planks', base='stone_bricks', basestair='stone_brick_stairs', path='dirt_path', yard='coarse_dirt')}
STAIR_SIDES = 9
STAIR_LIGHTS = {0: (0, 2), 1: (8, 2), 2: (8, 7), 3: (0, 7)}
LEDGER = written_book('Toll Ledger', 'The Counting Order', [f'book.more-doors.ledger.waystation.page{i}' for i in (1, 2, 3)])

def yard(t, p, W, D):
    for x in range(W):
        for z in (2, 3):
            t.set(x, 0, z, st(p['path']))
    for x in range(4, W - 4):
        t.set(x, 0, 4, st(p['yard']))
        t.set(x, 0, 5, st(p['yard']))
    t.set(5, 1, 1, st(p['log'], axis='y'))
    t.set(5, 2, 1, st(p['log'], axis='y'))
    t.set(5, 3, 1, st('lantern', hanging='false'))
    (gx, gz) = (2, 8)
    t.fill(gx, 0, gz - 1, gx + 2, 0, gz + 1, st(p['base']))
    t.fill(gx, 1, gz - 1, gx, 4, gz - 1, st(p['log'], axis='y'))
    t.fill(gx, 1, gz + 1, gx, 4, gz + 1, st(p['log'], axis='y'))
    t.fill(gx, 5, gz - 1, gx, 5, gz + 1, st(p['log'], axis='z'))
    t.set(gx, 4, gz - 2, st(p['trap'], facing='north', half='top', open='true'))
    t.bell(gx, 4, gz, facing='east')
    t.bell_pull((gx, 4, gz - 1), gx, 2, gz - 2, 'north', top=5)
    t.set(gx + 2, 1, gz, st('hay_block', axis='x'))
    t.set(gx + 2, 1, gz + 1, 'barrel')
    return (gx, gz)

def walls(t, p, x0, x1, z0, z1, y0, y1):
    t.fill(x0, y0, z0, x1, y1, z1, st(p['planks']))
    t.air(x0 + 1, y0, z0 + 1, x1 - 1, y1, z1 - 1)
    for (x, z) in ((x0, z0), (x1, z0), (x0, z1), (x1, z1)):
        t.fill(x, y0, z, x, y1, z, st(p['log'], axis='y'))
    for x in range(x0, x1 + 1, 4):
        t.fill(x, y0, z0, x, y1, z0, st(p['log'], axis='y'))
        t.fill(x, y0, z1, x, y1, z1, st(p['log'], axis='y'))
    t.fill(x0, y0 - 0, z0, x1, y0 - 0, z0, st(p['log'], axis='x'))
    t.fill(x0, y0, z1, x1, y0, z1, st(p['log'], axis='x'))
    t.fill(x0, y1, z0, x1, y1, z0, st(p['log'], axis='x'))
    t.fill(x0, y1, z1, x1, y1, z1, st(p['log'], axis='x'))
    t.fill(x0, y1, z0, x0, y1, z1, st(p['log'], axis='z'))
    t.fill(x1, y1, z0, x1, y1, z1, st(p['log'], axis='z'))

def window(t, x, y, z, along='x', trap=None, out='north'):
    t.fill(x, y, z, x, y + 1, z, st('glass_pane'))
    if trap:
        d = DIR[out]
        (s1, s2) = ('west', 'east') if along == 'x' else ('north', 'south')
        a = DIR[s1]
        b = DIR[s2]
        t.set(x + d[0] + a[0], y + 1, z + d[2] + a[2], st(trap, facing=s1, half='top', open='true'))
        t.set(x + d[0] + b[0], y + 1, z + d[2] + b[2], st(trap, facing=s2, half='top', open='true'))

def cabin(name, biome, variant):
    p = PAL[biome]
    (W, H, D) = (25, 14, 22)
    t = Tpl(f'vault/waystation/{biome}/cabin_{variant}', W, H, D)
    (gx, gz) = yard(t, p, W, D)
    (x0, x1, z0, z1) = (6, 20, 8, 17)
    t.fill(x0, 0, z0, x1, 0, z1, st(p['base']))
    t.fill(x0 + 1, 1, z0 + 1, x1 - 1, 1, z1 - 1, st(p['planks']))
    t.fill(x0, 1, z0, x1, 1, z0, st(p['base']))
    t.fill(x0, 1, z1, x1, 1, z1, st(p['base']))
    t.fill(x0, 1, z0, x0, 1, z1, st(p['base']))
    t.fill(x1, 1, z0, x1, 1, z1, st(p['base']))
    walls(t, p, x0, x1, z0, z1, 2, 5)
    t.fill(x0 + 1, 2, z0 + 1, x1 - 1, 5, z1 - 1, AIR)
    if variant == 'a':
        ridge = gable_x(t, x0, x1, z0, z1, 6, p['roof'], p['roofslab'], st(p['planks']), over=1)
    else:
        ridge = gable_z(t, x0, x1, z0, z1, 6, p['roof'], p['roofslab'], st(p['planks']), over=1)
    for x in range(x0 + 2, x1 - 1, 4):
        t.fill(x, 6, z0 + 1, x, 6, z1 - 1, st(p['log'], axis='z'))
    door(t, 12, 2, z0, p['door'], 'south', 'right')
    door(t, 13, 2, z0, p['door'], 'south', 'left')
    t.fill(9, 0, 5, 16, 0, 7, st(p['base']))
    t.fill(9, 1, 6, 16, 1, 7, st(p['planks']))
    t.fill(12, 1, 5, 13, 1, 5, st(p['stairs'], facing='south', half='bottom'))
    for x in (9, 16):
        t.fill(x, 1, 6, x, 4, 6, st(p['log'], axis='y'))
    t.fill(9, 5, 6, 16, 5, 7, st(p['roofslab'], type='bottom'))
    for x in range(10, 16):
        if x not in (12, 13):
            t.set(x, 2, 6, st(p['fence']))
    window(t, 8, 3, z0, 'x', p['trap'], 'north')
    window(t, 17, 3, z0, 'x', p['trap'], 'north')
    window(t, 18, 3, z1, 'x', p['trap'], 'south')
    window(t, 8, 3, z1, 'x', p['trap'], 'south')
    window(t, 13, 3, z1, 'x', p['trap'], 'south')
    window(t, x0, 3, 12, 'z', p['trap'], 'west')
    banner(t, 12 if variant == 'a' else 13, 5, z0 - 1, 'north', 'black', [('rhombus', 'yellow'), ('border', 'gray')])
    cz = 11
    t.fill(x1, 1, cz, x1 + 1, 12, cz + 2, st(p['base']))
    t.air(x1, 2, cz + 1, x1, 3, cz + 1)
    t.set(x1, 2, cz + 1, st('campfire', lit='true', facing='west', signal_fire='false'))
    t.set(x1 - 1, 2, cz, st(p['stairs'], facing='south', half='bottom'))
    t.set(x1 - 1, 2, cz + 2, st(p['stairs'], facing='north', half='bottom'))
    clerks_corner(t, p)
    guards_table(t, p, variant)
    t.fill(x0 + 1, 2, z0 + 1, x0 + 3, 2, z0 + 1, 'barrel')
    t.set(x0 + 1, 3, z0 + 1, 'barrel')
    coat_stand(t, 11, 2, 9)
    t.set(13, 5, 11, st('lantern', hanging='true'))
    t.set(13, 6, 11, st(p['planks']))
    t.fill(7, 0, 14, 11, 0, 16, AIR)
    t.fill(7, 1, 14, 10, 1, 16, AIR)
    stair_flight(t, 7, 1, 14, 1, 0, 2, p['stairs'], width=3)
    t.fill(8, 2, 13, 11, 2, 13, st(p['fence']))
    t.set(11, 1, 16, st(p['planks']))
    t.fill(11, 2, 14, 11, 2, 16, st(p['fence']))
    cellar_hatch(t)
    t.fill(16, 2, 14, 16, 5, 16, st(p['planks']))
    t.fill(17, 2, 13, 19, 5, 13, st(p['planks']))
    door(t, 16, 2, 15, p['door'], 'west', 'left')
    guard_bunks(t, p)
    t.marker(14, 2, 9, 'turnkey_post')
    t.marker(10, 2, 10, 'turnkey_post')
    t.marker(4, 1, 8, 'bellringer_post')
    t.marker(18, 2, 15, 'barracks')
    t.marker(12, 1, 4, 'route')
    t.marker(22, 1, 7, 'route')
    t.marker(4, 1, 15, 'route')
    t.marker(13, 1, 19, 'route')
    t.marker(13, 2, 5 + 2, 'entrance')
    if variant == 'b':
        for z in (7, 18):
            t.exempt(13, 13, z, 'OVERHANG', 'the ridge end of the roof overhangs like an eave')
        t.exempt(12, 7, 9, 'ROOM', 'a void in the roof between two beams, never meant to be entered')
    t.jigsaw(14, 0, 15, 'down', 'waystation_stairs', 'waystation_cellar_top', pool=MD + 'vault/waystation/cellar', final=st(p['base']))
    t.jigsaw(0, 0, 2, 'west', 'waystation_road', 'waystation_road', pool=MD + 'vault/waystation/road', final=st(p['path']))
    t.jigsaw(W - 1, 0, 2, 'east', 'waystation_road', 'waystation_road', pool=MD + 'vault/waystation/road', final=st(p['path']))
    return t

def clerks_corner(t, p):
    wood = p['slab'].removesuffix('_slab')
    t.fill(15, 2, 9, 15, 2, 11, st(p['planks']))
    t.fill(16, 2, 11, 17, 2, 11, st(p['planks']))
    t.set(15, 3, 9, 'barrel')
    t.decor(15, 3, 10, 'coin_tray', 'west')
    t.decor(16, 3, 11, 'ledger_stack', 'north')
    t.set(17, 3, 11, st('candle', candles=2, lit='true'))
    notice(t, 14, 3, 9, 'west', wood, 'waystation', 'tolls', 3)
    t.set(16, 2, 10, st(p['slab'], type='bottom'))
    lore_lectern(t, 18, 2, 9, 'south', 'waystation', 'clerk', "Clerk's Daybook")
    t.set(19, 2, 9, 'barrel')
    t.decor(19, 4, 9, 'key_rack', 'south')
    notice(t, 19, 4, 10, 'west', wood, 'waystation', 'duty_day', 4)
    notice(t, 19, 3, 10, 'west', wood, 'waystation', 'duty_night', 4)

def guards_table(t, p, variant):
    t.fill(12, 2, 14, 14, 2, 15, st(p['slab'], type='top'))
    t.set(13, 3, 14, st('cake', bites=3 if variant == 'a' else 5))
    t.set(12, 3, 15, 'flower_pot')
    t.set(14, 3, 15, 'flower_pot')
    t.set(14, 3, 14, st('candle', candles=1, lit='false'))
    t.set(13, 2, 13, st(p['slab'], type='bottom'))
    t.set(15, 2, 13, st(p['slab'], type='bottom'))
    t.set(12, 2, 16, st(p['slab'], type='bottom'))

def cellar_hatch(t):
    for z in (15, 16):
        t.set(7, 4, z, st('iron_trapdoor', facing='east', half='bottom', open='true', powered='false', waterlogged='false'))
    t.set(7, 5, 15, st('chain', axis='y'))

def guard_bunks(t, p):
    for z in (14, 16):
        t.set(17, 2, z, st('red_bed', facing='east', part='foot', occupied='false'))
        t.set(18, 2, z, st('red_bed', facing='east', part='head', occupied='false'))
    t.set(19, 2, 16, 'barrel')
    t.set(19, 3, 16, st('lantern', hanging='false'))
    lore_lectern(t, 19, 2, 14, 'west', 'waystation', 'letter', 'Unsent Letter')

def road(variant):
    t = Tpl(f'vault/waystation/road_{variant}', 16, 3, 2)
    for x in range(16):
        for z in range(2):
            t.set(x, 0, z, 'dirt_path')
    if variant == 'b':
        for x in (3, 4, 9, 10):
            t.set(x, 0, 0, 'coarse_dirt')
            t.set(x + 1, 0, 1, 'gravel')
    t.jigsaw(0, 0, 0, 'west', 'waystation_road', 'waystation_road', pool=MD + 'vault/waystation/road', final='minecraft:dirt_path')
    t.jigsaw(15, 0, 0, 'east', 'waystation_road', 'waystation_road', pool=MD + 'vault/waystation/road', final='minecraft:dirt_path')
    return t

def road_end():
    t = Tpl('vault/waystation/road_end', 8, 3, 2)
    for x in range(8):
        for z in range(2):
            if x < 5 or (x + z) % 2 == 0:
                t.set(x, 0, z, 'dirt_path' if x < 4 else 'coarse_dirt')
    t.jigsaw(0, 0, 0, 'west', 'waystation_road', 'waystation_road', final='minecraft:dirt_path')
    return t

def cellar(variant):
    (W, H, D) = (15, 8, 13)
    t = Tpl(f'vault/waystation/cellar_{variant}', W, H, D)
    t.shell(0, 0, 0, W - 1, H - 1, D - 1, st('stone_bricks'), floor=st('cobblestone'))
    t.fill(1, 1, 1, W - 2, 1, D - 2, 'cobblestone')
    t.fill(0, H - 1, 0, W - 1, H - 1, D - 1, 'stone')
    for x in range(3, W - 1, 4):
        t.fill(x, 6, 1, x, 6, D - 2, st('stripped_spruce_log', axis='z'))
    stair_flight(t, 3, 7, 10, 1, 0, 6, 'stone_brick_stairs', width=2, clear=4)
    t.fill(1, 2, 9, 9, 6, 9, AIR)
    for x in range(3, 9):
        y = 7 - (x - 3)
        for yy in range(1, y):
            t.set(x, yy, 10, st('stone_bricks'))
            t.set(x, yy, 11, st('stone_bricks'))
    t.air(1, 2, 10, 2, 5, 11)
    t.fill(1, 2, 10, 2, 2, 11, 'barrel')
    t.fill(5, 2, 1, 9, 2, 1, st('spruce_slab', type='top'))
    lectern(t, 7, 2, 2, 'south', LEDGER)
    t.set(5, 3, 1, st('candle', candles=2, lit='true'))
    t.set(9, 3, 1, 'flower_pot')
    t.set(7, 2, 3, st('spruce_stairs', facing='north', half='bottom'))
    t.fill(1, 2, 1, 2, 2, 2, 'barrel')
    t.set(1, 3, 1, 'barrel')
    t.set(1, 3, 2, st('spruce_trapdoor', facing='north', half='bottom'))
    t.fill(12, 2, 1, 13, 3, 1, 'bookshelf')
    t.set(11, 2, 1, st('chiseled_bookshelf', facing='south'))
    if variant == 'b':
        t.fill(1, 2, 4, 1, 3, 7, 'bookshelf')
        t.fill(2, 2, 5, 3, 2, 6, st('spruce_slab', type='top'))
        t.decor(2, 3, 5, 'ledger_stack', 'east')
        t.decor(3, 3, 6, 'coin_tray', 'east')
        t.set(4, 2, 6, st('spruce_slab', type='bottom'))
        t.fill(10, 2, 8, 12, 2, 8, 'barrel')
    else:
        t.fill(1, 2, 5, 2, 2, 7, 'barrel')
        t.set(1, 3, 6, 'barrel')
        t.fill(10, 2, 9, 12, 2, 9, st('spruce_slab', type='top'))
        t.decor(10, 3, 9, 'coin_tray', 'north')
        t.decor(12, 3, 9, 'ledger_stack', 'north')
        t.set(11, 2, 8, st('spruce_slab', type='bottom'))
    t.set(4, 5, 5, st('lantern', hanging='true'))
    t.set(11, 5, 4, st('lantern', hanging='true'))
    t.air(W - 1, 2, 5, W - 1, 4, 6)
    t.lamp(11, 5, 7)
    t.marker(12, 2, 5, 'route')
    t.marker(5, 2, 7, 'route')
    t.marker(12, 2, 6, 'way_out')
    t.marker(8, 2, 6, 'way_out')
    t.jigsaw(8, H - 1, 10, 'up', 'waystation_cellar_top', 'waystation_stairs', final='minecraft:stone')
    t.jigsaw(W - 1, 1, 5, 'east', 'waystation_stair_door', 'waystation_stair_top', pool=MD + 'vault/waystation/vault_stair', final=st('stone_bricks'))
    return t

def vault_stair(variant):
    (W, D) = (9, 9)
    (bottom, top) = (1, 1 + STAIR_SIDES * 3)
    H = top + 6
    t = Tpl(f'vault/waystation/vault_stair_{variant}', W, H, D)
    t.fill(0, 0, 0, W - 1, H - 1, D - 1, 'stone_bricks')
    t.air(1, bottom + 1, 1, W - 2, H - 2, D - 2)
    t.fill(1, bottom, 1, W - 2, bottom, D - 2, 'polished_andesite' if variant == 'a' else 'polished_deepslate')
    t.fill(3, 0, 3, 5, H - 1, 5, 'stone_bricks' if variant == 'a' else 'deepslate_bricks')
    spiral(t, 1, 1, top, STAIR_SIDES, 'stone_brick_stairs', 'smooth_stone')
    for side in range(1, STAIR_SIDES):
        (x, z) = STAIR_LIGHTS[side % 4]
        t.set(x, top - side * 3 + 3, z, 'sea_lantern')
    t.air(0, top + 1, 1, 0, top + 3, 2)
    t.air(W - 1, bottom + 1, 1, W - 1, bottom + 3, 2)
    t.marker(2, top + 1, 2, 'route')
    t.marker(7, bottom + 1, 1, 'route')
    t.marker(7, bottom + 1, 2, 'way_out')
    t.jigsaw(0, top, 1, 'west', 'waystation_stair_top', 'waystation_stair_door', final=st('stone_bricks'))
    t.jigsaw(W - 1, bottom, 1, 'east', 'waystation_room_door', 'waystation_room', pool=MD + 'vault/waystation/vault_room', final=st('stone_bricks'))
    return t

def vault_room(variant):
    shell = SHELL_BLOCK if variant == 'a' else SHELL_DEEP
    (W, H, D) = (15, 7, 12)
    t = Tpl(f'vault/waystation/vault_room_{variant}', W, H, D)
    t.fill(0, 0, 0, W - 1, H - 1, D - 1, shell)
    t.air(1, 1, 1, W - 2, H - 2, D - 2)
    t.fill(1, 1, 1, W - 2, 1, D - 2, 'polished_andesite' if variant == 'a' else 'polished_deepslate')
    t.seed(0, 2, 5, 'east', 'gold', 2, 3)
    t.air(0, 3, 5, 0, 4, 6)
    t.air(0, 2, 6, 0, 2, 6)
    trim = 'stone_brick_stairs' if variant == 'a' else 'deepslate_brick_stairs'
    pillar = 'stone_bricks' if variant == 'a' else 'deepslate_bricks'
    for x in (4, 9):
        for z in (2, 9):
            t.fill(x, 2, z, x, 4, z, pillar)
            t.set(x, 5, z, pillar)
    t.fill(1, 1, 5, 12, 1, 6, 'smooth_stone')
    if variant == 'a':
        t.box(7, 2, 1, 'south')
        t.box(7, 2, 10, 'north')
        t.box(10, 2, 2, 'south', 'bonus')
        t.fill(12, 2, 4, 12, 4, 4, 'iron_bars')
        t.fill(12, 2, 7, 12, 4, 7, 'iron_bars')
        t.fill(13, 1, 4, 13, 1, 7, 'chiseled_stone_bricks')
        t.box(13, 2, 5, 'west', 'top')
    else:
        t.fill(11, 2, 1, 11, 4, 4, 'iron_bars')
        t.fill(11, 2, 7, 11, 4, 10, 'iron_bars')
        t.box(6, 2, 1, 'south')
        t.box(6, 2, 10, 'north')
        t.box(10, 2, 10, 'north', 'bonus')
        t.fill(12, 1, 3, 13, 1, 8, 'chiseled_deepslate')
        t.box(13, 2, 6, 'west', 'top')
    for (x, z) in ((2, 3), (2, 8)):
        t.set(x, 5, z, st('lantern', hanging='true'))
    t.set(11, 5, 5, st('soul_lantern', hanging='true'))
    t.lamp(7, 5, 5)
    lockers(t, 2, 2, 1, 12, 4, 1, 'south')
    lockers(t, 2, 2, 10, 12, 4, 10, 'north')
    t.jigsaw(0, 1, 5, 'west', 'waystation_room', 'waystation_room_door', final=shell)
    return t

def build():
    P = Pools()
    weather = MD + 'vault/weathered_masonry'
    road_pool = MD + 'vault/waystation/road'
    P.add(road_pool, road('a'), 3, MD + 'vault/worn_road', 'terrain_matching')
    P.add(road_pool, road('b'), 3, MD + 'vault/worn_road', 'terrain_matching')
    P.add(road_pool, road_end(), 2, MD + 'vault/worn_road', 'terrain_matching')
    c = [cellar('a'), cellar('b')]
    for x in c:
        P.add(MD + 'vault/waystation/cellar', x, 1, weather)
    for x in 'ab':
        P.add(MD + 'vault/waystation/vault_stair', vault_stair(x), 1, weather)
    v = [vault_room('a'), vault_room('b')]
    for x in v:
        P.add(MD + 'vault/waystation/vault_room', jacket(x, 'stone_bricks'), 1, weather)
    starts = {}
    for biome in PAL:
        for var in 'ab':
            t = cabin('cabin', biome, var)
            P.add(MD + f'vault/waystation/{biome}/cabin', t, 1, weather)
            starts[biome, var] = t
    return (P, starts)
