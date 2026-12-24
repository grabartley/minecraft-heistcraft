package com.grahambartley.heistcraft.village.theft;

import com.grahambartley.heistcraft.HeistCraft;
import com.grahambartley.heistcraft.config.ServerConfigHolder;
import java.util.Optional;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.minecraft.block.entity.BarrelBlockEntity;
import net.minecraft.block.entity.ChestBlockEntity;
import net.minecraft.block.entity.LootableContainerBlockEntity;
import net.minecraft.inventory.LootableInventory;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;

public final class VillageChests {

  private static final AttachmentType<BlockPos> LOOTED_AT =
      AttachmentRegistry.create(
          Identifier.of(HeistCraft.MOD_ID, "village_chest"),
          builder -> builder.persistent(BlockPos.CODEC));

  private VillageChests() {}

  static void register() {}

  public static void lootRolled(final LootableInventory inventory) {
    if (inventory.getLootTable() != null
        && inventory instanceof LootableContainerBlockEntity chest
        && isChest(chest)
        && chest.getWorld() instanceof ServerWorld world
        && Village.at(world, chest.getPos()).isPresent()) {
      chest.setAttached(LOOTED_AT, chest.getPos().toImmutable());
    }
  }

  public static Optional<Village> ownerOf(final LootableContainerBlockEntity chest) {
    if (!ServerConfigHolder.current().jobs().villageChestsOwned()
        || !isChest(chest)
        || !(chest.getWorld() instanceof ServerWorld world)) {
      return Optional.empty();
    }
    if (chest.getLootTable() == null) {
      if (!chest.getPos().equals(chest.getAttached(LOOTED_AT))) {
        return Optional.empty();
      }
      if (chest.isEmpty()) {
        chest.removeAttached(LOOTED_AT);
        return Optional.empty();
      }
    }
    return Village.at(world, chest.getPos());
  }

  private static boolean isChest(final LootableContainerBlockEntity container) {
    return container instanceof ChestBlockEntity || container instanceof BarrelBlockEntity;
  }
}
