package com.grahambartley.heistcraft.registry;

import java.util.function.Supplier;
import net.minecraft.block.AbstractBlock;
import net.minecraft.block.MapColor;
import net.minecraft.block.piston.PistonBehavior;
import net.minecraft.sound.BlockSoundGroup;

public final class DoorSettings {

  public static final float WOOD_STRENGTH = 3.0f;
  public static final float GLASS_STRENGTH = 3.0f;
  public static final float LIGHT_WOOD_STRENGTH = 2.5f;
  public static final float STONE_STRENGTH = 3.5f;
  public static final float METAL_STRENGTH = 5.0f;
  public static final float WOOL_STRENGTH = 0.8f;

  private DoorSettings() {}

  public static Supplier<AbstractBlock.Settings> wood(
      final MapColor mapColor, final float strength) {
    return () -> base(mapColor, strength).sounds(BlockSoundGroup.WOOD).burnable();
  }

  public static Supplier<AbstractBlock.Settings> cherry(
      final MapColor mapColor, final float strength) {
    return () -> base(mapColor, strength).sounds(BlockSoundGroup.CHERRY_WOOD).burnable();
  }

  public static Supplier<AbstractBlock.Settings> wool(final MapColor mapColor) {
    return () -> base(mapColor, WOOL_STRENGTH).sounds(BlockSoundGroup.WOOL).burnable();
  }

  public static Supplier<AbstractBlock.Settings> glass(final MapColor mapColor) {
    return () -> base(mapColor, GLASS_STRENGTH).sounds(BlockSoundGroup.GLASS);
  }

  public static Supplier<AbstractBlock.Settings> stone(final MapColor mapColor) {
    return stone(mapColor, BlockSoundGroup.STONE);
  }

  public static Supplier<AbstractBlock.Settings> stone(
      final MapColor mapColor, final BlockSoundGroup sounds) {
    return () -> base(mapColor, STONE_STRENGTH).sounds(sounds).requiresTool();
  }

  public static Supplier<AbstractBlock.Settings> opaqueStone() {
    return () ->
        AbstractBlock.Settings.create()
            .mapColor(MapColor.STONE_GRAY)
            .strength(STONE_STRENGTH)
            .sounds(BlockSoundGroup.STONE)
            .requiresTool()
            .pistonBehavior(PistonBehavior.DESTROY);
  }

  public static Supplier<AbstractBlock.Settings> metal(final MapColor mapColor) {
    return metal(mapColor, BlockSoundGroup.METAL);
  }

  public static Supplier<AbstractBlock.Settings> metal(
      final MapColor mapColor, final BlockSoundGroup sounds) {
    return () -> base(mapColor, METAL_STRENGTH).sounds(sounds).requiresTool();
  }

  private static AbstractBlock.Settings base(final MapColor mapColor, final float strength) {
    return AbstractBlock.Settings.create()
        .mapColor(mapColor)
        .strength(strength)
        .nonOpaque()
        .pistonBehavior(PistonBehavior.DESTROY);
  }
}
