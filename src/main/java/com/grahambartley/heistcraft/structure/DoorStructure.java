package com.grahambartley.heistcraft.structure;

import com.grahambartley.heistcraft.block.DoorColumn;
import com.grahambartley.heistcraft.frame.DoorOrientation;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.function.IntPredicate;
import net.minecraft.block.enums.DoorHinge;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;

public record DoorStructure(
    BlockPos origin,
    Direction facing,
    int width,
    int height,
    int leftLeafWidth,
    DoorMotion motion) {

  public static final Codec<DoorStructure> CODEC =
      RecordCodecBuilder.create(
          instance ->
              instance
                  .group(
                      BlockPos.CODEC.fieldOf("origin").forGetter(DoorStructure::origin),
                      Direction.CODEC.fieldOf("facing").forGetter(DoorStructure::facing),
                      Codec.INT.fieldOf("width").forGetter(DoorStructure::width),
                      Codec.INT.fieldOf("height").forGetter(DoorStructure::height),
                      Codec.INT.fieldOf("left_leaf_width").forGetter(DoorStructure::leftLeafWidth),
                      DoorMotion.CODEC
                          .optionalFieldOf("motion", DoorMotion.SWING)
                          .forGetter(DoorStructure::motion))
                  .apply(instance, DoorStructure::new));

  public DoorStructure {
    if (width < 1 || height < 1) {
      throw new IllegalArgumentException("A door structure must be at least one by one");
    }
    if (facing.getAxis() == Direction.Axis.Y) {
      throw new IllegalArgumentException("A door cannot face " + facing + ", it is not level");
    }
    if (leftLeafWidth < 1 || leftLeafWidth > width) {
      throw new IllegalArgumentException(
          "A left leaf of " + leftLeafWidth + " does not fit a door " + width + " wide");
    }
    if (motion == null) {
      throw new IllegalArgumentException("A door structure needs a motion");
    }
    if (motion.neverSplits() && leftLeafWidth != width) {
      throw new IllegalArgumentException("A door that moves as one panel never splits");
    }
  }

  public DoorStructure(
      final BlockPos origin,
      final Direction facing,
      final int width,
      final int height,
      final int leftLeafWidth) {
    this(origin, facing, width, height, leftLeafWidth, DoorMotion.SWING);
  }

  public Direction widthDirection() {
    return motion.isHatch() ? facing : DoorOrientation.widthDirection(facing);
  }

  public Direction rowDirection() {
    return motion.isHatch() ? facing.rotateYClockwise() : Direction.UP;
  }

  public int size() {
    return width * height;
  }

  public boolean isDouble() {
    return DoorLeafSplit.isDouble(width, leftLeafWidth);
  }

  public int rightLeafWidth() {
    return width - leftLeafWidth;
  }

  public BlockPos posAt(final int column, final int row) {
    return origin.offset(widthDirection(), column).offset(rowDirection(), row);
  }

  public Direction swingDirection() {
    return facing;
  }

  public int leafOf(final int column) {
    return column < leftLeafWidth ? 0 : 1;
  }

  public int leafWidth(final int leaf) {
    return leaf == 0 ? leftLeafWidth : rightLeafWidth();
  }

  public int hingeColumn(final int leaf) {
    return leaf == 0 ? 0 : width - 1;
  }

  public int leafLocalIndex(final int column) {
    final int leaf = leafOf(column);
    return leaf == 0 ? column : hingeColumn(1) - column;
  }

  public int leafLocalRow(final int column, final int row) {
    return leafOf(column) == 0 ? row : height - 1 - row;
  }

  public DoorColumn columnAt(final int column) {
    return DoorColumn.forColumn(leafLocalIndex(column), leafWidth(leafOf(column)));
  }

  public Direction outward() {
    return facing.getOpposite();
  }

  public BlockPos openPosAt(final int column, final int row) {
    if (motion.slides()) {
      return posAt(column, row);
    }
    if (motion.lowers()) {
      return posAt(column, 0).offset(outward(), row);
    }
    final int leaf = leafOf(column);
    if (motion.isHatch()) {
      return posAt(hingeColumn(leaf), row).up(leafLocalIndex(column) + 1);
    }
    return posAt(hingeColumn(leaf), row).offset(swingDirection(), leafLocalIndex(column));
  }

  public List<BlockPos> openPositions() {
    return positionsWith(row -> true);
  }

  public List<BlockPos> swingOnlyPositions() {
    final Set<BlockPos> closed = Set.copyOf(positions());
    return openPositions().stream().filter(pos -> !closed.contains(pos)).toList();
  }

  public List<BlockPos> reservedPositions() {
    final List<BlockPos> reserved = new ArrayList<>(positions());
    reserved.addAll(swingOnlyPositions());
    return reserved;
  }

  public List<BlockPos> positionsWhen(final boolean open) {
    return open ? openPositions() : positions();
  }

  public BlockPos cellPos(final int column, final int row, final boolean open) {
    return open ? openPosAt(column, row) : posAt(column, row);
  }

  public List<BlockPos> positionsWith(final IntPredicate openRows) {
    final List<BlockPos> positions = new ArrayList<>(size());
    for (int column = 0; column < width; column++) {
      for (int row = 0; row < height; row++) {
        positions.add(cellPos(column, row, openRows.test(row)));
      }
    }
    if (motion.isHatch()) {
      for (int row = 0; row < height; row++) {
        if (openRows.test(row)) {
          positions.add(posAt(hingeColumn(0), row));
          if (isDouble()) {
            positions.add(posAt(hingeColumn(1), row));
          }
        }
      }
    }
    return positions;
  }

  public boolean keepsClosedCell(final int column, final int row) {
    return motion.isHatch()
        ? column == hingeColumn(leafOf(column))
        : openPosAt(column, row).equals(posAt(column, row));
  }

  public List<BlockPos> positions() {
    return positionsWith(row -> false);
  }

  public Direction pocketDirection() {
    return switch (motion) {
      case SLIDE_TOWARD_FIRST -> widthDirection().getOpposite();
      case SLIDE_TOWARD_LAST -> widthDirection();
      case RISE -> Direction.UP;
      case PART ->
          throw new IllegalStateException("A parting door has a pocket on each side of it");
      case LOWER -> throw new IllegalStateException("A drawbridge lowers, it has no pocket");
      case HATCH -> throw new IllegalStateException("A hatch swings up, it has no pocket");
      case SWING -> throw new IllegalStateException("A swinging door has no pocket");
    };
  }

  public Direction pocketDirectionAt(final int column) {
    if (!motion.parts()) {
      return pocketDirection();
    }
    return partsTowardLast(column) ? widthDirection() : widthDirection().getOpposite();
  }

  public boolean partsTowardLast(final int column) {
    return motion.parts() && column * 2 > width - 1;
  }

  public boolean isMiddleColumn(final int column) {
    return motion.parts() && column * 2 == width - 1;
  }

  public int cellFromPocket(final int column, final int row) {
    return switch (motion) {
      case SLIDE_TOWARD_LAST -> width - 1 - column;
      case RISE -> height - 1 - row;
      case SLIDE_TOWARD_FIRST -> column;
      case PART -> partsTowardLast(column) ? width - 1 - column : column;
      case SWING, LOWER, HATCH ->
          throw new IllegalStateException("A door that swings or lowers has no pocket");
    };
  }

  public List<BlockPos> pocketPositions() {
    if (!motion.slidesSideways()) {
      throw new IllegalStateException("Only a door that slides sideways has a pocket in the wall");
    }
    final Direction pocket = pocketDirection();
    final BlockPos pocketEdge =
        motion == DoorMotion.SLIDE_TOWARD_LAST ? posAt(width - 1, 0) : origin;
    final List<BlockPos> positions = new ArrayList<>(size());
    for (int depth = 1; depth <= width; depth++) {
      for (int row = 0; row < height; row++) {
        positions.add(pocketEdge.offset(pocket, depth).up(row));
      }
    }
    return positions;
  }

  public DoorHinge hingeForColumn(final int column) {
    if (motion == DoorMotion.SLIDE_TOWARD_LAST || partsTowardLast(column)) {
      return DoorHinges.hingedAtLastColumn(facing);
    }
    return column < leftLeafWidth
        ? DoorHinges.hingedAtFirstColumn(facing)
        : DoorHinges.hingedAtLastColumn(facing);
  }
}
