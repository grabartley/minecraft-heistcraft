import os

from lib import *
import world

BIOMES = ('desert', 'plains', 'savanna', 'snowy', 'taiga')
DOOR = (1, 1, 4)
EAVE = 'the roof eave counts as a way in but is out of reach from the ground, and the door is reached from the street'
SHIPPED = os.path.join(world.REPO, 'src', 'main', 'resources', 'data', 'more-doors')


def patch(biome):
    rel = os.path.join('structure', 'village', biome, 'locksmith_shop.nbt')
    root = read_nbt(os.path.join(SHIPPED, rel))
    if biome != 'desert':
        root['audit_exemptions'] = L(10, [{'pos': L(3, [I(c) for c in DOOR]), 'rule': 'REACH', 'reason': EAVE}])
    if biome == 'plains':
        for block in root['blocks'].items:
            tag = block.get('nbt')
            if tag and tag.get('id') == MC + 'jigsaw' and tag.get('name') == MC + 'building_entrance':
                tag['final_state'] = 'minecraft:cobblestone'
    write_nbt(os.path.join(world.ROOT, rel), root)


def write_all():
    for biome in BIOMES:
        patch(biome)
