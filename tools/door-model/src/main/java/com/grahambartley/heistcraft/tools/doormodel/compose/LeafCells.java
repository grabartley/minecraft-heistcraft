package com.grahambartley.heistcraft.tools.doormodel.compose;

import com.grahambartley.heistcraft.tools.doormodel.edges.EdgeStagger;
import com.grahambartley.heistcraft.tools.doormodel.num.Py;
import com.grahambartley.heistcraft.tools.doormodel.preview.Docs;
import com.grahambartley.heistcraft.tools.doormodel.slice.BlockModels;
import com.grahambartley.heistcraft.tools.doormodel.slice.CellSlicer;
import com.grahambartley.heistcraft.tools.doormodel.slice.Mirror;
import com.grahambartley.heistcraft.tools.doormodel.slice.Slots;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public final class LeafCells {

  public record Piece(Map<String, Object> left, Optional<Map<String, Object>> right) {}

  private LeafCells() {}

  public static Piece piece(
      final List<Map<String, Object>> cubes,
      final LeafFrame frame,
      final double front,
      final int width,
      final int height,
      final int column,
      final int row,
      final String particle,
      final boolean hinged) {
    final Slots slots = new Slots();
    final CellSlicer.Cell cell =
        new CellSlicer.Cell(
            (long) column * LeafSize.CELL,
            (long) row * LeafSize.CELL,
            column == 0,
            column == width - 1,
            row == 0,
            row == height - 1);
    final List<Map<String, Object>> elements =
        CellSlicer.cut(
            owned(cubes, frame, width, height, column, row),
            List.of(),
            frame.along(),
            frame.up(),
            cell,
            slots);
    if (cell.firstColumn()) {
      EdgeStagger.stagger(
          elements, new EdgeStagger.Edge(frame.along(), false, frame.depth(), front));
    }
    if (cell.lastColumn()) {
      EdgeStagger.stagger(
          elements, new EdgeStagger.Edge(frame.along(), true, frame.depth(), front));
    }
    if (cell.bottomRow()) {
      EdgeStagger.stagger(elements, new EdgeStagger.Edge(frame.up(), false, frame.depth(), front));
    }
    if (cell.topRow()) {
      EdgeStagger.stagger(elements, new EdgeStagger.Edge(frame.up(), true, frame.depth(), front));
    }
    final Map<String, Object> left = BlockModels.model(elements, slots, particle);
    if (!hinged) {
      return new Piece(left, Optional.empty());
    }
    return new Piece(
        left,
        Optional.of(BlockModels.model(elements.stream().map(Mirror::z).toList(), slots, particle)));
  }

  static List<Map<String, Object>> owned(
      final List<Map<String, Object>> cubes,
      final LeafFrame frame,
      final int width,
      final int height,
      final int column,
      final int row) {
    final List<Map<String, Object>> owned = new ArrayList<>();
    for (final Map<String, Object> cube : cubes) {
      if (!CellSlicer.rotated(cube)
          || (owner(cube, frame.along(), width) == column
              && owner(cube, frame.up(), height) == row)) {
        owned.add(cube);
      }
    }
    return owned;
  }

  private static int owner(final Map<String, Object> cube, final int axis, final int cells) {
    final double origin = Py.d(Docs.list(cube.get("origin")).get(axis));
    return Math.max(0, Math.min(cells - 1, (int) Math.floor(origin / LeafSize.CELL)));
  }
}
