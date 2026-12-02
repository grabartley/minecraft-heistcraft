package com.grahambartley.heistcraft.vault.world;

import java.util.Comparator;
import java.util.List;
import java.util.stream.Stream;
import net.minecraft.util.math.BlockBox;
import net.minecraft.util.math.BlockPos;

public final class VaultCover {

  private static final int SKIRT = 2;

  private VaultCover() {}

  public static BlockBox footprint(final BlockBox room) {
    return room.expand(SKIRT, 0, SKIRT);
  }

  public static List<BlockPos> columnsBeside(
      final BlockBox footprint, final BlockBox readable, final int x, final int z) {
    return Stream.of(
            new BlockPos(footprint.getMinX() - 1, 0, z),
            new BlockPos(footprint.getMaxX() + 1, 0, z),
            new BlockPos(x, 0, footprint.getMinZ() - 1),
            new BlockPos(x, 0, footprint.getMaxZ() + 1))
        .filter(
            column ->
                readable.intersectsXZ(column.getX(), column.getZ(), column.getX(), column.getZ()))
        .sorted(
            Comparator.comparingInt(
                column -> Math.abs(column.getX() - x) + Math.abs(column.getZ() - z)))
        .toList();
  }

  public static int top(final BlockBox room, final int cover) {
    return room.getMaxY() + cover;
  }
}
