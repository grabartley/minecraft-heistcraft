package com.grahambartley.heistcraft.advancement;

import com.grahambartley.heistcraft.block.DrawbridgeDoorBlock;
import com.grahambartley.heistcraft.structure.DoorStructure;
import com.grahambartley.heistcraft.structure.DoorStructures;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.registry.tag.FluidTags;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;

public final class DrawbridgeCrossings {

  private static final DrawbridgeCrossings SHARED = new DrawbridgeCrossings();

  private final Map<UUID, DrawbridgeCrossing> underway = new ConcurrentHashMap<>();

  public static DrawbridgeCrossings shared() {
    return SHARED;
  }

  public static void register() {
    ServerPlayConnectionEvents.DISCONNECT.register(
        (handler, server) -> SHARED.underway.remove(handler.getPlayer().getUuid()));
    ServerLifecycleEvents.SERVER_STOPPED.register(server -> SHARED.clear());
  }

  public void clear() {
    underway.clear();
  }

  public void stepped(
      final ServerWorld world, final ServerPlayerEntity player, final BlockPos cell) {
    final Optional<DoorStructure> found = DoorStructures.at(world, cell);
    if (found.isEmpty()) {
      return;
    }
    final DoorStructure bridge = found.get();
    final int row = rowOf(bridge, cell);
    final boolean water = isOverWater(world, cell);
    final DrawbridgeCrossing current = underway.get(player.getUuid());
    final DrawbridgeCrossing crossing =
        current != null && current.origin().equals(bridge.origin())
            ? current.steppedOn(row, water)
            : DrawbridgeCrossing.startingAt(bridge.origin(), row, water);
    if (crossing.spans(bridge.height())) {
      underway.remove(player.getUuid());
      ModCriteria.MILESTONE.trigger(player, DoorMilestone.DRAWBRIDGE_CROSSED);
    } else {
      underway.put(player.getUuid(), crossing);
    }
  }

  private static int rowOf(final DoorStructure bridge, final BlockPos cell) {
    final Direction outward = bridge.outward();
    final BlockPos offset = cell.subtract(bridge.origin());
    return offset.getX() * outward.getOffsetX() + offset.getZ() * outward.getOffsetZ();
  }

  private static boolean isOverWater(final ServerWorld world, final BlockPos cell) {
    return world.getBlockState(cell).get(DrawbridgeDoorBlock.WATERLOGGED)
        || world.getFluidState(cell.down()).isIn(FluidTags.WATER);
  }
}
