package com.grahambartley.heistcraft.tools.doormodel.compose;

import com.google.gson.JsonParser;
import com.grahambartley.heistcraft.leaf.LeafGrid;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;

public record LeafIndex(String style, LeafGrid grid) {

  public static Optional<LeafIndex> of(final String style, final Path assets) {
    final Path file = assets.resolve(LeafWriter.INDEXES).resolve(style + ".json");
    if (!Files.isRegularFile(file)) {
      return Optional.empty();
    }
    try {
      return Optional.of(
          new LeafIndex(
              style,
              LeafGrid.parse(
                  style, JsonParser.parseString(Files.readString(file)).getAsJsonObject())));
    } catch (final IOException e) {
      throw new UncheckedIOException(e);
    }
  }

  public Optional<String> model(
      final int leafWidth, final int height, final int column, final int row, final String hinge) {
    return grid.piece(leafWidth, height, column, row, hinge).map(this::model);
  }

  public Optional<String> flapModel(
      final int leafWidth, final int height, final int column, final String hinge) {
    return grid.flap(leafWidth, height, column, hinge).map(this::model);
  }

  private String model(final String piece) {
    return "heistcraft:block/leaf/" + style + "/" + piece;
  }
}
