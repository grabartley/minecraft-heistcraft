package com.grahambartley.heistcraft.village.theft;

import com.grahambartley.heistcraft.awareness.Onlookers;
import java.util.Comparator;
import java.util.Optional;
import net.minecraft.block.BellBlock;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LargeEntitySpawnHelper;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.ai.brain.BlockPosLookTarget;
import net.minecraft.entity.ai.brain.MemoryModuleType;
import net.minecraft.entity.passive.VillagerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Position;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.poi.PointOfInterestStorage;
import net.minecraft.world.poi.PointOfInterestTypes;

final class VillageBell {

  private static final double ANSWERS_WITHIN = 48.0;

  private static final int SPAWN_TRIES = 10;
  private static final int SPAWN_ACROSS = 8;
  private static final int SPAWN_UP = 6;

  private VillageBell() {}

  static void raiseTheAlarm(final ServerWorld world, final Village village, final BlockPos chest) {
    final Optional<BlockPos> bell = find(world, village, chest);
    bell.ifPresent(pos -> ring(world, village, pos));
    final BlockPos alarm = bell.orElse(chest);
    final boolean answered =
        VillageGolems.of(world, village).stream().anyMatch(golem -> answers(golem.getPos(), alarm));
    if (answered || !VillageRecords.of(world).of(village).golemMayCome()) {
      return;
    }
    LargeEntitySpawnHelper.trySpawnAt(
            EntityType.IRON_GOLEM,
            SpawnReason.MOB_SUMMONED,
            world,
            alarm,
            SPAWN_TRIES,
            SPAWN_ACROSS,
            SPAWN_UP,
            LargeEntitySpawnHelper.Requirements.IRON_GOLEM)
        .ifPresent(golem -> VillageRecords.of(world).change(village, VillageRecord::golemCame));
  }

  static boolean answers(final Position golem, final BlockPos alarm) {
    return Vec3d.ofCenter(alarm).isInRange(golem, ANSWERS_WITHIN);
  }

  private static Optional<BlockPos> find(
      final ServerWorld world, final Village village, final BlockPos chest) {
    final int across =
        MathHelper.ceil(
            Math.hypot(village.bounds().getBlockCountX(), village.bounds().getBlockCountZ())
                + Village.REACH);
    return world
        .getPointOfInterestStorage()
        .getNearestPosition(
            type -> type.matchesKey(PointOfInterestTypes.MEETING),
            pos ->
                village.owns(Vec3d.ofCenter(pos))
                    && world.isChunkLoaded(pos)
                    && world.getBlockState(pos).getBlock() instanceof BellBlock,
            chest,
            across,
            PointOfInterestStorage.OccupationStatus.ANY);
  }

  private static void ring(final ServerWorld world, final Village village, final BlockPos bell) {
    world
        .getEntitiesByClass(
            VillagerEntity.class,
            village.reach(),
            villager -> Onlookers.VILLAGE.include(villager) && village.owns(villager.getPos()))
        .stream()
        .min(Comparator.comparingDouble(villager -> villager.squaredDistanceTo(bell.toCenterPos())))
        .ifPresent(
            villager -> {
              villager
                  .getBrain()
                  .remember(MemoryModuleType.LOOK_TARGET, new BlockPosLookTarget(bell));
              ((BellBlock) world.getBlockState(bell).getBlock()).ring(villager, world, bell, null);
            });
  }
}
