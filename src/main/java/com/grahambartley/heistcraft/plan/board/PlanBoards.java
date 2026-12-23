package com.grahambartley.heistcraft.plan.board;

import com.grahambartley.heistcraft.HeistCraft;
import net.minecraft.block.AbstractBlock;
import net.minecraft.block.MapColor;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.block.enums.NoteBlockInstrument;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.tag.TagKey;
import net.minecraft.sound.BlockSoundGroup;
import net.minecraft.util.Identifier;

public final class PlanBoards {

  public static final String NAME = "plan_board";
  public static final float STRENGTH = 2.0f;
  public static final TagKey<Item> GEAR =
      TagKey.of(RegistryKeys.ITEM, Identifier.of(HeistCraft.MOD_ID, "plan_gear"));

  private static PlanBoardBlock block;
  private static Item item;
  private static BlockEntityType<PlanBoardBlockEntity> blockEntity;

  private PlanBoards() {}

  public static synchronized void register() {
    if (block != null) {
      return;
    }
    final Identifier id = Identifier.of(HeistCraft.MOD_ID, NAME);
    block = Registry.register(Registries.BLOCK, id, new PlanBoardBlock(settings()));
    item = Registry.register(Registries.ITEM, id, new BlockItem(block, new Item.Settings()));
    blockEntity =
        Registry.register(
            Registries.BLOCK_ENTITY_TYPE,
            id,
            BlockEntityType.Builder.create(PlanBoardBlockEntity::new, block).build());
  }

  public static AbstractBlock.Settings settings() {
    return AbstractBlock.Settings.create()
        .mapColor(MapColor.OAK_TAN)
        .instrument(NoteBlockInstrument.BASS)
        .strength(STRENGTH)
        .sounds(BlockSoundGroup.WOOD)
        .burnable()
        .nonOpaque();
  }

  public static PlanBoardBlock block() {
    return require(block);
  }

  public static Item item() {
    return require(item);
  }

  public static BlockEntityType<PlanBoardBlockEntity> blockEntity() {
    return require(blockEntity);
  }

  private static <T> T require(final T value) {
    if (value == null) {
      throw new IllegalStateException("The plan board is not registered yet");
    }
    return value;
  }
}
