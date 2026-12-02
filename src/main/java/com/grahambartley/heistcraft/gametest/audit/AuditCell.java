package com.grahambartley.heistcraft.gametest.audit;

import java.util.Map;

public record AuditCell(
    String block, Map<String, String> properties, BlockShape shape, Trait trait) {

  public enum Trait {
    PLAIN,
    CLIMBABLE,
    WATER,
    HAZARD
  }

  public static final AuditCell AIR =
      new AuditCell("minecraft:air", Map.of(), BlockShape.EMPTY, Trait.PLAIN);
  public static final AuditCell WALL =
      new AuditCell("audit:wall", Map.of(), BlockShape.FULL, Trait.PLAIN);
  public static final AuditCell GROUND =
      new AuditCell("audit:ground", Map.of(), BlockShape.FULL, Trait.PLAIN);

  public boolean isAir() {
    return block.endsWith(":air");
  }

  public boolean climbable() {
    return trait == Trait.CLIMBABLE;
  }

  public boolean water() {
    return trait == Trait.WATER;
  }

  public boolean hazard() {
    return trait == Trait.HAZARD;
  }

  public boolean hasBody() {
    return !shape.isEmpty();
  }

  public String property(final String name) {
    return properties.getOrDefault(name, "");
  }

  public boolean is(final String name) {
    return block.equals(name);
  }

  public boolean named(final String suffix) {
    return block.endsWith(suffix);
  }
}
