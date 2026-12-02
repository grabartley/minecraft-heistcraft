package com.grahambartley.heistcraft.tools.doormodel.slice;

import java.nio.file.Path;
import java.util.List;
import java.util.Map;

public final class SwingSet {

  private SwingSet() {}

  public static int write(
      final Path out,
      final String base,
      final List<Map<String, Object>> elements,
      final Slots slots,
      final String particle) {
    final Map<String, Object> left = BlockModels.model(elements, slots, particle);
    final Map<String, Object> right =
        BlockModels.model(elements.stream().map(Mirror::z).toList(), slots, particle);
    BlockModels.write(out.resolve(base + "_left.json"), left);
    BlockModels.write(out.resolve(base + "_right.json"), right);
    BlockModels.write(
        out.resolve(base + "_left_open.json"),
        BlockModels.parent("heistcraft:block/" + base + "_right"));
    BlockModels.write(
        out.resolve(base + "_right_open.json"),
        BlockModels.parent("heistcraft:block/" + base + "_left"));
    return 4;
  }
}
