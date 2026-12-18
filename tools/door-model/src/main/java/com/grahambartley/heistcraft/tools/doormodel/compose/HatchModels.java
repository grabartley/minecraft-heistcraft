package com.grahambartley.heistcraft.tools.doormodel.compose;

import com.grahambartley.heistcraft.tools.doormodel.hatch.HatchDisplay;
import com.grahambartley.heistcraft.tools.doormodel.slice.BlockModels;
import com.grahambartley.heistcraft.tools.doormodel.slice.CellSlicer;
import com.grahambartley.heistcraft.tools.doormodel.slice.Slots;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

public final class HatchModels {

  private HatchModels() {}

  static void write(
      final String style, final String particle, final String wholeLeaf, final Path assets) {
    BlockModels.write(assets.resolve("models/block/" + style + "_hinge.json"), rail(particle));
    final Map<String, Object> item = new LinkedHashMap<>();
    item.put("parent", "heistcraft:block/leaf/" + style + "/" + wholeLeaf);
    item.put("display", HatchDisplay.DISPLAY);
    BlockModels.writeIndented(assets.resolve("models/item/" + style + ".json"), item);
  }

  static Map<String, Object> rail(final String particle) {
    final LeafFrame frame = LeafFrame.FLAT;
    final List<Map<String, Object>> cubes =
        Stream.of(
                Cubes.cube("@darkiron.bevel", new Span(14, 16), new Span(0, 16), new Span(0, 2)),
                Cubes.cube("@darkiron.flat", new Span(12.5, 14), new Span(2, 14), new Span(0, 1)))
            .map(frame::lay)
            .toList();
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
