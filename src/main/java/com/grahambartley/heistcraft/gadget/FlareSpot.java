package com.grahambartley.heistcraft.gadget;

import java.util.Optional;
import java.util.function.Predicate;
import java.util.stream.Stream;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;

final class FlareSpot {

  private FlareSpot() {}

  static Optional<BlockPos> of(
      final BlockPos landed, final Direction outward, final Predicate<BlockPos> free) {
    return Stream.concat(
            Stream.of(landed, landed.offset(outward)),
            Stream.of(Direction.values()).map(landed::offset))
        .filter(free)
        .findFirst();
  }
}
