from lib import *
from decor import *
from world import *
SHELL = MD + 'reinforced_sculk_deepslate'
SEG = 32
NOTE = written_book('Keeper Notes', 'The Counting Order', [f'book.more-doors.ledger.reserve.page{i}' for i in (1, 2)])

def head(variant):
    (W, H, D) = (15, 20, 15)
    t = Tpl(f'vault/deep_reserve/head_{variant}', W, H, D)
    base = 'cobbled_deepslate'
    t.fill(2, 0, 2, 12, 0, 12, base)
    t.fill(2, 1, 2, 12, 5, 12, 'deepslate_bricks')
    t.air(3, 1, 3, 11, 5, 11)
    gable_x(t, 2, 12, 2, 12, 6, 'dark_oak_stairs', 'dark_oak_slab', st('dark_oak_planks'), over=1)
    if variant == 'b':
        for x in range(3, 8):
            t.air(x, 6, 3, x, 10, 6)
            t.air(x, 6, 2, x, 7, 2)
    t.air(7, 1, 12, 7, 3, 12)
    t.air(6, 1, 12, 6, 3, 12)
    t.air(2, 3, 7, 2, 4, 7)
    t.set(12, 3, 7, st('glass_pane'))
    t.fill(4, 0, 4, 10, 1, 10, 'polished_deepslate')
    t.air(5, 0, 5, 9, 1, 9)
    t.fill(5, 2, 5, 5, 1, 5, 'dark_oak_fence')
    for (x, z) in ((4, 4), (10, 4), (4, 10), (10, 10)):
        t.fill(x, 2, z, x, 12, z, st('dark_oak_log', axis='y'))
    t.fill(4, 13, 4, 10, 13, 4, st('dark_oak_log', axis='x'))
    t.fill(4, 13, 10, 10, 13, 10, st('dark_oak_log', axis='x'))
    t.fill(7, 13, 4, 7, 13, 10, st('dark_oak_log', axis='z'))
    t.fill(7, 3, 7, 7, 12, 7, st('chain', axis='y'))
    for y in range(0, 2):
        t.set(7, y, 9, st('ladder', facing='north'))
    t.set(7, 1, 11, st('polished_deepslate_stairs', facing='north', half='bottom'))
    t.fill(5, 2, 4, 9, 2, 4, 'dark_oak_fence')
    t.fill(4, 2, 5, 4, 2, 9, 'dark_oak_fence')
    t.fill(10, 2, 5, 10, 2, 9, 'dark_oak_fence')
    t.fill(5, 2, 10, 6, 2, 10, 'dark_oak_fence')
    t.fill(8, 2, 10, 9, 2, 10, 'dark_oak_fence')
    t.fill(3, 1, 3, 3, 2, 4, 'barrel')
    t.set(11, 1, 11, 'barrel')
    lectern(t, 11, 1, 8, 'west', NOTE)
    notice(t, 3, 3, 10, 'east', 'dark_oak', 'reserve', 'evacuate', 4)
    t.set(8, 1, 11, st('lantern', hanging='false'))
    t.set(9, 1, 3, 'barrel')
    t.set(7, 0, 10, 'polished_deepslate')
    if True:
        for x in (1, 13):
            t.exempt(x, 11, 7, 'OVERHANG', 'the ridge end of the roof overhangs like an eave')
    t.jigsaw(7, 0, 7, 'down', 'reserve_head', 'reserve_shaft_top', pool=MD + 'vault/deep_reserve/shaft_upper', final='minecraft:air')
    return t

