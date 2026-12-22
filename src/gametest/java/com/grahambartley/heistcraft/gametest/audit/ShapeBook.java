package com.grahambartley.heistcraft.gametest.audit;

import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.concurrent.ConcurrentHashMap;

public final class ShapeBook implements CellSource {

  private static final Set<String> CLIMBABLE =
      Set.of("minecraft:ladder", "minecraft:vine", "minecraft:scaffolding");
  private static final Set<String> SIDES = Set.of("north", "east", "south", "west");
  private final Map<String, AuditCell> known = new ConcurrentHashMap<>();

  @Override
  public AuditCell cell(
      final String block, final Map<String, String> properties, final int quarterTurns) {
    return known.computeIfAbsent(
        block + properties + quarterTurns, key -> measured(block, properties, quarterTurns));
  }

  private static AuditCell measured(
      final String block, final Map<String, String> properties, final int quarterTurns) {
    final Map<String, String> turned = turned(properties, quarterTurns);
    return new AuditCell(block, Map.copyOf(turned), BlockShapes.of(block, turned), trait(block));
  }

  static Map<String, String> turned(final Map<String, String> properties, final int quarterTurns) {
    final Map<String, String> turned = new TreeMap<>();
    properties.forEach(
        (name, value) -> {
          if (SIDES.contains(name)) {
            turned.put(Compass.turned(name, quarterTurns), value);
          } else if (name.equals("facing")) {
            turned.put(name, Compass.turned(value, quarterTurns));
          } else if (name.equals("axis") && !value.equals("y") && quarterTurns % 2 != 0) {
            turned.put(name, value.equals("x") ? "z" : "x");
          } else {
            turned.put(name, value);
          }
        });
    return turned;
  }

  private static AuditCell.Trait trait(final String block) {
    if (CLIMBABLE.contains(block)) {
      return AuditCell.Trait.CLIMBABLE;
    }
    return switch (block) {
      case "minecraft:water" -> AuditCell.Trait.WATER;
      case "minecraft:lava", "minecraft:fire" -> AuditCell.Trait.HAZARD;
      default -> AuditCell.Trait.PLAIN;
    };
  }
}
