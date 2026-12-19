package com.grahambartley.heistcraft.vault.loot;

import com.grahambartley.heistcraft.mixin.ItemEntityAccessor;
import com.grahambartley.heistcraft.vault.alarm.VaultAudience;
import com.grahambartley.heistcraft.vault.site.VaultSite;
import java.util.Comparator;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.world.ServerWorld;

public final class DroppedItemOwners {

  private DroppedItemOwners() {}

  public static Optional<UUID> of(
      final ServerWorld world, final VaultSite site, final ItemEntity item) {
    final UUID pickupOwner = ((ItemEntityAccessor) item).heistCraft$pickupOwner();
    if (pickupOwner != null) {
      return Optional.of(pickupOwner);
    }
    if (item.getOwner() instanceof PlayerEntity player) {
      return Optional.of(player.getUuid());
    }
    final UUID thrower = ((ItemEntityAccessor) item).heistCraft$throwerUuid();
    if (thrower != null && item.getOwner() == null) {
      return Optional.of(thrower);
    }
    return VaultAudience.of(world, site).stream()
        .min(Comparator.comparingDouble(player -> player.squaredDistanceTo(item)))
        .map(PlayerEntity::getUuid);
  }
}
