package com.grahambartley.heistcraft.vault.loot;

import com.grahambartley.heistcraft.vault.site.VaultFixture;
import com.grahambartley.heistcraft.vault.site.VaultSite;
import java.util.Comparator;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.entity.ItemEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.Vec3d;

public final class RescueBoxes {

  private RescueBoxes() {}

  public static void deposit(
      final ServerWorld world, final VaultSite site, final UUID owner, final ItemStack stack) {
    nearestToEntrance(world, site)
        .ifPresentOrElse(
            box -> box.deposit(owner, stack), () -> leaveAtEntrance(world, site, owner, stack));
  }

  public static void depositLeftovers(
      final ServerWorld world, final VaultSite site, final DepositBoxBlockEntity box) {
    box.leftovers()
        .forEach(
            (owner, stacks) -> stacks.forEach(stack -> deposit(world, site, owner, stack.copy())));
  }

  private static Optional<DepositBoxBlockEntity> nearestToEntrance(
      final ServerWorld world, final VaultSite site) {
    return site.fixtures(VaultFixture.RESCUE_BOX).stream()
        .sorted(Comparator.comparingDouble(pos -> pos.getSquaredDistance(site.entrance())))
        .map(world::getBlockEntity)
        .filter(DepositBoxBlockEntity.class::isInstance)
        .map(DepositBoxBlockEntity.class::cast)
        .findFirst();
  }

  private static void leaveAtEntrance(
      final ServerWorld world, final VaultSite site, final UUID owner, final ItemStack stack) {
    leaveAtEntrance(world, site, stack).setOwner(owner);
  }

  public static ItemEntity leaveAtEntrance(
      final ServerWorld world, final VaultSite site, final ItemStack stack) {
    final Vec3d at = Vec3d.ofCenter(site.entrance());
    final ItemEntity item = new ItemEntity(world, at.x, at.y, at.z, stack);
    item.setNeverDespawn();
    world.spawnEntity(item);
    return item;
  }
}
