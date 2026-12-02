package com.grahambartley.heistcraft.tools.doormodel.slice;

import com.grahambartley.heistcraft.tools.doormodel.materials.DoorMaterials;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public final class DoorSlicer {

  public enum Profile {
    SWING,
    PANEL
  }

  public record Options(
      Profile profile, boolean panel, boolean framed, boolean cull, double head) {}

  private DoorSlicer() {}

  public static int slice(
      final String style, final Project project, final Path assets, final Options options) {
    final Path out = assets.resolve("models/block");
    final String along = options.profile() == Profile.SWING ? "z" : "x";
    int written = 0;
    for (final String seg : CellSlicer.SEGMENTS.keySet()) {
      for (final String col : CellSlicer.COLUMNS.keySet()) {
        final Slots slots = new Slots();
        final String cell = DoorMaterials.panelTexture(style, seg, col);
        List<Map<String, Object>> elements =
            new ArrayList<>(CellSlicer.cell(project, seg, col, along, slots));
        if (options.head() > 0 && seg.equals("top")) {
          elements = HeadCut.apply(elements, options.head());
        }
        final String base = style + "_" + seg + "_" + col;
        if (options.profile() == Profile.SWING) {
          if (options.panel()) {
            elements.add(
                0,
                SwingPanel.panel(
                    seg,
                    slots.slotOr(cell, "panel"),
                    DoorMaterials.TURNED.contains(style),
                    options.framed()));
          }
          written += SwingSet.write(out, base, culled(elements, slots, options), slots, cell);
        } else {
          BlockModels.write(
              out.resolve(base + ".json"),
              BlockModels.model(culled(elements, slots, options), slots, cell));
          written++;
        }
      }
    }
    return written;
  }

  private static List<Map<String, Object>> culled(
      final List<Map<String, Object>> elements, final Slots slots, final Options options) {
    return options.cull() ? FaceCull.cull(elements, slots) : elements;
  }
}
