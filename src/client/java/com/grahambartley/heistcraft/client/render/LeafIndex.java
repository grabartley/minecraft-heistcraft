package com.grahambartley.heistcraft.client.render;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.grahambartley.heistcraft.HeistCraft;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import net.minecraft.block.enums.DoorHinge;
import net.minecraft.util.Identifier;

public record LeafIndex(String style, Map<String, List<String>> grids) {

  private static final String FOLDER = "block/leaf/";

  public LeafIndex {
    grids = Map.copyOf(grids);
  }

  public static LeafIndex parse(final String style, final JsonObject json) {
    final Map<String, List<String>> grids = new HashMap<>();
    for (final Map.Entry<String, JsonElement> size : json.getAsJsonObject("sizes").entrySet()) {
      for (final DoorHinge hinge : DoorHinge.values()) {
        final JsonArray names = size.getValue().getAsJsonObject().getAsJsonArray(hinge.asString());
        final List<String> grid = new ArrayList<>(names.size());
        names.forEach(name -> grid.add(name.getAsString()));
        grids.put(key(size.getKey(), hinge), List.copyOf(grid));
      }
    }
    return new LeafIndex(style, grids);
  }

  public Optional<Identifier> piece(
      final int leafWidth,
      final int height,
      final int column,
      final int row,
      final DoorHinge hinge) {
    final List<String> grid = grids.get(key(leafWidth + "x" + height, hinge));
    final int cell = row * leafWidth + column;
    if (grid == null || column < 0 || column >= leafWidth || cell < 0 || cell >= grid.size()) {
      return Optional.empty();
    }
    return Optional.of(id(grid.get(cell)));
  }

  public List<Identifier> pieces() {
    return grids.values().stream().flatMap(List::stream).distinct().sorted().map(this::id).toList();
  }

  private Identifier id(final String name) {
    return Identifier.of(HeistCraft.MOD_ID, FOLDER + style + "/" + name);
  }

  private static String key(final String size, final DoorHinge hinge) {
    return size + "/" + hinge.asString();
  }
}
