package com.grahambartley.heistcraft.tools.doormodel.preview;

import com.grahambartley.heistcraft.tools.doormodel.compose.LeafIndex;
import com.grahambartley.heistcraft.tools.doormodel.compose.LeafSize;
import com.grahambartley.heistcraft.tools.doormodel.families.PanelDoors;
import com.grahambartley.heistcraft.tools.doormodel.num.Py;
import java.util.List;
import java.util.Map;

public final class PanelStager {

  private static final double DECK = 3.0;
  private static final double LOWERED = 90.0;

  private PanelStager() {}

  public static void stageCell(
      final Stage stage,
      final String style,
      final Size size,
      final int column,
      final int row,
      final List<List<Object>> cut,
      final List<Object> at) {
    final String piece =
        LeafIndex.of(style, stage.assets())
            .flatMap(index -> index.model(size.width(), size.height(), column, row, "left"))
            .orElseThrow(
                () ->
                    new IllegalStateException(
                        "No composed " + style + " is " + size.width() + "x" + size.height()));
    Map<String, Object> doc = stage.resolve(piece);
    if (cut != null) {
      doc = CellCut.clipAll(doc, alongWidth(cut.get(0)), alongWidth(cut.get(1)));
    }
    stage.add(doc, PanelDoors.DOORS.get(style).southTurn(), at);
  }

  static List<Object> alongWidth(final List<Object> corner) {
    return Docs.numbers(corner.get(2), corner.get(1), corner.get(0));
  }

  public static void stageMoved(
      final Stage stage,
      final String style,
      final PanelDoors.Motion motion,
      final int width,
      final int height,
      final long atX,
      final double progress,
      final double head) {
    final double length =
        switch (motion) {
          case PART -> width / 2.0;
          case RISE -> height;
          default -> width;
        };
    final double offset = progress * (length - 0.25);
    final double top = height - head;
    final double rise = motion == PanelDoors.Motion.RISE ? offset : 0.0;
    final Size size = new Size(width, height);
    for (int c = 0; c < width; c++) {
      for (int row = 0; row < height; row++) {
        final double high = Math.min(1.0, top - row - rise);
        if (high > 0) {
          final List<Object> lo = Docs.numbers(0L, 0L, -16L);
          final List<Object> hi = Docs.numbers(16L, high * 16, 32L);
          final long x = atX + c * 16L;
          final long y = row * 16L;
          switch (motion) {
            case RISE ->
                stageCell(
                    stage,
                    style,
                    size,
                    c,
                    row,
                    List.of(lo, hi),
                    Docs.numbers(x, y + offset * 16, 0L));
            case SLIDE -> {
              final double moved = c * 16 - offset * 16;
              if (moved + 16 > 0) {
                final List<Object> slid = Docs.numbers(Corners.max(0L, -moved), 0L, -16L);
                stageCell(
                    stage,
                    style,
                    size,
                    c,
                    row,
                    List.of(slid, hi),
                    Docs.numbers(atX + moved, y, 0L));
              }
            }
            default -> stageParted(stage, style, size, c, row, offset, high, x, y);
          }
        }
        if (head != 0 && row == height - 1) {
          stageCell(
              stage,
              style,
              size,
              c,
              row,
              List.of(Docs.numbers(0L, (1 - head) * 16, -16L), Docs.numbers(16L, 16L, 32L)),
              Docs.numbers(atX + c * 16L, row * 16L, 0L));
        }
      }
    }
  }

  public static void stageLowered(
      final Stage stage,
      final String style,
      final int width,
      final int height,
      final long atX,
      final double progress) {
    final int start = stage.elements().size();
    stageClosed(stage, style, width, height, atX);
    final double hinge = DECK / 2;
    for (final Map<String, Object> e : stage.elements().subList(start, stage.elements().size())) {
      e.put(
          "origin", Docs.numbers(Docs.list(e.get("origin")).get(0), hinge, LeafSize.CELL - hinge));
      e.put("rotation", Docs.numbers(-LOWERED * progress, 0L, 0L));
    }
  }

  public static void stageClosed(
      final Stage stage, final String style, final int width, final int height, final long atX) {
    for (int c = 0; c < width; c++) {
      for (int row = 0; row < height; row++) {
        stageCell(
            stage,
            style,
            new Size(width, height),
            c,
            row,
            null,
            Docs.numbers(atX + c * 16L, row * 16L, 0L));
      }
    }
  }

  private static void stageParted(
      final Stage stage,
      final String style,
      final Size size,
      final int c,
      final int row,
      final double offset,
      final double high,
      final long x,
      final long y) {
    final List<Object[]> parts =
        size.width() % 2 != 0 && c == size.width() / 2
            ? List.of(new Object[] {0L, 0.5, false}, new Object[] {0.5, 1L, true})
            : List.<Object[]>of(new Object[] {0L, 1L, c >= size.width() / 2.0});
    for (final Object[] part : parts) {
      final boolean toward = (Boolean) part[2];
      final Object low = toward ? part[0] : Corners.max(part[0], offset - c);
      final Object hig = toward ? Corners.min(part[1], size.width() - c - offset) : part[1];
      if (Py.d(low) < Py.d(hig)) {
        final int sign = toward ? 1 : -1;
        stageCell(
            stage,
            style,
            size,
            c,
            row,
            List.of(
                Docs.numbers(Py.mul(low, 16L), 0L, -16L),
                Docs.numbers(Py.mul(hig, 16L), high * 16, 32L)),
            Docs.numbers(x + sign * offset * 16, y, 0L));
      }
    }
  }
}
