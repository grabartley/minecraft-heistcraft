package com.grahambartley.moredoors.vault.world;

import java.util.function.IntBinaryOperator;
import java.util.stream.Stream;
import net.minecraft.util.math.BlockBox;

public final class VaultCover {

  private VaultCover() {}

  public static boolean covers(
      final BlockBox room, final int cover, final IntBinaryOperator ground) {
    final int least = room.getMaxY() + cover;
    return Stream.of(
            new int[] {room.getMinX(), room.getMinZ()},
            new int[] {room.getMinX(), room.getMaxZ()},
            new int[] {room.getMaxX(), room.getMinZ()},
            new int[] {room.getMaxX(), room.getMaxZ()},
            new int[] {room.getCenter().getX(), room.getCenter().getZ()})
        .allMatch(column -> ground.applyAsInt(column[0], column[1]) >= least);
  }
}
