package com.grahambartley.heistcraft.tools.doormodel.preview;

import com.grahambartley.heistcraft.tools.common.JsonReader;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.Map;

public final class ModelResolver {

  private ModelResolver() {}

  public static Map<String, Object> resolve(
      final String ref, final Path assets, final Path vanilla) {
    final Map<String, Object> doc =
        JsonReader.object(locate(ref, assets, vanilla, "models", ".json"));
    if (!doc.containsKey("parent")) {
      return doc;
    }
    final Map<String, Object> parent = resolve((String) doc.get("parent"), assets, vanilla);
    final Map<String, Object> textures =
        new LinkedHashMap<>(Docs.map(parent.getOrDefault("textures", Map.of())));
    textures.putAll(Docs.map(doc.getOrDefault("textures", Map.of())));
    final Map<String, Object> merged = new LinkedHashMap<>(parent);
    merged.putAll(doc);
    merged.put("textures", textures);
    if (!merged.containsKey("elements")) {
      merged.put("elements", parent.getOrDefault("elements", new ArrayList<>()));
    }
    return merged;
  }

  public static Path texturePath(final String textureId, final Path assets, final Path vanilla) {
    return locate(textureId, assets, vanilla, "textures", ".png");
  }

  private static Path locate(
      final String ref,
      final Path assets,
      final Path vanilla,
      final String kind,
      final String extension) {
    final String[] parts = ref.contains(":") ? ref.split(":", -1) : new String[] {"minecraft", ref};
    if (parts.length != 2) {
      throw new IllegalArgumentException("Not a resource id: " + ref);
    }
    if (parts[0].equals("heistcraft")) {
      return assets.resolve(kind).resolve(parts[1] + extension);
    }
    return vanilla.resolve("minecraft").resolve(kind).resolve(parts[1] + extension);
  }
}
