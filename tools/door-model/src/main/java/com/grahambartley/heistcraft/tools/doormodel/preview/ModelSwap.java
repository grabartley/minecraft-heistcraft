package com.grahambartley.heistcraft.tools.doormodel.preview;

import com.grahambartley.heistcraft.tools.doormodel.compose.DyedLeaves;
import java.util.LinkedHashMap;
import java.util.Map;

public record ModelSwap(String refPart, String refReplacement, Map<String, String> textures) {

  public static final ModelSwap NONE = new ModelSwap(null, null, Map.of());

  public static ModelSwap dye(final String style, final String dye) {
    final String leaves = "block/leaf/" + style + "/";
    return new ModelSwap(leaves, leaves + DyedLeaves.folder(dye), Map.of());
  }

  public static ModelSwap texture(final String from, final String to) {
    return new ModelSwap(null, null, Map.of("minecraft:block/" + from, "minecraft:block/" + to));
  }

  public String ref(final String ref) {
    return refPart == null ? ref : ref.replace(refPart, refReplacement);
  }

  public Map<String, Object> doc(final Map<String, Object> doc) {
    if (textures.isEmpty()) {
      return doc;
    }
    final Map<String, Object> swapped = new LinkedHashMap<>();
    Docs.map(doc.getOrDefault("textures", Map.of()))
        .forEach(
            (slot, texture) -> swapped.put(slot, textures.getOrDefault(texture, (String) texture)));
    final Map<String, Object> out = new LinkedHashMap<>(doc);
    out.put("textures", swapped);
    return out;
  }
}
