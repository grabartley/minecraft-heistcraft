package com.grahambartley.heistcraft.tools.doormodel.hatch;

import com.grahambartley.heistcraft.tools.doormodel.slice.BlockModels;
import java.nio.file.Path;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class HatchDisplay {

  public static final Map<String, Object> DISPLAY = display();

  private HatchDisplay() {}

  public static void writeItem(final Path assets, final String style, final String parent) {
    final Map<String, Object> item = new LinkedHashMap<>();
    item.put("parent", parent);
    item.put("display", DISPLAY);
    BlockModels.writeIndented(assets.resolve("models/item/" + style + ".json"), item);
  }

  private static Map<String, Object> display() {
    final Map<String, Object> display = new LinkedHashMap<>();
    display.put("gui", transform(List.of(30L, 225L, 0L), List.of(0L, -3.5, 0L), scale(0.625)));
    display.put("ground", transform(null, List.of(0L, -1L, 0L), scale(0.25)));
    display.put("fixed", transform(List.of(90L, 0L, 0L), List.of(0L, 0L, 3L), scale(0.5)));
    display.put(
        "firstperson_righthand", transform(List.of(0L, 45L, 0L), List.of(0L, -2L, 0L), scale(0.4)));
    display.put(
        "firstperson_lefthand", transform(List.of(0L, 225L, 0L), List.of(0L, -2L, 0L), scale(0.4)));
    display.put("thirdperson_righthand", transform(List.of(75L, 45L, 0L), null, scale(0.375)));
    display.put("thirdperson_lefthand", transform(List.of(75L, 225L, 0L), null, scale(0.375)));
    return Collections.unmodifiableMap(display);
  }

  private static Map<String, Object> transform(
      final List<Object> rotation, final List<Object> translation, final List<Object> scale) {
    final Map<String, Object> t = new LinkedHashMap<>();
    if (rotation != null) {
      t.put("rotation", rotation);
    }
    if (translation != null) {
      t.put("translation", translation);
    }
    t.put("scale", scale);
    return Collections.unmodifiableMap(t);
  }

  private static List<Object> scale(final double s) {
    return List.of(s, s, s);
  }
}
