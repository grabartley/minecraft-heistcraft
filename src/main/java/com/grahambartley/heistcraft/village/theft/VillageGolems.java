package com.grahambartley.heistcraft.village.theft;

import java.util.List;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.passive.IronGolemEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;

public final class VillageGolems {

  private VillageGolems() {}

  public static int grudgeAgainst(final LivingEntity local, final PlayerEntity player) {
    return local.getWorld() instanceof ServerWorld world
        ? VillageRecords.of(world).grudgeAt(local.getPos(), player.getUuid())
        : 0;
  }

  public static boolean turnedOverAGrudge(
      final IronGolemEntity golem, final ServerPlayerEntity player) {
    if (!(golem.getWorld() instanceof ServerWorld world)) {
      return false;
    }
    final VillageRecords records = VillageRecords.of(world);
    boolean holdsOne = false;
    for (final VillageRecord record : records.all()) {
      final Grudge grudge = record.against(player.getUuid());
      if (grudge.isForgiven() || !record.village().owns(golem.getPos())) {
        continue;
      }
      holdsOne = true;
      if (!grudge.golemsTold()) {
        records.change(
            record.village(), told -> told.change(player.getUuid(), Grudge::withGolemsTold));
        VillageNotices.tell(player, VillageNotice.GOLEMS);
      }
    }
    return holdsOne;
  }

  static List<IronGolemEntity> of(final ServerWorld world, final Village village) {
    return world.getEntitiesByClass(
        IronGolemEntity.class,
        village.reach(),
        golem -> golem.isAlive() && !golem.isPlayerCreated() && village.owns(golem.getPos()));
  }

  static void standDown(final IronGolemEntity golem, final PlayerEntity player) {
    if (golem.getTarget() == player && golem.getAttacker() != player) {
      golem.stopAnger();
    }
  }
}