def shaft(name, pool, variant):
    (W, H, D) = (9, SEG, 9)
    t = Tpl(f'vault/deep_reserve/shaft_{name}_{variant}', W, H, D)
    t.fill(0, 0, 0, W - 1, H - 1, D - 1, 'deepslate_bricks' if name != 'upper' else 'stone_bricks')
    t.air(2, 0, 2, 6, H - 1, 6)
    t.air(3, 0, 3, 5, H - 1, 5)
    for y in range(H):
        t.set(4, y, 6, st('ladder', facing='north'))
    t.fill(4, 0, 7, 4, H - 1, 7, 'polished_deepslate')
    for y in range(4, H, 9):
        t.fill(2, y, 2, 6, y, 2, st('dark_oak_log', axis='x'))
        t.fill(2, y, 3, 2, y, 5, st('dark_oak_log', axis='z'))
        t.fill(6, y, 3, 6, y, 5, st('dark_oak_log', axis='z'))
        t.fill(2, y, 6, 3, y, 6, st('dark_oak_log', axis='x'))
        t.fill(5, y, 6, 6, y, 6, st('dark_oak_log', axis='x'))
        t.set(2, y - 1, 2, st('soul_lantern', hanging='true'))
    if name == 'lower':
        t.fill(2, 7, 3, 3, 12, 4, 'sculk') if variant == 'b' else None
        for y in range(0, H, 5):
            t.set(6, y, 3, st('sculk_vein', west='true', down='false'))
    t.fill(2, 0, 2, 6, 0, 6, AIR)
    t.set(4, 0, 6, st('ladder', facing='north'))
    t.jigsaw(4, H - 1, 4, 'up', 'reserve_shaft_top', 'reserve_shaft_join', final='minecraft:air')
    t.jigsaw(4, 0, 4, 'down', 'reserve_shaft_join', 'reserve_shaft_top', pool=MD + pool, final='minecraft:air')
    return t

def gallery(variant):
    (W, H, D) = (47, 12, 15)
    t = Tpl(f'vault/deep_reserve/gallery_{variant}', W, H, D)
    t.fill(0, 0, 0, W - 1, H - 1, D - 1, 'deepslate_bricks')
    t.air(1, 2, 1, W - 2, H - 2, D - 2)
    t.fill(1, 1, 1, W - 2, 1, D - 2, 'deepslate_tiles')
    for x in range(3, W - 1, 6):
        for z in (1, D - 2):
            t.fill(x, 2, z, x, H - 3, z, 'polished_deepslate')
        t.fill(x, H - 2, 1, x, H - 2, D - 2, 'polished_deepslate')
        t.set(x, H - 3, 2, 'polished_deepslate')
        t.set(x, H - 3, D - 3, 'polished_deepslate')
    for x in (9, 27) if variant == 'a' else (15, 33):
        for z in (1, D - 2):
            t.fill(x, 2, z, x + 3, 5, z, 'bookshelf')
            t.fill(x, 6, z, x + 3, 7, z, 'cobbled_deepslate')
    for x in range(8, W - 3):
        for z in range(1, D - 1):
            if (x * 7 + z * 13) % 11 < (x - 4) / 7:
                t.set(x, 1, z, 'sculk')
    t.fill(16, 1, 6, 30, 1, 8, 'sculk')
    sensors = [(12, 4), (12, 10), (19, 7), (24, 3), (24, 11), (30, 7), (36, 4), (36, 10), (41, 7)]
    if variant == 'b':
        sensors = [(11, 7), (17, 3), (17, 11), (23, 7), (29, 3), (29, 11), (35, 7), (41, 4), (41, 10)]
    for (x, z) in sensors:
        t.set(x, 2, z, st('sculk_sensor', power=0, sculk_sensor_phase='inactive', waterlogged='false'))
    for (x, z) in ((22, 2), (22, 12), (38, 2), (38, 12)):
        t.set(x, 2, z, st('sculk_shrieker', can_summon='false', shrieking='false', waterlogged='false'))
        t.set(x, 1, z, 'sculk')
    for (x, z) in ((16, 2), (32, 12)):
        t.set(x, 1, z, 'sculk_catalyst')
    t.set(6, 2, 12, st('barrel', facing='up', open='true'))
    t.set(7, 2, 12, st('lantern', hanging='false'))
    t.set(6, 2, 2, st('lantern', hanging='false'))
    notice(t, 3, 4, 2, 'south', 'dark_oak', 'reserve', 'stacks', 3)
    for x in range(10, W - 3, 3):
        t.set(x, 2, 1 + x % 2 * 11 + 1, st('sculk_vein', down='true', waterlogged='false')) if t.get(x, 2, 1 + x % 2 * 11 + 1) == AIR else None
    t.lamp(8, H - 3, 7, high=True)
    t.set(8, H - 2, 7, 'polished_deepslate')
    t.lamp(38, H - 3, 7, high=True)
    t.set(38, H - 2, 7, 'polished_deepslate')
    (north, south) = (12, 30) if variant == 'a' else (20, 36)
    t.fill(north - 1, 1, 0, north + 1, 4, 0, 'polished_deepslate')
    t.fill(south - 1, 1, D - 1, south + 1, 4, D - 1, 'polished_deepslate')
    t.side_door(north, 2, 0, 'north')
    t.set(north, 3, 0, AIR)
    t.side_door(south, 2, D - 1, 'south')
    t.set(south, 3, D - 1, AIR)
    t.jigsaw(north, 1, 0, 'north', 'reserve_side', 'reserve_side_room', pool=MD + 'vault/deep_reserve/side_room', final='minecraft:polished_deepslate')
    t.jigsaw(south, 1, D - 1, 'south', 'reserve_side', 'reserve_side_room', pool=MD + 'vault/deep_reserve/side_room', final='minecraft:polished_deepslate')
    t.marker(5, 2, 7, 'entrance')
    t.box(1, 2, 7, 'east', 'rescue')
    t.marker(10, 2, 7, 'warden_post')
    t.marker(14, 2, 7, 'way_out')
    t.air(W - 1, 2, 6, W - 1, 5, 8)
    t.air(3, H - 2, 3, 5, H - 1, 5)
    for y in range(2, H):
        t.set(4, y, 6, st('ladder', facing='north'))
    for y in range(2, H - 1):
        t.set(4, y, 7, 'polished_deepslate')
    t.jigsaw(4, H - 1, 4, 'up', 'reserve_shaft_top', 'reserve_shaft_join', final='minecraft:air')
    t.jigsaw(W - 1, 1, 6, 'east', 'reserve_door', 'reserve_room', pool=MD + 'vault/deep_reserve/vault_room', final='minecraft:deepslate_tiles')
    return t

