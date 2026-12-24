package com.grahambartley.heistcraft.hearing;

import java.util.Optional;
import net.minecraft.entity.ai.FuzzyTargeting;
import net.minecraft.entity.ai.brain.Activity;
import net.minecraft.entity.ai.brain.Brain;
import net.minecraft.entity.ai.brain.MemoryModuleType;
import net.minecraft.entity.ai.brain.WalkTarget;
import net.minecraft.entity.passive.VillagerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.GlobalPos;
import net.minecraft.world.poi.PointOfInterestStorage;
import net.minecraft.world.poi.PointOfInterestTypes;

public final class VillagerCover {

  static final int HIDES_TICKS = 300;
  static final int BED_WITHIN = 32;
  static final int RUNS_ACROSS = 16;
  static final int RUNS_UP = 7;
  static final float RUN_SPEED = 0.7f;

  private VillagerCover() {}

  static boolean take(final ServerWorld world, final VillagerEntity villager, final BlockPos shot) {
    final Brain<VillagerEntity> brain = villager.getBrain();
    if (world.getRaidAt(villager.getBlockPos()) != null || brain.hasActivity(Activity.PANIC)) {
      return false;
    }
    brain.remember(MemoryModuleType.HEARD_BELL_TIME, world.getTime());
    if (brain.hasActivity(Activity.HIDE) && brain.hasMemoryModule(MemoryModuleType.HIDING_PLACE)) {
      return true;
    }
    brain.forget(MemoryModuleType.WALK_TARGET);
    brain.forget(MemoryModuleType.LOOK_TARGET);
    brain.forget(MemoryModuleType.INTERACTION_TARGET);
    brain.forget(MemoryModuleType.BREED_TARGET);
    final BlockPos cover =
        hasBed(world, villager)
            ? villager.getBlockPos()
            : awayFrom(villager, shot).orElse(villager.getBlockPos());
    brain.remember(MemoryModuleType.HIDING_PLACE, GlobalPos.create(world.getRegistryKey(), cover));
    if (!cover.equals(villager.getBlockPos())) {
      brain.remember(MemoryModuleType.WALK_TARGET, new WalkTarget(cover, RUN_SPEED, 1));
    }
    return true;
  }

  public static void leaveToPanic(final VillagerEntity villager) {
    if (HeardNoises.gunshotWithin(villager, HIDES_TICKS).isPresent()) {
      HeardNoises.forget(villager);
      villager.getBrain().forget(MemoryModuleType.HEARD_BELL_TIME);
      villager.getBrain().forget(MemoryModuleType.HIDING_PLACE);
    }
  }

  private static boolean hasBed(final ServerWorld world, final VillagerEntity villager) {
    return villager.getBrain().hasMemoryModule(MemoryModuleType.HOME)
        || world
            .getPointOfInterestStorage()
            .getPosition(
                type -> type.matchesKey(PointOfInterestTypes.HOME),
                pos -> true,
                villager.getBlockPos(),
                BED_WITHIN,
                PointOfInterestStorage.OccupationStatus.ANY)
            .isPresent();
  }

  private static Optional<BlockPos> awayFrom(final VillagerEntity villager, final BlockPos shot) {
    return Optional.ofNullable(
            FuzzyTargeting.findFrom(villager, RUNS_ACROSS, RUNS_UP, shot.toCenterPos()))
        .map(BlockPos::ofFloored);
  }
}
