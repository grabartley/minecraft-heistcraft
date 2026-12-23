package com.grahambartley.heistcraft.vault.twin;

import java.util.List;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;

public final class TwinLayout {

  public static final int KEYHOLE_GAP = 6;
  private static final int FROM_BOX = KEYHOLE_GAP / 2;

  private TwinLayout() {}

  public static List<BlockPos> keyholesOf(final BlockPos box, final Direction facing) {
    final Direction along = facing.rotateYClockwise();
    return List.of(box.up().offset(along, FROM_BOX), box.up().offset(along, -FROM_BOX));
  }

  public static List<BlockPos> boxSpotsOf(final BlockPos keyhole, final Direction facing) {
    final Direction along = facing.rotateYClockwise();
    return List.of(keyhole.down().offset(along, FROM_BOX), keyhole.down().offset(along, -FROM_BOX));
  }

  public static BlockPos partnerOf(final BlockPos keyhole, final BlockPos box) {
    return box.up().multiply(2).subtract(keyhole);
  }
}
