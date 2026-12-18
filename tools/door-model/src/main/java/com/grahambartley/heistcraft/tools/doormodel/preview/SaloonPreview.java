package com.grahambartley.heistcraft.tools.doormodel.preview;

import com.grahambartley.heistcraft.tools.common.JsonReader;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;

public final class SaloonPreview {

  public static final String STYLE = "saloon_door";
  public static final String RESTING = "resting";
  public static final List<String> SWINGS = List.of(RESTING, "forward", "back");
  private static final List<String> HALVES = List.of("lower", "upper");

  public record Options(Path assets, String swing, Path out, Path vanilla) {}

  private SaloonPreview() {}

  public static String render(final Options options) {
    if (!SWINGS.contains(options.swing())) {
      throw new IllegalArgumentException(
          "A saloon door swings " + SWINGS + ", not " + options.swing());
    }
    final Stage stage = new Stage(options.assets(), options.vanilla());
    final Map<String, Object> states =
        Docs.map(
            JsonReader.object(
                    options.assets().resolve("blockstates/" + SaloonPreview.STYLE + ".json"))
                .get("variants"));
    final List<String> hinges = List.of("right", "left");
    for (int column = 0; column < hinges.size(); column++) {
      stageLeaf(stage, states, hinges.get(column), options.swing(), column * 16L);
    }
    stageLeaf(stage, states, "right", options.swing(), 48L);
    return stage.save(options.out());
  }

  private static void stageLeaf(
      final Stage stage,
      final Map<String, Object> states,
      final String hinge,
      final String swing,
      final long x) {
    for (int row = 0; row < HALVES.size(); row++) {
      final String key =
          "facing=south,half=" + HALVES.get(row) + ",hinge=" + hinge + ",swing=" + swing;
      final Map<String, Object> variant = Docs.map(states.get(key));
      if (variant == null) {
        throw new IllegalArgumentException("no variant for " + key);
      }
      stage.add(
          stage.resolve((String) variant.get("model")),
          ((Number) variant.getOrDefault("y", 0L)).longValue(),
          Docs.numbers(x, row * 16L, 0L));
    }
  }
}
