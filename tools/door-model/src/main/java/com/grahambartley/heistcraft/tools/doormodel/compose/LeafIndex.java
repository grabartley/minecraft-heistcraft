package com.grahambartley.heistcraft.tools.doormodel.compose;

import com.grahambartley.heistcraft.leaf.LeafGrid;
import com.grahambartley.heistcraft.leaf.LeafGrowth;
import com.grahambartley.heistcraft.tools.common.JsonReader;
import com.grahambartley.heistcraft.tools.doormodel.preview.Docs;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public record LeafIndex(String style, LeafGrid grid) {

  private static final List<String> HINGES = List.of("left", "right");

  public static Optional<LeafIndex> of(final String style, final Path assets) {
    final Path file = assets.resolve(LeafWriter.INDEXES).resolve(style + ".json");
    if (!Files.isRegularFile(file)) {
      return Optional.empty();
    }
    final Map<String, LeafGrid.Size> sizes = new HashMap<>();
    Docs.map(JsonReader.object(file).get("sizes"))
        .forEach((size, hinges) -> sizes.put(size, size(Docs.map(hinges))));
    return Optional.of(new LeafIndex(style, LeafGrid.of(sizes)));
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

  private static LeafGrid.Size size(final Map<String, Object> hinges) {
    final Map<String, Object> flap =
        hinges.get(LeafComposer.FLAP) instanceof Map<?, ?>
            ? Docs.map(hinges.get(LeafComposer.FLAP))
            : Map.of();
    final Map<String, Object> grow =
        hinges.get(LeafWriter.GROW) instanceof Map<?, ?>
            ? Docs.map(hinges.get(LeafWriter.GROW))
            : Map.of();
    final Map<String, List<String>> cells = new HashMap<>();
    final Map<String, List<String>> flaps = new HashMap<>();
    final Map<String, Map<String, String>> grown = new HashMap<>();
    for (final String hinge : HINGES) {
      if (hinges.containsKey(hinge)) {
        cells.put(hinge, names(hinges.get(hinge)));
      }
      if (flap.containsKey(hinge)) {
        flaps.put(hinge, names(flap.get(hinge)));
      }
      if (grow.containsKey(hinge)) {
        final Map<String, String> pieces = new HashMap<>();
        Docs.map(grow.get(hinge)).forEach((cell, piece) -> pieces.put(cell, (String) piece));
        grown.put(hinge, pieces);
      }
    }
    final LeafGrowth growth =
        grow.isEmpty()
            ? LeafGrowth.NONE
            : new LeafGrowth(seams(grow.get("rows")), seams(grow.get("columns")));
    return new LeafGrid.Size(cells, flaps, growth, grown);
  }

  private static List<String> names(final Object names) {
    return Docs.list(names).stream().map(String.class::cast).toList();
  }

  private static List<List<Integer>> seams(final Object panels) {
    return Docs.list(panels).stream()
        .map(panel -> Docs.list(panel).stream().map(seam -> ((Number) seam).intValue()).toList())
        .toList();
  }
}
