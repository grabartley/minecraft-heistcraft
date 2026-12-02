package com.grahambartley.heistcraft.tools.doormodel.families;

import com.grahambartley.heistcraft.tools.doormodel.materials.DoorMaterials;
import com.grahambartley.heistcraft.tools.doormodel.slice.CellSlicer;
import com.grahambartley.heistcraft.tools.doormodel.slice.Project;
import com.grahambartley.heistcraft.tools.doormodel.slice.Slots;
import com.grahambartley.heistcraft.tools.doormodel.slice.SwingPanel;
import com.grahambartley.heistcraft.tools.doormodel.slice.SwingSet;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

final class FramedSwing {

  private FramedSwing() {}

  static int write(
      final String style,
      final Project part,
      final String partSeg,
      final String seg,
      final String col,
      final String base,
      final Path out) {
    final Slots slots = new Slots();
    final String cell = DoorMaterials.panelTexture(style, seg, col);
    final List<Map<String, Object>> elements =
        new ArrayList<>(CellSlicer.cell(part, partSeg, col, "z", slots));
    elements.add(
        0,
        SwingPanel.panel(
            seg, slots.slotOr(cell, "panel"), DoorMaterials.TURNED.contains(style), true));
    return SwingSet.write(out, base, elements, slots, cell);
  }
}
