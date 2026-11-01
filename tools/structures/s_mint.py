from lib import *
from decor import *
from world import *
SHELL = MD + 'reinforced_iron'
PAY = written_book('Pour Log', 'The Counting Order', [f'book.more-doors.ledger.mint.page{i}' for i in (1, 2)])

def head(variant):
    (W, H, D) = (11, 11, 11)
    t = Tpl(f'vault/mint/head_{variant}', W, H, D)
    base = 'cobblestone' if variant == 'a' else 'cobbled_deepslate'
    t.fill(1, 0, 1, 9, 1, 9, base)
    t.fill(3, 0, 3, 7, 5, 7, base)
    t.air(4, 1, 4, 6, 5, 6)
    t.fill(3, 6, 3, 7, 6, 7, 'iron_bars')
    t.air(4, 6, 4, 6, 6, 6)
    t.fill(2, 7, 2, 8, 7, 8, st('polished_blackstone_slab', type='bottom'))
    t.fill(3, 7, 3, 7, 7, 7, 'polished_blackstone_bricks')
    t.fill(4, 8, 4, 6, 9, 6, 'polished_blackstone_bricks')
    t.set(5, 10, 5, st('polished_blackstone_brick_slab', type='bottom'))
    t.air(5, 8, 5, 5, 9, 5)
    t.air(5, 1, 3, 5, 2, 3)
    t.air(4, 1, 1, 6, 1, 2)
    t.set(5, 3, 3, base)
    door(t, 5, 1, 3, 'spruce_door', 'south')
    t.fill(5, 0, 5, 5, 0, 5, AIR)
    for y in range(0, 6):
        t.set(5, y, 6, base)
        t.set(5, y, 5, st('ladder', facing='north'))
    t.set(5, 5, 4, st('lantern', hanging='true'))
    t.jigsaw(5, 0, 4, 'down', 'mint_head', 'mint_vent_top', pool=MD + 'vault/mint/vent', final='minecraft:' + base)
    return t

def vent(variant):
    (W, H, D) = (7, 24, 7)
    t = Tpl(f'vault/mint/vent_{variant}', W, H, D)
    t.fill(0, 0, 0, W - 1, H - 1, D - 1, 'stone_bricks')
    t.air(2, 0, 2, 4, H - 1, 4)
    t.fill(1, 0, 1, 5, H - 1, 1, 'deepslate_bricks')
    t.fill(1, 0, 5, 5, H - 1, 5, 'deepslate_bricks')
    t.fill(1, 0, 1, 1, H - 1, 5, 'deepslate_bricks')
    t.fill(5, 0, 1, 5, H - 1, 5, 'deepslate_bricks')
    for y in range(H):
        t.set(3, y, 4, st('ladder', facing='north'))
    for y in range(4, H, 8):
        for x in (2, 4):
            t.set(x, y, 2, 'deepslate_bricks')
            t.set(x, y + 1, 2, st('soul_lantern' if variant == 'b' else 'lantern', hanging='false'))
    t.jigsaw(3, H - 1, 3, 'up', 'mint_vent_top', 'mint_head', final='minecraft:air')
    t.jigsaw(3, 0, 3, 'down', 'mint_vent_bottom', 'mint_foundry_top', pool=MD + 'vault/mint/foundry', final='minecraft:air')
    return t

def trapdoor_mould(t, x, y, z, facing):
    t.set(x, y, z, st('iron_trapdoor', facing=facing, half='bottom', open='false'))

def catwalk(t, W):
    t.fill(1, 8, 8, W - 2, 8, 9, st('polished_blackstone_slab', type='top'))
    only_air(t, 1, 8, 6, W - 2, 8, 7, st('polished_blackstone_slab', type='top'))
    t.fill(1, 9, 9, W - 2, 9, 9, 'iron_bars')
    for x in (9, 17, 25, 33):
        t.set(x, 7, 7, st('lantern', hanging='true'))

def office_stair(t, wall):
    for k in range(7):
        x = 22 + k
        t.fill(x, 2, 4, x, 1 + k, 5, wall) if k else None
        t.fill(x, 2 + k, 4, x, 2 + k, 5, st('polished_blackstone_brick_stairs', facing='east', half='bottom', shape='straight'))

