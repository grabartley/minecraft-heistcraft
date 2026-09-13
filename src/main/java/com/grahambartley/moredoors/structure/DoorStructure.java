package com.grahambartley.moredoors.structure;

import com.grahambartley.moredoors.block.DoorColumn;
import com.grahambartley.moredoors.block.DoorSegment;
import com.grahambartley.moredoors.frame.DoorOrientation;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import net.minecraft.block.enums.DoorHinge;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;

public record DoorStructure(
    BlockPos origin, Direction facing, int width, int height, int leftLeafWidth) {

  public static final Codec<DoorStructure> CODEC =
      RecordCodecBuilder.create(
          instance ->
              instance
                  .group(
                      BlockPos.CODEC.fieldOf("origin").forGetter(DoorStructure::origin),
                      Direction.CODEC.fieldOf("facing").forGetter(DoorStructure::facing),
                      Codec.INT.fieldOf("width").forGetter(DoorStructure::width),
                      Codec.INT.fieldOf("height").forGetter(DoorStructure::height),
                      Codec.INT.fieldOf("left_leaf_width").forGetter(DoorStructure::leftLeafWidth))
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
  }

  public Direction widthDirection() {
    return DoorOrientation.widthDirection(facing);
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
    return origin.offset(widthDirection(), column).up(row);
  }

  public Direction swingDirection() {
    return DoorSwing.direction(facing);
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

  public DoorColumn columnAt(final int column) {
    return DoorColumn.forColumn(leafLocalIndex(column), leafWidth(leafOf(column)));
  }

  public BlockPos openPosAt(final int column, final int row) {
    final int leaf = leafOf(column);
    return posAt(hingeColumn(leaf), row).offset(swingDirection(), leafLocalIndex(column));
  }

  public List<BlockPos> openPositions() {
    final List<BlockPos> positions = new ArrayList<>(size());
    for (int column = 0; column < width; column++) {
      for (int row = 0; row < height; row++) {
        positions.add(openPosAt(column, row));
      }
    }
    return positions;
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

  public List<BlockPos> positions() {
    final List<BlockPos> positions = new ArrayList<>(size());
    for (int column = 0; column < width; column++) {
      for (int row = 0; row < height; row++) {
        positions.add(posAt(column, row));
      }
    }
    return positions;
  }

  public boolean contains(final BlockPos pos) {
    return column(pos) >= 0 && row(pos) >= 0;
  }

  public int column(final BlockPos pos) {
    final Direction across = widthDirection();
    final int along =
        (pos.getX() - origin.getX()) * across.getOffsetX()
            + (pos.getZ() - origin.getZ()) * across.getOffsetZ();
    final boolean onLine =
        pos.getX() - origin.getX() == along * across.getOffsetX()
            && pos.getZ() - origin.getZ() == along * across.getOffsetZ();
    return onLine && along >= 0 && along < width ? along : -1;
  }

  public int row(final BlockPos pos) {
    final int row = pos.getY() - origin.getY();
    return row >= 0 && row < height ? row : -1;
  }

  public DoorSegment segmentAt(final BlockPos pos) {
    return DoorSegment.forRow(row(pos), height);
  }

  public DoorHinge hingeForColumn(final int column) {
    return column < leftLeafWidth
        ? DoorHinges.hingedAtFirstColumn(facing)
        : DoorHinges.hingedAtLastColumn(facing);
  }
}