def side_room(variant):
    (W, H, D) = (9, 6, 8)
    t = Tpl(f'vault/deep_reserve/side_room_{variant}', W, H, D)
    t.fill(0, 0, 0, W - 1, H - 1, D - 1, 'deepslate_bricks')
    t.air(1, 2, 1, W - 2, H - 2, D - 2)
    t.fill(1, 1, 1, W - 2, 1, D - 2, 'polished_deepslate')
    t.air(4, 2, D - 1, 4, 3, D - 1)
    stash = {'id': MC + 'barrel', 'Items': L(10, [{'Slot': B(0), 'id': MC + 'white_wool', 'count': I(16)}, {'Slot': B(1), 'id': MC + 'snowball', 'count': I(8)}])}
    t.set(2, 2, 1, st('barrel', facing='south', open='false'), stash)
    t.fill(5, 2, 1, 6, 2, 1, 'barrel')
    t.set(6, 3, 1, 'barrel')
    if variant == 'a':
        record_stacks(t)
    else:
        survey_camp(t)
    t.set(4, 4, 3, st('soul_lantern', hanging='true'))
    for (x, z) in ((1, 1), (7, 6)):
        t.exempt(x, 2, z, 'ROOM', 'the room is behind a side door that only grows from its seed when the structure is placed')
    t.jigsaw(4, 1, D - 1, 'south', 'reserve_side_room', 'reserve_side', final='minecraft:polished_deepslate')
    return t

def record_stacks(t):
    for x in (1, 7):
        t.fill(x, 2, 2, x, 4, 5, 'bookshelf')
        t.fill(x, 4, 2, x, 4, 5, st('chiseled_bookshelf', facing='east' if x == 1 else 'west'))
    t.fill(2, 3, 2, 2, 3, 5, st('chain', axis='z'))
    t.fill(6, 3, 2, 6, 3, 5, st('chain', axis='z'))
    lore_lectern(t, 4, 2, 1, 'south', 'reserve', 'stacks', 'Stack Register')
    t.fill(5, 1, 5, 6, 1, 6, 'sculk')
    t.set(6, 2, 6, st('sculk_vein', down='true', waterlogged='false'))

