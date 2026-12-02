package com.grahambartley.heistcraft.tools.doormodel.families;

import com.grahambartley.heistcraft.tools.common.JsonReader;
import com.grahambartley.heistcraft.tools.doormodel.slice.Project;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;

final class FamilyProjects {

  private static final List<String> FACES = List.of("north", "east", "south", "west", "up", "down");

  private FamilyProjects() {}

  static Map<String, Object> cube(final int texture, final Object[] from, final Object[] to) {
    final Map<String, Object> faces = new LinkedHashMap<>();
    for (final String face : FACES) {
      final Map<String, Object> f = new LinkedHashMap<>();
      f.put("uv", new ArrayList<>(List.of(0L, 0L, 2L, 2L)));
      f.put("texture", (long) texture);
      faces.put(face, f);
    }
    final Map<String, Object> cube = new LinkedHashMap<>();
    cube.put("name", "cube");
    cube.put("from", new ArrayList<>(List.of(from)));
    cube.put("to", new ArrayList<>(List.of(to)));
    cube.put("origin", new ArrayList<>(List.of(from)));
    cube.put("faces", faces);
    return cube;
  }

  static Project project(final List<Map<String, Object>> cubes, final String... textures) {
    final List<Object> entries = new ArrayList<>();
    for (final String texture : textures) {
      entries.add(Map.of("name", texture + ".png", "width", 16L, "height", 16L));
    }
    final Map<String, Object> data = new LinkedHashMap<>();
    data.put("resolution", Map.of("width", 16L, "height", 16L));
    data.put("textures", entries);
    data.put("elements", new ArrayList<Object>(cubes));
    return Project.of(data);
  }

  static Map<String, Object> model(final Path assets, final String name) {
    return JsonReader.object(assets.resolve("models/block/" + name + ".json"));
  }

  @SuppressWarnings("unchecked")
  static Set<Object> textures(final Map<String, Object> model) {
    return new TreeSet<>(((Map<String, Object>) model.get("textures")).values());
  }

  @SuppressWarnings("unchecked")
  static double[] extent(final Map<String, Object> model, final int axis) {
    double lo = Double.MAX_VALUE;
    double hi = -Double.MAX_VALUE;
    for (final Object item : (List<Object>) model.get("elements")) {
      final Map<String, Object> e = (Map<String, Object>) item;
      lo = Math.min(lo, ((Number) ((List<Object>) e.get("from")).get(axis)).doubleValue());
      hi = Math.max(hi, ((Number) ((List<Object>) e.get("to")).get(axis)).doubleValue());
    }
    return new double[] {lo, hi};
  }

  @SuppressWarnings("unchecked")
  static List<Map<String, Object>> elements(final Map<String, Object> model) {
    return (List<Map<String, Object>>) model.get("elements");
  }
}
