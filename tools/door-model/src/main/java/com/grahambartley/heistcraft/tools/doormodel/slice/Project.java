package com.grahambartley.heistcraft.tools.doormodel.slice;

import com.grahambartley.heistcraft.tools.common.JsonReader;
import com.grahambartley.heistcraft.tools.doormodel.num.Py;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;

public record Project(Map<String, Object> data, List<Texture> textures) {

  public record Texture(String id, double width, double height) {}

  private static final Set<String> NAMESPACES = Set.of("heistcraft", "minecraft");

  private static String shippable(final String id) {
    final int colon = id.indexOf(':');
    if (colon >= 0 && !NAMESPACES.contains(id.substring(0, colon))) {
      throw new IllegalArgumentException(
          "Texture "
              + id
              + " is in a namespace the mod does not ship. Use heistcraft or minecraft.");
    }
    return id;
  }

  public static Project load(final Path file) {
    return of(JsonReader.object(file));
  }

  @SuppressWarnings("unchecked")
  public static Project of(final Map<String, Object> data) {
    final Map<String, Object> resolution =
        (Map<String, Object>) data.getOrDefault("resolution", Map.of("width", 16L, "height", 16L));
    final List<Texture> textures = new ArrayList<>();
    for (final Object item : (List<Object>) data.getOrDefault("textures", List.of())) {
      final Map<String, Object> t = (Map<String, Object>) item;
      final String name = (String) t.get("name");
      textures.add(
          new Texture(
              shippable(name.endsWith(".png") ? name.substring(0, name.length() - 4) : name),
              size(t, "uv_width", "width", resolution.get("width")),
              size(t, "uv_height", "height", resolution.get("height"))));
    }
    return new Project(data, textures);
  }

  @SuppressWarnings("unchecked")
  public List<Map<String, Object>> elements() {
    return (List<Map<String, Object>>) data.get("elements");
  }

  private static double size(
      final Map<String, Object> t, final String uv, final String plain, final Object fallback) {
    if (Py.truthy(t.get(uv))) {
      return Py.d(t.get(uv));
    }
    if (Py.truthy(t.get(plain))) {
      return Py.d(t.get(plain));
    }
    return Py.d(fallback);
  }
}
