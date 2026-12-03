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

public final class LeafCells {

  private static final int ALONG = 2;
  private static final int UP = 1;

  public record Piece(Map<String, Object> left, Map<String, Object> right) {}

  private LeafCells() {}

  public static Piece piece(
      final List<Map<String, Object>> cubes,
      final LeafSize size,
      final int column,
      final int row,
      final String particle) {
    final Slots slots = new Slots();
    final CellSlicer.Cell cell =
        new CellSlicer.Cell(
            (long) column * LeafSize.CELL,
            (long) row * LeafSize.CELL,
            column == 0,
            column == size.width() - 1,
            row == 0,
            row == size.height() - 1);
    final List<Map<String, Object>> elements =
        CellSlicer.cut(owned(cubes, size, column, row), List.of(), ALONG, cell, slots);
    if (cell.firstColumn()) {
      EdgeStagger.stagger(elements, new EdgeStagger.Edge(ALONG, false));
    }
    if (cell.lastColumn()) {
      EdgeStagger.stagger(elements, new EdgeStagger.Edge(ALONG, true));
    }
    if (cell.bottomRow()) {
      EdgeStagger.stagger(elements, new EdgeStagger.Edge(UP, false));
    }
    if (cell.topRow()) {
      EdgeStagger.stagger(elements, new EdgeStagger.Edge(UP, true));
    }
    return new Piece(
        BlockModels.model(elements, slots, particle),
        BlockModels.model(elements.stream().map(Mirror::z).toList(), slots, particle));
  }

  static List<Map<String, Object>> owned(
      final List<Map<String, Object>> cubes, final LeafSize size, final int column, final int row) {
    final List<Map<String, Object>> owned = new ArrayList<>();
    for (final Map<String, Object> cube : cubes) {
      if (!CellSlicer.rotated(cube)
          || (owner(cube, ALONG, size.width()) == column
              && owner(cube, UP, size.height()) == row)) {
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
