package com.grahambartley.heistcraft.hearing;

import java.util.List;
import java.util.Optional;
import net.minecraft.entity.ai.brain.Brain;
import net.minecraft.entity.ai.brain.MemoryModuleState;
import net.minecraft.entity.ai.brain.MemoryModuleType;
import net.minecraft.entity.ai.brain.WalkTarget;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.passive.BatEntity;
import net.minecraft.entity.passive.SquidEntity;
import net.minecraft.entity.passive.TameableEntity;
import net.minecraft.entity.passive.VillagerEntity;
import net.minecraft.entity.raid.RaiderEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.Vec3d;

public final class ShotReactions {

  public static final int ANSWER_TICKS = 200;
  public static final int BOLT_TICKS = 40;
  private static final long LOOKS_FOR_TICKS = 600L;
  private static final float LOOK_SPEED = 1.0f;
  private static final int LOOK_FROM = 2;
  private static final double ARRIVED_SQUARED = 9.0;
  private static final double SQUID_DASH = 0.5;

  private ShotReactions() {}

  static void start(
      final ServerWorld world, final List<MobEntity> hearers, final HeardNoise heard) {
    HeardNoises.tell(hearers.stream().filter(mob -> remembers(world, mob, heard)).toList(), heard);
  }

  public static boolean isBolting(final MobEntity mob) {
    return ShotReaction.of(mob.getClass()) == ShotReaction.BOLT
        && HeardNoises.gunshotWithin(mob, BOLT_TICKS).isPresent();
  }

  public static Optional<Float> yawToTheShot(final MobEntity mob) {
    final Optional<Vec3d> shot =
        HeardNoises.of(mob)
            .filter(HeardNoise::gunshot)
            .map(heard -> Vec3d.ofBottomCenter(heard.pos()));
    if (shot.filter(at -> hasReached(mob, at)).isPresent()) {
      HeardNoises.forget(mob);
      return Optional.empty();
    }
    return shot.map(at -> yawAlong(at.x - mob.getX(), at.z - mob.getZ()));
  }

  static boolean hasReached(final MobEntity mob, final Vec3d shot) {
    return mob.squaredDistanceTo(shot) <= ARRIVED_SQUARED;
  }

  static float yawAlong(final double east, final double south) {
    return (float) Math.toDegrees(Math.atan2(-east, south));
  }

  private static boolean remembers(
      final ServerWorld world, final MobEntity mob, final HeardNoise heard) {
    return switch (ShotReaction.of(mob.getClass())) {
      case ANSWER, TURN -> true;
      case HIDE -> {
        VillagerCover.take(world, (VillagerEntity) mob, heard.pos());
        yield false;
      }
      case BOLT -> bolts(mob, heard);
      case COME_TO_LOOK -> comesToLook(mob, heard);
      case NONE -> false;
    };
  }

  private static boolean bolts(final MobEntity mob, final HeardNoise heard) {
    if (mob instanceof TameableEntity pet && pet.isSitting()) {
      return false;
    }
    if (mob instanceof BatEntity bat) {
      bat.setRoosting(false);
    }
    if (mob instanceof SquidEntity squid) {
      final Vec3d away =
          squid.getPos().subtract(heard.pos().toCenterPos()).normalize().multiply(SQUID_DASH);
      squid.setSwimmingVector((float) away.x, 0.0f, (float) away.z);
    }
    mob.getBrain().remember(MemoryModuleType.IS_PANICKING, true, BOLT_TICKS);
    return true;
  }

  private static boolean comesToLook(final MobEntity mob, final HeardNoise heard) {
    if (mob.getTarget() != null || mob instanceof RaiderEntity raider && raider.hasActiveRaid()) {
      return false;
    }
    final Brain<?> brain = mob.getBrain();
    if (!brain.isMemoryInState(MemoryModuleType.WALK_TARGET, MemoryModuleState.REGISTERED)) {
      return true;
    }
    brain.remember(
        MemoryModuleType.WALK_TARGET,
        new WalkTarget(heard.pos(), LOOK_SPEED, LOOK_FROM),
        LOOKS_FOR_TICKS);
    return false;
  }
}
