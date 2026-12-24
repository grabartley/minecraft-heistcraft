package com.grahambartley.heistcraft.village.theft;

import java.util.Optional;
import net.minecraft.block.entity.LootableContainerBlockEntity;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.world.World;

record OwnedChest(LootableContainerBlockEntity chest, World world, Village village) {

  static Optional<OwnedChest> of(final Object holder) {
    return holder instanceof LootableContainerBlockEntity chest
        ? VillageChests.settleOwner(chest)
            .map(village -> new OwnedChest(chest, chest.getWorld(), village))
        : Optional.empty();
  }

  boolean isGone() {
    return chest.isRemoved() || world.getBlockEntity(chest.getPos()) != chest;
  }

  void stolenBy(final ServerPlayerEntity player) {
    if (player.getWorld() == world) {
      VillageThefts.stolen(player, chest.getPos(), village);
    }
  }
}
