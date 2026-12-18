package com.grahambartley.heistcraft.gametest.vault;

import com.grahambartley.heistcraft.vault.enemy.CountingOrderEntity;
import com.grahambartley.heistcraft.vault.site.VaultSite;
import com.grahambartley.heistcraft.vault.site.VaultSites;
import java.util.function.BooleanSupplier;
import net.minecraft.entity.EntityType;
import net.minecraft.test.TestContext;
import net.minecraft.util.math.BlockBox;
import net.minecraft.util.math.BlockPos;

final class VaultEnemySupport {

  private VaultEnemySupport() {}

  static <T extends CountingOrderEntity> T stationed(
      final TestContext context,
      final VaultTestRig rig,
      final EntityType<T> type,
      final BlockPos spawn,
      final BlockPos post) {
    final T guard = context.spawnEntity(type, spawn);
    guard.stationAt(rig.site(), context.getAbsolutePos(post));
    return guard;
  }

  static <T extends CountingOrderEntity> T stationed(
      final TestContext context,
      final VaultTestRig rig,
      final EntityType<T> type,
      final BlockPos post) {
    return stationed(context, rig, type, post, post);
  }

  static void when(
      final TestContext context,
      final int ticksLeft,
      final BooleanSupplier condition,
      final String failure,
      final Runnable then) {
    if (condition.getAsBoolean()) {
      then.run();
    } else if (ticksLeft <= 0) {
      context.assertTrue(false, failure);
    } else {
      context.waitAndRun(1, () -> when(context, ticksLeft - 1, condition, failure, then));
    }
  }

  static void shrinkBounds(
      final TestContext context, final VaultTestRig rig, final BlockPos from, final BlockPos to) {
    final VaultSite site = rig.site();
    VaultSites.of(context.getWorld())
        .put(
            new VaultSite(
                site.key(),
                site.type(),
                BlockBox.create(context.getAbsolutePos(from), context.getAbsolutePos(to)),
                site.wards(),
                site.entrance(),
                site.fixtures(),
                site.run(),
                site.shift(),
                site.runs(),
                site.rooms()));
  }
}
