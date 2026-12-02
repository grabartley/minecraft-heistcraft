package com.grahambartley.heistcraft.tools.doormodel.families;

import com.grahambartley.heistcraft.tools.doormodel.materials.DoorMaterials;
import com.grahambartley.heistcraft.tools.doormodel.num.Py;
import com.grahambartley.heistcraft.tools.doormodel.slice.BlockModels;
import com.grahambartley.heistcraft.tools.doormodel.slice.CellSlicer;
import com.grahambartley.heistcraft.tools.doormodel.slice.Mirror;
import com.grahambartley.heistcraft.tools.doormodel.slice.Project;
import com.grahambartley.heistcraft.tools.doormodel.slice.Slots;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class SaloonDoor implements DoorFamily {

  public static final String STYLE = "saloon_door";
  public static final double SHIFT_X = 6.5;
  public static final List<String> SEGMENTS = List.of("bottom", "top");

  @Override
  public int slice(final Project project, final Path assets) {
    final Path out = assets.resolve("models/block");
    int written = 0;
    for (final String seg : SEGMENTS) {
      final Slots slots = new Slots();
      final String cell = DoorMaterials.panelTexture(STYLE, seg, "only");
      final List<Map<String, Object>> elements =
          CellSlicer.cell(project, seg, "only", "z", slots).stream()
              .map(SaloonDoor::shifted)
              .toList();
      final List<Map<String, Object>> mirrored = elements.stream().map(Mirror::z).toList();
      BlockModels.write(
          out.resolve(STYLE + "_" + seg + "_left.json"), standing(elements, slots, cell));
      BlockModels.write(
          out.resolve(STYLE + "_" + seg + "_right.json"), standing(mirrored, slots, cell));
      written += 2;
    }
    return written;
  }

  private static Map<String, Object> standing(
      final List<Map<String, Object>> elements, final Slots slots, final String cell) {
    final Map<String, Object> doc = BlockModels.parent("minecraft:block/block");
    doc.putAll(BlockModels.model(elements, slots, cell));
    return doc;
  }

  @SuppressWarnings("unchecked")
  private static Map<String, Object> shifted(final Map<String, Object> e) {
    final Map<String, Object> out = new LinkedHashMap<>(e);
    for (final String key : List.of("from", "to")) {
      final List<Object> point = new ArrayList<>((List<Object>) e.get(key));
      point.set(0, Py.rounded(Py.add(point.get(0), SHIFT_X)));
      out.put(key, point);
    }
    return out;
  }
}
