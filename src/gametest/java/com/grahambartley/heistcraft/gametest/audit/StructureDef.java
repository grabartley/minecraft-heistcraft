package com.grahambartley.heistcraft.gametest.audit;

import java.util.OptionalInt;

public record StructureDef(
    String name,
    String startPool,
    int depth,
    OptionalInt groundY,
    boolean buried,
    String vault,
    int boxes) {

  public StructureDef(
      final String name,
      final String startPool,
      final int depth,
      final OptionalInt groundY,
      final boolean buried) {
    this(name, startPool, depth, groundY, buried, "", 0);
  }
}
