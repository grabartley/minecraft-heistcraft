package com.grahambartley.heistcraft.client.render;

import com.grahambartley.heistcraft.structure.DoorStructure;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;

public final class PanelPieces {

  private static final double HALF = 0.5;

  private PanelPieces() {}

  public static List<PanelPiece> of(
      final DoorStructure structure, final double offset, final double headDepth) {
    final List<PanelPiece> pieces = new ArrayList<>(2 * structure.size() + structure.width());
    final double visibleTop = structure.height() - headDepth;
    final double rise = structure.motion().rises() ? offset : 0.0;
    for (int column = 0; column < structure.width(); column++) {
      for (int row = 0; row < structure.height(); row++) {
        final double high = Math.min(1.0, visibleTop - row - rise);
        if (high > 0.0) {
          addCell(pieces, structure, column, row, offset, CellCut.rows(0.0, high));
        }
      }
      if (headDepth > 0.0) {
        pieces.add(PanelPiece.head(structure.posAt(column, structure.height() - 1), headDepth));
      }
    }
    return pieces;
  }

  private static void addCell(
      final List<PanelPiece> pieces,
      final DoorStructure structure,
      final int column,
      final int row,
      final double offset,
      final CellCut rows) {
    final BlockPos pos = structure.posAt(column, row);
    if (structure.motion().slidesSideways() && !structure.motion().parts()) {
      final boolean towardLast = structure.pocketDirection() == structure.widthDirection();
      addPart(pieces, structure, pos, column, offset, rows, 0.0, 1.0, towardLast);
      return;
    }
    if (!structure.motion().parts()) {
      pieces.add(
          PanelPiece.moving(pos, SlidingPanelOffsets.slide(structure, column, offset), rows));
      return;
    }
    if (structure.isMiddleColumn(column)) {
      addPart(pieces, structure, pos, column, offset, rows, 0.0, HALF, false);
      addPart(pieces, structure, pos, column, offset, rows, HALF, 1.0, true);
      return;
    }
    addPart(
        pieces, structure, pos, column, offset, rows, 0.0, 1.0, structure.partsTowardLast(column));
  }

  private static void addPart(
      final List<PanelPiece> pieces,
      final DoorStructure structure,
      final BlockPos pos,
      final int column,
      final double offset,
      final CellCut rows,
      final double from,
      final double to,
      final boolean towardLast) {
    final double low = towardLast ? from : Math.max(from, offset - column);
    final double high = towardLast ? Math.min(to, structure.width() - column - offset) : to;
    if (low >= high) {
      return;
    }
    final Direction width = structure.widthDirection();
    final Direction pocket = towardLast ? width : width.getOpposite();
    pieces.add(
        PanelPiece.moving(
            pos,
            SlidingPanelOffsets.toward(pocket, offset),
            rows.along(width.getAxis(), low, high)));
  }
}
