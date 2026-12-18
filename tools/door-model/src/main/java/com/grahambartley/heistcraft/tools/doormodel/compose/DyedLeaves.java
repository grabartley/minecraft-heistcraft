package com.grahambartley.heistcraft.tools.doormodel.compose;

import com.grahambartley.heistcraft.tools.doormodel.materials.DoorMaterials;
import com.grahambartley.heistcraft.tools.doormodel.preview.Docs;
import com.grahambartley.heistcraft.tools.doormodel.slice.BlockModels;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

public final class DyedLeaves {

  public static final String KEY = "dyes";
  public static final String UNDYED = "undyed";
  public static final List<String> DYES =
      Stream.concat(Stream.of(UNDYED), DoorMaterials.DYES.stream()).toList();
  public static final List<String> COLOURS = DYES.subList(1, DYES.size());
  private static final String DYE = "<dye>";

  private DyedLeaves() {}

  public static boolean dyed(final Map<String, Object> recipe) {
    return recipe.containsKey(KEY);
  }

  public static String texture(final Map<String, Object> recipe, final String dye) {
    final Map<String, Object> dyes = Spec.child(recipe, KEY);
    final String from = Spec.text(dyes, "from");
    final String to = Spec.text(dyes, "to");
    if (!to.contains(DYE)) {
      throw new IllegalArgumentException("A dyed texture names where the dye goes with " + DYE);
    }
    if (!DYES.contains(dye)) {
      throw new IllegalArgumentException("A dye is one of " + DYES + ", not " + dye);
    }
    return dye.equals(UNDYED) ? from : to.replace(DYE, dye);
  }

  public static String folder(final String dye) {
    return dye.equals(UNDYED) ? "" : dye + "/";
  }

  static void write(
      final String style,
      final Map<String, Object> recipe,
      final Map<String, Map<String, Object>> pieces,
      final Path folder) {
    final String from = texture(recipe, UNDYED);
    for (final String dye : COLOURS) {
      final String to = texture(recipe, dye);
      for (final Map.Entry<String, Map<String, Object>> piece : pieces.entrySet()) {
        BlockModels.write(
            folder.resolve(dye).resolve(piece.getKey() + ".json"),
            child(style, piece.getKey(), piece.getValue(), from, to));
      }
    }
  }

  static Map<String, Object> child(
      final String style,
      final String name,
      final Map<String, Object> piece,
      final String from,
      final String to) {
    final Map<String, Object> textures = new LinkedHashMap<>();
    Docs.map(piece.getOrDefault("textures", Map.of()))
        .forEach(
            (slot, texture) -> {
              if (from.equals(texture)) {
                textures.put(slot, to);
              }
            });
    final Map<String, Object> doc =
        BlockModels.parent("heistcraft:block/leaf/" + style + "/" + name);
    if (!textures.isEmpty()) {
      doc.put("textures", textures);
    }
    return doc;
  }
}
