package com.grahambartley.heistcraft.tools.doormodel.families;

import com.grahambartley.heistcraft.tools.doormodel.materials.DoorMaterials;
import com.grahambartley.heistcraft.tools.doormodel.slice.BlockModels;
import com.grahambartley.heistcraft.tools.doormodel.slice.CellSlicer;
import com.grahambartley.heistcraft.tools.doormodel.slice.FaceCull;
import com.grahambartley.heistcraft.tools.doormodel.slice.Mirror;
import com.grahambartley.heistcraft.tools.doormodel.slice.Project;
import com.grahambartley.heistcraft.tools.doormodel.slice.Slots;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

public final class StainedGlassDoor implements DoorFamily {

  public static final String STYLE = "stained_glass_door";
  public static final String CLEAR_GLASS = "minecraft:block/glass";
  public static final List<String> DYES =
      Stream.concat(Stream.of("undyed"), DoorMaterials.DYES.stream()).toList();
  private static final List<String> GLASS_REF = List.of("#glass");

  @Override
  public int slice(final Project project, final Path assets) {
    final Path out = assets.resolve("models/block");
    StainedGlassBlockstate.rewrite(assets.resolve("blockstates/" + STYLE + ".json"));
    deleteOld(out);
    int written = 0;
    for (final String seg : CellSlicer.SEGMENTS.keySet()) {
      for (final String col : CellSlicer.COLUMNS.keySet()) {
        final Slots slots = new Slots();
        final List<Map<String, Object>> elements =
            FaceCull.cull(CellSlicer.cell(project, seg, col, "z", slots), slots);
        ownGlass(elements, slots.remove(CLEAR_GLASS));
        elements.add(0, pane());
        final String lead = STYLE + "_lead_" + seg + "_" + col;
        BlockModels.write(
            out.resolve(lead + "_left.json"),
            BlockModels.model(elements, slots, "#glass", GLASS_REF));
        BlockModels.write(
            out.resolve(lead + "_right.json"),
            BlockModels.model(
                elements.stream().map(Mirror::z).toList(), slots, "#glass", GLASS_REF));
        written += 2;
        for (final String dye : DYES) {
          final String cell = STYLE + "_" + dye + "_" + seg + "_" + col;
          BlockModels.write(out.resolve(cell + "_left.json"), child(lead + "_left", dye));
          BlockModels.write(out.resolve(cell + "_left_open.json"), child(lead + "_right", dye));
          BlockModels.write(out.resolve(cell + "_right.json"), child(lead + "_right", dye));
          BlockModels.write(out.resolve(cell + "_right_open.json"), child(lead + "_left", dye));
          written += 4;
        }
      }
    }
    return written;
  }

  public static String glassOf(final String dye) {
    return dye.equals("undyed") ? CLEAR_GLASS : "minecraft:block/" + dye + "_stained_glass";
  }

  static Map<String, Object> child(final String parent, final String dye) {
    final Map<String, Object> doc = BlockModels.parent("heistcraft:block/" + parent);
    doc.put("textures", Map.of("glass", glassOf(dye)));
    return doc;
  }

  static Map<String, Object> pane() {
    final Map<String, Object> faces = new LinkedHashMap<>();
    faces.put("west", face(List.of(0L, 0L, 16L, 16L)));
    faces.put("east", face(List.of(16L, 0L, 0L, 16L)));
    final Map<String, Object> pane = new LinkedHashMap<>();
    pane.put("from", List.of(1L, 0L, 0L));
    pane.put("to", List.of(2L, 16L, 16L));
    pane.put("faces", faces);
    return pane;
  }

  @SuppressWarnings("unchecked")
  static void ownGlass(final List<Map<String, Object>> elements, final String slot) {
    final String ref = "#" + slot;
    for (final Map<String, Object> e : elements) {
      final Map<String, Object> faces = new LinkedHashMap<>();
      ((Map<String, Object>) e.get("faces"))
          .forEach(
              (name, f) -> {
                final Map<String, Object> face = new LinkedHashMap<>((Map<String, Object>) f);
                if (ref.equals(face.get("texture"))) {
                  face.put("texture", "#glass");
                }
                faces.put(name, face);
              });
      e.put("faces", faces);
    }
  }

  private static Map<String, Object> face(final List<Object> uv) {
    final Map<String, Object> face = new LinkedHashMap<>();
    face.put("uv", uv);
    face.put("texture", "#glass");
    return face;
  }

  private static void deleteOld(final Path out) {
    if (!Files.isDirectory(out)) {
      return;
    }
    final List<Path> old = new ArrayList<>();
    try (DirectoryStream<Path> files = Files.newDirectoryStream(out, STYLE + "_*.json")) {
      files.forEach(old::add);
      for (final Path file : old) {
        Files.delete(file);
      }
    } catch (final IOException e) {
      throw new UncheckedIOException(e);
    }
  }
}
