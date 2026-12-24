package com.grahambartley.heistcraft.vault.heat;

import com.grahambartley.heistcraft.hearing.Earshot.Listener;
import com.grahambartley.heistcraft.vault.VaultTypes;
import com.grahambartley.heistcraft.vault.site.VaultSite;
import com.grahambartley.heistcraft.vault.site.VaultSites;
import java.util.Objects;
import java.util.stream.Stream;
import net.minecraft.block.entity.SculkSensorBlockEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockBox;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.Vec3d;

public final class VaultSculkEars {

  private VaultSculkEars() {}

  public static Stream<Listener<Long>> listening(
      final ServerWorld world, final Vec3d from, final double reach) {
    final Box heard = Box.of(from, 0.0, 0.0, 0.0).expand(reach);
    return VaultSites.of(world).active().stream()
        .filter(site -> site.type().equals(VaultTypes.DEEP_RESERVE))
        .filter(site -> Box.enclosing(low(site.bounds()), high(site.bounds())).intersects(heard))
        .flatMap(
            site ->
                sensors(world, site, heard)
                    .map(
                        pos ->
                            new Listener<>(site.key(), pos.toCenterPos().squaredDistanceTo(from))));
  }

  private static Stream<BlockPos> sensors(
      final ServerWorld world, final VaultSite site, final Box heard) {
    final ChunkPos from =
        new ChunkPos(
            BlockPos.ofFloored(
                Math.max(heard.minX, site.bounds().getMinX()),
                0.0,
                Math.max(heard.minZ, site.bounds().getMinZ())));
    final ChunkPos to =
        new ChunkPos(
            BlockPos.ofFloored(
                Math.min(heard.maxX, site.bounds().getMaxX()),
                0.0,
                Math.min(heard.maxZ, site.bounds().getMaxZ())));
    return ChunkPos.stream(from, to)
        .map(chunk -> world.getChunkManager().getWorldChunk(chunk.x, chunk.z))
        .filter(Objects::nonNull)
        .flatMap(chunk -> chunk.getBlockEntities().values().stream())
        .filter(SculkSensorBlockEntity.class::isInstance)
        .map(sensor -> sensor.getPos())
        .filter(site::contains);
  }

  private static BlockPos low(final BlockBox box) {
    return new BlockPos(box.getMinX(), box.getMinY(), box.getMinZ());
  }

  private static BlockPos high(final BlockBox box) {
    return new BlockPos(box.getMaxX(), box.getMaxY(), box.getMaxZ());
  }
}
