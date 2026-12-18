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
    boolean dyed,
    int widest,
    int tallest) {

  private static final String FOLDER = "block/leaf/";
  private static final String FLAP = "flap";
  private static final String DYES = "dyes";
  private static final String HINGED = "hinged";

  public LeafIndex {
    grids = Map.copyOf(grids);
    flaps = Map.copyOf(flaps);
  }

  public static LeafIndex parse(final String style, final JsonObject json) {
    final Map<String, List<String>> grids = new HashMap<>();
    final Map<String, List<String>> flaps = new HashMap<>();
    int widest = 0;
    int tallest = 0;
    final List<DoorHinge> hinged =
        !json.has(HINGED) || json.get(HINGED).getAsBoolean()
            ? List.of(DoorHinge.values())
            : List.of(DoorHinge.LEFT);
    for (final Map.Entry<String, JsonElement> size : json.getAsJsonObject("sizes").entrySet()) {
      final JsonObject hinges = size.getValue().getAsJsonObject();
      final JsonObject flap = hinges.getAsJsonObject(FLAP);
      final int[] sides = sides(size.getKey());
      widest = Math.max(widest, sides[0]);
      tallest = Math.max(tallest, sides[1]);
      for (final DoorHinge hinge : hinged) {
        final String key = key(size.getKey(), hinge);
        grids.put(key, names(hinges, hinge, sides[0] * sides[1], style, size.getKey()));
        if (flap != null) {
          flaps.put(key, names(flap, hinge, sides[0], style, size.getKey()));
        }
      }
    }
    return new LeafIndex(style, grids, flaps, dyed(json, style), widest, tallest);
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
    return at(
        grids.get(key(width + "x" + Math.min(height, tallest), hinge)),
        fitted(row, height, tallest) * width + fitted(column, leafWidth, widest),
        dye);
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
    return at(
        flaps.get(key(Math.min(leafWidth, widest) + "x" + Math.min(height, tallest), hinge)),
        fitted(column, leafWidth, widest),
        dye);
  }

  public List<Identifier> pieces() {
    final List<String> names =
        Stream.concat(grids.values().stream(), flaps.values().stream())
            .flatMap(List::stream)
            .distinct()
            .sorted()
            .toList();
    return (dyed ? Arrays.stream(DoorDye.values()) : Stream.of(DoorDye.UNDYED))
        .flatMap(dye -> names.stream().map(name -> id(name, dye)))
        .toList();
  }

  static int fitted(final int cell, final int cells, final int largest) {
    if (cells <= largest) {
      return cell;
    }
    final int edge = largest / 2;
    final int fromFarEnd = cells - 1 - cell;
    if (cell < edge) {
      return cell;
    }
    return fromFarEnd < edge ? largest - 1 - fromFarEnd : edge;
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
