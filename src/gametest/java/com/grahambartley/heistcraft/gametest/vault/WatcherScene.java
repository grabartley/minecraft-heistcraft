package com.grahambartley.heistcraft.gametest.vault;

import static com.grahambartley.heistcraft.gametest.vault.VaultEnemySupport.stationed;

import com.grahambartley.heistcraft.awareness.HeistWatchers;
import com.grahambartley.heistcraft.gametest.ConnectedTestPlayer;
import com.grahambartley.heistcraft.lock.LockMetal;
import com.grahambartley.heistcraft.vault.VaultTypes;
import com.grahambartley.heistcraft.vault.enemy.CountingOrderEntity;
import com.grahambartley.shared.awareness.api.Watcher;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.test.TestContext;
import net.minecraft.util.math.BlockPos;

final class WatcherScene {

  static final float FACING_THE_MIDDLE = 90.0f;
  static final float FACING_AWAY = -90.0f;
  static final BlockPos LEFT = new BlockPos(1, 1, 2);
  static final BlockPos MIDDLE = new BlockPos(4, 1, 2);
  static final BlockPos RIGHT = new BlockPos(7, 1, 2);

  private WatcherScene() {}

  static VaultTestRig rig(final TestContext context) {
    return VaultTestRig.build(context, VaultTypes.WAYSTATION, LockMetal.GOLD);
  }

  static ServerPlayerEntity player(final TestContext context) {
    return ConnectedTestPlayer.join(context).inSurvival().standingAt(context, MIDDLE).player();
  }

  static <T extends CountingOrderEntity> T guard(
      final TestContext context,
      final VaultTestRig rig,
      final EntityType<T> type,
      final float yaw) {
    final T guard = stationed(context, rig, type, RIGHT);
    guard.setAiDisabled(true);
    guard.setHeadYaw(yaw);
    return guard;
  }

  static <T extends MobEntity> T local(final TestContext context, final EntityType<T> type) {
    final T mob = context.spawnEntity(type, RIGHT);
    mob.setAiDisabled(true);
    mob.setHeadYaw(FACING_THE_MIDDLE);
    return mob;
  }

  static double awareness(final LivingEntity watcher, final ServerPlayerEntity player) {
    return HeistWatchers.CHANNEL.value(Watcher.of(watcher), player);
  }
}
