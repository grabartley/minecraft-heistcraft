package com.grahambartley.heistcraft.vault.world;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import net.minecraft.util.math.BlockBox;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;

public final class VaultStepPlan {

  public static final int LENGTH = 24;
  static final int HEADROOM = 3;
  private static final int DEEPEST_FILL = 64;

  public record Step(BlockPos tread, Direction facing, int ground) {}

  private VaultStepPlan() {}

  public static Optional<List<Step>> plan(
      final VaultThreshold door,
      final List<BlockBox> others,
      final VaultSiting.Solid solid,
      final int bottomY) {
    final List<Step> steps = new ArrayList<>();
    boolean meetsGround = false;
    final BlockPos floor = door.floor();
    final Direction side = door.out().rotateYClockwise();
    for (int step = 1; step <= LENGTH; step++) {
      final int away = step;
      for (int across = -1; across <= 1; across++) {
        final BlockPos at = floor.offset(door.out(), away).offset(side, across);
        if (others.stream().anyMatch(box -> standsInTheWay(box, at, away))) {
          continue;
        }
        final BlockPos upFeet = at.up(away + 1);
        if (solid.at(upFeet.getX(), upFeet.getY(), upFeet.getZ())) {
          steps.add(new Step(upFeet.down(), door.out(), upFeet.getY() - 1));
          continue;
        }
        final int tread = floor.getY() - away + 1;
        final int ground = groundUnder(solid, at, bottomY);
        if (ground < tread) {
          steps.add(new Step(at.withY(tread), door.out().getOpposite(), ground));
        } else if (across == 0) {
          meetsGround = true;
        }
      }
    }
    return meetsGround ? Optional.of(steps) : Optional.empty();
  }

  static boolean standsInTheWay(final BlockBox piece, final BlockPos at, final int away) {
    return piece.contains(at.withY(piece.getMinY()))
        && piece.getMinY() <= at.getY() + away + 1 + HEADROOM
        && piece.getMaxY() >= at.getY() - away;
  }

  private static int groundUnder(
      final VaultSiting.Solid solid, final BlockPos at, final int bottomY) {
    final int lowest = Math.max(bottomY, at.getY() - DEEPEST_FILL);
    int y = at.getY();
    while (y > lowest && !solid.at(at.getX(), y, at.getZ())) {
      y--;
    }
    return y;
  }
}