def survey_camp(t):
    t.fill(1, 4, 3, 2, 4, 6, 'white_wool')
    t.set(1, 2, 4, st('brown_bed', facing='south', part='foot', occupied='false'))
    t.set(1, 2, 5, st('brown_bed', facing='south', part='head', occupied='false'))
    t.set(5, 2, 4, st('campfire', lit='false', facing='north', signal_fire='false', waterlogged='false'))
    t.set(7, 2, 2, 'cartography_table')
    lore_lectern(t, 7, 2, 3, 'west', 'reserve', 'survey', 'Survey Notes')
    t.set(7, 2, 5, 'barrel')
    t.set(7, 3, 5, st('lantern', hanging='false'))
    t.fill(1, 1, 5, 3, 1, 6, 'sculk')
    t.set(3, 2, 5, st('sculk_vein', down='true', waterlogged='false'))

def vault_room(variant):
    (W, H, D) = (25, 12, 23)
    t = Tpl(f'vault/deep_reserve/vault_room_{variant}', W, H, D)
    t.fill(0, 0, 0, W - 1, H - 1, D - 1, SHELL)
    t.air(1, 1, 1, W - 2, H - 2, D - 2)
    t.fill(1, 1, 1, W - 2, 2, D - 2, 'lava')
    t.fill(4, 2, 4, W - 5, 2, D - 5, 'deepslate_tiles')
    t.fill(4, 1, 4, W - 5, 1, D - 5, 'lava')
    t.fill(1, 2, 10, 4, 2, 12, 'polished_deepslate')
    t.fill(1, 1, 10, 4, 1, 12, 'polished_deepslate')
    t.seed(0, 3, 10, 'east', 'diamond', 3, 4)
    for y in range(3, 7):
        for z in range(10, 13):
            if (y, z) != (3, 10):
                t.set(0, y, z, AIR)
    for (x, z) in ((6, 6), (6, 16), (18, 6), (18, 16), (12, 6), (12, 16)):
        t.fill(x, 3, z, x, H - 2, z, 'polished_deepslate' if variant == 'a' else 'deepslate_bricks')
    for (x, z) in ((8, 11), (14, 8), (14, 14), (19, 11)):
        t.set(x, 1, z, 'deepslate_bricks')
        t.set(x, 2, z, 'iron_bars')
        t.marker(x, 3, z, 'fluid_source')
    t.box(8, 3, 5, 'south')
    t.box(8, 3, 17, 'north')
    t.box(15, 3, 5, 'south')
    t.box(15, 3, 17, 'north')
    t.box(10, 3, 5, 'south', 'bonus')
    t.fill(20, 3, 8, 20, 5, 10, 'iron_bars')
    t.fill(20, 3, 12, 20, 5, 14, 'iron_bars')
    t.box(20, 3, 11, 'west', 'top')
    for (x, z) in ((9, 11), (16, 11)):
        t.set(x, H - 2, z, st('soul_lantern', hanging='true'))
    t.lamp(13, H - 2, 11, high=True)
    for (x, z) in ((6, 6), (6, 16), (12, 6), (12, 16), (18, 6), (18, 16)):
        t.set(x, 3, z, 'chiseled_deepslate')
        t.set(x, H - 2, z, 'chiseled_deepslate')
    t.fill(16, 3, 4, 19, 5, 4, 'iron_bars')
    t.fill(16, 3, 18, 19, 5, 18, 'iron_bars')
    t.jigsaw(0, 2, 11, 'west', 'reserve_room', 'reserve_door', final=SHELL)
    return t

def build():
    P = Pools()
    creep = MD + 'vault/sculk_creep'
    starts = {}
    for v in 'ab':
        P.add(MD + 'vault/deep_reserve/shaft_upper', shaft('upper', 'vault/deep_reserve/shaft_mid', v), 1, MD + 'vault/weathered_masonry')
        P.add(MD + 'vault/deep_reserve/shaft_mid', shaft('mid', 'vault/deep_reserve/shaft_lower', v), 1, MD + 'vault/weathered_masonry')
        P.add(MD + 'vault/deep_reserve/shaft_lower', shaft('lower', 'vault/deep_reserve/gallery', v), 1, creep)
        P.add(MD + 'vault/deep_reserve/gallery', gallery(v), 1, creep)
        P.add(MD + 'vault/deep_reserve/side_room', side_room(v), 1)
        P.add(MD + 'vault/deep_reserve/vault_room', jacket(vault_room(v), 'deepslate_bricks'), 1, MD + 'vault/weathered_masonry')
        t = head(v)
        P.add(MD + 'vault/deep_reserve/head', t, 1)
        starts[v] = t
    return (P, starts)
