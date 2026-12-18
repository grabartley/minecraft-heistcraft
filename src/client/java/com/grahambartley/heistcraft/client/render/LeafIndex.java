package com.grahambartley.heistcraft.client.render;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.grahambartley.heistcraft.HeistCraft;
import com.grahambartley.heistcraft.dye.DoorDye;
import com.grahambartley.heistcraft.leaf.LeafGrid;
import com.grahambartley.heistcraft.leaf.LeafGrowth;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Stream;
import net.minecraft.block.enums.DoorHinge;
import net.minecraft.util.Identifier;

public record LeafIndex(String style, LeafGrid grid, boolean dyed) {

  private static final String FOLDER = "block/leaf/";
  private static final String FLAP = "flap";
  private static final String GROW = "grow";
  private static final String DYES = "dyes";
  private static final String HINGED = "hinged";

  public static LeafIndex parse(final String style, final JsonObject json) {
    final Map<String, LeafGrid.Size> sizes = new HashMap<>();
    final List<DoorHinge> hinged =
        !json.has(HINGED) || json.get(HINGED).getAsBoolean()
            ? List.of(DoorHinge.values())
            : List.of(DoorHinge.LEFT);
    for (final Map.Entry<String, JsonElement> size : json.getAsJsonObject("sizes").entrySet()) {
      final JsonObject hinges = size.getValue().getAsJsonObject();
      final JsonObject flap = hinges.getAsJsonObject(FLAP);
      final JsonObject grow = hinges.getAsJsonObject(GROW);
      final int[] sides = sides(size.getKey());
      final Map<String, List<String>> cells = new HashMap<>();
      final Map<String, List<String>> flaps = new HashMap<>();
      final Map<String, Map<String, String>> grown = new HashMap<>();
      for (final DoorHinge hinge : hinged) {
        cells.put(
            hinge.asString(), names(hinges, hinge, sides[0] * sides[1], style, size.getKey()));
        if (flap != null) {
          flaps.put(hinge.asString(), names(flap, hinge, sides[0], style, size.getKey()));
        }
        if (grow != null) {
          grown.put(hinge.asString(), grown(grow, hinge, style, size.getKey()));
        }
      }
      final LeafGrowth growth =
          grow == null
              ? LeafGrowth.NONE
              : new LeafGrowth(seams(grow, "rows"), seams(grow, "columns"));
      sizes.put(size.getKey(), new LeafGrid.Size(cells, flaps, growth, grown));
    }
    return new LeafIndex(style, LeafGrid.of(sizes), dyed(json, style));
  }

  public Optional<Identifier> piece(
      final int leafWidth,
      final int height,
      final int column,
      final int row,
      final DoorHinge hinge,
      final DoorDye dye) {
    return grid.piece(leafWidth, height, column, row, hinge.asString()).map(name -> id(name, dye));
  }

  public Optional<Identifier> flapPiece(
      final int leafWidth,
      final int height,
      final int column,
      final DoorHinge hinge,
      final DoorDye dye) {
    return grid.flap(leafWidth, height, column, hinge.asString()).map(name -> id(name, dye));
  }

  public List<Identifier> pieces() {
    final List<String> names = grid.names().toList();
    return (dyed ? Arrays.stream(DoorDye.values()) : Stream.of(DoorDye.UNDYED))
        .flatMap(dye -> names.stream().map(name -> id(name, dye)))
        .toList();
  }

  private Identifier id(final String name, final DoorDye dye) {
    final String folder = dyed && dye != DoorDye.UNDYED ? dye.asString() + "/" : "";
    return Identifier.of(HeistCraft.MOD_ID, FOLDER + style + "/" + folder + name);
  }

  private static boolean dyed(final JsonObject json, final String style) {
    final JsonArray dyes = json.getAsJsonArray(DYES);
    if (dyes == null) {
      return false;
    }
    final List<String> named = new ArrayList<>();
    dyes.forEach(dye -> named.add(dye.getAsString()));
    final List<String> expected =
        Arrays.stream(DoorDye.values())
            .filter(dye -> dye != DoorDye.UNDYED)
            .map(DoorDye::asString)
            .toList();
    if (!named.equals(expected)) {
      throw new JsonParseException(
          "The leaves of " + style + " are dyed " + expected + ", not " + named);
    }
    return true;
  }

  private static List<String> names(
      final JsonObject hinges,
      final DoorHinge hinge,
      final int count,
      final String style,
      final String size) {
    final JsonArray names = hinges.getAsJsonArray(hinge.asString());
    if (names == null || names.size() != count) {
      throw new JsonParseException(
          "Leaf " + size + " of " + style + " needs one piece per cell on each hinge");
    }
    final List<String> grid = new ArrayList<>(names.size());
    names.forEach(name -> grid.add(name.getAsString()));
    return List.copyOf(grid);
  }

  private static List<List<Integer>> seams(final JsonObject grow, final String axis) {
    final JsonArray panels = grow.getAsJsonArray(axis);
    if (panels == null) {
      throw new JsonParseException("A leaf that grows lists its " + axis + " seams");
    }
    final List<List<Integer>> seams = new ArrayList<>();
    for (final JsonElement panel : panels) {
      final List<Integer> seam = new ArrayList<>();
      panel.getAsJsonArray().forEach(at -> seam.add(at.getAsInt()));
      if (seam.isEmpty()) {
        throw new JsonParseException("A panel that grows has at least one seam");
      }
      seams.add(seam);
    }
    return seams;
  }

  private static Map<String, String> grown(
      final JsonObject grow, final DoorHinge hinge, final String style, final String size) {
    final JsonObject names = grow.getAsJsonObject(hinge.asString());
    if (names == null) {
      throw new JsonParseException(
          "Leaf " + size + " of " + style + " needs grown pieces on each hinge");
    }
    final Map<String, String> grown = new HashMap<>();
    names.entrySet().forEach(name -> grown.put(name.getKey(), name.getValue().getAsString()));
    return Map.copyOf(grown);
  }

  private static int[] sides(final String size) {
    try {
      return LeafGrid.sides(size);
    } catch (final IllegalArgumentException e) {
      throw new JsonParseException(e.getMessage(), e);
    }
  }
}
