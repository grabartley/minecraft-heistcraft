package com.grahambartley.heistcraft.tools.doormodel.families;

import com.grahambartley.heistcraft.tools.common.JsonCopy;
import com.grahambartley.heistcraft.tools.doormodel.num.Py;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class PetFlap {

  private static final int PIECES = 3;

  private PetFlap() {}

  @SuppressWarnings("unchecked")
  public static List<Map<String, Object>> pieces(
      final Map<String, Object> source, final String panelSlot) {
    final List<Object> elements = (List<Object>) source.get("elements");
    final List<Map<String, Object>> pieces = new ArrayList<>();
    for (final Object item : elements.subList(0, PIECES)) {
      final Map<String, Object> piece = JsonCopy.deep((Map<String, Object>) item);
      final Map<String, Object> faces = new LinkedHashMap<>();
      for (final Map.Entry<String, Object> entry :
          ((Map<String, Object>) piece.get("faces")).entrySet()) {
        final String name = entry.getKey();
        if (shows(piece, name)) {
          faces.put(name, retextured(name, (Map<String, Object>) entry.getValue(), panelSlot));
        }
      }
      piece.put("faces", faces);
      pieces.add(piece);
    }
    return pieces;
  }

  @SuppressWarnings("unchecked")
  public static Map<String, Object> leaf(final Map<String, Object> source) {
    final Map<String, Object> leaf =
        JsonCopy.deep((Map<String, Object>) ((List<Object>) source.get("elements")).get(PIECES));
    leaf.remove("rotation");
    return leaf;
  }

  @SuppressWarnings("unchecked")
  static boolean shows(final Map<String, Object> piece, final String name) {
    final List<Object> from = (List<Object>) piece.get("from");
    final List<Object> to = (List<Object>) piece.get("to");
    return switch (name) {
      case "west", "east" -> true;
      case "down" -> !Py.eq(from.get(1), 0L);
      case "south" -> Py.eq(to.get(2), 5L);
      case "north" -> Py.eq(from.get(2), 11L);
      default -> false;
    };
  }

  @SuppressWarnings("unchecked")
  private static Map<String, Object> retextured(
      final String name, final Map<String, Object> face, final String panelSlot) {
    final Map<String, Object> out = new LinkedHashMap<>(face);
    out.remove("cullface");
    out.put("texture", "#" + panelSlot);
    if (name.equals("west") || name.equals("east")) {
      final List<Object> uv = (List<Object>) out.get("uv");
      out.put("uv", new ArrayList<>(List.of(uv.get(1), uv.get(0), uv.get(3), uv.get(2))));
      out.put("rotation", 90L);
    }
    return out;
  }
}
