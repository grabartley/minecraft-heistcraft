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
import java.util.Optional;
import java.util.stream.Stream;
import net.minecraft.block.enums.DoorHinge;
import net.minecraft.util.Identifier;

public record LeafIndex(String style, LeafGrid grid, boolean dyed) {

  private static final String FOLDER = "block/leaf/";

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
