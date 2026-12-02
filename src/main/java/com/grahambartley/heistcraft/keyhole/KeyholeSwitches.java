package com.grahambartley.heistcraft.keyhole;

import com.grahambartley.heistcraft.HeistCraft;
import com.grahambartley.heistcraft.lock.LockMetal;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import net.minecraft.block.AbstractBlock;
import net.minecraft.block.MapColor;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.block.piston.PistonBehavior;
import net.minecraft.item.Item;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.sound.BlockSoundGroup;
import net.minecraft.util.Identifier;

public final class KeyholeSwitches {

  public static final String SUFFIX = "_keyhole_switch";
  public static final String BLOCK_ENTITY_NAME = "keyhole_switch";
  public static final float STRENGTH = 1.0f;

  private static final Map<LockMetal, KeyholeSwitchBlock> BLOCKS = new EnumMap<>(LockMetal.class);
  private static final Map<LockMetal, KeyholeSwitchItem> ITEMS = new EnumMap<>(LockMetal.class);

  private static volatile BlockEntityType<KeyholeSwitchBlockEntity> blockEntity;

  private KeyholeSwitches() {}

  public static String nameOf(final LockMetal metal) {
    return metal.metal() + SUFFIX;
  }

  public static synchronized void register() {
    if (blockEntity != null) {
      return;
    }
    for (final LockMetal metal : LockMetal.softestFirst()) {
      final Identifier id = Identifier.of(HeistCraft.MOD_ID, nameOf(metal));
      final KeyholeSwitchBlock block =
          Registry.register(Registries.BLOCK, id, new KeyholeSwitchBlock(metal, settings(metal)));
      BLOCKS.put(metal, block);
      ITEMS.put(
          metal,
          Registry.register(
              Registries.ITEM, id, new KeyholeSwitchItem(block, new Item.Settings())));
    }
    blockEntity =
        Registry.register(
            Registries.BLOCK_ENTITY_TYPE,
            Identifier.of(HeistCraft.MOD_ID, BLOCK_ENTITY_NAME),
            BlockEntityType.Builder.create(
                    KeyholeSwitchBlockEntity::new,
                    BLOCKS.values().toArray(KeyholeSwitchBlock[]::new))
                .build(null));
  }

  public static AbstractBlock.Settings settings(final LockMetal metal) {
    return AbstractBlock.Settings.create()
        .mapColor(MapColor.IRON_GRAY)
        .noCollision()
        .strength(STRENGTH)
        .sounds(soundsOf(metal))
        .pistonBehavior(PistonBehavior.DESTROY);
  }

  public static BlockSoundGroup soundsOf(final LockMetal metal) {
    return switch (metal) {
      case COPPER -> BlockSoundGroup.COPPER;
      case NETHERITE -> BlockSoundGroup.NETHERITE;
      case GOLD, IRON, DIAMOND -> BlockSoundGroup.METAL;
    };
  }

  public static KeyholeSwitchBlock block(final LockMetal metal) {
    return require(BLOCKS.get(metal));
  }

  public static KeyholeSwitchItem item(final LockMetal metal) {
    return require(ITEMS.get(metal));
  }

  public static List<Item> items() {
    return LockMetal.softestFirst().stream().<Item>map(KeyholeSwitches::item).toList();
  }

  public static BlockEntityType<KeyholeSwitchBlockEntity> blockEntity() {
    return require(blockEntity);
  }

  private static <T> T require(final T value) {
    if (value == null) {
      throw new IllegalStateException("Keyhole switches are not registered yet");
    }
    return value;
  }
}