def foremans_office(t, H, variant):
    (planks, y) = ('spruce_planks', 8)
    t.fill(29, y, 1, 37, y, 7, planks)
    t.fill(29, y + 5, 1, 37, y + 5, 7, planks)
    t.fill(29, y + 1, 1, 29, y + 4, 7, planks)
    t.fill(37, y + 1, 1, 37, y + 4, 7, planks)
    t.fill(30, y + 1, 7, 36, y + 4, 7, planks)
    for x in (29, 37):
        t.fill(x, 2, 6, x, H - 2, 6, 'polished_blackstone_bricks')
    for (a, b) in ((30, 31), (35, 36)):
        t.fill(a, y + 2, 7, b, y + 3, 7, st('glass_pane'))
    door(t, 33, y + 1, 7, 'spruce_door', 'south')
    only_air(t, 31, y + 1, 3, 35, y + 1, 5, 'brown_carpet')
    t.fill(32, y + 1, 3, 34, y + 1, 3, st('dark_oak_slab', type='top'))
    t.decor(32, y + 2, 3, 'ledger_stack', 'south')
    t.decor(34, y + 2, 3, 'coin_tray', 'south')
    t.set(33, y + 1, 2, st('dark_oak_stairs', facing='north' if variant == 'a' else 'west', half='bottom'))
    t.fill(35, y + 1, 1, 36, y + 2, 1, 'bookshelf')
    t.set(36, y + 2, 1, 'chiseled_bookshelf')
    t.set(30, y + 1, 1, 'barrel')
    t.decor(30, y + 2, 1, 'ledger_stack', 'south')
    t.decor(32, y + 3, 1, 'key_rack', 'south')
    t.set(33, y + 4, 4, st('lantern', hanging='true'))
    lore_lectern(t, 36, y + 1, 5, 'west', 'mint', 'foreman', "Foreman's Daybook")

def crucible(t, x, z):
    t.fill(x, 2, z, x + 2, 3, z + 2, 'cobbled_deepslate')
    t.set(x + 1, 2, z, st('blast_furnace', facing='north', lit='true'))
    t.set(x + 1, 3, z + 1, 'magma_block')
    t.set(x + 1, 4, z + 1, 'lava_cauldron')
    for (a, b) in ((0, 0), (2, 0), (0, 2), (2, 2)):
        t.set(x + a, 4, z + b, 'iron_bars')

def casting_table(t):
    t.fill(26, 2, 16, 27, 2, 20, st('smooth_stone_slab', type='top'))
    t.set(26, 3, 18, st('anvil', facing='north'))
    for (x, z) in ((26, 16), (26, 17), (26, 19), (26, 20), (27, 16), (27, 18), (27, 20)):
        trapdoor_mould(t, x, 3, z, 'west')
    t.set(25, 2, 19, st('spruce_stairs', facing='west', half='bottom'))

def mould_bench(t, x0, x1, z, facing='south'):
    t.fill(x0, 2, z, x1, 2, z, st('smooth_stone_slab', type='top'))
    for x in range(x0, x1 + 1):
        if x % 3:
            trapdoor_mould(t, x, 3, z, facing)

def assay_bench(t):
    t.fill(7, 2, 3, 11, 2, 3, st('spruce_slab', type='top'))
    t.set(7, 3, 3, st('lantern', hanging='false'))
    t.set(8, 3, 3, 'brewing_stand')
    t.set(9, 3, 3, 'light_weighted_pressure_plate')
    t.set(10, 3, 3, 'heavy_weighted_pressure_plate')
    t.decor(11, 3, 3, 'coin_tray', 'south')
    t.set(9, 2, 4, st('spruce_stairs', facing='south', half='bottom'))
    lore_lectern(t, 12, 2, 3, 'south', 'mint', 'assay', 'Assay Notes')

def fuel_store(t, variant):
    for x in range(23, 28):
        t.set(x, 2, 2, 'coal_block')
        t.set(x, 2, 3, 'coal_block' if x % 2 else 'barrel')
    t.set(25 if variant == 'a' else 24, 3, 2, 'coal_block')

def ore_bin(t, x0, z0, x1, z1, ore):
    t.fill(x0, 2, z0, x1, 2, z1, st('stripped_spruce_log', axis='x'))
    t.fill(x0 + 1, 2, z0 + 1, x1 - 1, 2, z1 - 1, ore)
    t.fill(x0 + 1, 3, z0 + 1, x1 - 1, 3, z1 - 1, ore)

