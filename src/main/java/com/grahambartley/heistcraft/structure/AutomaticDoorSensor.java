package com.grahambartley.heistcraft.structure;

import com.grahambartley.heistcraft.block.entity.AutomaticDoorBlockEntity;
import com.grahambartley.heistcraft.config.ServerConfigHolder;
import com.grahambartley.heistcraft.config.SlidingDoorConfig;
import java.util.Optional;
import net.minecraft.block.BlockState;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

public final class AutomaticDoorSensor {

  public static final int CHECK_EVERY_TICKS = 10;
  public static final int CLOSE_AFTER_TICKS = 20;

  private AutomaticDoorSensor() {}

  public static void tick(
      final World world,
      final BlockPos pos,
      final BlockState state,
      final AutomaticDoorBlockEntity entity) {
    if (!(world instanceof ServerWorld server) || !isCheckTick(server.getTime(), pos)) {
      return;
    }
    final SlidingDoorConfig config = ServerConfigHolder.current().slidingDoors();
    if (!config.opensAutomaticDoorsOnApproach()) {
      return;
    }
    final Optional<DoorStructure> found = DoorStructures.at(server, pos);
    if (found.isEmpty() || !found.get().origin().equals(pos)) {
      return;
    }
    final DoorStructure structure = found.get();
    final long now = server.getTime();
    final Optional<PlayerEntity> player = firstPlayerInRange(server, structure);
    if (player.isPresent()) {
      entity.sawPlayerAt(now);
      if (!DoorStructureToggle.isOpen(server, structure)) {
        SlidingDoorToggle.setOpen(server, structure, true, player.get());
      }
      return;
    }
    if (DoorStructureToggle.isOpen(server, structure)
        && !DoorStructureRedstone.isRecordedPowered(server, structure)
        && entity.noPlayerSince(now, CLOSE_AFTER_TICKS)) {
      SlidingDoorToggle.setOpen(server, structure, false, null);
    }
  }

  public static boolean isCheckTick(final long tick, final BlockPos pos) {
    return Math.floorMod(tick + pos.hashCode(), CHECK_EVERY_TICKS) == 0;
  }

  public static boolean anyPlayerInRange(final ServerWorld world, final DoorStructure structure) {
    return firstPlayerInRange(world, structure).isPresent();
  }

  public static Box detectionBox(final DoorStructure structure, final int distance) {
    final Direction facing = structure.facing();
    return Box.enclosing(
            structure.origin(), structure.posAt(structure.width() - 1, structure.height() - 1))
        .expand(
            Math.abs(facing.getOffsetX()) * distance,
            0.0,
            Math.abs(facing.getOffsetZ()) * distance);
  }

  private static Optional<PlayerEntity> firstPlayerInRange(
      final ServerWorld world, final DoorStructure structure) {
    final int distance =
        ServerConfigHolder.current().slidingDoors().automatic().detectionDistance();
    return world
        .getEntitiesByClass(
            PlayerEntity.class,
            detectionBox(structure, distance),
            player -> !player.isSpectator() && player.isAlive())
        .stream()
        .findFirst();
  }
}
