package com.grahambartley.heistcraft.tools.doormodel.slice;

import com.grahambartley.heistcraft.tools.doormodel.materials.DoorMaterials;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public final class DoorSlicer {

  private DoorSlicer() {}

  public static int slice(final String style, final Project project, final Path assets) {
    final Path out = assets.resolve("models/block");
    final String cell = DoorMaterials.panel(style);
    int written = 0;
    for (final String seg : CellSlicer.SEGMENTS.keySet()) {
      for (final String col : CellSlicer.COLUMNS.keySet()) {
        final Slots slots = new Slots();
        final List<Map<String, Object>> elements =
            new ArrayList<>(CellSlicer.cell(project, seg, col, "z", slots));
        elements.add(0, SwingPanel.panel(seg, slots.slotOr(cell, "panel")));
        written += SwingSet.write(out, style + "_" + seg + "_" + col, elements, slots, cell);
      }
    }
    return written;
  }
}
