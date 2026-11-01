import os

from lib import *
from decor import *
import world

W = 9
H = 17
D = 9
FLOOR = 8
BIOMES = {
    'plains': dict(wall='oak_planks', frame='oak_log', base='cobblestone', floor='oak_planks', roof='oak', door='oak', lower='stone_bricks'),
    'desert': dict(wall='smooth_sandstone', frame='cut_sandstone', base='sandstone', floor='jungle_planks', roof=None, door='jungle', lower='sandstone'),
    'savanna': dict(wall='acacia_planks', frame='acacia_log', base='terracotta', floor='acacia_planks', roof='acacia', door='acacia', lower='stone_bricks'),
    'snowy': dict(wall='snow_block', frame='stripped_spruce_log', base='packed_ice', floor='spruce_planks', roof='spruce', door='spruce', lower='stone_bricks'),
    'taiga': dict(wall='spruce_planks', frame='spruce_log', base='cobblestone', floor='spruce_planks', roof='spruce', door='spruce', lower='stone_bricks'),
}


def foundation(t, p):
    t.fill(1, 0, 0, 8, FLOOR, 8, st(p['lower']))
    t.fill(1, FLOOR, 0, 8, FLOOR, 8, st(p['base']))
    t.fill(2, FLOOR, 1, 7, FLOOR, 7, st(p['floor']))
    t.fill(0, FLOOR, 3, 0, FLOOR, 5, st('cobblestone'))


def walls(t, p):
    t.fill(1, FLOOR + 1, 0, 8, FLOOR + 3, 8, st(p['wall']))
    t.air(2, FLOOR + 1, 1, 7, FLOOR + 3, 7)
    for (x, z) in ((1, 0), (8, 0), (1, 8), (8, 8)):
        t.fill(x, FLOOR + 1, z, x, FLOOR + 3, z, st(p['frame']))
    for (x, z) in ((8, 4), (4, 0), (4, 8)):
        t.set(x, FLOOR + 2, z, 'glass_pane')
    door(t, 1, FLOOR + 1, 4, p['door'] + '_door', 'east')


def roof(t, p):
    y = FLOOR + 4
    if not p['roof']:
        t.fill(1, y, 0, 8, y, 8, st(p['frame']))
        t.air(2, y, 1, 7, y, 7)
        t.fill(2, y, 1, 7, y, 7, st('smooth_sandstone_slab', type='bottom'))
        return
    gable_x(t, 1, 8, 0, 8, y, p['roof'] + '_stairs', p['roof'] + '_slab', st(p['wall']), over=0)


def upstairs(t, p):
    y = FLOOR + 1
    t.set(7, y, 7, 'crafting_table')
    t.set(7, y, 1, 'barrel')
    t.set(6, y, 1, 'composter')
    t.set(7, y, 3, st('red_bed', facing='east', part='head', occupied='false'))
    t.set(6, y, 3, st('red_bed', facing='east', part='foot', occupied='false'))


def clue(t, p):
    t.set(0, FLOOR + 1, 5, st(p['frame']))
    t.set(0, FLOOR + 2, 5, st('soul_lantern', hanging='false'))
    t.set(3, FLOOR + 1, 1, st('soul_lantern', hanging='false'))


def hidden_way(t, p):
    t.set(2, FLOOR, 1, st(p['door'] + '_trapdoor', facing='south', half='top', open='false', powered='false', waterlogged='false'))
    for y in (5, 6, 7):
        t.set(2, y, 1, st('ladder', facing='south', waterlogged='false'))
    t.air(2, 5, 2, 2, 7, 2)
    stair_flight(t, 2, 4, 3, 0, 1, 4, 'stone_brick_stairs', clear=3)
    t.air(2, 1, 7, 2, 3, 7)
    t.air(3, 1, 7, 3, 2, 7)


def den(t):
    t.air(4, 1, 1, 7, 4, 7)
    t.set(5, 1, 1, MD + 'fence_ledger')
    t.set(4, 1, 1, st('red_bed', facing='north', part='head', occupied='false'))
    t.set(4, 1, 2, st('red_bed', facing='north', part='foot', occupied='false'))
    crate(t, 7, 1, 1, 'barrel', 'barrel')
    crate(t, 6, 1, 1, 'barrel')
    t.set(7, 1, 7, 'decorated_pot')
    t.set(6, 1, 7, 'gold_block')
    lore_lectern(t, 7, 1, 4, 'west', 'hideout', 'informant', "Informant's Report")
    banner(t, 7, 3, 4, 'west', 'black', [('skull', 'white')])
    t.fill(5, 1, 3, 6, 1, 5, st('black_carpet'))
    t.set(5, 4, 4, st('lantern', hanging='true'))
    t.set(6, 4, 2, st('soul_lantern', hanging='true'))


def build(biome, p):
    t = Tpl(f'village/{biome}/hideout', W, H, D)
    foundation(t, p)
    walls(t, p)
    roof(t, p)
    upstairs(t, p)
    den(t)
    hidden_way(t, p)
    clue(t, p)
    t.set(0, FLOOR, 4, st('jigsaw', orientation='west_up'), {'id': MC + 'jigsaw', 'name': MC + 'building_entrance', 'target': MC + 'building_entrance', 'pool': MC + 'empty', 'joint': 'aligned', 'final_state': MC + 'cobblestone'})
    return t


def write_all():
    for biome, palette in BIOMES.items():
        build(biome, palette).save(os.path.join(world.ROOT, 'structure'))
