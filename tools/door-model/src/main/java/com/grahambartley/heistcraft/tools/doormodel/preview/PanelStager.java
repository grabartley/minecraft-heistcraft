package com.grahambartley.heistcraft.tools.doormodel.preview;

import com.grahambartley.heistcraft.tools.common.JsonReader;
import com.grahambartley.heistcraft.tools.doormodel.families.PanelDoors;
import com.grahambartley.heistcraft.tools.doormodel.num.Py;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class PanelStager {

  private PanelStager() {}

  public static void stageCell(
      final Stage stage,
      final String style,
      final String column,
      final String segment,
      final List<List<Object>> cut,
      final List<Object> at) {
    final Map<String, Object> states =
        Docs.map(
            JsonReader.object(stage.assets().resolve("blockstates").resolve(style + ".json"))
                .get("variants"));
    final Map<String, String> want = new LinkedHashMap<>();
    want.put("facing", "south");
    want.put("segment", segment);
    want.put("column", column);
    final Map<String, Object> variant = Docs.map(Variants.lookup(states, want));
    Map<String, Object> doc = stage.resolve((String) variant.get("model"));
    if (cut != null) {
      doc = CellCut.clipAll(doc, cut.get(0), cut.get(1));
    }
    stage.add(doc, ((Number) variant.getOrDefault("y", 0L)).longValue(), at);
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
    for (int c = 0; c < width; c++) {
      final String name = CellNames.column(c, width);
      for (int row = 0; row < height; row++) {
        final double high = Math.min(1.0, top - row - rise);
        final String seg = CellNames.segment(row, height);
        if (high > 0) {
          final List<Object> lo = Docs.numbers(0L, 0L, -16L);
          final List<Object> hi = Docs.numbers(16L, high * 16, 32L);
          final long x = atX + c * 16L;
          final long y = row * 16L;
          switch (motion) {
            case RISE ->
                stageCell(
                    stage, style, name, seg, List.of(lo, hi), Docs.numbers(x, y + offset * 16, 0L));
            case SLIDE -> {
              final double moved = c * 16 - offset * 16;
              if (moved + 16 > 0) {
                final List<Object> slid = Docs.numbers(Corners.max(0L, -moved), 0L, -16L);
                stageCell(
                    stage, style, name, seg, List.of(slid, hi), Docs.numbers(atX + moved, y, 0L));
              }
            }
            default -> stageParted(stage, style, name, seg, width, c, offset, high, x, y);
          }
        }
        if (head != 0 && row == height - 1) {
          stageCell(
              stage,
              style,
              name,
              seg,
              List.of(Docs.numbers(0L, (1 - head) * 16, -16L), Docs.numbers(16L, 16L, 32L)),
              Docs.numbers(atX + c * 16L, row * 16L, 0L));
        }
      }
    }
  }

  public static void stageLowered(
      final Stage stage, final String style, final int width, final int height, final long atX) {
    final int start = stage.elements().size();
    stageClosed(stage, style, width, height, atX);
    for (final Map<String, Object> e : stage.elements().subList(start, stage.elements().size())) {
      e.put("origin", Docs.numbers(Docs.list(e.get("origin")).get(0), 1.5, 1.5));
      e.put("rotation", Docs.numbers(90L, 0L, 0L));
    }
  }

  public static void stageClosed(
      final Stage stage, final String style, final int width, final int height, final long atX) {
    for (int c = 0; c < width; c++) {
      for (int row = 0; row < height; row++) {
        stageCell(
            stage,
            style,
            CellNames.column(c, width),
            CellNames.segment(row, height),
            null,
            Docs.numbers(atX + c * 16L, row * 16L, 0L));
      }
    }
  }

  private static void stageParted(
      final Stage stage,
      final String style,
      final String name,
      final String seg,
      final int width,
      final int c,
      final double offset,
      final double high,
      final long x,
      final long y) {
    final List<Object[]> parts =
        width % 2 != 0 && c == width / 2
            ? List.of(new Object[] {0L, 0.5, false}, new Object[] {0.5, 1L, true})
            : List.<Object[]>of(new Object[] {0L, 1L, c >= width / 2.0});
    for (final Object[] part : parts) {
      final boolean toward = (Boolean) part[2];
      final Object low = toward ? part[0] : Corners.max(part[0], offset - c);
      final Object hig = toward ? Corners.min(part[1], width - c - offset) : part[1];
      if (Py.d(low) < Py.d(hig)) {
        final int sign = toward ? 1 : -1;
        stageCell(
            stage,
            style,
            name,
            seg,
            List.of(
                Docs.numbers(Py.mul(low, 16L), 0L, -16L),
                Docs.numbers(Py.mul(hig, 16L), high * 16, 32L)),
            Docs.numbers(x + sign * offset * 16, y, 0L));
      }
    }
  }
}
