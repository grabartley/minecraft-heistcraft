package com.grahambartley.heistcraft.village.theft;

import com.grahambartley.heistcraft.awareness.CrimeSeen;
import com.grahambartley.heistcraft.awareness.HeistMasks;
import com.grahambartley.heistcraft.awareness.HeistWatchers;
import com.grahambartley.heistcraft.village.theft.TheftLog.Spot;
import com.grahambartley.heistcraft.village.theft.TheftLog.Theft;
import com.grahambartley.shared.awareness.api.WatcherSight;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.minecraft.entity.LivingEntity;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.GlobalPos;

public final class VillageThefts {

  private static final TheftLog THEFTS = new TheftLog();
  private static final int ANGRY_PUFFS = 5;
  private static final double PUFF_SPREAD = 0.4;
  private static final double PUFF_LIFT = 0.4;

  private VillageThefts() {}

  public static void register() {
    VillageChests.register();
    VillageNotices.register();
    GolemChases.register();
    VillageClock.register();
    CrimeSeen.EVENT.register(
        (world, witness, player, act) ->
            act.chest().ifPresent(chest -> caught(world, witness, player, chest)));
    ServerLifecycleEvents.SERVER_STOPPED.register(server -> THEFTS.clear());
  }

  static void stolen(final ServerPlayerEntity player, final BlockPos chest, final Village village) {
    if (!WatcherSight.seeable(player)) {
      return;
    }
    THEFTS.took(spot(player, chest), village, player.getServer().getTicks());
    HeistWatchers.stoleFrom(player, chest);
  }

  private static void caught(
      final ServerWorld world,
      final LivingEntity witness,
      final ServerPlayerEntity player,
      final BlockPos chest) {
    THEFTS
        .find(spot(player, chest), world.getServer().getTicks())
        .filter(theft -> answer(world, player, chest, theft))
        .ifPresent(
            theft -> {
              VillageNotices.tell(player, VillageNotice.CAUGHT);
              world.spawnParticles(
                  ParticleTypes.ANGRY_VILLAGER,
                  witness.getX(),
                  witness.getEyeY() + PUFF_LIFT,
                  witness.getZ(),
                  ANGRY_PUFFS,
                  PUFF_SPREAD,
                  PUFF_SPREAD,
                  PUFF_SPREAD,
                  0.0);
            });
  }

  private static boolean answer(
      final ServerWorld world,
      final ServerPlayerEntity player,
      final BlockPos chest,
      final Theft theft) {
    if (HeistMasks.hides(player)) {
      if (!theft.chaseOnce()) {
        return false;
      }
      GolemChases.start(world, theft.village(), player, chest);
      return true;
    }
    if (!theft.blameOnce()) {
      return false;
    }
    VillageRecords.of(world)
        .change(
            theft.village(),
            record -> record.change(player.getUuid(), grudge -> grudge.plus(Grudge.FOR_A_CHEST)));
    return true;
  }

  private static Spot spot(final ServerPlayerEntity player, final BlockPos chest) {
    return new Spot(player.getUuid(), GlobalPos.create(player.getWorld().getRegistryKey(), chest));
  }
}
