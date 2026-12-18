package com.grahambartley.heistcraft.client.render;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.grahambartley.heistcraft.HeistCraft;
import com.grahambartley.heistcraft.dye.DoorDye;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Stream;
import net.minecraft.block.enums.DoorHinge;
import net.minecraft.util.Identifier;

public record LeafIndex(
    String style,
    Map<String, List<String>> grids,
    Map<String, List<String>> flaps,
    Map<String, LeafGrowth> growth,
    Map<String, Map<String, String>> grown,
    boolean dyed,
    int widest,
    int tallest) {

  private static final String FOLDER = "block/leaf/";
  private static final String FLAP = "flap";
  private static final String GROW = "grow";
  private static final String DYES = "dyes";
  private static final String HINGED = "hinged";

  public LeafIndex {
    grids = Map.copyOf(grids);
    flaps = Map.copyOf(flaps);
    growth = Map.copyOf(growth);
    grown = Map.copyOf(grown);
  }

  public static LeafIndex parse(final String style, final JsonObject json) {
    final Map<String, List<String>> grids = new HashMap<>();
    final Map<String, List<String>> flaps = new HashMap<>();
    final Map<String, LeafGrowth> growth = new HashMap<>();
    final Map<String, Map<String, String>> grown = new HashMap<>();
    int widest = 0;
    int tallest = 0;
    final List<DoorHinge> hinged =
        !json.has(HINGED) || json.get(HINGED).getAsBoolean()
            ? List.of(DoorHinge.values())
            : List.of(DoorHinge.LEFT);
    for (final Map.Entry<String, JsonElement> size : json.getAsJsonObject("sizes").entrySet()) {
      final JsonObject hinges = size.getValue().getAsJsonObject();
      final JsonObject flap = hinges.getAsJsonObject(FLAP);
      final JsonObject grow = hinges.getAsJsonObject(GROW);
      final int[] sides = sides(size.getKey());
      widest = Math.max(widest, sides[0]);
      tallest = Math.max(tallest, sides[1]);
      if (grow != null) {
        growth.put(size.getKey(), new LeafGrowth(seams(grow, "rows"), seams(grow, "columns")));
      }
      for (final DoorHinge hinge : hinged) {
        final String key = key(size.getKey(), hinge);
        grids.put(key, names(hinges, hinge, sides[0] * sides[1], style, size.getKey()));
        if (flap != null) {
          flaps.put(key, names(flap, hinge, sides[0], style, size.getKey()));
        }
        if (grow != null) {
          grown.put(key, grown(grow, hinge, style, size.getKey()));
        }
      }
    }
    return new LeafIndex(style, grids, flaps, growth, grown, dyed(json, style), widest, tallest);
  }

  public Optional<Identifier> piece(
      final int leafWidth,
      final int height,
      final int column,
      final int row,
      final DoorHinge hinge,
      final DoorDye dye) {
    if (column < 0 || column >= leafWidth || row < 0 || row >= height) {
      return Optional.empty();
    }
    final int width = Math.min(leafWidth, widest);
    final int high = Math.min(height, tallest);
    final String size = width + "x" + high;
    final LeafGrowth grows = growth.getOrDefault(size, LeafGrowth.NONE);
    final Optional<LeafGrowth.Place> across =
        LeafGrowth.place(column, leafWidth, width, grows.columns());
    final Optional<LeafGrowth.Place> up = LeafGrowth.place(row, height, high, grows.rows());
    if (across.isEmpty() || up.isEmpty()) {
      return Optional.empty();
    }
    final String key = key(size, hinge);
    if (!across.get().grown() && !up.get().grown()) {
      return at(grids.get(key), up.get().index() * width + across.get().index(), dye);
    }
    return Optional.ofNullable(grown.get(key))
        .map(names -> names.get(across.get().token() + "," + up.get().token()))
        .map(name -> id(name, dye));
  }

  public Optional<Identifier> flapPiece(
      final int leafWidth,
      final int height,
      final int column,
      final DoorHinge hinge,
      final DoorDye dye) {
    if (column < 0 || column >= leafWidth) {
      return Optional.empty();
    }
    final int width = Math.min(leafWidth, widest);
    final String size = width + "x" + Math.min(height, tallest);
    return LeafGrowth.place(
            column, leafWidth, width, growth.getOrDefault(size, LeafGrowth.NONE).columns())
        .filter(place -> !place.grown())
        .flatMap(place -> at(flaps.get(key(size, hinge)), place.index(), dye));
  }

  public List<Identifier> pieces() {
    final List<String> names =
        Stream.of(
                grids.values().stream().flatMap(List::stream),
                flaps.values().stream().flatMap(List::stream),
                grown.values().stream().flatMap(cells -> cells.values().stream()))
            .flatMap(stream -> stream)
            .distinct()
            .sorted()
            .toList();
    return (dyed ? Arrays.stream(DoorDye.values()) : Stream.of(DoorDye.UNDYED))
        .flatMap(dye -> names.stream().map(name -> id(name, dye)))
        .toList();
  }

  private Optional<Identifier> at(final List<String> names, final int cell, final DoorDye dye) {
    if (names == null || cell < 0 || cell >= names.size()) {
      return Optional.empty();
    }
    return Optional.of(id(names.get(cell), dye));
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
    final String[] sides = size.split("x", -1);
    try {
      if (sides.length == 2) {
        return new int[] {Integer.parseInt(sides[0]), Integer.parseInt(sides[1])};
      }
    } catch (final NumberFormatException e) {
      throw new JsonParseException("A leaf size is width x height, not " + size, e);
    }
    throw new JsonParseException("A leaf size is width x height, not " + size);
  }

  private static String key(final String size, final DoorHinge hinge) {
    return size + "/" + hinge.asString();
  }
}
