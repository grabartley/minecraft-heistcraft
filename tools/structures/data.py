import importlib, json, os
import world
MC='minecraft:'; MD='more-doors:'

def w(rel, obj):
    p = f'{world.ROOT}/{rel}.json'; os.makedirs(os.path.dirname(p), exist_ok=True)
    with open(p, 'w') as f:
        json.dump(obj, f, indent=2)
        f.write('\n')

def opt(tag): return {'id': tag, 'required': False}

SPAWNS = {'monster': {'bounding_box': 'piece', 'spawns': []}}

COVER = 3

def avoid(other_set, chunks): return {'other_set': MC + other_set, 'chunk_count': chunks}

TOWNS = [avoid('villages', 10), avoid('pillager_outposts', 8)]

def structure(name, vault, tag, pool, step, adapt, size, reach, height=0, heightmap='WORLD_SURFACE_WG', extra=None):
    o = {'type': MD + 'vault', 'vault': vault, 'biomes': f'#{MD}has_structure/{tag}', 'step': step,
         'spawn_overrides': SPAWNS, 'terrain_adaptation': adapt,
         'start_pool': MD + pool, 'size': size, 'start_height': {'absolute': height},
         'max_distance_from_center': reach, 'use_expansion_hack': False, 'liquid_settings': 'ignore_waterlogging'}
    if heightmap: o['project_start_to_heightmap'] = heightmap
    o.update(extra or {})
    w(f'worldgen/structure/{name}', o)

def spread(name, vault, members, spacing, separation, salt):
    w(f'worldgen/structure_set/{name}', {'structures': [{'structure': MD + m, 'weight': 1} for m in members],
      'placement': {'type': MD + 'vault', 'vault': vault, 'spacing': spacing, 'separation': separation, 'salt': salt}})
    w(f'tags/worldgen/structure/{name}', {'replace': False, 'values': [MD + m for m in members]})

def biomes(tag, values):
    w(f'tags/worldgen/biome/has_structure/{tag}', {'replace': False, 'values': values})

def rule(block, out, p):
    return {'input_predicate': {'predicate_type': MC + 'random_block_match', 'block': MC + block, 'probability': p},
            'location_predicate': {'predicate_type': MC + 'always_true'}, 'output_state': {'Name': MC + out}}

def processors(name, rules):
    w(f'worldgen/processor_list/vault/{name}', {'processors': [{'processor_type': MC + 'rule', 'rules': [rule(*r) for r in rules]}]})

