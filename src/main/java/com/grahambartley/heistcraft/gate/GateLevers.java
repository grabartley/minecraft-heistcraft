package com.grahambartley.heistcraft.gate;

import com.grahambartley.heistcraft.HeistCraft;
import net.minecraft.block.AbstractBlock;
import net.minecraft.block.MapColor;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.block.piston.PistonBehavior;
import net.minecraft.component.ComponentType;
import net.minecraft.item.Item;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.sound.BlockSoundGroup;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.GlobalPos;

public final class GateLevers {

  public static final String NAME = "gate_lever";
  public static final String LINK_NAME = "gate_link";
  public static final Identifier ID = Identifier.of(HeistCraft.MOD_ID, NAME);
  public static final float STRENGTH = 1.5f;

  private static volatile GateLeverBlock block;
  private static volatile GateLeverItem item;
  private static volatile BlockEntityType<GateLeverBlockEntity> blockEntity;
  private static volatile ComponentType<GlobalPos> link;

  private GateLevers() {}

  public static synchronized void register() {
    if (block != null) {
      return;
    }
    link =
        Registry.register(
            Registries.DATA_COMPONENT_TYPE,
            Identifier.of(HeistCraft.MOD_ID, LINK_NAME),
            ComponentType.<GlobalPos>builder()
                .codec(GlobalPos.CODEC)
                .packetCodec(GlobalPos.PACKET_CODEC)
                .build());
    block = Registry.register(Registries.BLOCK, ID, new GateLeverBlock(settings()));
    item = Registry.register(Registries.ITEM, ID, new GateLeverItem(block, new Item.Settings()));
    blockEntity =
        Registry.register(
            Registries.BLOCK_ENTITY_TYPE,
            ID,
            BlockEntityType.Builder.create(GateLeverBlockEntity::new, block).build(null));
  }

  public static AbstractBlock.Settings settings() {
    return AbstractBlock.Settings.create()
        .mapColor(MapColor.IRON_GRAY)
        .noCollision()
        .strength(STRENGTH)
        .sounds(BlockSoundGroup.CHAIN)
        .pistonBehavior(PistonBehavior.DESTROY);
  }

  public static GateLeverBlock block() {
    return require(block);
  }

  public static GateLeverItem item() {
    return require(item);
  }

  public static BlockEntityType<GateLeverBlockEntity> blockEntity() {
    return require(blockEntity);
  }

  public static ComponentType<GlobalPos> link() {
    return require(link);
  }

  private static <T> T require(final T value) {
    if (value == null) {
      throw new IllegalStateException("The gate lever is not registered yet");
    }
    return value;
  }
}
