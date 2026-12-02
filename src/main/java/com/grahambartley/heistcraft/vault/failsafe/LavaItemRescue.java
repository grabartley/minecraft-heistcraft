package com.grahambartley.heistcraft.vault.failsafe;

import com.grahambartley.heistcraft.config.ServerConfigHolder;
import com.grahambartley.heistcraft.vault.alarm.VaultAudience;
import com.grahambartley.heistcraft.vault.site.VaultSite;
import com.grahambartley.heistcraft.vault.site.VaultSites;
import java.util.Comparator;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.registry.tag.DamageTypeTags;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;

public final class LavaItemRescue {

  private LavaItemRescue() {}

  public static boolean rescues(final ItemEntity item, final DamageSource source) {
    if (!(item.getWorld() instanceof ServerWorld world)
        || !source.isIn(DamageTypeTags.IS_FIRE)
        || ServerConfigHolder.current().vaults().failsafeLavaDestroysItems()) {
      return false;
    }
    final BlockPos pos = item.getBlockPos();
    final Optional<VaultSite> site =
        VaultSites.of(world)
            .at(pos)
            .filter(found -> found.run().failsafeRunning() && found.warded(pos));
    final Optional<ItemRescue> rescue = ItemRescues.installed();
    final Optional<UUID> owner = site.flatMap(found -> ownerOf(world, found, item));
    if (site.isEmpty() || rescue.isEmpty() || owner.isEmpty()) {
      return false;
    }
    rescue.get().deposit(world, site.get(), owner.get(), item.getStack().copy());
    item.discard();
    return true;
  }

  private static Optional<UUID> ownerOf(
      final ServerWorld world, final VaultSite site, final ItemEntity item) {
    final Entity thrower = item.getOwner();
    if (thrower instanceof PlayerEntity player) {
      return Optional.of(player.getUuid());
    }
    return VaultAudience.of(world, site).stream()
        .min(Comparator.comparingDouble(player -> player.squaredDistanceTo(item)))
        .map(PlayerEntity::getUuid);
  }
}
