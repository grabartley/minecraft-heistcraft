package com.grahambartley.heistcraft.tools.doormodel.preview;

import com.grahambartley.heistcraft.tools.doormodel.num.Py;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class YTurn {

  public static final List<String> FACES = List.of("north", "east", "south", "west", "up", "down");

  private static final Map<String, String> NEXT =
      Map.of(
          "north", "east",
          "east", "south",
          "south", "west",
          "west", "north",
          "up", "up",
          "down", "down");

  private YTurn() {}

  public static Map<String, Object> turn(final Map<String, Object> element, final int quarters) {
    Map<String, Object> turned = element;
    for (int i = 0; i < quarters; i++) {
      turned = once(turned);
    }
    return turned;
  }

  private static Map<String, Object> once(final Map<String, Object> element) {
    final List<Object> from = Docs.list(element.get("from"));
    final List<Object> to = Docs.list(element.get("to"));
    final Map<String, Object> turned = new LinkedHashMap<>(element);
    turned.put("from", Docs.numbers(Py.sub(16L, to.get(2)), from.get(1), from.get(0)));
    turned.put("to", Docs.numbers(Py.sub(16L, from.get(2)), to.get(1), to.get(0)));
    final Map<String, Object> faces = new LinkedHashMap<>();
    for (final Map.Entry<String, Object> entry : Docs.map(element.get("faces")).entrySet()) {
      final Map<String, Object> face = new LinkedHashMap<>(Docs.map(entry.getValue()));
      final long extra =
          switch (entry.getKey()) {
            case "up" -> 90L;
            case "down" -> 270L;
            default -> 0L;
          };
      face.put("rotation", Py.mod(Py.add(face.getOrDefault("rotation", 0L), extra), 360L));
      faces.put(NEXT.get(entry.getKey()), face);
    }
    turned.put("faces", faces);
    if (element.containsKey("rotation")) {
      turned.put("rotation", turnRotation(Docs.map(element.get("rotation"))));
    }
    return turned;
  }

  private static Map<String, Object> turnRotation(final Map<String, Object> rotation) {
    final Map<String, Object> turned = new LinkedHashMap<>(rotation);
    final List<Object> origin = Docs.list(rotation.get("origin"));
    turned.put("origin", Docs.numbers(Py.sub(16L, origin.get(2)), origin.get(1), origin.get(0)));
    final Object axis = rotation.get("axis");
    if ("x".equals(axis)) {
      turned.put("axis", "z");
    } else if ("z".equals(axis)) {
      turned.put("axis", "x");
      turned.put("angle", Py.neg(rotation.get("angle")));
    }
    return turned;
  }
}