def ore_line(t, variant):
    turn = 34 if variant == 'a' else 18
    t.fill(1, 2, 12, turn - 1, 2, 12, st('rail', shape='east_west'))
    t.set(turn, 2, 12, st('rail', shape='south_west'))
    t.fill(turn, 2, 13, turn, 2, 18, st('rail', shape='north_south'))
    ore_cart(t, turn, 2, 16, 'deepslate_iron_ore')
    ore_cart(t, 10, 2, 12, 'coal_ore' if variant == 'a' else 'deepslate_iron_ore')
    if variant == 'a':
        ore_bin(t, 30, 18, 33, 22, 'deepslate_iron_ore')
        ore_bin(t, 35, 18, 38, 22, 'gravel')
        heap(t, 18, 2, 21, 2, 'deepslate_iron_ore', 'cobbled_deepslate')
    else:
        ore_bin(t, 32, 18, 36, 22, 'gravel')
        ore_bin(t, 16, 19, 20, 22, 'deepslate_iron_ore')

def crew_room(t, variant):
    t.fill(1, 6, 20, 6, 9, 23, 'deepslate_bricks')
    t.fill(1, 2, 20, 1, 3, 23, 'barrel')
    t.fill(2, 2, 22, 3, 2, 22, st('spruce_slab', type='top'))
    t.set(2, 3, 22, st('cake', bites='2' if variant == 'a' else '4'))
    t.set(3, 3, 22, 'decorated_pot')
    t.set(2, 2, 21, st('spruce_stairs', facing='north', half='bottom'))
    t.set(4, 2, 23, st('spruce_stairs', facing='east', half='bottom'))
    t.set(3, 5, 21, st('lantern', hanging='true'))

def soot(t, W, D):
    for x in range(2, W - 2):
        for z in (2, 3, D - 4, D - 3):
            if (x * 31 + z * 17) % 7 < 3:
                t.set(x, 1, z, 'blackstone')
        for y in range(4, 8):
            for z in (0, D - 1):
                if (x * 7 + y * 13) % 5 == 0:
                    t.set(x, y, z, 'blackstone')
    for (x, z) in ((12, 15), (13, 15), (16, 19), (15, 19), (12, 19), (25, 14), (25, 15)):
        t.set(x, 1, z, 'smooth_basalt')

