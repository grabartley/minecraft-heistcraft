package com.grahambartley.heistcraft.tools.doormodel.compose;

import java.util.Map;

public final class LeafParts {

  private static final Map<String, LeafPart> PARTS =
      Map.of(
          "slab", new SlabPart(),
          "frame", new FramePart(),
          "rails", new RailsPart(),
          "bays", new BaysPart(),
          "bands", new BandsPart(),
          "handle", new HandlePart(),
          "crest", new CrestPart(),
          "glint", new GlintPart(),
          "bars", new BarsPart(),
          "porthole", new PortholePart());

  private LeafParts() {}

  public static LeafPart of(final String name) {
    final LeafPart part = PARTS.get(name);
    if (part == null) {
      throw new IllegalArgumentException(
          "No leaf part is called "
              + name
              + ". The parts are "
              + PARTS.keySet().stream().sorted().toList());
    }
    return part;
  }
}
