package com.grahambartley.heistcraft.hearing;

import java.util.List;
import net.minecraft.entity.ai.brain.Brain;
import net.minecraft.entity.ai.brain.MemoryModuleState;
import net.minecraft.entity.ai.brain.MemoryModuleType;
import net.minecraft.entity.ai.brain.WalkTarget;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.passive.TameableEntity;
import net.minecraft.entity.passive.VillagerEntity;
import net.minecraft.entity.raid.RaiderEntity;
import net.minecraft.server.world.ServerWorld;

public final class ShotReactions {

  public static final int ANSWER_TICKS = 200;
  public static final int BOLT_TICKS = 40;
  private static final long LOOKS_FOR_TICKS = 600L;
  private static final float LOOK_SPEED = 1.0f;
  private static final int LOOK_FROM = 2;

  private ShotReactions() {}

  static void start(
      final ServerWorld world, final List<MobEntity> hearers, final HeardNoise heard) {
    HeardNoises.tell(hearers.stream().filter(mob -> remembers(world, mob, heard)).toList(), heard);
  }

  public static boolean isBolting(final MobEntity mob) {
    return ShotReaction.of(mob.getClass()) == ShotReaction.BOLT
        && HeardNoises.gunshotWithin(mob, BOLT_TICKS).isPresent();
  }

  private static boolean remembers(
      final ServerWorld world, final MobEntity mob, final HeardNoise heard) {
    return switch (ShotReaction.of(mob.getClass())) {
      case ANSWER, TURN -> true;
      case HIDE -> {
        VillagerCover.take(world, (VillagerEntity) mob, heard.pos());
        yield false;
      }
      case BOLT -> bolts(mob);
      case COME_TO_LOOK -> comesToLook(mob, heard);
      case NONE -> false;
    };
  }

  private static boolean bolts(final MobEntity mob) {
    if (mob instanceof TameableEntity pet && pet.isSitting()) {
      return false;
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
