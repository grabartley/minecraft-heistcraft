package com.grahambartley.moredoors.knock;

import java.util.Set;
import net.minecraft.sound.BlockSoundGroup;

public enum KnockMaterial {
  WOOD("wood"),
  METAL("metal"),
  GLASS("glass"),
  STONE("stone");

  private static final String SOUND_PREFIX = "block.door.knock.";

  private static final Set<BlockSoundGroup> METALS =
      Set.of(
          BlockSoundGroup.METAL,
          BlockSoundGroup.COPPER,
          BlockSoundGroup.COPPER_GRATE,
          BlockSoundGroup.COPPER_BULB,
          BlockSoundGroup.NETHERITE,
          BlockSoundGroup.CHAIN,
          BlockSoundGroup.ANVIL,
          BlockSoundGroup.LANTERN,
          BlockSoundGroup.HEAVY_CORE,
          BlockSoundGroup.VAULT);

  private static final Set<BlockSoundGroup> STONES =
      Set.of(
          BlockSoundGroup.STONE,
          BlockSoundGroup.DEEPSLATE,
          BlockSoundGroup.DEEPSLATE_BRICKS,
          BlockSoundGroup.DEEPSLATE_TILES,
          BlockSoundGroup.POLISHED_DEEPSLATE,
          BlockSoundGroup.TUFF,
          BlockSoundGroup.TUFF_BRICKS,
          BlockSoundGroup.POLISHED_TUFF,
          BlockSoundGroup.NETHER_BRICKS,
          BlockSoundGroup.NETHERRACK,
          BlockSoundGroup.BASALT,
          BlockSoundGroup.CALCITE,
          BlockSoundGroup.DRIPSTONE_BLOCK,
          BlockSoundGroup.MUD_BRICKS,
          BlockSoundGroup.PACKED_MUD,
          BlockSoundGroup.LODESTONE,
          BlockSoundGroup.GILDED_BLACKSTONE,
          BlockSoundGroup.BONE);

  private final String soundSuffix;

  KnockMaterial(final String soundSuffix) {
    this.soundSuffix = soundSuffix;
  }

  public String soundName() {
    return SOUND_PREFIX + soundSuffix;
  }

  public static KnockMaterial of(final BlockSoundGroup sounds) {
    if (sounds == BlockSoundGroup.GLASS) {
      return GLASS;
    }
    if (METALS.contains(sounds)) {
      return METAL;
    }
    if (STONES.contains(sounds)) {
      return STONE;
    }
    return WOOD;
  }
}