def write_all():
    for g in ('plains', 'taiga', 'meadow'):
        structure(f'waystation_{g}', 'waystation', f'waystation_{g}', f'vault/waystation/{g}/cabin', 'surface_structures', 'beard_thin', 4, 96, extra={'cover': COVER, 'avoids': TOWNS})
    spread('waystation', 'waystation', ['waystation_plains', 'waystation_taiga', 'waystation_meadow'], 66, 22, 1740211)
    biomes('waystation_plains', [MC + 'plains', MC + 'sunflower_plains', opt('#c:is_plains')])
    biomes('waystation_taiga', ['#' + MC + 'is_taiga', opt('#c:is_taiga')])
    biomes('waystation_meadow', [MC + 'meadow'])

    for g in ('temperate', 'cold'):
        structure(f'customs_house_{g}', 'customs_house', f'customs_house_{g}', f'vault/customs_house/{g}/hall', 'surface_structures', 'none', 6, 96, height=-14, extra={'cover': COVER, 'avoids': TOWNS, 'footing': {'y': 44, 'block': MC + 'stone', 'reach': 12}, 'openings': [{'piece': '/pier_', 'block': MC + 'water', 'y': 62}]})
    spread('customs_house', 'customs_house', ['customs_house_temperate', 'customs_house_cold'], 84, 27, 1740212)
    biomes('customs_house_temperate', [MC + 'beach', opt('#c:is_beach')])
    biomes('customs_house_cold', [MC + 'snowy_beach', MC + 'stony_shore', opt('#c:is_stony_shores')])

    structure('mint', 'mint', 'mint', 'vault/mint/head', 'underground_structures', 'bury', 9, 112, extra={'avoids': TOWNS, 'openings': [{'piece': '/mouth_', 'block': MC + 'air', 'rise': 3}], 'approaches': [{'piece': '/mouth_', 'x': 0, 'y': 1, 'z': 3, 'facing': 'west'}, {'piece': '/head_', 'x': 5, 'y': 0, 'z': 1, 'facing': 'north'}]})
    spread('mint', 'mint', ['mint'], 96, 30, 1740213)
    biomes('mint', [MC + 'stony_peaks', MC + 'jagged_peaks', MC + 'frozen_peaks', MC + 'snowy_slopes', MC + 'grove', MC + 'windswept_hills', MC + 'windswept_gravelly_hills', opt('#c:is_mountain/peak'), opt('#c:is_mountain/slope')])

    for g in ('plains', 'desert', 'savanna'):
        structure(f'bank_{g}', 'bank', f'bank_{g}', f'vault/bank/{g}/hall', 'surface_structures', 'beard_thin', 7, 110, extra={'wards': 3, 'cover': COVER, 'avoids': TOWNS, 'approaches': [{'piece': '/hall_', 'x': 17, 'y': 0, 'z': 30, 'facing': 'south'}]})
    spread('bank', 'bank', ['bank_plains', 'bank_desert', 'bank_savanna'], 120, 36, 1740214)
    biomes('bank_plains', [MC + 'plains', MC + 'sunflower_plains', opt('#c:is_plains')])
    biomes('bank_desert', [MC + 'desert', opt('#c:is_desert')])
    biomes('bank_savanna', ['#' + MC + 'is_savanna', opt('#c:is_savanna')])

    structure('deep_reserve', 'deep_reserve', 'deep_reserve', 'vault/deep_reserve/head', 'underground_structures', 'bury', 7, 116, extra={'avoids': TOWNS, 'biome_offset': -100, 'dimension_padding': 4, 'approaches': [{'piece': '/head_', 'x': 7, 'y': 0, 'z': 12, 'facing': 'south'}]})
    spread('deep_reserve', 'deep_reserve', ['deep_reserve'], 120, 36, 1740215)
    biomes('deep_reserve', [MC + 'deep_dark', MC + 'dripstone_caves', MC + 'lush_caves', MC + 'plains', MC + 'sunflower_plains', MC + 'snowy_plains', MC + 'desert', MC + 'swamp',
                            '#' + MC + 'is_forest', '#' + MC + 'is_taiga', '#' + MC + 'is_savanna', '#' + MC + 'is_badlands',
                            opt('#c:is_plains'), opt('#c:is_forest'), opt('#c:is_taiga'), opt('#c:is_savanna'), opt('#c:is_desert'), opt('#c:is_swamp')])

    structure('black_treasury', 'black_treasury', 'black_treasury', 'vault/black_treasury/gatehouse', 'top_layer_modification', 'none', 7, 100, height=40, heightmap=None,
              extra={'avoids': [avoid('nether_complexes', 8)], 'shuns': {'biomes': [MC + 'crimson_forest', MC + 'warped_forest'], 'reach': 96}, 'footing': {'y': 31, 'block': MC + 'lava', 'reach': 24}, 'approaches': [{'piece': '/landing_', 'x': 11, 'y': 5, 'z': 5, 'facing': 'east'}]})
    spread('black_treasury', 'black_treasury', ['black_treasury'], 108, 36, 1740216)
    biomes('black_treasury', ['#' + MC + 'is_nether', opt('#c:is_nether')])

    processors('weathered_masonry', [('stone_bricks', 'cracked_stone_bricks', .12), ('stone_bricks', 'mossy_stone_bricks', .1), ('cobblestone', 'mossy_cobblestone', .2)])
    processors('worn_road', [('dirt_path', 'coarse_dirt', .15), ('dirt_path', 'gravel', .08)])
    processors('tidewashed', [('stone_bricks', 'mossy_stone_bricks', .25), ('stone_bricks', 'cracked_stone_bricks', .1), ('cobblestone', 'mossy_cobblestone', .3)])
    processors('salt_worn_timber', [('spruce_planks', 'dark_oak_planks', .12), ('spruce_fence', 'air', .08)])
    processors('sooted_masonry', [('deepslate_bricks', 'cracked_deepslate_bricks', .15), ('polished_blackstone_bricks', 'cracked_polished_blackstone_bricks', .1), ('stone_bricks', 'cracked_stone_bricks', .15)])
    processors('sculk_creep', [('deepslate_tiles', 'sculk', .18), ('deepslate_bricks', 'cracked_deepslate_bricks', .1), ('polished_deepslate', 'sculk', .05), ('stone_bricks', 'cracked_stone_bricks', .1)])
    processors('scorched_blackstone', [('polished_blackstone_bricks', 'cracked_polished_blackstone_bricks', .18), ('polished_blackstone', 'blackstone', .1), ('smooth_basalt', 'blackstone', .1)])

    for m in ('waystation', 'customs', 'mint', 'bank', 'reserve', 'treasury'):
        P, starts = importlib.import_module('s_' + m).build()
        P.write()
    importlib.import_module('s_village').write_all()
    importlib.import_module('s_hideout').write_all()