def foundry(variant):
    (W, H, D) = (41, 17, 25)
    t = Tpl(f'vault/mint/foundry_{variant}', W, H, D)
    wall = 'deepslate_bricks'
    t.fill(0, 0, 0, W - 1, H - 1, D - 1, wall)
    t.air(1, 2, 1, W - 2, H - 2, D - 2)
    t.fill(1, 1, 1, W - 2, 1, D - 2, 'polished_deepslate')
    t.fill(1, 1, 11, W - 2, 1, 13, 'stone_bricks')
    for x in range(5, W - 2, 8):
        for z in (6, 18):
            t.fill(x, 2, z, x, H - 2, z, 'polished_blackstone_bricks')
        t.fill(x, H - 2, 1, x, H - 2, D - 2, 'polished_blackstone_bricks')
    for x in range(3, W - 3):
        if x % 8 == 5:
            continue
        if x % 4 in (1, 3):
            t.set(x, 2, 1, st('blast_furnace', facing='south', lit='true'))
            t.set(x, 2, D - 2, st('blast_furnace', facing='north', lit='true'))
            t.set(x, 3, 1, 'polished_blackstone_bricks')
            t.set(x, 3, D - 2, 'polished_blackstone_bricks')
        else:
            t.set(x, 2, 1, 'magma_block')
            t.set(x, 2, D - 2, 'magma_block')
    y = 12
    t.fill(1, y, 11, W - 2, y, 13, 'polished_blackstone_bricks')
    t.fill(1, y + 1, 11, W - 2, y + 1, 11, 'polished_blackstone_bricks')
    t.fill(1, y + 1, 13, W - 2, y + 1, 13, 'polished_blackstone_bricks')
    t.fill(1, y + 1, 12, W - 2, y + 1, 12, 'lava')
    for x in range(6, W - 2, 4):
        t.fill(x, y - 1, 12, x, y - 1, 12, st('chain', axis='y'))
        t.set(x, y - 2, 12, st('lava_cauldron'))
    catwalk(t, W)
    office_stair(t, wall)
    foremans_office(t, H, variant)
    crucible(t, 13, 16)
    crucible(t, 22, 14) if variant == 'a' else crucible(t, 8, 15)
    casting_table(t)
    assay_bench(t)
    mould_bench(t, 14, 19, 3)
    mould_bench(t, 30, 35, 3, 'north')
    fuel_store(t, variant)
    ore_line(t, variant)
    t.set(16, 2, 15, 'smithing_table')
    t.set(16, 2, 4, st('anvil', facing='east'))
    t.fill(6, 2, 16, 6, 2, 17, st('water_cauldron', level='3') if variant == 'a' else 'cauldron')
    soot(t, W, D)
    for x in (10, 18, 26, 34):
        t.set(x, 10, 12, st('chain', axis='y')) if t.get(x, 10, 12) == AIR else None
    t.fill(1, 2, 19, 6, 10, 19, wall)
    t.fill(7, 2, 19, 7, 10, 23, wall)
    t.fill(1, 10, 19, 7, H - 3, 23, wall)
    t.air(4, 2, 19, 5, 4, 19)
    for x in (4, 5):
        for yy in (2, 3, 4):
            t.shutter(x, yy, 19, 'north')
    crew_room(t, variant)
    t.marker(5, 2, 21, 'barracks')
    t.air(0, 2, 11, 0, 5, 13)
    lectern(t, 12, 2, 8, 'south', PAY)
    t.decor(27, 3, 17, 'coin_tray', 'west')
    t.decor(27, 3, 19, 'coin_tray', 'west')
    t.set(13, 2, 9, 'barrel')
    t.decor(13, 3, 9, 'ledger_stack', 'north')
    t.fill(37, 6, 7, 37, 7, 7, st('chain', axis='y'))
    t.set(37, 5, 7, st('bell', facing='east', attachment='ceiling'))
    t.fixtures.append(('bell', (37, 5, 7)))
    t.bell_pull((37, 5, 7), 37, 3, 7, 'south', top=5)
    t.bell_pull((13, 5, 7), 13, 3, 7, 'south', top=5)
    t.set(13, 5, 7, st('bell', facing='east', attachment='ceiling'))
    t.fixtures.append(('bell', (13, 5, 7)))
    t.fill(13, 6, 7, 13, 7, 7, st('chain', axis='y'))
    t.lamp(14, 7 + 0, 15)
    t.set(14, 8, 15, st('chain', axis='y'))
    t.lamp(30, 7, 15)
    t.set(30, 8, 15, st('chain', axis='y'))
    t.fill(14, 9, 15, 14, 15, 15, st('chain', axis='y'))
    t.fill(30, 9, 15, 30, 15, 15, st('chain', axis='y'))
    t.lamp(38, 5, 12)
    t.fill(38, 6, 12, 38, 11, 12, st('chain', axis='y'))
    t.marker(24, 2, 11, 'route')
    t.marker(10, 2, 14, 'route')
    t.marker(35, 2, 11, 'route')
    t.marker(17, 2, 7, 'route')
    t.marker(8, 2, 10, 'turnkey_post')
    t.marker(16, 2, 9, 'turnkey_post')
    t.marker(32, 2, 10, 'turnkey_post')
    t.marker(26, 2, 11, 'bellringer_post')
    t.marker(36, 2, 8, 'bailiff_post')
    t.marker(3, 2, 7, 'entrance')
    t.box(1, 2, 6, 'east', 'rescue')
    t.marker(2, 2, 11, 'way_out')
    t.marker(7, 2, 11, 'way_out')
    t.air(2, H - 1, 2, 4, H - 1, 4)
    t.fill(2, H - 2, 2, 4, H - 2, 4, AIR)
    t.fill(3, 2, 3, 3, H - 1, 3, AIR)
    for y in range(2, H):
        t.set(3, y, 4, st('ladder', facing='north'))
    for y in range(2, H - 1):
        t.set(3, y, 5, 'deepslate_bricks')
    t.jigsaw(3, H - 1, 3, 'up', 'mint_foundry_top', 'mint_vent_bottom', final='minecraft:air')
    t.jigsaw(0, 1, 12, 'west', 'mint_adit_in', 'mint_adit_out', pool=MD + 'vault/mint/adit', final='minecraft:stone_bricks')
    t.air(W - 1, 2, 11, W - 1, 4, 12)
    t.jigsaw(W - 1, 1, 12, 'east', 'mint_room_door', 'mint_room', pool=MD + 'vault/mint/vault_room', final='minecraft:stone_bricks')
    return t

