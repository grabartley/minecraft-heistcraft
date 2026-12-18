package com.grahambartley.heistcraft.tools.doormodel.compose;

import com.grahambartley.heistcraft.tools.common.JsonReader;
import com.grahambartley.heistcraft.tools.doormodel.preview.Docs;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public record LeafIndex(String style, Map<String, Object> sizes) {

  public static Optional<LeafIndex> of(final String style, final Path assets) {
    final Path file = assets.resolve(LeafWriter.INDEXES).resolve(style + ".json");
    if (!Files.isRegularFile(file)) {
      return Optional.empty();
    }
    return Optional.of(new LeafIndex(style, Docs.map(JsonReader.object(file).get("sizes"))));
  }

  public Optional<String> model(
      final int leafWidth, final int height, final int column, final int row, final String hinge) {
    final Object size = sizes.get(leafWidth + "x" + height);
    if (size == null) {
      return Optional.empty();
    }
    final List<Object> grid = Docs.list(Docs.map(size).get(hinge));
    return Optional.of("heistcraft:block/leaf/" + style + "/" + grid.get(row * leafWidth + column));
  }

  public Optional<String> flapModel(
      final int leafWidth, final int height, final int column, final String hinge) {
    final Object size = sizes.get(leafWidth + "x" + height);
    if (size == null || !(Docs.map(size).get(LeafComposer.FLAP) instanceof Map<?, ?> flaps)) {
      return Optional.empty();
    }
    final List<Object> row = Docs.list(flaps.get(hinge));
    return Optional.of("heistcraft:block/leaf/" + style + "/" + row.get(column));
  }
}
