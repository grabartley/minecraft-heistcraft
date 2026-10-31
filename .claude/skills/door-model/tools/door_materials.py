PANELS = {
    "amethyst_door": "block/amethyst_block",
    "automatic_door": "block/glass",
    "barn_door": "block/mangrove_planks",
    "barred_door": "block/iron_block",
    "bone_door": "block/polished_deepslate",
    "deepslate_door": "block/deepslate",
    "drawbridge_door": "block/spruce_planks",
    "dutch_door": "block/oak_planks",
    "gilded_blackstone_door": "block/polished_blackstone",
    "glass_door": "block/glass",
    "gold_door": "block/gold_block",
    "ice_door": "block/ice",
    "keep_door": "block/dark_oak_planks",
    "mushroom_door": "block/red_mushroom_block",
    "netherite_door": "block/netherite_block",
    "pet_door": "block/oak_planks",
    "portcullis_door": "block/dark_oak_planks",
    "porthole_door": "block/spruce_planks",
    "prismarine_door": "block/prismarine",
    "purpur_door": "block/purpur_block",
    "quartz_door": "block/quartz_block_bottom",
    "roller_shutter_door": "block/iron_block",
    "saloon_door": "block/jungle_planks",
    "sandstone_door": "block/sandstone_top",
    "screen_door": "block/birch_planks",
    "sculk_door": "block/black_concrete",
    "shoji_door": "block/cherry_planks",
    "tuff_brick_door": "block/tuff_bricks",
    "vault_door": "block/iron_block",
    "windowed_door": "block/oak_planks",
    "wrought_iron_door": "block/anvil",
}

TURNED = {"barn_door", "dutch_door", "keep_door", "pet_door", "porthole_door", "windowed_door"}

DYES = ("white", "orange", "magenta", "light_blue", "yellow", "lime", "pink", "gray",
        "light_gray", "cyan", "purple", "blue", "brown", "green", "red", "black")

BORDERED = {"minecraft:block/" + name for name in (
    "copper_block", "cut_sandstone", "diamond_block", "exposed_copper", "glass", "gold_block",
    "iron_block", "netherite_block", "oxidized_copper", "polished_blackstone", "polished_deepslate",
    "polished_tuff", "quartz_block_side", "sea_lantern", "weathered_copper",
    *(dye + "_stained_glass" for dye in DYES))}


def panel_texture(style, seg, col):
    if style in PANELS:
        return "minecraft:" + PANELS[style]
    return f"more-doors:block/{style}_{seg}_{col}"
