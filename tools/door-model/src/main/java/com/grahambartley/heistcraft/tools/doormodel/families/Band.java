package com.grahambartley.heistcraft.tools.doormodel.families;

import com.grahambartley.heistcraft.tools.common.JsonCopy;
import com.grahambartley.heistcraft.tools.doormodel.num.Py;
import com.grahambartley.heistcraft.tools.doormodel.slice.Project;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class Band {

  private Band() {}

  @SuppressWarnings("unchecked")
  public static Project of(final Project project, final long base, final long height) {
    final List<Object> elements = new ArrayList<>();
    for (final Map<String, Object> e : project.elements()) {
      final double y = Py.d(((List<Object>) e.get("from")).get(1));
      if (base <= y && y < base + height) {
        final Map<String, Object> copy = JsonCopy.deep(e);
        for (final String key : List.of("from", "to", "origin")) {
          final List<Object> point = (List<Object>) copy.get(key);
          point.set(1, Py.sub(point.get(1), base));
        }
        elements.add(copy);
      }
    }
    final Map<String, Object> data = new LinkedHashMap<>(project.data());
    data.put("elements", elements);
    return new Project(data, project.textures());
  }
}
