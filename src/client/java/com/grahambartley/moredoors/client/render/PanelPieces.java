package com.grahambartley.moredoors.client.render;

import com.grahambartley.moredoors.structure.DoorStructure;
import com.grahambartley.moredoors.structure.SlidingPanel;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.util.math.Vec3d;

public final class PanelPieces {

  public static final double HEAD_DEPTH = SlidingPanel.EDGE_LEFT_SHOWING;

  private PanelPieces() {}

  public static List<PanelPiece> of(
      final DoorStructure structure, final double offset, final boolean fixedHead) {
    final Vec3d shift = SlidingPanelOffsets.slide(structure, offset);
    final List<PanelPiece> pieces = new ArrayList<>(structure.size() + structure.width());
    final double visibleTop = structure.height() - (fixedHead ? HEAD_DEPTH : 0.0);
    for (int column = 0; column < structure.width(); column++) {
      for (int row = 0; row < structure.height(); row++) {
        final double high =
            structure.motion().rises() ? Math.min(1.0, visibleTop - row - offset) : 1.0;
        if (high > 0.0) {
          pieces.add(new PanelPiece(structure.posAt(column, row), shift, 0.0, high));
        }
      }
      if (fixedHead) {
        pieces.add(
            new PanelPiece(
                structure.posAt(column, structure.height() - 1),
                Vec3d.ZERO,
                1.0 - HEAD_DEPTH,
                1.0));
      }
    }
    return pieces;
  }
}
