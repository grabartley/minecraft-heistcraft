package com.grahambartley.heistcraft.tools.doormodel.families;

import com.grahambartley.heistcraft.tools.doormodel.slice.BlockModels;
import com.grahambartley.heistcraft.tools.doormodel.slice.CellSlicer;
import com.grahambartley.heistcraft.tools.doormodel.slice.CubeElement;
import com.grahambartley.heistcraft.tools.doormodel.slice.Project;
import com.grahambartley.heistcraft.tools.doormodel.slice.Slots;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class CamouflageDoor implements DoorFamily {

  public static final String STYLE = "camouflage_door";
  public static final String DISGUISE = "minecraft:block/stone";
  private static final List<String> HINGES = List.of("left", "right");

  @Override
  public int slice(final Project project, final Path assets) {
    final Path out = assets.resolve("models/block");
    BlockModels.write(out.resolve(STYLE + "_leaf.json"), leafModel(project));
    BlockModels.write(out.resolve(STYLE + "_closed.json"), BlockModels.parent(DISGUISE));
    int written = 2;
    for (final String seg : CellSlicer.SEGMENTS.keySet()) {
      for (final String hinge : HINGES) {
        BlockModels.write(
            out.resolve(STYLE + "_" + seg + "_" + hinge + "_open.json"),
            BlockModels.parent("heistcraft:block/" + STYLE + "_leaf"));
        written++;
      }
    }
    return written;
  }

  @SuppressWarnings("unchecked")
  static Map<String, Object> leafModel(final Project project) {
    final Map<String, Object> cube = project.elements().get(0);
    final Slots slots = new Slots();
    final Map<String, Object> leaf =
        CubeElement.element(
            cube,
            project.textures(),
            (List<Object>) cube.get("from"),
            (List<Object>) cube.get("to"),
            CubeElement.ALL_FACES,
            slots,
            List.of(0L, 0L, 0L));
    if (leaf == null) {
      throw new IllegalStateException("the camouflage door's first cube shows no textured face");
    }
    final Map<String, Object> faces = new LinkedHashMap<>();
    ((Map<String, Object>) leaf.get("faces"))
        .forEach(
            (name, f) -> {
              final Map<String, Object> face = new LinkedHashMap<>((Map<String, Object>) f);
              if (!name.equals("east")) {
                face.put("cullface", name);
              }
              faces.put(name, face);
            });
    leaf.put("faces", faces);
    final Map<String, Object> textures = new LinkedHashMap<>();
    textures.put("particle", DISGUISE);
    slots.byTexture().forEach((texture, slot) -> textures.put(slot, texture));
    final Map<String, Object> doc = new LinkedHashMap<>();
    doc.put("textures", textures);
    doc.put("elements", List.of(leaf));
    return doc;
  }
}
