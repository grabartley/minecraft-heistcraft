package com.grahambartley.heistcraft.vault.enemy;

import java.util.Comparator;
import java.util.function.BiPredicate;
import java.util.function.Predicate;
import java.util.stream.Stream;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;

final class CoverSpots {

  static final int WITHIN = 8;

  private CoverSpots() {}

  static Stream<BlockPos> nearestFirst(
      final BlockPos from,
      final BlockPos shot,
      final BiPredicate<BlockPos, Direction> solid,
      final Predicate<BlockPos> standable) {
    return BlockPos.stream(from.add(-WITHIN, -WITHIN, -WITHIN), from.add(WITHIN, WITHIN, WITHIN))
        .map(BlockPos::toImmutable)
        .filter(block -> block.getSquaredDistance(from) <= WITHIN * WITHIN)
        .sorted(Comparator.comparingDouble(block -> block.getSquaredDistance(from)))
        .filter(block -> solid.test(block, awayFrom(shot, block)))
        .map(block -> block.offset(awayFrom(shot, block)))
        .filter(standable);
  }

  static boolean covered(
      final BlockPos spot, final BlockPos shot, final BiPredicate<BlockPos, Direction> solid) {
    final Direction away = awayFrom(shot, spot);
    return solid.test(spot.offset(away.getOpposite()), away);
  }

  static Direction awayFrom(final BlockPos shot, final BlockPos block) {
    final int x = block.getX() - shot.getX();
    final int z = block.getZ() - shot.getZ();
    if (Math.abs(x) >= Math.abs(z)) {
      return x >= 0 ? Direction.EAST : Direction.WEST;
    }
    return z >= 0 ? Direction.SOUTH : Direction.NORTH;
  }
}
