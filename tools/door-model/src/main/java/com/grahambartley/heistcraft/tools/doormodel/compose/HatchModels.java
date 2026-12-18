package com.grahambartley.heistcraft.tools.doormodel.compose;

import com.grahambartley.heistcraft.tools.doormodel.hatch.HatchDisplay;
import com.grahambartley.heistcraft.tools.doormodel.slice.BlockModels;
import com.grahambartley.heistcraft.tools.doormodel.slice.CellSlicer;
import com.grahambartley.heistcraft.tools.doormodel.slice.Slots;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

final class HatchModels {

  private HatchModels() {}

  static void write(
      final String style,
      final String particle,
      final Map<String, Object> rail,
      final String wholeLeaf,
      final Path assets) {
    BlockModels.write(
        assets.resolve("models/block/" + style + "_hinge.json"), rail(particle, rail));
    HatchDisplay.writeItem(assets, style, "heistcraft:block/leaf/" + style + "/" + wholeLeaf);
  }

  static Map<String, Object> rail(final String particle, final Map<String, Object> spec) {
    final LeafFrame frame = LeafFrame.FLAT;
    final List<Map<String, Object>> parts = new ArrayList<>();
    parts.add(Cubes.cube("@darkiron.bevel", new Span(14, 16), new Span(0, 16), new Span(0, 2)));
    parts.add(Cubes.cube("@darkiron.flat", new Span(12.5, 14), new Span(2, 14), new Span(0, 1)));
    final String studs = Spec.text(spec, "studs", null);
    if (studs != null) {
      for (final Span up : List.of(new Span(3, 4), new Span(11, 12))) {
        parts.add(Cubes.cube(studs, new Span(15, 15.5), up, new Span(1.5, 2.5)));
      }
    }
    final List<Map<String, Object>> cubes = parts.stream().map(frame::lay).toList();
    final Slots slots = new Slots();
    return BlockModels.model(
        CellSlicer.cut(
            cubes,
            List.of(),
            frame.along(),
            frame.up(),
            new CellSlicer.Cell(0L, 0L, true, true, true, true),
            slots),
        slots,
        particle);
  }
}
