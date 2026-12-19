package com.grahambartley.heistcraft.vault.loot;

import com.grahambartley.heistcraft.mixin.ItemEntityAccessor;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.UserCache;

public final class DroppedItemOwners {

  private DroppedItemOwners() {}

  public static Optional<UUID> of(final ServerWorld world, final ItemEntity item) {
    final UUID pickupOwner = ((ItemEntityAccessor) item).heistCraft$pickupOwner();
    if (pickupOwner != null) {
      return Optional.of(pickupOwner);
    }
    final Entity thrower = item.getOwner();
    if (thrower instanceof PlayerEntity player) {
      return Optional.of(player.getUuid());
    }
    if (thrower != null) {
      return Optional.empty();
    }
    final UUID throwerId = ((ItemEntityAccessor) item).heistCraft$throwerUuid();
    return throwerId != null && knownPlayer(world, throwerId)
        ? Optional.of(throwerId)
        : Optional.empty();
  }

  private static boolean knownPlayer(final ServerWorld world, final UUID uuid) {
    final UserCache users = world.getServer().getUserCache();
    return users != null && users.getByUuid(uuid).isPresent();
  }
}