def adit(variant, far=0):
    (W, H, D) = (24, 6, 7)
    t = Tpl(f"vault/mint/adit{'_far' * far}_{variant}", W, H, D)
    t.air(0, 2, 1, W - 1, 5, 5)
    t.fill(0, 1, 1, W - 1, 1, 5, 'gravel')
    t.fill(0, 0, 2, W - 1, 0, 4, 'cobblestone')
    t.fill(0, 2, 3, W - 1, 2, 3, st('rail', shape='east_west'))
    for x in range(2, W, 6):
        t.fill(x, 2, 1, x, 4, 1, st('stripped_spruce_log', axis='y'))
        t.fill(x, 2, 5, x, 4, 5, st('stripped_spruce_log', axis='y'))
        t.fill(x, 5, 1, x, 5, 5, st('stripped_spruce_log', axis='z'))
        t.set(x, 4, 3, st('lantern', hanging='true')) if variant == 'a' or x % 12 == 2 else None
    if variant == 'b':
        t.fill(14, 2, 1, 15, 2, 2, 'cobblestone')
        t.set(14, 3, 1, 'gravel')
    t.jigsaw(W - 1, 1, 3, 'east', 'mint_adit_out', 'mint_adit_in', final='minecraft:gravel')
    if far == 2:
        t.jigsaw(0, 1, 3, 'west', 'mint_adit_next', 'mint_adit_out', pool=MD + 'vault/mint/adit_end', final='minecraft:gravel')
    else:
        t.jigsaw(0, 1, 3, 'west', 'mint_adit_in', 'mint_adit_out', pool=MD + ('vault/mint/adit_far_far' if far else 'vault/mint/adit_far'), final='minecraft:gravel')
    return t

def mouth(variant):
    (W, H, D) = (10, 8, 7)
    t = Tpl(f'vault/mint/mouth_{variant}', W, H, D)
    t.air(0, 2, 1, W - 1, 5, 5)
    t.fill(0, 1, 1, W - 1, 1, 5, 'gravel')
    for x in (W - 3, 3):
        t.fill(x, 2, 1, x, 5, 1, st('stripped_spruce_log', axis='y'))
        t.fill(x, 2, 5, x, 5, 5, st('stripped_spruce_log', axis='y'))
        t.fill(x, 6, 1, x, 6, 5, st('stripped_spruce_log', axis='z'))
    t.fill(3, 7, 2, 3, 7, 4, st('spruce_slab', type='bottom'))
    t.set(3, 5, 3, st('lantern', hanging='true'))
    for z in (0, 6):
        t.fill(1, 2, z, 1, 6, z, st('stripped_spruce_log', axis='y'))
    t.fill(1, 7, 0, 1, 7, 6, st('stripped_spruce_log', axis='z'))
    t.set(1, 6, 3, st('chain', axis='y'))
    t.set(1, 5, 3, st('lantern', hanging='true'))
    t.fill(0, 2, 0, 0, 2, 1, 'cobblestone')
    t.set(0, 3, 0, 'gravel')
    t.jigsaw(W - 1, 1, 3, 'east', 'mint_adit_out', 'mint_adit_next', final='minecraft:gravel')
    return t

