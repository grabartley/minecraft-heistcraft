package com.grahambartley.heistcraft.tools.doormodel.compose;

import static java.util.Map.entry;

import java.util.Map;

public final class LeafParts {

  private static final Map<String, LeafPart> PARTS =
      Map.ofEntries(
          entry("slab", new SlabPart()),
          entry("frame", new FramePart()),
          entry("rails", new RailsPart()),
          entry("bays", new BaysPart()),
          entry("bands", new BandsPart()),
          entry("handle", new HandlePart()),
          entry("crest", new CrestPart()),
          entry("glint", new GlintPart()),
          entry("bars", new BarsPart()),
          entry("porthole", new PortholePart()),
          entry("creep", new CreepPart()),
          entry("spots", new SpotsPart()),
          entry("cluster", new ClusterPart()),
          entry("flap", new FlapPart()));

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
