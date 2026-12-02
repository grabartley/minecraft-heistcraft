package com.grahambartley.heistcraft.hatch;

import com.grahambartley.heistcraft.advancement.DoorMilestone;
import com.grahambartley.heistcraft.advancement.ModCriteria;
import com.grahambartley.heistcraft.config.ServerConfigHolder;
import com.grahambartley.heistcraft.structure.DoorStructure;
import com.grahambartley.heistcraft.structure.DoorStructures;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.block.BlockState;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;

public final class HatchFalls {

  public static final float GAP_DISTANCE = 10.0f;

  private static final int DRIFT = 1;
  private static final HatchFalls SHARED = new HatchFalls();

  private final Set<UUID> judged = new HashSet<>();

  public static HatchFalls shared() {
    return SHARED;
  }

  public static void register() {
    ServerTickEvents.END_SERVER_TICK.register(SHARED::tick);
    ServerLifecycleEvents.SERVER_STOPPED.register(server -> SHARED.clear());
  }

  public void clear() {
    judged.clear();
  }

  private void tick(final MinecraftServer server) {
    for (final ServerPlayerEntity player : server.getPlayerManager().getPlayerList()) {
      watch(player);
    }
  }

  public void watch(final ServerPlayerEntity player) {
    if (player.fallDistance < GAP_DISTANCE) {
      judged.remove(player.getUuid());
      return;
    }
    if (judged.add(player.getUuid()) && fellThroughHatch(player)) {
      ModCriteria.MILESTONE.trigger(player, DoorMilestone.FELL_THROUGH_HATCH);
    }
  }

  private static boolean fellThroughHatch(final ServerPlayerEntity player) {
    final ServerWorld world = player.getServerWorld();
    final BlockPos feet = player.getBlockPos();
    final int reach = ServerConfigHolder.current().hatches().maxHatchSize();
    final int climb = (int) Math.ceil(player.fallDistance) + 1;
    for (int up = 0; up <= climb; up++) {
      for (int x = -reach; x <= reach; x++) {
        for (int z = -reach; z <= reach; z++) {
          final BlockPos cell = feet.add(x, up, z);
          if (isOpenHinge(world.getBlockState(cell))
              && DoorStructures.at(world, cell)
                  .filter(hatch -> spansColumn(hatch, feet))
                  .isPresent()) {
            return true;
          }
        }
      }
    }
    return false;
  }

  private static boolean isOpenHinge(final BlockState state) {
    return state.getBlock() instanceof HatchBlock
        && state.get(HatchBlock.OPEN)
        && state.get(HatchBlock.PART).staysInTheFloor();
  }

  static boolean spansColumn(final DoorStructure hatch, final BlockPos feet) {
    return hatch.positions().stream()
        .anyMatch(
            cell ->
                Math.abs(cell.getX() - feet.getX()) <= DRIFT
                    && Math.abs(cell.getZ() - feet.getZ()) <= DRIFT);
  }
}