def vault_room(variant):
    (W, H, D) = (25, 11, 19)
    t = Tpl(f'vault/mint/vault_room_{variant}', W, H, D)
    t.fill(0, 0, 0, W - 1, H - 1, D - 1, SHELL)
    t.air(1, 1, 1, W - 2, H - 2, D - 2)
    t.fill(1, 1, 1, W - 2, 1, D - 2, 'polished_blackstone_bricks')
    t.fill(1, 1, 8, W - 2, 1, 10, 'polished_deepslate')
    t.seed(0, 2, 8, 'east', 'iron', 2, 3)
    t.air(0, 3, 8, 0, 4, 9)
    t.air(0, 2, 9, 0, 2, 9)
    for x in range(3, W - 1, 4):
        t.fill(x, H - 2, 1, x, H - 2, D - 2, 'polished_blackstone_bricks')
        for z in (1, D - 2):
            t.fill(x, 2, z, x, H - 3, z, 'polished_blackstone_bricks')
    for (x, z) in ((21, 5), (21, 13), (16, 5), (16, 13), (11, 5), (11, 13), (22, 9)):
        t.set(x, H - 2, z, st('iron_bars'))
        t.marker(x, H - 3, z, 'fluid_source')
    for (x, z) in ((6, 4), (6, 14), (11, 4 + 0), (11, 14)):
        if (x, z) in ((11, 5), (11, 13)):
            continue
        t.fill(x, 2, z, x + 1, 2, z + 1, 'polished_blackstone_bricks')
        t.set(x, 3, z, st('anvil', facing='north'))
        t.set(x + 1, 3, z + 1, 'stonecutter')
        t.fill(x, 4, z, x, H - 3, z, st('chain', axis='y'))
    t.box(9, 2, 1 + 1, 'south')
    t.box(9, 2, D - 3, 'north')
    t.box(14, 2, 2, 'south')
    t.box(14, 2, D - 3, 'north')
    t.box(19, 2, 2, 'south', 'bonus')
    t.box(19, 2, D - 3, 'north')
    t.fill(21, 2, 6, 21, 4, 8, 'iron_bars')
    t.fill(21, 2, 10, 21, 4, 12, 'iron_bars')
    t.fill(22, 1, 7, 23, 1, 11, 'chiseled_polished_blackstone')
    t.box(23, 2, 9, 'west', 'top')
    for (x, z) in ((4, 9), (12, 9), (18, 9)):
        t.set(x, H - 3, z, st('lantern', hanging='true'))
        t.set(x, H - 2, z, st('chain', axis='y'))
    t.lamp(8, H - 2, 9, high=True)
    lockers(t, 2, 3, 1, W - 3, 6, 1, 'south')
    lockers(t, 2, 3, D - 2, W - 3, 6, D - 2, 'north')
    lockers(t, W - 2, 3, 2, W - 2, 6, D - 3, 'west')
    for z in (3, D - 4):
        for x in range(5, 20, 7):
            if t.get(x, 2, z) == AIR:
                t.fill(x, 2, z, x + 1, 2, z, st('polished_blackstone_slab', type='top'))
                t.decor(x, 3, z, 'coin_tray', 'north' if z == 3 else 'south')
                t.decor(x + 1, 3, z, 'ledger_stack', 'north' if z == 3 else 'south')
    t.jigsaw(0, 1, 8, 'west', 'mint_room', 'mint_room_door', final=SHELL)
    t.jigsaw(12, H - 1, 9, 'up', 'mint_room_top', 'mint_reservoir_floor', pool=MD + 'vault/mint/reservoir', final=SHELL)
    return t

def reservoir(variant):
    (W, H, D) = (27, 6, 21)
    t = Tpl(f'vault/mint/reservoir_{variant}', W, H, D)
    t.fill(0, 0, 0, W - 1, H - 1, D - 1, 'polished_blackstone_bricks')
    t.fill(1, 1, 1, W - 2, 3, D - 2, 'lava')
    t.air(1, 4, 1, W - 2, 4, D - 2)
    for x in range(4, W - 1, 6):
        t.fill(x, 1, 1, x, 4, D - 2, 'polished_blackstone_bricks')
        t.air(x, 1, 7, x, 3, 11)
        t.fill(x, 1, 7, x, 3, 11, 'lava')
    t.jigsaw(13, 0, 10, 'down', 'mint_reservoir_floor', 'mint_room_top', final='minecraft:polished_blackstone_bricks')
    return t

def build():
    P = Pools()
    weather = MD + 'vault/sooted_masonry'
    starts = {}
    for v in 'ab':
        P.add(MD + 'vault/mint/vent', vent(v), 1, weather)
        P.add(MD + 'vault/mint/foundry', foundry(v), 1, weather)
        P.add(MD + 'vault/mint/adit', adit(v), 1)
        P.add(MD + 'vault/mint/adit_far', adit(v, 1), 1)
        P.add(MD + 'vault/mint/adit_far_far', adit(v, 2), 1)
        P.add(MD + 'vault/mint/adit_end', mouth(v), 1)
        P.add(MD + 'vault/mint/vault_room', jacket(vault_room(v), 'deepslate_bricks'), 1, weather)
        P.add(MD + 'vault/mint/reservoir', reservoir(v), 1)
        t = head(v)
        P.add(MD + 'vault/mint/head', t, 1, weather)
        starts[v] = t
    return (P, starts)

