package com.grahambartley.heistcraft.vault.loot;

import com.grahambartley.heistcraft.HeistCraft;
import com.grahambartley.heistcraft.vault.seal.VaultBlocks;
import net.minecraft.block.MapColor;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.sound.BlockSoundGroup;
import net.minecraft.util.Identifier;

public final class DepositBoxes {

  public static final String NAME = "deposit_box";

  private static DepositBoxBlock block;
  private static BlockEntityType<DepositBoxBlockEntity> blockEntity;

  private DepositBoxes() {}

  public static synchronized void register() {
    if (block != null) {
      return;
    }
    final Identifier id = Identifier.of(HeistCraft.MOD_ID, NAME);
    block =
        Registry.register(
            Registries.BLOCK,
            id,
            new DepositBoxBlock(
                VaultBlocks.sealed(MapColor.IRON_GRAY, BlockSoundGroup.METAL).nonOpaque()));
    blockEntity =
        Registry.register(
            Registries.BLOCK_ENTITY_TYPE,
            id,
            BlockEntityType.Builder.create(DepositBoxBlockEntity::new, block).build());
  }

  public static DepositBoxBlock block() {
    return require(block);
  }

  public static BlockEntityType<DepositBoxBlockEntity> blockEntity() {
    return require(blockEntity);
  }

  private static <T> T require(final T value) {
    if (value == null) {
      throw new IllegalStateException("The deposit box is not registered yet");
    }
    return value;
  }
}
