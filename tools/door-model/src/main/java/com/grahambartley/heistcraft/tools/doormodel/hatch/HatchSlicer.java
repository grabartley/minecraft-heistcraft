package com.grahambartley.heistcraft.tools.doormodel.hatch;

import com.grahambartley.heistcraft.tools.doormodel.slice.BlockModels;
import com.grahambartley.heistcraft.tools.doormodel.slice.CubeElement;
import com.grahambartley.heistcraft.tools.doormodel.slice.Project;
import com.grahambartley.heistcraft.tools.doormodel.slice.Slots;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class HatchSlicer {

  private HatchSlicer() {}

  public static int slice(
      final String style, final Project project, final Path assets, final String particle) {
    final Path out = assets.resolve("models/block");
    for (final String col : HatchCells.CELLS.keySet()) {
      for (final String row : HatchCells.CELLS.keySet()) {
        final Slots slots = new Slots();
        final List<Map<String, Object>> elements = HatchCells.cell(project, col, row, slots);
        BlockModels.write(
            out.resolve(style + "_" + col + "_" + row + ".json"),
            BlockModels.model(elements, slots, particle));
      }
    }
    writeRail(style, project, out, particle);
    writeItem(style, project, assets, out, particle);
    BlockModels.writeIndented(
        assets.resolve("blockstates/" + style + ".json"), HatchBlockstate.variants(style));
    return HatchCells.CELLS.size() * HatchCells.CELLS.size() + 1;
  }

  private static void writeRail(
      final String style, final Project project, final Path out, final String particle) {
    BlockModels.write(
        out.resolve(style + "_hinge.json"), tagged(project, "#rail", 96, particle).model());
    final Tagged handle = tagged(project, "#handle", 112, particle);
    if (!handle.elements().isEmpty()) {
      BlockModels.write(out.resolve("mechanism/" + style + "_handle.json"), handle.model());
    }
  }

  private record Tagged(Map<String, Object> model, List<Map<String, Object>> elements) {}

  @SuppressWarnings("unchecked")
  private static Tagged tagged(
      final Project project, final String tag, final long shiftX, final String particle) {
    final Slots slots = new Slots();
    final List<Map<String, Object>> elements = new ArrayList<>();
    for (final Map<String, Object> cube : project.elements()) {
      if (((String) cube.getOrDefault("name", "")).contains(tag)) {
        final Map<String, Object> e =
            CubeElement.element(
                cube,
                project.textures(),
                new ArrayList<>((List<Object>) cube.get("from")),
                new ArrayList<>((List<Object>) cube.get("to")),
                CubeElement.ALL_FACES,
                slots,
                List.of(shiftX, 0L, 0L));
        if (e != null) {
          elements.add(e);
        }
      }
    }
    return new Tagged(BlockModels.model(elements, slots, particle), elements);
  }

  @SuppressWarnings("unchecked")
  private static void writeItem(
      final String style,
      final Project project,
      final Path assets,
      final Path out,
      final String particle) {
    final Slots slots = new Slots();
    final List<Map<String, Object>> elements =
        new ArrayList<>(HatchCells.cell(project, "only", "only", slots));
    for (final Map<String, Object> cube : project.elements()) {
      final String name = (String) cube.getOrDefault("name", "");
      final Long shift =
          name.contains("#handle") ? (Long) 112L : name.contains("#item") ? (Long) 128L : null;
      if (shift != null) {
        final Map<String, Object> e =
            CubeElement.element(
                cube,
                project.textures(),
                new ArrayList<>((List<Object>) cube.get("from")),
                new ArrayList<>((List<Object>) cube.get("to")),
                CubeElement.ALL_FACES,
                slots,
                List.of(shift, 0L, 0L));
        if (e != null) {
          elements.add(e);
        }
      }
    }
    BlockModels.write(
        out.resolve(style + "_item.json"), BlockModels.model(elements, slots, particle));
    final Map<String, Object> item = new LinkedHashMap<>();
    item.put("parent", "heistcraft:block/" + style + "_item");
    item.put("display", HatchDisplay.DISPLAY);
    BlockModels.writeIndented(assets.resolve("models/item/" + style + ".json"), item);
  }
}
