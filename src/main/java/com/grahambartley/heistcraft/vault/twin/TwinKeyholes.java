package com.grahambartley.heistcraft.vault.twin;

import com.grahambartley.heistcraft.HeistCraft;
import com.grahambartley.heistcraft.vault.seal.VaultBlocks;
import net.minecraft.block.MapColor;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.sound.BlockSoundGroup;
import net.minecraft.util.Identifier;

public final class TwinKeyholes {

  public static final String NAME = "twin_keyhole";

  private static TwinKeyholeBlock block;
  private static BlockEntityType<TwinKeyholeBlockEntity> blockEntity;

  private TwinKeyholes() {}

  public static synchronized void register() {
    if (block != null) {
      return;
    }
    final Identifier id = Identifier.of(HeistCraft.MOD_ID, NAME);
    block =
        Registry.register(
            Registries.BLOCK,
            id,
            new TwinKeyholeBlock(
                VaultBlocks.sealed(MapColor.IRON_GRAY, BlockSoundGroup.METAL)
                    .nonOpaque()
                    .noCollision()));
    blockEntity =
        Registry.register(
            Registries.BLOCK_ENTITY_TYPE,
            id,
            BlockEntityType.Builder.create(TwinKeyholeBlockEntity::new, block).build());
  }

  public static TwinKeyholeBlock block() {
    return require(block);
  }

  public static BlockEntityType<TwinKeyholeBlockEntity> blockEntity() {
    return require(blockEntity);
  }

  private static <T> T require(final T value) {
    if (value == null) {
      throw new IllegalStateException("The twin keyhole is not registered yet");
    }
    return value;
  }
}
