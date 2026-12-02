package com.grahambartley.heistcraft.knock;

import com.grahambartley.heistcraft.HeistCraft;
import net.minecraft.block.AbstractBlock;
import net.minecraft.block.MapColor;
import net.minecraft.block.piston.PistonBehavior;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;

public final class Doorbells {

  public static final String NAME = "doorbell";
  public static final Identifier ID = Identifier.of(HeistCraft.MOD_ID, NAME);
  public static final float STRENGTH = 0.5f;

  private static volatile DoorbellBlock block;
  private static volatile BlockItem item;

  private Doorbells() {}

  public static synchronized void register() {
    if (block != null) {
      return;
    }
    block = Registry.register(Registries.BLOCK, ID, new DoorbellBlock(settings()));
    item = Registry.register(Registries.ITEM, ID, new BlockItem(block, new Item.Settings()));
  }

  public static AbstractBlock.Settings settings() {
    return AbstractBlock.Settings.create()
        .mapColor(MapColor.ORANGE)
        .noCollision()
        .strength(STRENGTH)
        .pistonBehavior(PistonBehavior.DESTROY);
  }

  public static DoorbellBlock block() {
    return require(block);
  }

  public static BlockItem item() {
    return require(item);
  }

  private static <T> T require(final T value) {
    if (value == null) {
      throw new IllegalStateException("The doorbell is not registered yet");
    }
    return value;
  }
}
