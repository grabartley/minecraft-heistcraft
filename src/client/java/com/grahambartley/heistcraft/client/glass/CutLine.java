package com.grahambartley.heistcraft.client.glass;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.shape.VoxelShape;

record CutLine(Direction side, double depth, double lowU, double lowV, double highU, double highV) {

  static final int STEPS = 8;
  private static final double INSET = 2.0 / 16.0;
  private static final double WIDEST_INSET = 0.25;
  private static final double SAME_FACE = 0.01;

  record Piece(double fromU, double fromV, double toU, double toV) {

    double length() {
      return Math.abs(toU - fromU) + Math.abs(toV - fromV);
    }
  }

  static Optional<CutLine> on(final VoxelShape shape, final Direction side, final double depth) {
    CutLine line = null;
    for (final Box box : shape.getBoundingBoxes()) {
      final double face =
          side.getDirection() == Direction.AxisDirection.POSITIVE
              ? box.getMax(side.getAxis())
              : box.getMin(side.getAxis());
      if (Math.abs(face - depth) < SAME_FACE) {
        final CutLine part =
            new CutLine(
                side,
                face,
                box.getMin(acrossOf(side)),
                box.getMin(upOf(side)),
                box.getMax(acrossOf(side)),
                box.getMax(upOf(side)));
        line = line == null ? part : line.joinedWith(part);
      }
    }
    return Optional.ofNullable(line).map(CutLine::insideTheEdge);
  }

  static int stepsAt(final double progress) {
    return Math.min(STEPS, (int) Math.floor(progress * STEPS) + 1);
  }

  List<Piece> pieces(final int steps) {
    final double middle = (lowU + highU) / 2.0;
    final double first = clockwiseGoesUp(side) ? highU : lowU;
    final double second = lowU + highU - first;
    final double[][] corners = {
      {middle, highV},
      {first, highV},
      {first, lowV},
      {second, lowV},
      {second, highV},
      {middle, highV}
    };
    final double around = 2.0 * (highU - lowU + highV - lowV);
    double left = around * steps / STEPS;
    final List<Piece> pieces = new ArrayList<>();
    for (int corner = 0; corner + 1 < corners.length && left > 0.0; corner++) {
      final double[] from = corners[corner];
      final double[] to = corners[corner + 1];
      final Piece whole = new Piece(from[0], from[1], to[0], to[1]);
      final double share = Math.min(1.0, left / whole.length());
      pieces.add(
          new Piece(
              from[0],
              from[1],
              from[0] + (to[0] - from[0]) * share,
              from[1] + (to[1] - from[1]) * share));
      left -= whole.length();
    }
    return pieces;
  }

  Vec3d at(final double u, final double v, final double lift) {
    final double out = depth + side.getDirection().offset() * lift;
    return switch (side.getAxis()) {
      case X -> new Vec3d(out, v, u);
      case Y -> new Vec3d(u, out, v);
      case Z -> new Vec3d(u, v, out);
    };
  }

  private static Direction.Axis acrossOf(final Direction side) {
    return side.getAxis() == Direction.Axis.X ? Direction.Axis.Z : Direction.Axis.X;
  }

  private static boolean clockwiseGoesUp(final Direction side) {
    return switch (side) {
      case SOUTH, WEST, DOWN -> true;
      case NORTH, EAST, UP -> false;
    };
  }

  private static Direction.Axis upOf(final Direction side) {
    return side.getAxis() == Direction.Axis.Y ? Direction.Axis.Z : Direction.Axis.Y;
  }

  private CutLine joinedWith(final CutLine other) {
    return new CutLine(
        side,
        depth,
        Math.min(lowU, other.lowU),
        Math.min(lowV, other.lowV),
        Math.max(highU, other.highU),
        Math.max(highV, other.highV));
  }

  private CutLine insideTheEdge() {
    final double u = Math.min(INSET, (highU - lowU) * WIDEST_INSET);
    final double v = Math.min(INSET, (highV - lowV) * WIDEST_INSET);
    return new CutLine(side, depth, lowU + u, lowV + v, highU - u, highV - v);
  }
}
