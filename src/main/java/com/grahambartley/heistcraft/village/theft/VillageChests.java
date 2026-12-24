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

  private static final AttachmentType<BlockPos> FOUND_AT =
      AttachmentRegistry.create(
          Identifier.of(HeistCraft.MOD_ID, "village_chest"),
          builder -> builder.persistent(BlockPos.CODEC));

  private VillageChests() {}

  static void register() {}

  public static void lootRolled(final LootableInventory inventory) {
    if (inventory instanceof LootableContainerBlockEntity chest && isChest(chest)) {
      rememberWhereItWasFound(chest);
    }
  }

  static Optional<Village> settleOwner(final LootableContainerBlockEntity chest) {
    if (!isChest(chest) || !(chest.getWorld() instanceof ServerWorld world)) {
      return Optional.empty();
    }
    rememberWhereItWasFound(chest);
    if (!ServerConfigHolder.current().jobs().villageChestsOwned()
        || !chest.getPos().equals(chest.getAttached(FOUND_AT))) {
      return Optional.empty();
    }
    if (chest.getLootTable() == null && chest.isEmpty()) {
      chest.removeAttached(FOUND_AT);
      return Optional.empty();
    }
    return Village.at(world, chest.getPos());
  }

  private static void rememberWhereItWasFound(final LootableContainerBlockEntity chest) {
    if (chest.getLootTable() != null
        && !chest.hasAttached(FOUND_AT)
        && chest.getWorld() instanceof ServerWorld) {
      chest.setAttached(FOUND_AT, chest.getPos().toImmutable());
    }
  }

  private static boolean isChest(final LootableContainerBlockEntity container) {
    return container instanceof ChestBlockEntity || container instanceof BarrelBlockEntity;
  }
}
