package com.grahambartley.heistcraft.gametest;

import com.grahambartley.heistcraft.mixin.ServerEntityManagerAccessor;
import com.grahambartley.heistcraft.mixin.ServerWorldAccessor;
import java.util.function.Supplier;
import net.minecraft.entity.Entity;
import net.minecraft.server.world.ServerEntityManager;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.entity.EntityTrackingStatus;

public final class HiddenChunkEntities {

  private HiddenChunkEntities() {}

  public static <T> T during(
      final ServerWorld world, final ChunkPos chunk, final Supplier<T> action) {
    final ServerEntityManager<Entity> manager =
        ((ServerWorldAccessor) world).heistCraft$entityManager();
    final EntityTrackingStatus before =
        ((ServerEntityManagerAccessor) manager).heistCraft$trackingStatuses().get(chunk.toLong());
    manager.updateTrackingStatus(chunk, EntityTrackingStatus.HIDDEN);
    try {
      return action.get();
    } finally {
      manager.updateTrackingStatus(chunk, before == null ? EntityTrackingStatus.HIDDEN : before);
    }
  }
}
