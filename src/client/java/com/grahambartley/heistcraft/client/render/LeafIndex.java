package com.grahambartley.heistcraft.client.render;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.grahambartley.heistcraft.HeistCraft;
import com.grahambartley.heistcraft.dye.DoorDye;
import com.grahambartley.heistcraft.leaf.LeafGrid;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Stream;
import net.minecraft.block.enums.DoorHinge;
import net.minecraft.util.Identifier;

public final class LeafIndex {

  private static final String FOLDER = "block/leaf/";

  private record Layout(int leafWidth, int height, DoorHinge hinge, DoorDye dye) {}

  private final String style;
  private final LeafGrid grid;
  private final boolean dyed;
  private final Map<Layout, List<Optional<Identifier>>> cells = new ConcurrentHashMap<>();
  private final Map<Layout, List<Optional<Identifier>>> flaps = new ConcurrentHashMap<>();

  private LeafIndex(final String style, final LeafGrid grid, final boolean dyed) {
    this.style = style;
    this.grid = grid;
    this.dyed = dyed;
  }

  public static LeafIndex parse(final String style, final JsonObject json) {
    return new LeafIndex(style, LeafGrid.parse(style, json), dyed(json, style));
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
    return cells
        .computeIfAbsent(new Layout(leafWidth, height, hinge, drawn(dye)), this::cellsOf)
        .get(row * leafWidth + column);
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
    return flaps
        .computeIfAbsent(new Layout(leafWidth, height, hinge, drawn(dye)), this::flapsOf)
        .get(column);
  }

  private DoorDye drawn(final DoorDye dye) {
    return dyed ? dye : DoorDye.UNDYED;
  }

  private List<Optional<Identifier>> cellsOf(final Layout layout) {
    final List<Optional<Identifier>> found = new ArrayList<>();
    for (int row = 0; row < layout.height(); row++) {
      for (int column = 0; column < layout.leafWidth(); column++) {
        found.add(
            grid.piece(layout.leafWidth(), layout.height(), column, row, layout.hinge().asString())
                .map(name -> id(name, layout.dye())));
      }
    }
    return List.copyOf(found);
  }

  private List<Optional<Identifier>> flapsOf(final Layout layout) {
    final List<Optional<Identifier>> found = new ArrayList<>();
    for (int column = 0; column < layout.leafWidth(); column++) {
      found.add(
          grid.flap(layout.leafWidth(), layout.height(), column, layout.hinge().asString())
              .map(name -> id(name, layout.dye())));
    }
    return List.copyOf(found);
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
    final JsonArray dyes = json.getAsJsonArray(LeafGrid.DYES);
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
}
